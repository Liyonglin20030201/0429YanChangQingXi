package com.tobacco.cleaning.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassRateTrendVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<String> categories;
    private List<SeriesData> series;
    private SummaryData summary;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeriesData {
        private String name;
        private List<BigDecimal> data;
        private String type;
        private String color;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryData {
        private BigDecimal overallPassRate;
        private Long totalInspections;
        private Long passCount;
        private Long failCount;
        private BigDecimal maxPassRate;
        private BigDecimal minPassRate;
        private BigDecimal avgPassRate;
    }
}
