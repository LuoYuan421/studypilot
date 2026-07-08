package cn.iocoder.yudao.module.studypilot.controller.admin.study;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyRecordCreateReqVO;
import cn.iocoder.yudao.module.studypilot.service.study.StudyRecordService;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "学习记录管理")
@RestController
@RequestMapping("/studypilot/study-record")
public class StudyRecordController {

    @Resource
    private StudyRecordService studyRecordService;

    @PostMapping("/create")
    @Operation(summary = "创建学习记录（打卡）")
    public CommonResult<Long> createRecord(@Valid @RequestBody StudyRecordCreateReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyRecordService.createRecord(userId, reqVO));
    }

    @GetMapping("/list")
    @Operation(summary = "获取当前用户的学习记录列表")
    public CommonResult<List<?>> getRecordList() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyRecordService.getRecordList(userId));
    }

    @GetMapping("/stats")
    @Operation(summary = "获取当前用户的学习统计")
    public CommonResult<Map<String, Object>> getUserStats() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyRecordService.getUserStats(userId));
    }
}
