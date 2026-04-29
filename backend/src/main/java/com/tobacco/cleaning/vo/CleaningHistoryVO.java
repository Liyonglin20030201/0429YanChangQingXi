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
public class CleaningHistoryVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long taskId;
    private Long deviceId;
    private String deviceName;
    private String deviceCode;
    private String taskName;
    private Integer cleaningType;
    private String cleaningTypeText;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String executorName;
    private Long durationMinutes;
    private Integer status;
    private String statusText;
    private Integer progress;

    private InspectionInfo inspectionInfo;
    private List<CleaningAgentUsage> cleaningAgents;
    private String toolsUsed;
    private String remark;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InspectionInfo {
        private Long inspectionId;
        private LocalDateTime inspectionTime;
        private String inspectorName;
        private Integer overallResult;
        private String overallResultText;
        private BigDecimal passRate;
        private List<InspectionItem> items;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InspectionItem {
        private String itemName;
        private String inspectionValue;
        private String inspectionResult;
        private String inspectionResultText;
        private String remark;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CleaningAgentUsage {
        private String agentName;
        private String batchNo;
        private String quantity;
        private String unit;
    }
}
