package cn.iocoder.yudao.module.studypilot.dal.dataobject.study;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 学习计划 DO
 */
@TableName("study_plan")
@KeySequence("study_plan_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyPlanDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 计划名称
     */
    private String name;
    /**
     * 计划描述
     */
    private String description;
    /**
     * 目标学科/领域
     */
    private String subject;
    /**
     * 计划开始时间
     */
    private LocalDateTime startTime;
    /**
     * 计划结束时间
     */
    private LocalDateTime endTime;
    /**
     * 状态：0-进行中，1-已完成，2-已暂停
     */
    private Integer status;
}
