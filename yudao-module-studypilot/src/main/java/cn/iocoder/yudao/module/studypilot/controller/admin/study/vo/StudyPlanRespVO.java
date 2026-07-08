package cn.iocoder.yudao.module.studypilot.controller.admin.study.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学习计划 Response VO
 */
@Data
public class StudyPlanRespVO {

    private Long id;
    private Long userId;
    private String name;
    private String description;
    private String subject;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createTime;
}
