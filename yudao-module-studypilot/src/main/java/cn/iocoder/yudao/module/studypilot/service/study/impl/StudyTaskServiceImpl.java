package cn.iocoder.yudao.module.studypilot.service.study.impl;

import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskCreateReqVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskRespVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskUpdateReqVO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyPlanDO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyRecordDO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyTaskDO;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyPlanMapper;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyRecordMapper;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyTaskMapper;
import cn.iocoder.yudao.module.studypilot.service.study.StudyTaskService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;
import static cn.iocoder.yudao.module.studypilot.enums.ErrorCodeConstants.*;

/**
 * 学习任务 Service 实现类
 */
@Validated
@Service
public class StudyTaskServiceImpl implements StudyTaskService {

    @Resource
    private StudyTaskMapper studyTaskMapper;

    @Resource
    private StudyRecordMapper studyRecordMapper;

    @Resource
    private StudyPlanMapper studyPlanMapper;

    @Override
    public Long createTask(Long userId, StudyTaskCreateReqVO reqVO) {
        StudyTaskDO task = toBean(reqVO, StudyTaskDO.class);
        task.setUserId(userId);
        task.setStatus(0); // 待完成
        studyTaskMapper.insert(task);
        return task.getId();
    }

    @Override
    public void deleteTask(Long id) {
        validateTaskExists(id);
        studyTaskMapper.deleteById(id);
    }

    @Override
    public void updateTask(cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskUpdateReqVO reqVO) {
        validateTaskExists(reqVO.getId());
        // 构建更新对象，只更新非空字段
        StudyTaskDO updateObj = new StudyTaskDO();
        updateObj.setId(reqVO.getId());
        if (reqVO.getName() != null) {
            updateObj.setName(reqVO.getName());
        }
        if (reqVO.getDescription() != null) {
            updateObj.setDescription(reqVO.getDescription());
        }
        if (reqVO.getPlannedDuration() != null) {
            updateObj.setPlannedDuration(reqVO.getPlannedDuration());
        }
        if (reqVO.getPlannedEndTime() != null) {
            updateObj.setPlannedEndTime(java.time.Instant.ofEpochMilli(reqVO.getPlannedEndTime())
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
        }
        studyTaskMapper.updateById(updateObj);
    }

    @Override
    public List<StudyTaskRespVO> getTaskList(Long planId) {
        List<StudyTaskDO> taskList = studyTaskMapper.selectByPlanId(planId);
        return toBean(taskList, StudyTaskRespVO.class);
    }

    @Override
    public List<StudyTaskRespVO> getTaskListByUserId(Long userId) {
        List<StudyTaskDO> taskList = studyTaskMapper.selectByUserId(userId);
        return toBean(taskList, StudyTaskRespVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTaskStatus(Long userId, Long id, Integer status, Integer actualDuration, String content, Integer satisfaction) {
        validateTaskExists(id);

        // 检查计划状态，暂停或已完成的计划不允许更新任务状态
        StudyTaskDO task = studyTaskMapper.selectById(id);
        if (task != null && task.getPlanId() != null) {
            StudyPlanDO plan = studyPlanMapper.selectById(task.getPlanId());
            if (plan != null && (plan.getStatus() == 2 || plan.getStatus() == 1)) {
                // 计划暂停(2)或已完成(1)，不允许更新任务状态
                throw exception(STUDY_PLAN_STATUS_CANNOT_UPDATE_TASK);
            }
        }

        StudyTaskDO updateObj = new StudyTaskDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        updateObj.setActualDuration(actualDuration);
        studyTaskMapper.updateById(updateObj);

        // 完成任务时自动创建学习记录（打卡）
        if (status != null && status == 2 && userId != null) {
            StudyRecordDO record = new StudyRecordDO();
            record.setUserId(userId);
            record.setTaskId(id);
            record.setDuration(actualDuration != null ? actualDuration : 0);
            record.setContent(content);
            record.setSatisfaction(satisfaction);
            studyRecordMapper.insert(record);
        }
    }

    @Override
    public boolean canTaskPunchIn(Long userId, Long taskId) {
        StudyTaskDO task = studyTaskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            return false;
        }

        // 检查计划状态
        if (task.getPlanId() != null) {
            StudyPlanDO plan = studyPlanMapper.selectById(task.getPlanId());
            if (plan == null) {
                return false;
            }
            // 计划暂停(2)或已完成(1)时，不允许打卡
            if (plan.getStatus() == 2 || plan.getStatus() == 1) {
                return false;
            }
        }

        // 任务已完成(2)也不允许重复打卡
        if (task.getStatus() == 2) {
            return false;
        }

        return true;
    }

    private void validateTaskExists(Long id) {
        if (studyTaskMapper.selectById(id) == null) {
            throw exception(STUDY_TASK_NOT_EXISTS);
        }
    }
}
