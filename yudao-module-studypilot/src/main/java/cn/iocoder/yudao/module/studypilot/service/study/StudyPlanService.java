package cn.iocoder.yudao.module.studypilot.service.study;

import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanCreateReqVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanRespVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanUpdateReqVO;

import java.util.List;

/**
 * 学习计划 Service 接口
 */
public interface StudyPlanService {

    /**
     * 创建学习计划
     */
    Long createPlan(Long userId, StudyPlanCreateReqVO reqVO);

    /**
     * 更新学习计划
     */
    void updatePlan(StudyPlanUpdateReqVO reqVO);

    /**
     * 删除学习计划
     */
    void deletePlan(Long id);

    /**
     * 获取学习计划
     */
    StudyPlanRespVO getPlan(Long id);

    /**
     * 获取学习计划列表
     */
    List<StudyPlanRespVO> getPlanList(Long userId);

    /**
     * 更新计划状态（暂停/恢复/完成）
     * @param id 计划ID
     * @param status 新状态：0-进行中，1-已完成，2-已暂停
     */
    void updatePlanStatus(Long id, Integer status);
}
