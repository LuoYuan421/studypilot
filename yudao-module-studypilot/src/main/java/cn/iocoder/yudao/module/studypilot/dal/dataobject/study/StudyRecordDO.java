package cn.iocoder.yudao.module.studypilot.dal.dataobject.study;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * 学习记录 DO
 */
@TableName("study_record")
@KeySequence("study_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyRecordDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private Long taskId;
    private String taskName;
    private Integer duration;
    private String content;
    private Integer satisfaction;
}
