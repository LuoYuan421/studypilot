package cn.iocoder.yudao.module.studypilot.service.study;

import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyRecordCreateReqVO;

import java.util.List;
import java.util.Map;

/**
 * 学习记录 Service 接口
 */
public interface StudyRecordService {

    /**
     * 创建学习记录（打卡）
     */
    Long createRecord(Long userId, StudyRecordCreateReqVO reqVO);

    /**
     * 获取用户的学习记录列表
     */
    List<?> getRecordList(Long userId);

    /**
     * 获取用户今日学习统计
     * @return Map: todayDuration(今日时长), todayTaskCount(今日任务数), totalDuration(累计时长)
     */
    Map<String, Object> getUserStats(Long userId);
}
