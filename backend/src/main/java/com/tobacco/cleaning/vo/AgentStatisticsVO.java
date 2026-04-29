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
public class AgentStatisticsVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private TrendChartData trendChart;
    private BarChartData costChart;
    private List<DimensionStat> dimensionStats;
    private SummaryData summary;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendChartData {
        private List<String> categories;
        private List<Series> series;
        private Map<String, Object> tooltip;
        private Map<String, Object> legend;
        private Map<String, Object> grid;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BarChartData {
        private List<String> categories;
        private List<Series> series;
        private Map<String, Object> tooltip;
        private Map<String, Object> legend;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Series {
        private String name;
        private String type;
        private List<Object> data;
        private Boolean smooth;
        private Boolean showSymbol;
        private Integer barWidth;
        private ItemStyle itemStyle;
        private LineStyle lineStyle;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemStyle {
        private String color;
        private String borderRadius;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LineStyle {
        private Integer width;
        private String type;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DimensionStat {
        private String dimension;
        private String dimensionName;
        private BigDecimal totalQuantity;
        private BigDecimal totalCost;
        private String unit;
        private List<AgentDetail> agentDetails;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentDetail {
        private String agentName;
        private String unit;
        private BigDecimal quantity;
        private BigDecimal unitPrice;
        private BigDecimal cost;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryData {
        private BigDecimal totalQuantity;
        private BigDecimal totalCost;
        private Integer recordCount;
        private String unit;
        private String periodType;
        private String startDate;
        private String endDate;
    }
}
