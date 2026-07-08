package cn.iocoder.yudao.module.studypilot.dal.dataobject.study;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 学习任务 DO
 */
@TableName("study_task")
@KeySequence("study_task_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyTaskDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 关联学习计划ID
     */
    private Long planId;
    /**
     * 任务名称
     */
    private String name;
    /**
     * 任务描述
     */
    private String description;
    /**
     * 计划学习时长（分钟）
     */
    private Integer plannedDuration;
    /**
     * 实际学习时长（分钟）
     */
    private Integer actualDuration;
    /**
     * 状态：0-待完成，1-进行中，2-已完成
     */
    private Integer status;
    /**
     * 计划完成时间
     */
    private LocalDateTime plannedEndTime;
}
