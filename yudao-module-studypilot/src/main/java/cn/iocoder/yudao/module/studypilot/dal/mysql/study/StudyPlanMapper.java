package cn.iocoder.yudao.module.studypilot.dal.mysql.study;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyPlanDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface StudyPlanMapper extends BaseMapperX<StudyPlanDO> {

    /**
     * 根据用户ID查询学习计划列表
     */
    default List<StudyPlanDO> selectByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<StudyPlanDO>()
                .eq(StudyPlanDO::getUserId, userId)
                .orderByDesc(StudyPlanDO::getCreateTime));
    }

    /**
     * 根据用户ID和状态查询学习计划列表
     */
    default List<StudyPlanDO> selectByUserIdAndStatus(Long userId, Integer status) {
        return selectList(new LambdaQueryWrapperX<StudyPlanDO>()
                .eq(StudyPlanDO::getUserId, userId)
                .eq(StudyPlanDO::getStatus, status)
                .orderByDesc(StudyPlanDO::getCreateTime));
    }
}
