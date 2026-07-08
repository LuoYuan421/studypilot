package cn.iocoder.yudao.module.studypilot.controller.admin.study.vo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学习任务更新 Request VO
 */
@Data
public class StudyTaskUpdateReqVO {

    @NotNull(message = "任务ID不能为空")
    private Long id;

    private String name;

    private String description;

    private Integer plannedDuration;

    private Long plannedEndTime;
}
