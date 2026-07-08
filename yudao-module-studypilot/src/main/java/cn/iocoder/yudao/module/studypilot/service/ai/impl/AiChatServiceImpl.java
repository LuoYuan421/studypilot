package cn.iocoder.yudao.module.studypilot.service.ai.impl;

import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyRecordDO;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyRecordMapper;
import cn.iocoder.yudao.module.studypilot.service.ai.AiChatService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI 学习助手 Service 实现类
 * 直接使用 Spring AI 的 ChatModel 调用 AI，绕过 yudao-module-ai 的对话服务
 */
@Slf4j
@Validated
@Service
public class AiChatServiceImpl implements AiChatService {

    private final ChatClient chatClient;

    @Resource
    private StudyRecordMapper studyRecordMapper;

    public AiChatServiceImpl(@Qualifier("openAiChatModel") ChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    /**
     * AI通用对话
     */
    @Override
    public String chat(Long userId, String message) {
        String systemPrompt = "你是一个专业的学习助手，名叫StudyPilot。你可以帮助用户解答学习问题、" +
                "制定学习计划、分析学习情况等。请用中文回答，语气亲切友好。";
        return chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .call()
                .content();
    }

    /**
     * AI生成学习计划
     * 返回：{ planName, tasks: [{name, description, duration, dayIndex}] }
     */
    @Override
    public Map<String, Object> generateStudyPlan(Long userId, String subject, int days) {
        String prompt = buildStudyPlanPrompt(subject, days);
        String systemPrompt = "你是一个专业的学习规划师，只输出JSON格式的学习计划，不要输出任何解释文字。";
        String response = chatClient.prompt()
                .system(systemPrompt)
                .user(prompt)
                .call()
                .content();
        return parseStudyPlanResponse(response);
    }

    /**
     * AI每日学习总结
     */
    @Override
    public String generateDailySummary(Long userId, String dateStr) {
        LocalDate targetDate = (dateStr != null && !dateStr.isEmpty())
                ? LocalDate.parse(dateStr) : LocalDate.now();

        LocalDateTime dayStart = LocalDateTime.of(targetDate, LocalTime.MIN);
        LocalDateTime dayEnd = LocalDateTime.of(targetDate, LocalTime.MAX);

        List<StudyRecordDO> records = studyRecordMapper.selectByUserIdAndTimeRange(userId, dayStart, dayEnd);

        if (records.isEmpty()) {
            return targetDate + " 暂无学习记录，建议今天开始学习。";
        }

        int totalMinutes = records.stream().mapToInt(StudyRecordDO::getDuration).sum();
        int totalHours = totalMinutes / 60;
        int remainMinutes = totalMinutes % 60;
        int recordCount = records.size();

        // 构建学习内容摘要
        StringBuilder contentSummary = new StringBuilder();
        for (StudyRecordDO record : records) {
            if (record.getContent() != null && !record.getContent().isBlank()) {
                contentSummary.append("- ").append(record.getContent()).append("（").append(record.getDuration()).append("分钟）\n");
            }
        }

        String prompt = String.format(
            "你是一个专业的学习总结助手。请根据以下今日学习数据，生成一段简洁的学习总结：\n\n" +
            "日期：%s\n" +
            "学习时长：%d小时%d分钟\n" +
            "完成记录数：%d条\n" +
            "学习内容：%s\n\n" +
            "要求：\n" +
            "1. 开头用一句话概括今日学习情况\n" +
            "2. 点评学习效率（时长是否合理）\n" +
            "3. 给出1条改进建议\n" +
            "4. 语气积极鼓励，不超过150字",
            targetDate, totalHours, remainMinutes, recordCount,
            contentSummary.length() > 0 ? contentSummary.toString() : "未记录具体内容"
        );

        String systemPrompt = "你是一个专业的学习总结助手，请用简洁友好的语气给出学习总结和建议。";
        return chatClient.prompt()
                .system(systemPrompt)
                .user(prompt)
                .call()
                .content();
    }

    @Override
    public String getStudyAdvice(Long userId) {
        // 分析最近7天的学习数据
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        List<StudyRecordDO> weekRecords = studyRecordMapper.selectByUserIdAndTimeRange(userId, weekAgo, LocalDateTime.now());

        // 分析最近3天
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        List<StudyRecordDO> recentRecords = studyRecordMapper.selectByUserIdAndTimeRange(userId, threeDaysAgo, LocalDateTime.now());

        int weekTotalMinutes = weekRecords.stream().mapToInt(StudyRecordDO::getDuration).sum();
        int weekDaysWithRecord = (int) weekRecords.stream()
                .map(r -> r.getCreateTime().toLocalDate())
                .distinct().count();
        int recentDaysWithRecord = (int) recentRecords.stream()
                .map(r -> r.getCreateTime().toLocalDate())
                .distinct().count();

        // 计算满意度平均值
        OptionalDouble avgSatisfaction = weekRecords.stream()
                .filter(r -> r.getSatisfaction() != null)
                .mapToInt(StudyRecordDO::getSatisfaction)
                .average();

        String prompt = String.format(
            "你是一个专业的学习顾问。请根据以下学习数据，给出个性化的学习建议：\n\n" +
            "最近7天数据：\n" +
            "- 总学习时长：%d分钟（%.1f小时）\n" +
            "- 有学习记录的天数：%d天/7天\n" +
            "- 学习频率：每%s学习一次\n\n" +
            "最近3天数据：\n" +
            "- 有学习记录的天数：%d天/3天\n\n" +
            "满意度均值：%s\n\n" +
            "请给出针对性建议（包含以下至少一种场景）：\n" +
            "1. 如果最近3天没学习：温馨提醒回归学习\n" +
            "2. 如果连续学习表现好：鼓励坚持并建议挑战更高目标\n" +
            "3. 如果满意度低：分析可能原因并建议调整学习方法\n" +
            "4. 如果学习时长不足：建议合理安排学习时间\n" +
            "语气亲切友好，不超过200字",
            weekTotalMinutes, weekTotalMinutes / 60.0,
            weekDaysWithRecord,
            weekDaysWithRecord > 0 ? String.format("%.1f天", 7.0 / weekDaysWithRecord) : "无",
            recentDaysWithRecord,
            avgSatisfaction.isPresent() ? String.format("%.1f/5", avgSatisfaction.getAsDouble()) : "暂无评价数据"
        );

        String systemPrompt = "你是一个专业的学习顾问，请根据用户的学习数据给出个性化建议，语气亲切友好，不超过200字。";
        return chatClient.prompt()
                .system(systemPrompt)
                .user(prompt)
                .call()
                .content();
    }

    // ==================== 私有方法 ====================

    /**
     * 构建学习计划生成的Prompt
     */
    private String buildStudyPlanPrompt(String subject, int days) {
        return String.format(
            "你是一个专业的学习规划师。请为我制定一个学习计划：\n\n" +
            "学习主题：%s\n" +
            "学习周期：%d天\n\n" +
            "请严格按照以下JSON格式返回（不要输出其他内容）：\n" +
            "```json\n" +
            "{\n" +
            "  \"planName\": \"学习计划名称\",\n" +
            "  \"tasks\": [\n" +
            "    {\n" +
            "      \"name\": \"Day X 任务名称\",\n" +
            "      \"description\": \"任务描述，具体学习什么内容\",\n" +
            "      \"duration\": 60,\n" +
            "      \"dayIndex\": 1\n" +
            "    }\n" +
            "  ]\n" +
            "}\n" +
            "```\n\n" +
            "要求：\n" +
            "1. tasks数组必须包含正好%d个任务，对应第1天到第%d天\n" +
            "2. duration是建议学习时长（分钟），一般45-90分钟\n" +
            "3. 内容要循序渐进，由浅入深\n" +
            "4. dayIndex从1开始，每天一个任务\n" +
            "5. 只返回JSON，不要有任何解释文字",
            subject, days, days, days
        );
    }

    /**
     * 解析AI返回的学习计划JSON
     */
    private Map<String, Object> parseStudyPlanResponse(String response) {
        Map<String, Object> result = new HashMap<>();

        // 提取JSON部分
        String json = response;
        // 尝试提取```json ... ```中的内容
        Pattern pattern = Pattern.compile("```json\\s*(\\{.*?})\\s*```", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            json = matcher.group(1);
        }

        // 简单解析JSON（不用引入额外依赖，手动解析关键字段）
        try {
            // 提取planName
            Pattern namePattern = Pattern.compile("\"planName\"\\s*:\\s*\"(.*?)\"");
            Matcher nameMatcher = namePattern.matcher(json);
            if (nameMatcher.find()) {
                result.put("planName", nameMatcher.group(1));
            }

            // 提取tasks数组
            Pattern tasksPattern = Pattern.compile("\"tasks\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);
            Matcher tasksMatcher = tasksPattern.matcher(json);
            if (tasksMatcher.find()) {
                String tasksJson = tasksMatcher.group(1);
                List<Map<String, Object>> tasks = new ArrayList<>();

                // 提取每个任务
                Pattern taskPattern = Pattern.compile("\\{[^}]*\\}");
                Matcher taskMatcher = taskPattern.matcher(tasksJson);
                while (taskMatcher.find()) {
                    String taskStr = taskMatcher.group();
                    Map<String, Object> task = new HashMap<>();
                    task.put("name", extractJsonString(taskStr, "name"));
                    task.put("description", extractJsonString(taskStr, "description"));
                    task.put("duration", extractJsonInt(taskStr, "duration"));
                    task.put("dayIndex", extractJsonInt(taskStr, "dayIndex"));
                    tasks.add(task);
                }
                result.put("tasks", tasks);
            }
        } catch (Exception e) {
            // JSON解析失败，返回原始文本
            result.put("rawResponse", response);
        }

        return result;
    }

    private String extractJsonString(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"(.*?)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private int extractJsonInt(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}
