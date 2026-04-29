package com.tobacco.cleaning.entity.report;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cleaning_report")
public class CleaningReport extends BaseEntity {
    private static final long serialVersionUID = 1L;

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
    private BigDecimal passRate;
    private String inspectionItems;
    private String cleaningAgents;
    private String tools;
    private String remark;
    private String pdfPath;
    private Integer status;

    public static final int STATUS_GENERATING = 0;
    public static final int STATUS_GENERATED = 1;
    public static final int STATUS_FAILED = 2;
}
