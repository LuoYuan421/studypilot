package cn.iocoder.yudao.module.studypilot.service.study.impl;

import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyPlanDO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyRecordDO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyTaskDO;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyPlanMapper;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyRecordMapper;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyTaskMapper;
import cn.iocoder.yudao.module.studypilot.service.study.StudyStatisticsService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudyStatisticsServiceImpl implements StudyStatisticsService {

    @Resource
    private StudyPlanMapper studyPlanMapper;

    @Resource
    private StudyTaskMapper studyTaskMapper;

    @Resource
    private StudyRecordMapper studyRecordMapper;

    @Override
    public Map<String, Object> getSummary(Long userId) {
        Map<String, Object> summary = new HashMap<>();

        // 学习计划统计
        List<StudyPlanDO> plans = studyPlanMapper.selectByUserId(userId);
        summary.put("totalPlans", plans.size());
        summary.put("activePlans", plans.stream().filter(p -> p.getStatus() == 0).count());

        // 学习任务统计
        List<StudyTaskDO> allTasks = studyTaskMapper.selectByUserId(userId);
        summary.put("totalTasks", allTasks.size());
        summary.put("completedTasks", allTasks.stream().filter(t -> t.getStatus() == 2).count());
        summary.put("inProgressTasks", allTasks.stream().filter(t -> t.getStatus() == 1).count());

        // 今日任务数
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        List<StudyRecordDO> todayRecords = studyRecordMapper.selectByUserIdAndTimeRange(userId, todayStart, todayEnd);
        summary.put("todayRecordCount", todayRecords.size());

        // 今日学习时长（分钟）
        int todayDuration = todayRecords.stream().mapToInt(StudyRecordDO::getDuration).sum();
        summary.put("todayDuration", todayDuration);

        // 累计学习时长（分钟）
        List<StudyRecordDO> allRecords = studyRecordMapper.selectByUserId(userId);
        int totalDuration = allRecords.stream().mapToInt(StudyRecordDO::getDuration).sum();
        summary.put("totalDuration", totalDuration);

        // 任务完成率
        double completionRate = allTasks.isEmpty() ? 0.0 :
                (double) allTasks.stream().filter(t -> t.getStatus() == 2).count() / allTasks.size() * 100;
        summary.put("completionRate", String.format("%.1f%%", completionRate));

        return summary;
    }
}
