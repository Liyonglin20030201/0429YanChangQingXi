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
public class CleaningReportVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String reportCode;
    private Long taskId;
    private Long deviceId;
    private String deviceName;
    private String deviceCode;
    private LocalDateTime cleaningStartTime;
    private LocalDateTime cleaningEndTime;
    private String executorName;
    private Long inspectionId;
    private Integer inspectionResult;
    private String inspectionResultText;
    private BigDecimal passRate;
    private List<InspectionItemVO> inspectionItemList;
    private List<CleaningAgentVO> cleaningAgentList;
    private String tools;
    private String remark;
    private String pdfPath;
    private Integer status;
    private String statusText;
    private LocalDateTime createTime;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InspectionItemVO {
        private String itemName;
        private String inspectionValue;
        private String inspectionResult;
        private String remark;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CleaningAgentVO {
        private String agentName;
        private String batchNo;
        private String quantity;
        private String unit;
    }
}
