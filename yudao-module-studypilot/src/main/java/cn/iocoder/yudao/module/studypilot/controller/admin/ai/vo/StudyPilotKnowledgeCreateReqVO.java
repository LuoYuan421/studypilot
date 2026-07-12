package cn.iocoder.yudao.module.studypilot.controller.admin.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * StudyPilot RAG 知识库创建 Request VO
 */
@Schema(description = "StudyPilot RAG 知识库创建 Request VO")
@Data
public class StudyPilotKnowledgeCreateReqVO {

    @Schema(description = "知识库名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "Java学习笔记")
    @NotBlank(message = "知识库名称不能为空")
    private String name;

    @Schema(description = "知识库描述", example = "我的Java学习资料库")
    private String description;
}
