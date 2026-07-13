package cn.iocoder.yudao.module.studypilot.controller.admin.ai;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.ai.dal.dataobject.knowledge.AiKnowledgeDO;
import cn.iocoder.yudao.module.ai.dal.dataobject.knowledge.AiKnowledgeDocumentDO;
import cn.iocoder.yudao.module.studypilot.controller.admin.ai.vo.StudyPilotKnowledgeCreateReqVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.ai.vo.StudyPilotRagChatReqVO;
import cn.iocoder.yudao.module.studypilot.service.ai.StudyPilotRagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * StudyPilot RAG 知识库问答 Controller
 *
 * 提供文件上传 → 解析 → 向量化 → 检索增强生成的完整 RAG 流程。
 * 依赖 yudao-module-ai 的现有知识库、向量检索能力。
 */
@Tag(name = "StudyPilot RAG 知识库问答")
@RestController
@RequestMapping("/studypilot/rag")
public class StudyPilotRagController {

    @Resource
    private StudyPilotRagService studyPilotRagService;

    // ========== 知识库管理 ==========

    @PostMapping("/knowledge/create")
    @Operation(summary = "创建知识库")
    public CommonResult<Long> createKnowledgeBase(@Valid @RequestBody StudyPilotKnowledgeCreateReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyPilotRagService.createKnowledgeBase(userId, reqVO.getName(), reqVO.getDescription()));
    }

    @GetMapping("/knowledge/list")
    @Operation(summary = "获取知识库列表")
    public CommonResult<List<AiKnowledgeDO>> getKnowledgeBaseList() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyPilotRagService.getKnowledgeBaseList(userId));
    }

    @DeleteMapping("/knowledge/delete")
    @Operation(summary = "删除知识库")
    @Parameter(name = "id", description = "知识库编号", required = true)
    public CommonResult<Boolean> deleteKnowledgeBase(@RequestParam("id") Long id) {
        studyPilotRagService.deleteKnowledgeBase(id);
        return success(true);
    }

    // ========== 文档管理 ==========

    @PostMapping("/document/upload")
    @Operation(summary = "上传学习文档（支持 PDF/TXT/DOCX/MD）")
    public CommonResult<Long> uploadDocument(
            @RequestParam("knowledgeId") Long knowledgeId,
            @RequestParam("file") MultipartFile file) {
        return success(studyPilotRagService.uploadDocument(knowledgeId, file));
    }

    @GetMapping("/document/list")
    @Operation(summary = "获取文档列表")
    @Parameter(name = "knowledgeId", description = "知识库编号", required = true)
    public CommonResult<List<AiKnowledgeDocumentDO>> getDocumentList(
            @RequestParam("knowledgeId") Long knowledgeId) {
        return success(studyPilotRagService.getDocumentList(knowledgeId));
    }

    @DeleteMapping("/document/delete")
    @Operation(summary = "删除文档")
    @Parameter(name = "id", description = "文档编号", required = true)
    public CommonResult<Boolean> deleteDocument(@RequestParam("id") Long id) {
        studyPilotRagService.deleteDocument(id);
        return success(true);
    }

    // ========== RAG 问答 ==========

    @PostMapping("/chat")
    @Operation(summary = "RAG 问答：基于已上传的学习资料回答问题")
    public CommonResult<String> ragChat(@Valid @RequestBody StudyPilotRagChatReqVO reqVO) {
        return success(studyPilotRagService.ragChat(reqVO.getKnowledgeId(), reqVO.getQuestion()));
    }

    @PostMapping("/chat-stream")
    @Operation(summary = "RAG 问答（流式）：基于已上传的学习资料流式回答问题")
    public ResponseEntity<StreamingResponseBody> ragChatStream(
            @Valid @RequestBody StudyPilotRagChatReqVO reqVO) {
        StreamingResponseBody stream = outputStream -> {
            try {
                studyPilotRagService.ragChatStream(reqVO.getKnowledgeId(), reqVO.getQuestion(), outputStream);
            } catch (Exception e) {
                // 捕获所有异常，确保流能正常关闭
                String errorMsg = "\n\n❌ 回答生成失败: " + e.getMessage();
                outputStream.write(errorMsg.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                outputStream.flush();
            }
        };
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "plain", java.nio.charset.StandardCharsets.UTF_8))
                .body(stream);
    }
}
