package cn.iocoder.yudao.module.studypilot.service.study;

import java.util.Map;

public interface StudyStatisticsService {
    Map<String, Object> getSummary(Long userId);
}
