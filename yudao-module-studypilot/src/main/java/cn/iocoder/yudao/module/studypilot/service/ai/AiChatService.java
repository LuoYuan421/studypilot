package cn.iocoder.yudao.module.studypilot.service.ai;

import java.util.List;
import java.util.Map;

/**
 * AI 学习助手 Service 接口
 * 调用 yudao-module-ai 的能力，为学习场景提供 AI 对话和智能分析
 */
public interface AiChatService {

    /**
     * AI通用对话
     */
    String chat(Long userId, String message);

    /**
     * AI生成学习计划
     * @param userId 用户ID
     * @param subject 学科学习内容（如：Java基础、Python数据分析）
     * @param days 学习天数
     * @return 包含planName和tasks的Map
     */
    Map<String, Object> generateStudyPlan(Long userId, String subject, int days);

    /**
     * AI每日学习总结
     * @param userId 用户ID
     * @param dateStr 日期字符串，如 "2026-07-07"，null则表示今天
     * @return 学习总结文本
     */
    String generateDailySummary(Long userId, String dateStr);

    /**
     * AI学习建议
     * @param userId 用户ID
     * @return 学习建议文本
     */
    String getStudyAdvice(Long userId);
}
