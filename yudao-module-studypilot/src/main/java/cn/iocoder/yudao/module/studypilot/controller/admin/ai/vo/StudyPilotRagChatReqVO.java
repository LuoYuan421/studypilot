package cn.iocoder.yudao.module.studypilot.controller.admin.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * StudyPilot RAG 问答 Request VO
 */
@Schema(description = "StudyPilot RAG 问答 Request VO")
@Data
public class StudyPilotRagChatReqVO {

    @Schema(description = "知识库编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "知识库编号不能为空")
    private Long knowledgeId;

    @Schema(description = "用户问题", requiredMode = Schema.RequiredMode.REQUIRED, example = "HashMap的工作原理是什么？")
    @NotBlank(message = "问题不能为空")
    private String question;
}
