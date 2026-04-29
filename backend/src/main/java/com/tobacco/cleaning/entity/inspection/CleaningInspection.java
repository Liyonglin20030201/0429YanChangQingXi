package com.tobacco.cleaning.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cleaning_inspection")
public class CleaningInspection extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String inspectionCode;
    private Long taskId;
    private Long deviceId;
    private String deviceName;
    private Long standardId;
    private LocalDateTime inspectionTime;
    private Long inspectorId;
    private String inspectorName;
    private Integer overallResult;
    private BigDecimal passRate;
    private String remark;
}
