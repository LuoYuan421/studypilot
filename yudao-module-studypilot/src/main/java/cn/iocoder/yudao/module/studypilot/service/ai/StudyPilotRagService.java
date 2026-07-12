package cn.iocoder.yudao.module.studypilot.service.ai;

import cn.iocoder.yudao.module.ai.dal.dataobject.knowledge.AiKnowledgeDO;
import cn.iocoder.yudao.module.ai.dal.dataobject.knowledge.AiKnowledgeDocumentDO;
import org.springframework.web.multipart.MultipartFile;
import java.io.OutputStream;
import java.util.List;

/**
 * StudyPilot RAG 知识库问答 Service 接口
 *
 * 基于 yudao-module-ai 的现有知识库、向量检索能力，
 * 为学习场景提供文件上传 → 解析切片 → 向量化存储 → 检索增强生成 的完整 RAG 流程。
 */
public interface StudyPilotRagService {

    // ========== 知识库管理 ==========

    /**
     * 创建用户的学习知识库
     *
     * @param userId      用户编号
     * @param name        知识库名称
     * @param description 知识库描述
     * @return 知识库编号
     */
    Long createKnowledgeBase(Long userId, String name, String description);

    /**
     * 获取用户的学习知识库列表
     *
     * @param userId 用户编号
     * @return 知识库列表
     */
    List<AiKnowledgeDO> getKnowledgeBaseList(Long userId);

    /**
     * 删除知识库
     *
     * @param knowledgeId 知识库编号
     */
    void deleteKnowledgeBase(Long knowledgeId);

    // ========== 文档管理 ==========

    /**
     * 上传文档并处理（解析 → 切片 → 向量化）
     *
     * @param knowledgeId 知识库编号
     * @param file        上传的文件（支持 PDF、TXT、DOCX、MD 等格式）
     * @return 文档编号
     */
    Long uploadDocument(Long knowledgeId, MultipartFile file);

    /**
     * 获取知识库下的文档列表
     *
     * @param knowledgeId 知识库编号
     * @return 文档列表
     */
    List<AiKnowledgeDocumentDO> getDocumentList(Long knowledgeId);

    /**
     * 删除文档（同时删除向量数据）
     *
     * @param documentId 文档编号
     */
    void deleteDocument(Long documentId);

    // ========== RAG 问答 ==========

    /**
     * RAG 问答：检索知识库 → 增强上下文 → LLM 生成
     *
     * @param knowledgeId 知识库编号
     * @param question    用户问题
     * @return AI 回答
     */
    String ragChat(Long knowledgeId, String question);

    /**
     * RAG 问答（流式）：检索知识库 → 流式输出 LLM 生成结果
     *
     * @param knowledgeId 知识库编号
     * @param question    用户问题
     * @param outputStream 输出流，用于写入流式结果
     */
    void ragChatStream(Long knowledgeId, String question, OutputStream outputStream);
}
