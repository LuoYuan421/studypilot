package cn.iocoder.yudao.module.studypilot.controller.admin.study;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskCreateReqVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskRespVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyTaskUpdateReqVO;
import cn.iocoder.yudao.module.studypilot.service.study.StudyTaskService;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "学习任务管理")
@RestController
@RequestMapping("/studypilot/study-task")
public class StudyTaskController {

    @Resource
    private StudyTaskService studyTaskService;

    @PostMapping("/create")
    @Operation(summary = "创建学习任务")
    public CommonResult<Long> createTask(@Valid @RequestBody StudyTaskCreateReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyTaskService.createTask(userId, reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新学习任务")
    public CommonResult<Boolean> updateTask(@Valid @RequestBody StudyTaskUpdateReqVO reqVO) {
        studyTaskService.updateTask(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除学习任务")
    public CommonResult<Boolean> deleteTask(@RequestParam("id") Long id) {
        studyTaskService.deleteTask(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获取学习任务列表（按计划）")
    public CommonResult<List<StudyTaskRespVO>> getTaskList(@RequestParam("planId") Long planId) {
        return success(studyTaskService.getTaskList(planId));
    }

    @GetMapping("/list-by-user")
    @Operation(summary = "获取用户所有任务")
    public CommonResult<List<StudyTaskRespVO>> getTaskListByUser() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyTaskService.getTaskListByUserId(userId));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新任务状态")
    public CommonResult<Boolean> updateTaskStatus(@RequestParam("id") Long id,
                                                  @RequestParam("status") Integer status,
                                                  @RequestParam(value = "actualDuration", required = false) Integer actualDuration,
                                                  @RequestParam(value = "content", required = false) String content,
                                                  @RequestParam(value = "satisfaction", required = false) Integer satisfaction) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        studyTaskService.updateTaskStatus(userId, id, status, actualDuration, content, satisfaction);
        return success(true);
    }

    @GetMapping("/check-plan-status")
    @Operation(summary = "检查计划是否可以打卡")
    public CommonResult<Boolean> checkPlanStatus(@RequestParam("taskId") Long taskId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyTaskService.canTaskPunchIn(userId, taskId));
    }
}
