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
    //定义id
    private Long id;
    //定义用户id
    private Long userId;
    //定义计划名称
    private String name;
   //定义计划描述
    private String description;
   //定义计划主题
    private String subject;
    //定义计划开始时间
    private LocalDateTime startTime;
  //定义计划结束时间
    private LocalDateTime endTime;
    //定义计划状态
    private Integer status;
}
