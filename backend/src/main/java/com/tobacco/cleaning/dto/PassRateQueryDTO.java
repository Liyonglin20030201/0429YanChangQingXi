package com.tobacco.cleaning.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class PassRateQueryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String dimensionType;
    private Long deviceTypeId;
    private String workshop;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer days;
    private String groupBy;
}
