package cn.iocoder.yudao.module.studypilot.controller.admin.study;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanCreateReqVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanRespVO;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyPlanUpdateReqVO;
import cn.iocoder.yudao.module.studypilot.service.study.StudyPlanService;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "学习计划管理")
@RestController
@RequestMapping("/studypilot/study-plan")
public class StudyPlanController {

    @Resource
    private StudyPlanService studyPlanService;

    @PostMapping("/create")
    @Operation(summary = "创建学习计划")
    public CommonResult<Long> createPlan(@Valid @RequestBody StudyPlanCreateReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyPlanService.createPlan(userId, reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新学习计划")
    @PreAuthorize("@ss.hasPermission('studypilot:study-plan:update')")
    public CommonResult<Boolean> updatePlan(@Valid @RequestBody StudyPlanUpdateReqVO reqVO) {
        studyPlanService.updatePlan(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除学习计划")
    public CommonResult<Boolean> deletePlan(@RequestParam("id") Long id) {
        studyPlanService.deletePlan(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取学习计划")
    public CommonResult<StudyPlanRespVO> getPlan(@RequestParam("id") Long id) {
        return success(studyPlanService.getPlan(id));
    }

    @GetMapping("/list")
    @Operation(summary = "获取当前用户的学习计划列表")
    public CommonResult<List<StudyPlanRespVO>> getPlanList() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyPlanService.getPlanList(userId));
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新计划状态（暂停/恢复/完成）")
    @PreAuthorize("@ss.hasPermission('studypilot:study-plan:update')")
    public CommonResult<Boolean> updatePlanStatus(@RequestParam("id") Long id,
                                                   @RequestParam("status") Integer status) {
        studyPlanService.updatePlanStatus(id, status);
        return success(true);
    }
}
