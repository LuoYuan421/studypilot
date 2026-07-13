package cn.iocoder.yudao.module.studypilot.service.ai.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.module.ai.dal.dataobject.knowledge.AiKnowledgeDO;
import cn.iocoder.yudao.module.ai.dal.dataobject.knowledge.AiKnowledgeDocumentDO;
import cn.iocoder.yudao.module.ai.dal.mysql.knowledge.AiKnowledgeDocumentMapper;
import cn.iocoder.yudao.module.ai.dal.mysql.knowledge.AiKnowledgeMapper;
import cn.iocoder.yudao.module.ai.enums.model.AiModelTypeEnum;
import cn.iocoder.yudao.module.ai.service.knowledge.AiKnowledgeDocumentService;
import cn.iocoder.yudao.module.ai.service.knowledge.AiKnowledgeSegmentService;
import cn.iocoder.yudao.module.ai.service.knowledge.AiKnowledgeService;
import cn.iocoder.yudao.module.ai.service.knowledge.bo.AiKnowledgeSegmentSearchReqBO;
import cn.iocoder.yudao.module.ai.service.knowledge.bo.AiKnowledgeSegmentSearchRespBO;
import cn.iocoder.yudao.module.ai.service.model.AiModelService;
import cn.iocoder.yudao.module.studypilot.service.ai.StudyPilotRagService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.tokenizer.TokenCountEstimator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.studypilot.enums.ErrorCodeConstants.*;

/**
 * StudyPilot RAG 知识库问答 Service 实现类
 *
 * 核心流程：
 * 1. 上传文件 → Tika 解析 → TokenTextSplitter 切片 → Embedding 向量化 → 存入 VectorStore
 * 2. 用户提问 → 向量检索 TopK → 拼接上下文 Prompt → LLM 生成回答
 */
@Slf4j
@Service
public class StudyPilotRagServiceImpl implements StudyPilotRagService {

    /** 默认分片大小（Token 数） */
    private static final int DEFAULT_SEGMENT_MAX_TOKENS = 500;
    /** 默认 TopK 检索数量 */
    private static final int DEFAULT_TOP_K = 5;
    /** 默认相似度阈值 */
    private static final double DEFAULT_SIMILARITY_THRESHOLD = 0.5;

    @Resource
    private AiKnowledgeService aiKnowledgeService;
    @Resource
    private AiKnowledgeDocumentService aiKnowledgeDocumentService;
    @Resource
    private AiKnowledgeSegmentService aiKnowledgeSegmentService;
    @Resource
    private AiModelService aiModelService;
    @Resource
    private AiKnowledgeMapper aiKnowledgeMapper;
    @Resource
    private AiKnowledgeDocumentMapper aiKnowledgeDocumentMapper;
    @Resource
    private TokenCountEstimator tokenCountEstimator;

    private final ChatClient chatClient;

    public StudyPilotRagServiceImpl(@Qualifier("openAiChatModel") ChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    // ========== 知识库管理 ==========

    @Override
    public Long createKnowledgeBase(Long userId, String name, String description) {
        // 1. 查找可用的 Embedding 模型
        var embeddingModel = aiModelService.getModelListByStatusAndType(
                CommonStatusEnum.ENABLE.getStatus(),
                AiModelTypeEnum.EMBEDDING.getType(),
                null);
        if (CollUtil.isEmpty(embeddingModel)) {
            throw exception(KNOWLEDGE_EMBEDDING_MODEL_NOT_CONFIGURED);
        }

        // 2. 构建知识库创建请求
        var reqVO = new cn.iocoder.yudao.module.ai.controller.admin.knowledge.vo.knowledge.AiKnowledgeSaveReqVO();
        reqVO.setName(name);
        reqVO.setDescription(description);
        reqVO.setEmbeddingModelId(embeddingModel.get(0).getId());
        reqVO.setTopK(DEFAULT_TOP_K);
        reqVO.setSimilarityThreshold(DEFAULT_SIMILARITY_THRESHOLD);
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());

        // 3. 创建知识库
        return aiKnowledgeService.createKnowledge(reqVO);
    }

    @Override
    public List<AiKnowledgeDO> getKnowledgeBaseList(Long userId) {
        // 简化实现：获取所有启用的知识库
        // 实际可按 userId 过滤（需扩展 ai_knowledge 表）
        return aiKnowledgeService.getKnowledgeSimpleListByStatus(CommonStatusEnum.ENABLE.getStatus());
    }

    @Override
    public void deleteKnowledgeBase(Long knowledgeId) {
        aiKnowledgeService.deleteKnowledge(knowledgeId);
    }

    // ========== 文档管理 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long uploadDocument(Long knowledgeId, MultipartFile file) {
        // 1. 校验知识库存在
        aiKnowledgeService.validateKnowledgeExists(knowledgeId);

        // 2. 读取文件内容（使用 Tika 自动解析格式：PDF、DOCX、TXT、MD 等）
        String content = parseFileContent(file);

        if (StrUtil.isBlank(content)) {
            throw exception(KNOWLEDGE_DOCUMENT_FILE_READ_FAIL);
        }

        // 3. 文档记录入库
        AiKnowledgeDocumentDO documentDO = new AiKnowledgeDocumentDO();
        documentDO.setKnowledgeId(knowledgeId);
        documentDO.setName(file.getOriginalFilename());
        documentDO.setContent(content);
        documentDO.setContentLength(content.length());
        documentDO.setTokens(tokenCountEstimator.estimate(content));
        documentDO.setSegmentMaxTokens(DEFAULT_SEGMENT_MAX_TOKENS);
        documentDO.setUrl(""); // 上传文件无 URL
        documentDO.setRetrievalCount(0);
        documentDO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        aiKnowledgeDocumentMapper.insert(documentDO);

        // 4. 文档切片 + 向量化（同步处理）
        // 注意：使用同步方式，确保返回给用户时文档已完全索引
        // 如果用 @Async 异步，异常会被吞掉且用户无法立即使用
        try {
            aiKnowledgeSegmentService.createKnowledgeSegmentBySplitContent(documentDO.getId(), content);
            log.info("[uploadDocument][知识库({}) 上传文档({}) 成功，切片+向量化完成，内容长度: {}]",
                    knowledgeId, file.getOriginalFilename(), content.length());
        } catch (Exception e) {
            log.error("[uploadDocument][知识库({}) 上传文档({}) 切片/向量化失败]",
                    knowledgeId, file.getOriginalFilename(), e);
            // 文档记录已保存，但切片失败，删除文档记录
            aiKnowledgeDocumentMapper.deleteById(documentDO.getId());
            String errMsg = e.getMessage();
            if (errMsg != null && (errMsg.contains("Connection") || errMsg.contains("timeout")
                    || errMsg.contains("503") || errMsg.contains("502"))) {
                throw new RuntimeException("文档向量化失败：AI 模型连接超时，请检查网络或 API Key 配置", e);
            }
            throw new RuntimeException("文档处理失败: " + errMsg, e);
        }
        return documentDO.getId();
    }

    @Override
    public List<AiKnowledgeDocumentDO> getDocumentList(Long knowledgeId) {
        return aiKnowledgeDocumentService.getKnowledgeDocumentListByKnowledgeId(knowledgeId);
    }

    @Override
    public void deleteDocument(Long documentId) {
        aiKnowledgeDocumentService.deleteKnowledgeDocument(documentId);
    }

    // ========== RAG 问答 ==========

    @Override
    public String ragChat(Long knowledgeId, String question) {
        // 1. 校验知识库存在
        aiKnowledgeService.validateKnowledgeExists(knowledgeId);

        // 2. 向量搜索：检索最相关的段落
        AiKnowledgeSegmentSearchReqBO searchReq = new AiKnowledgeSegmentSearchReqBO();
        searchReq.setKnowledgeId(knowledgeId);
        searchReq.setContent(question);
        searchReq.setTopK(DEFAULT_TOP_K);
        searchReq.setSimilarityThreshold(DEFAULT_SIMILARITY_THRESHOLD);

        List<AiKnowledgeSegmentSearchRespBO> segments = aiKnowledgeSegmentService.searchKnowledgeSegment(searchReq);

        // 3. 构建增强 Prompt
        String augmentedPrompt = buildRagPrompt(question, segments);

        // 4. LLM 生成回答
        String systemPrompt = "你是一个专业的学习助手，名叫 StudyPilot。请根据提供的参考资料回答用户问题。\n" +
                "要求：\n" +
                "1. 优先使用参考资料中的内容来回答问题\n" +
                "2. 如果参考资料不足以回答，诚实地说明你不知道\n" +
                "3. 在回答中引用参考来源的编号，例如 [1]、[2]\n" +
                "4. 使用中文回答，语气亲切友好，适合学习者理解";

        return chatClient.prompt()
                .system(systemPrompt)
                .user(augmentedPrompt)
                .call()
                .content();
    }

    // ========== RAG 问答（流式） ==========

    @Override
    public void ragChatStream(Long knowledgeId, String question, OutputStream outputStream) {
        // 1. 校验知识库存在
        aiKnowledgeService.validateKnowledgeExists(knowledgeId);

        // 2. 向量搜索：检索最相关的段落
        AiKnowledgeSegmentSearchReqBO searchReq = new AiKnowledgeSegmentSearchReqBO();
        searchReq.setKnowledgeId(knowledgeId);
        searchReq.setContent(question);
        searchReq.setTopK(DEFAULT_TOP_K);
        searchReq.setSimilarityThreshold(DEFAULT_SIMILARITY_THRESHOLD);

        List<AiKnowledgeSegmentSearchRespBO> segments;
        try {
            segments = aiKnowledgeSegmentService.searchKnowledgeSegment(searchReq);
        } catch (Exception e) {
            log.error("[ragChatStream][知识库({}) 向量检索失败]", knowledgeId, e);
            String errorMsg = "向量检索失败，请检查知识库是否已正确索引: " + e.getMessage();
            try {
                outputStream.write(errorMsg.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                outputStream.flush();
            } catch (IOException ignored) {}
            return;
        }

        // 3. 构建增强 Prompt
        String augmentedPrompt = buildRagPrompt(question, segments);

        // 4. 流式调用 LLM（普通流式输出，无 SSE data: 前缀）
        String systemPrompt = "你是一个专业的学习助手，名叫 StudyPilot。请根据提供的参考资料回答用户问题。\n" +
                "要求：\n" +
                "1. 优先使用参考资料中的内容来回答问题\n" +
                "2. 如果参考资料不足以回答，诚实地说明你不知道\n" +
                "3. 在回答中引用参考来源的编号，例如 [1]、[2]\n" +
                "4. 使用中文回答，语气亲切友好，适合学习者理解";

        StringBuilder buffer = new StringBuilder();
        String SENTENCE_DELIMITERS = "。！？.!?\n";
        int MIN_FLUSH_LENGTH = 10;

        // 用闭锁等待流式完成，避免 Spring 提前关闭响应
        CountDownLatch latch = new CountDownLatch(1);

        try {
            chatClient.prompt()
                    .system(systemPrompt)
                    .user(augmentedPrompt)
                    .stream()
                    .content()
                    .subscribe(
                        chunk -> {
                            try {
                                buffer.append(chunk);
                                String current = buffer.toString();
                                boolean hasDelimiter = StrUtil.containsAny(current, SENTENCE_DELIMITERS);
                                if ((hasDelimiter && current.length() >= MIN_FLUSH_LENGTH) || current.length() >= 50) {
                                    int flushEnd = -1;
                                    for (int i = current.length() - 1; i >= 0; i--) {
                                        if (SENTENCE_DELIMITERS.indexOf(current.charAt(i)) >= 0) {
                                            flushEnd = i + 1;
                                            break;
                                        }
                                    }
                                    String toSend;
                                    if (flushEnd > 0) {
                                        toSend = current.substring(0, flushEnd);
                                        buffer.delete(0, flushEnd);
                                    } else {
                                        toSend = current;
                                        buffer.setLength(0);
                                    }
                                    outputStream.write(toSend.getBytes(StandardCharsets.UTF_8));
                                    outputStream.flush();
                                }
                            } catch (IOException e) {
                                // 客户端断开连接
                            }
                        },
                        error -> {
                            try {
                                if (buffer.length() > 0) {
                                    outputStream.write(buffer.toString().getBytes(StandardCharsets.UTF_8));
                                    outputStream.flush();
                                }
                                outputStream.write(("\n\n❌ 回答生成失败: " + error.getMessage()).getBytes(StandardCharsets.UTF_8));
                                outputStream.flush();
                            } catch (IOException ignored) {}
                            latch.countDown();
                        },
                        () -> {
                            try {
                                if (buffer.length() > 0) {
                                    outputStream.write(buffer.toString().getBytes(StandardCharsets.UTF_8));
                                    outputStream.flush();
                                }
                            } catch (IOException ignored) {}
                            latch.countDown();
                        }
                    );
        } catch (Exception e) {
            log.error("[ragChatStream][知识库({}) LLM 流式调用失败]", knowledgeId, e);
            try {
                outputStream.write(("\n\n❌ 回答生成失败: " + e.getMessage()).getBytes(StandardCharsets.UTF_8));
                outputStream.flush();
            } catch (IOException ignored) {}
            latch.countDown();
        }

        // 等待流式完成（最长 180 秒）
        try {
            latch.await(180, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[ragChatStream][知识库({}) 流式等待被中断]", knowledgeId);
        } finally {
            try {
                outputStream.close();
            } catch (IOException ignored) {}
        }
    }

    // ========== 私有方法 ==========

    /**
     * 使用 Tika 解析上传文件的内容
     */
    private String parseFileContent(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return fileName; // 传递文件名给 Tika，帮助类型检测
                }
            };
            TikaDocumentReader reader = new TikaDocumentReader(resource);
            var documents = reader.get();
            if (CollUtil.isNotEmpty(documents)) {
                String text = documents.get(0).getText();
                if (StrUtil.isNotBlank(text)) {
                    return text;
                }
            }
            log.warn("[parseFileContent][文件({}) Tika 解析返回空内容，请确认文件非空]", fileName);
            throw new RuntimeException("文件内容为空，请确认文件非空且格式正确");
        } catch (Exception e) {
            log.error("[parseFileContent][文件({}) 解析失败: {}]", fileName, e.getMessage(), e);
            throw exception(KNOWLEDGE_DOCUMENT_FILE_READ_FAIL, e.getMessage());
        }
    }

    /**
     * 构建 RAG 增强 Prompt
     *
     * 格式：
     *  参考来源：
     *  [1] xxx
     *  [2] xxx
     *
     *  问题：xxx
     */
    private String buildRagPrompt(String question, List<AiKnowledgeSegmentSearchRespBO> segments) {
        StringBuilder prompt = new StringBuilder();

        // 如果有检索到相关段落，拼接为参考上下文
        if (CollUtil.isNotEmpty(segments)) {
            prompt.append("以下是从学习资料中检索到的相关内容：\n\n");
            for (int i = 0; i < segments.size(); i++) {
                AiKnowledgeSegmentSearchRespBO seg = segments.get(i);
                prompt.append("[").append(i + 1).append("] ")
                        .append(seg.getContent())
                        .append("\n\n");
            }
            prompt.append("---\n\n");
        }

        prompt.append("用户的问题是：").append(question);

        return prompt.toString();
    }
}
