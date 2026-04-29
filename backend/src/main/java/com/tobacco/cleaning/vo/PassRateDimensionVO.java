package com.tobacco.cleaning.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassRateDimensionVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<DimensionItem> items;
    private ChartData chartData;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DimensionItem {
        private String dimensionKey;
        private String dimensionName;
        private BigDecimal passRate;
        private Long totalCount;
        private Long passCount;
        private Long failCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartData {
        private List<String> labels;
        private List<BigDecimal> passRates;
        private List<Long> totalCounts;
    }
}
