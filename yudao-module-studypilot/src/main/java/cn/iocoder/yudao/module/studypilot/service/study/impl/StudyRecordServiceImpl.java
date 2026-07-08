package cn.iocoder.yudao.module.studypilot.service.study.impl;

import cn.iocoder.yudao.module.studypilot.controller.admin.study.vo.StudyRecordCreateReqVO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyRecordDO;
import cn.iocoder.yudao.module.studypilot.dal.dataobject.study.StudyTaskDO;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyRecordMapper;
import cn.iocoder.yudao.module.studypilot.dal.mysql.study.StudyTaskMapper;
import cn.iocoder.yudao.module.studypilot.service.study.StudyRecordService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;

/**
 * 学习记录 Service 实现类
 */
@Validated
@Service
public class StudyRecordServiceImpl implements StudyRecordService {

    @Resource
    private StudyRecordMapper studyRecordMapper;

    @Resource
    private StudyTaskMapper studyTaskMapper;

    @Override
    public Long createRecord(Long userId, StudyRecordCreateReqVO reqVO) {
        StudyRecordDO record = toBean(reqVO, StudyRecordDO.class);
        record.setUserId(userId);
        // 自动存入任务名（快照，后续改名不影响历史记录）
        StudyTaskDO task = studyTaskMapper.selectById(reqVO.getTaskId());
        if (task != null) {
            record.setTaskName(task.getName());
        }
        studyRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public List<StudyRecordDO> getRecordList(Long userId) {
        return studyRecordMapper.selectByUserId(userId);
    }

    @Override
    public Map<String, Object> getUserStats(Long userId) {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        // 今日学习时长
        int todayDuration = studyRecordMapper.sumDurationByUserIdAndTimeRange(userId, todayStart, todayEnd);

        // 今日学习记录数
        List<StudyRecordDO> todayRecords = studyRecordMapper.selectByUserIdAndTimeRange(userId, todayStart, todayEnd);

        // 累计学习时长
        List<StudyRecordDO> allRecords = studyRecordMapper.selectByUserId(userId);
        int totalDuration = allRecords.stream().mapToInt(StudyRecordDO::getDuration).sum();

        Map<String, Object> stats = new HashMap<>();
        stats.put("todayDuration", todayDuration);
        stats.put("todayRecordCount", todayRecords.size());
        stats.put("totalDuration", totalDuration);
        stats.put("totalRecordCount", allRecords.size());
        return stats;
    }
}
