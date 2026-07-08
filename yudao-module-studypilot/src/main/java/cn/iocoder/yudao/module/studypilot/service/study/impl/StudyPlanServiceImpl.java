package cn.iocoder.yudao.module.studypilot.service.study.impl;

import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanCreateReqVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanRespVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanUpdateReqVO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyPlanDO;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyPlanMapper;
import cn.iocoder.yudao.module.studypilot.service.study.StudyPlanService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;
import static cn.iocoder.yudao.module.studypilot.enums.ErrorCodeConstants.STUDY_PLAN_NOT_EXISTS;

/**
 * 学习计划 Service 实现类
 */
@Validated
@Service
public class StudyPlanServiceImpl implements StudyPlanService {

    @Resource
    private StudyPlanMapper studyPlanMapper;

    @Override
    public Long createPlan(Long userId, StudyPlanCreateReqVO reqVO) {
        StudyPlanDO plan = toBean(reqVO, StudyPlanDO.class);
        plan.setUserId(userId);
        plan.setStatus(0); // 待开始
        studyPlanMapper.insert(plan);
        return plan.getId();
    }

    @Override
    public void updatePlan(StudyPlanUpdateReqVO reqVO) {
        validatePlanExists(reqVO.getId());
        StudyPlanDO updateObj = toBean(reqVO, StudyPlanDO.class);
        studyPlanMapper.updateById(updateObj);
    }

    @Override
    public void deletePlan(Long id) {
        validatePlanExists(id);
        studyPlanMapper.deleteById(id);
    }

    @Override
    public StudyPlanRespVO getPlan(Long id) {
        StudyPlanDO plan = studyPlanMapper.selectById(id);
        if (plan == null) {
            throw exception(STUDY_PLAN_NOT_EXISTS);
        }
        return toBean(plan, StudyPlanRespVO.class);
    }

    @Override
    public List<StudyPlanRespVO> getPlanList(Long userId) {
        List<StudyPlanDO> planList = studyPlanMapper.selectByUserId(userId);
        return toBean(planList, StudyPlanRespVO.class);
    }

    @Override
    public void updatePlanStatus(Long id, Integer status) {
        validatePlanExists(id);
        StudyPlanDO updateObj = new StudyPlanDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        studyPlanMapper.updateById(updateObj);
    }

    private void validatePlanExists(Long id) {
        if (studyPlanMapper.selectById(id) == null) {
            throw exception(STUDY_PLAN_NOT_EXISTS);
        }
    }
}
