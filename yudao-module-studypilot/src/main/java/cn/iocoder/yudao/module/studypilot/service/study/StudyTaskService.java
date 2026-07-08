package cn.iocoder.yudao.module.studypilot.service.study;

import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskCreateReqVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskRespVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskUpdateReqVO;

import java.util.List;

/**
 * 学习任务 Service 接口
 */
public interface StudyTaskService {

    /**
     * 创建学习任务
     */
    Long createTask(Long userId, StudyTaskCreateReqVO reqVO);

    /**
     * 更新学习任务
     */
    void updateTask(StudyTaskUpdateReqVO reqVO);

    /**
     * 删除学习任务
     */
    void deleteTask(Long id);

    /**
     * 根据计划ID获取任务列表
     */
    List<StudyTaskRespVO> getTaskList(Long planId);

    /**
     * 根据用户ID获取任务列表
     */
    List<StudyTaskRespVO> getTaskListByUserId(Long userId);

    /**
     * 更新任务状态
     * 当状态变为已完成(2)时，自动创建学习记录
     */
    void updateTaskStatus(Long userId, Long id, Integer status, Integer actualDuration, String content, Integer satisfaction);

    /**
     * 检查任务是否可以打卡
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return true=可以打卡，false=计划暂停或已完成，不可打卡
     */
    boolean canTaskPunchIn(Long userId, Long taskId);
}
