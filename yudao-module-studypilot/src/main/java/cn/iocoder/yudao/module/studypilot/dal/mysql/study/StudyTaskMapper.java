package cn.iocoder.yudao.module.studypilot.dal.mysql.study;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyTaskDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StudyTaskMapper extends BaseMapperX<StudyTaskDO> {

    /**
     * 根据计划ID查询任务列表
     */
    default List<StudyTaskDO> selectByPlanId(Long planId) {
        return selectList(new LambdaQueryWrapperX<StudyTaskDO>()
                .eq(StudyTaskDO::getPlanId, planId)
                .orderByAsc(StudyTaskDO::getCreateTime));
    }

    /**
     * 根据计划ID和状态查询任务列表
     */
    default List<StudyTaskDO> selectByPlanIdAndStatus(Long planId, Integer status) {
        return selectList(new LambdaQueryWrapperX<StudyTaskDO>()
                .eq(StudyTaskDO::getPlanId, planId)
                .eq(StudyTaskDO::getStatus, status)
                .orderByAsc(StudyTaskDO::getCreateTime));
    }

    /**
     * 根据用户ID查询所有任务（跨计划）
     */
    default List<StudyTaskDO> selectByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<StudyTaskDO>()
                .eq(StudyTaskDO::getUserId, userId)
                .orderByDesc(StudyTaskDO::getCreateTime));
    }

    /**
     * 统计计划下指定状态的任务数
     */
    default Long countByPlanIdAndStatus(Long planId, Integer status) {
        return selectCount(new LambdaQueryWrapperX<StudyTaskDO>()
                .eq(StudyTaskDO::getPlanId, planId)
                .eq(StudyTaskDO::getStatus, status));
    }
}
