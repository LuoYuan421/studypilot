package cn.iocoder.yudao.module.studypilot.controller.admin.study.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学习记录创建 Request VO
 */
@Data
public class StudyRecordCreateReqVO {

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotNull(message = "学习时长不能为空")
    private Integer duration;

    private String content;

    private Integer satisfaction;
}
