package cn.iocoder.yudao.module.studypilot.controller.admin.study.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习计划更新 Request VO
 */
@Data
public class StudyPlanUpdateReqVO {

    @NotNull(message = "计划ID不能为空")
    private Long id;

    private String name;

    private String description;

    private String subject;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}
