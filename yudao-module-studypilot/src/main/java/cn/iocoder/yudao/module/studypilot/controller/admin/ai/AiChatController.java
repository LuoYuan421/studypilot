package cn.iocoder.yudao.module.studypilot.controller.admin.ai;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.studypilot.service.ai.AiChatService;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "AI学习助手")
@RestController
@RequestMapping("/studypilot/ai")
public class AiChatController {

    @Resource
    private AiChatService aiChatService;

    @PostMapping("/chat")
    @Operation(summary = "AI通用对话")
    public CommonResult<String> chat(@RequestParam("message") String message) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(aiChatService.chat(userId, message));
    }

    @PostMapping("/generate-plan")
    @Operation(summary = "AI生成学习计划（自动拆分为每日任务）")
    public CommonResult<Map<String, Object>> generateStudyPlan(
            @RequestParam("subject") String subject,
            @RequestParam("days") int days) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(aiChatService.generateStudyPlan(userId, subject, days));
    }

    @GetMapping("/daily-summary")
    @Operation(summary = "AI每日学习总结")
    public CommonResult<String> getDailySummary(
            @RequestParam(value = "date", required = false) String date) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(aiChatService.generateDailySummary(userId, date));
    }

    @GetMapping("/advice")
    @Operation(summary = "AI智能学习建议")
    public CommonResult<String> getStudyAdvice() {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(aiChatService.getStudyAdvice(userId));
    }
}
