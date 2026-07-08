package cn.iocoder.yudao.module.studypilot.controller.admin.study.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习任务创建 Request VO
 */
@Data
public class StudyTaskCreateReqVO {

    @NotNull(message = "计划ID不能为空")
    private Long planId;

    @NotBlank(message = "任务名称不能为空")
    private String name;

    private String description;

    @NotNull(message = "计划时长不能为空")
    private Integer plannedDuration;

    private LocalDateTime plannedEndTime;
}
