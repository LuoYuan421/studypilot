package cn.iocoder.yudao.module.studypilot.dal.mysql.study;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface StudyRecordMapper extends BaseMapperX<StudyRecordDO> {

    /**
     * 根据用户ID查询学习记录列表
     */
    default List<StudyRecordDO> selectByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<StudyRecordDO>()
                .eq(StudyRecordDO::getUserId, userId)
                .orderByDesc(StudyRecordDO::getCreateTime));
    }

    /**
     * 根据任务ID查询学习记录列表
     */
    default List<StudyRecordDO> selectByTaskId(Long taskId) {
        return selectList(new LambdaQueryWrapperX<StudyRecordDO>()
                .eq(StudyRecordDO::getTaskId, taskId)
                .orderByDesc(StudyRecordDO::getCreateTime));
    }

    /**
     * 查询用户指定时间范围内的学习记录
     */
    default List<StudyRecordDO> selectByUserIdAndTimeRange(Long userId, LocalDateTime start, LocalDateTime end) {
        return selectList(new LambdaQueryWrapperX<StudyRecordDO>()
                .eq(StudyRecordDO::getUserId, userId)
                .ge(StudyRecordDO::getCreateTime, start)
                .le(StudyRecordDO::getCreateTime, end)
                .orderByDesc(StudyRecordDO::getCreateTime));
    }

    /**
     * 统计用户指定时间范围内的学习总时长（分钟）
     */
    default int sumDurationByUserIdAndTimeRange(Long userId, LocalDateTime start, LocalDateTime end) {
        List<StudyRecordDO> records = selectList(new LambdaQueryWrapperX<StudyRecordDO>()
                .eq(StudyRecordDO::getUserId, userId)
                .ge(StudyRecordDO::getCreateTime, start)
                .le(StudyRecordDO::getCreateTime, end));
        return records.stream().mapToInt(StudyRecordDO::getDuration).sum();
    }
}
