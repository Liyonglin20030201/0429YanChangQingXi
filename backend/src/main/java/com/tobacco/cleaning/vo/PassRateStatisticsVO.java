package com.tobacco.cleaning.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassRateStatisticsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String groupKey;
    private String groupName;
    private Long totalCount;
    private Long passCount;
    private Long failCount;
    private BigDecimal passRate;
    private String period;
    private String workshop;
    private Long deviceTypeId;
    private String deviceTypeName;
}
