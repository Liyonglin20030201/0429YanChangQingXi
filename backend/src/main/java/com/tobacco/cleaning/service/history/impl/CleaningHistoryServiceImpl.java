package com.tobacco.cleaning.service.history.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tobacco.cleaning.entity.device.DeviceInfo;
import com.tobacco.cleaning.entity.inspection.CleaningInspection;
import com.tobacco.cleaning.entity.inspection.InspectionResultDetail;
import com.tobacco.cleaning.entity.task.CleaningTask;
import com.tobacco.cleaning.entity.task.CleaningTaskRecord;
import com.tobacco.cleaning.exception.BusinessException;
import com.tobacco.cleaning.mapper.device.DeviceInfoMapper;
import com.tobacco.cleaning.mapper.inspection.CleaningInspectionMapper;
import com.tobacco.cleaning.mapper.inspection.InspectionResultDetailMapper;
import com.tobacco.cleaning.mapper.task.CleaningTaskMapper;
import com.tobacco.cleaning.mapper.task.CleaningTaskRecordMapper;
import com.tobacco.cleaning.service.history.CleaningHistoryService;
import com.tobacco.cleaning.util.ExcelExportUtil;
import com.tobacco.cleaning.vo.CleaningHistoryVO;
import com.tobacco.cleaning.vo.HistoryTimelineVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CleaningHistoryServiceImpl implements CleaningHistoryService {

    private final DeviceInfoMapper deviceInfoMapper;
    private final CleaningTaskMapper taskMapper;
    private final CleaningTaskRecordMapper taskRecordMapper;
    private final CleaningInspectionMapper inspectionMapper;
    private final InspectionResultDetailMapper resultDetailMapper;
    private final ExcelExportUtil excelExportUtil;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public List<CleaningHistoryVO> getHistoryByDeviceId(Long deviceId, LocalDateTime startTime, LocalDateTime endTime) {
        return getHistoryWithInspection(deviceId, startTime, endTime);
    }

    @Override
    public List<CleaningHistoryVO> getHistoryWithInspection(Long deviceId, LocalDateTime startTime, LocalDateTime endTime) {
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }

        LambdaQueryWrapper<CleaningTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(CleaningTask::getDeviceId, deviceId)
               .eq(CleaningTask::getStatus, 3)
               .orderByDesc(CleaningTask::getActualEndTime);

        if (startTime != null) {
            taskWrapper.ge(CleaningTask::getActualStartTime, startTime);
        }
        if (endTime != null) {
            taskWrapper.le(CleaningTask::getActualEndTime, endTime);
        }

        List<CleaningTask> tasks = taskMapper.selectList(taskWrapper);

        if (CollectionUtils.isEmpty(tasks)) {
            return new ArrayList<>();
        }

        return tasks.stream()
            .map(task -> convertToVO(task, device))
            .collect(Collectors.toList());
    }

    @Override
    public HistoryTimelineVO getTimelineByDeviceId(Long deviceId, LocalDateTime startTime, LocalDateTime endTime) {
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }

        if (startTime == null || endTime == null) {
            endTime = LocalDateTime.now();
            startTime = endTime.minusMonths(1);
        }

        List<CleaningHistoryVO> historyList = getHistoryWithInspection(deviceId, startTime, endTime);

        HistoryTimelineVO.HistoryTimelineVOBuilder builder = HistoryTimelineVO.builder();
        builder.deviceId(deviceId)
               .deviceName(device.getDeviceName())
               .deviceCode(device.getDeviceCode())
               .startTime(startTime)
               .endTime(endTime)
               .totalCount(historyList.size());

        int passCount = (int) historyList.stream()
            .filter(h -> h.getInspectionInfo() != null 
                && h.getInspectionInfo().getOverallResult() != null 
                && h.getInspectionInfo().getOverallResult() == 1)
            .count();
        
        int failCount = (int) historyList.stream()
            .filter(h -> h.getInspectionInfo() != null 
                && h.getInspectionInfo().getOverallResult() != null 
                && h.getInspectionInfo().getOverallResult() == 0)
            .count();

        builder.passCount(passCount)
               .failCount(failCount);

        if (!historyList.isEmpty()) {
            BigDecimal avgPassRate = historyList.stream()
                .filter(h -> h.getInspectionInfo() != null && h.getInspectionInfo().getPassRate() != null)
                .map(h -> h.getInspectionInfo().getPassRate())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(historyList.size()), 2, BigDecimal.ROUND_HALF_UP);
            builder.avgPassRate(avgPassRate);
        }

        List<HistoryTimelineVO.TimelineItem> timelineItems = historyList.stream()
            .sorted(Comparator.comparing(CleaningHistoryVO::getStartTime).reversed())
            .map(this::convertToTimelineItem)
            .collect(Collectors.toList());

        builder.items(timelineItems);

        HistoryTimelineVO.TimelineSliderData sliderData = generateSliderData(startTime, endTime, historyList);
        builder.sliderData(sliderData);

        return builder.build();
    }

    private HistoryTimelineVO.TimelineSliderData generateSliderData(LocalDateTime startTime, 
                                                                       LocalDateTime endTime,
                                                                       List<CleaningHistoryVO> historyList) {
        java.time.Duration duration = java.time.Duration.between(startTime, endTime);
        long days = duration.toDays();
        
        String periodType;
        if (days <= 7) {
            periodType = "day";
        } else if (days <= 30) {
            periodType = "week";
        } else {
            periodType = "month";
        }

        List<HistoryTimelineVO.TimelineSliderMark> marks = new ArrayList<>();
        
        long minTimestamp = startTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        long maxTimestamp = endTime.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        long totalRange = maxTimestamp - minTimestamp;
        
        int markCount = 10;
        long step = totalRange / (markCount - 1);

        for (int i = 0; i < markCount; i++) {
            long timestamp = minTimestamp + step * i;
            LocalDateTime dateTime = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestamp),
                java.time.ZoneId.systemDefault()
            );
            
            String dateStr = dateTime.format(DATE_FORMATTER);
            String label;
            String labelShort;
            boolean isMajor = false;
            
            switch (periodType) {
                case "month":
                    label = dateTime.format(DateTimeFormatter.ofPattern("yyyy年MM月"));
                    labelShort = dateTime.format(DateTimeFormatter.ofPattern("MM月"));
                    isMajor = dateTime.getDayOfMonth() == 1;
                    break;
                case "week":
                    label = dateTime.format(DateTimeFormatter.ofPattern("MM月dd日")) + " " + getDayOfWeekText(dateTime.getDayOfWeek());
                    labelShort = dateTime.format(DateTimeFormatter.ofPattern("MM/dd"));
                    isMajor = dateTime.getDayOfWeek() == java.time.DayOfWeek.MONDAY;
                    break;
                case "day":
                default:
                    label = dateTime.format(DateTimeFormatter.ofPattern("MM月dd日 HH:mm"));
                    labelShort = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"));
                    isMajor = dateTime.getHour() == 0;
            }

            int eventCount = countEventsInPeriod(historyList, timestamp, timestamp + step);
            boolean hasEvent = eventCount > 0;

            marks.add(HistoryTimelineVO.TimelineSliderMark.builder()
                .timestamp(timestamp)
                .date(dateStr)
                .label(label)
                .labelShort(labelShort)
                .value(i)
                .isMajor(isMajor)
                .hasEvent(hasEvent)
                .eventCount(eventCount)
                .build());
        }

        return HistoryTimelineVO.TimelineSliderData.builder()
            .minTimestamp(minTimestamp)
            .maxTimestamp(maxTimestamp)
            .minDate(startTime.format(DATE_FORMATTER))
            .maxDate(endTime.format(DATE_FORMATTER))
            .marks(marks)
            .step(1)
            .periodType(periodType)
            .totalMarks(marks.size())
            .build();
    }

    private String getDayOfWeekText(java.time.DayOfWeek dayOfWeek) {
        switch (dayOfWeek) {
            case MONDAY: return "周一";
            case TUESDAY: return "周二";
            case WEDNESDAY: return "周三";
            case THURSDAY: return "周四";
            case FRIDAY: return "周五";
            case SATURDAY: return "周六";
            case SUNDAY: return "周日";
            default: return "";
        }
    }

    private int countEventsInPeriod(List<CleaningHistoryVO> historyList, long startTimestamp, long endTimestamp) {
        if (CollectionUtils.isEmpty(historyList)) {
            return 0;
        }
        
        return (int) historyList.stream()
            .filter(h -> {
                if (h.getStartTime() == null) return false;
                long eventTimestamp = h.getStartTime()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
                return eventTimestamp >= startTimestamp && eventTimestamp < endTimestamp;
            })
            .count();
    }

    @Override
    public byte[] exportHistoryToExcel(Long deviceId, LocalDateTime startTime, LocalDateTime endTime) {
        DeviceInfo device = deviceInfoMapper.selectById(deviceId);
        if (device == null) {
            throw new BusinessException("设备不存在");
        }

        List<CleaningHistoryVO> historyList = getHistoryWithInspection(deviceId, startTime, endTime);

        try {
            return excelExportUtil.exportCleaningHistory(
                device.getDeviceName(),
                device.getDeviceCode(),
                startTime,
                endTime,
                historyList
            );
        } catch (IOException e) {
            log.error("导出Excel失败, deviceId={}", deviceId, e);
            throw new BusinessException("导出Excel失败: " + e.getMessage());
        }
    }

    private CleaningHistoryVO convertToVO(CleaningTask task, DeviceInfo device) {
        CleaningHistoryVO.CleaningHistoryVOBuilder builder = CleaningHistoryVO.builder();
        
        builder.id(task.getId())
               .taskId(task.getId())
               .deviceId(task.getDeviceId())
               .deviceName(task.getDeviceName() != null ? task.getDeviceName() : device.getDeviceName())
               .deviceCode(device.getDeviceCode())
               .taskName(task.getTaskName())
               .cleaningType(task.getCleaningType())
               .cleaningTypeText(getCleaningTypeText(task.getCleaningType()))
               .startTime(task.getActualStartTime())
               .endTime(task.getActualEndTime())
               .executorName(task.getExecutorName())
               .status(task.getStatus())
               .statusText(getStatusText(task.getStatus()))
               .progress(task.getProgress());

        if (task.getActualStartTime() != null && task.getActualEndTime() != null) {
            long minutes = Duration.between(task.getActualStartTime(), task.getActualEndTime()).toMinutes();
            builder.durationMinutes(minutes);
        }

        List<CleaningInspection> inspections = inspectionMapper.selectList(
            new LambdaQueryWrapper<CleaningInspection>()
                .eq(CleaningInspection::getTaskId, task.getId())
                .orderByDesc(CleaningInspection::getInspectionTime)
        );

        if (!CollectionUtils.isEmpty(inspections)) {
            CleaningInspection inspection = inspections.get(0);
            
            List<InspectionResultDetail> details = resultDetailMapper.selectList(
                new LambdaQueryWrapper<InspectionResultDetail>()
                    .eq(InspectionResultDetail::getInspectionId, inspection.getId())
            );

            List<CleaningHistoryVO.InspectionItem> items = details.stream()
                .map(detail -> CleaningHistoryVO.InspectionItem.builder()
                    .itemName(detail.getItemName())
                    .inspectionValue(detail.getInspectionValue())
                    .inspectionResult(detail.getInspectionResult() != null ? detail.getInspectionResult().toString() : null)
                    .inspectionResultText(detail.getInspectionResult() != null 
                        ? (detail.getInspectionResult() == 1 ? "合格" : "不合格") : null)
                    .remark(detail.getRemark())
                    .build())
                .collect(Collectors.toList());

            CleaningHistoryVO.InspectionInfo inspectionInfo = CleaningHistoryVO.InspectionInfo.builder()
                .inspectionId(inspection.getId())
                .inspectionTime(inspection.getInspectionTime())
                .inspectorName(inspection.getInspectorName())
                .overallResult(inspection.getOverallResult())
                .overallResultText(inspection.getOverallResult() != null 
                    ? (inspection.getOverallResult() == 1 ? "合格" : "不合格") : null)
                .passRate(inspection.getPassRate())
                .items(items)
                .build();

            builder.inspectionInfo(inspectionInfo);
        }

        List<CleaningTaskRecord> records = taskRecordMapper.selectList(
            new LambdaQueryWrapper<CleaningTaskRecord>()
                .eq(CleaningTaskRecord::getTaskId, task.getId())
                .orderByAsc(CleaningTaskRecord::getCreateTime)
        );

        List<CleaningHistoryVO.CleaningAgentUsage> agentList = new ArrayList<>();
        StringBuilder toolsBuilder = new StringBuilder();
        
        for (CleaningTaskRecord record : records) {
            if (StringUtils.hasText(record.getCleaningAgentUsed())) {
                String[] agents = record.getCleaningAgentUsed().split(",");
                for (String agent : agents) {
                    agentList.add(CleaningHistoryVO.CleaningAgentUsage.builder()
                        .agentName(agent.trim())
                        .build());
                }
            }
            if (StringUtils.hasText(record.getToolsUsed())) {
                if (toolsBuilder.length() > 0) toolsBuilder.append(", ");
                toolsBuilder.append(record.getToolsUsed());
            }
        }

        builder.cleaningAgents(agentList);
        builder.toolsUsed(toolsBuilder.length() > 0 ? toolsBuilder.toString() : null);

        return builder.build();
    }

    private HistoryTimelineVO.TimelineItem convertToTimelineItem(CleaningHistoryVO history) {
        HistoryTimelineVO.TimelineItem.TimelineItemBuilder builder = HistoryTimelineVO.TimelineItem.builder();
        
        builder.id(history.getId())
               .title(history.getTaskName())
               .executor(history.getExecutorName())
               .durationMinutes(history.getDurationMinutes());

        if (history.getStartTime() != null) {
            builder.time(history.getStartTime().format(TIME_FORMATTER));
            builder.date(history.getStartTime().format(DATE_FORMATTER));
        }

        StringBuilder descBuilder = new StringBuilder();
        if (history.getCleaningTypeText() != null) {
            descBuilder.append("【").append(history.getCleaningTypeText()).append("】");
        }
        if (history.getDurationMinutes() != null) {
            descBuilder.append(" 用时: ").append(history.getDurationMinutes()).append("分钟");
        }
        builder.description(descBuilder.toString());

        if (history.getInspectionInfo() != null) {
            builder.result(history.getInspectionInfo().getOverallResultText());
            builder.passRate(history.getInspectionInfo().getPassRate());
            
            if ("合格".equals(history.getInspectionInfo().getOverallResultText())) {
                builder.resultColor("#67C23A");
                builder.status("已完成");
                builder.statusColor("#67C23A");
            } else if ("不合格".equals(history.getInspectionInfo().getOverallResultText())) {
                builder.resultColor("#F56C6C");
                builder.status("需要复检");
                builder.statusColor("#F56C6C");
            } else {
                builder.status("已完成");
                builder.statusColor("#409EFF");
            }
        } else {
            builder.status("已完成");
            builder.statusColor("#409EFF");
        }

        if (history.getCleaningAgents() != null && !history.getCleaningAgents().isEmpty()) {
            List<String> agentNames = history.getCleaningAgents().stream()
                .map(CleaningHistoryVO.CleaningAgentUsage::getAgentName)
                .filter(name -> name != null && !name.isEmpty())
                .distinct()
                .collect(Collectors.toList());
            builder.cleaningAgents(agentNames);
        }

        builder.tools(history.getToolsUsed());

        return builder.build();
    }

    private String getCleaningTypeText(Integer type) {
        if (type == null) return null;
        switch (type) {
            case 1: return "日常清洗";
            case 2: return "定期清洗";
            case 3: return "深度清洗";
            default: return "未知";
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) return null;
        switch (status) {
            case 0: return "待分配";
            case 1: return "待执行";
            case 2: return "执行中";
            case 3: return "已完成";
            case 4: return "已取消";
            default: return "未知";
        }
    }
}
