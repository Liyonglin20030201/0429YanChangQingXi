package com.tobacco.cleaning.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentStatisticsQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String periodType;

    private String dimension;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer deviceType;

    private String workshop;

    private Long deviceId;

    private String chartType;
}
