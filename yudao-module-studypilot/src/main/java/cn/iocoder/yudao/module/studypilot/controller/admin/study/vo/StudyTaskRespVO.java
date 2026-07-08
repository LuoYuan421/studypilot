package cn.iocoder.yudao.module.studypilot.controller.admin.study.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习任务 Response VO
 */
@Data
public class StudyTaskRespVO {
    private Long id;
    private Long userId;
    private Long planId;
    private String name;
    private String description;
    private Integer plannedDuration;
    private Integer actualDuration;
    private Integer status;
    private LocalDateTime plannedEndTime;
    private LocalDateTime createTime;
}
