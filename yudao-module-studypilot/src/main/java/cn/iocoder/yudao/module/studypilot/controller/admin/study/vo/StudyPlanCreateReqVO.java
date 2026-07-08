package cn.iocoder.yudao.module.studypilot.controller.admin.study.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习计划创建 Request VO
 */
@Data
public class StudyPlanCreateReqVO {

    @NotBlank(message = "计划名称不能为空")
    private String name;

    private String description;

    @NotBlank(message = "目标学科不能为空")
    private String subject;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
}
