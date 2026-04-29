package com.tobacco.cleaning.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryTimelineVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long deviceId;
    private String deviceName;
    private String deviceCode;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalCount;
    private Integer passCount;
    private Integer failCount;
    private BigDecimal avgPassRate;
    private List<TimelineItem> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimelineItem {
        private Long id;
        private String time;
        private String date;
        private String title;
        private String description;
        private String status;
        private String statusColor;
        private BigDecimal passRate;
        private String result;
        private String resultColor;
        private String executor;
        private Long durationMinutes;
        private List<String> cleaningAgents;
        private String tools;
    }
}
