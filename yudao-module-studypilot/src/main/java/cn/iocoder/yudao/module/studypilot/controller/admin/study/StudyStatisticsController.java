package cn.iocoder.yudao.module.studypilot.controller.admin.study;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.studypilot.service.study.StudyStatisticsService;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "学习统计")
@RestController
@RequestMapping("/studypilot/statistics")
public class StudyStatisticsController {

    @Resource
    private StudyStatisticsService studyStatisticsService;

    @GetMapping("/summary")
    @Operation(summary = "获取当前用户的学习统计摘要")
    public CommonResult<Map<String, Object>> getSummary() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(studyStatisticsService.getSummary(userId));
    }
}
