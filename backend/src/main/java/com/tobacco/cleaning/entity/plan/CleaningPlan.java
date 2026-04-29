package com.tobacco.cleaning.entity.plan;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cleaning_plan")
public class CleaningPlan extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String planName;
    private String planCode;
    private Long deviceId;
    private String deviceName;
    private Integer cleaningType;
    private Integer cleaningCycle;
    private Integer cleaningDuration;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate nextExecutionDate;
    private Long executorId;
    private String executorName;
    private Integer status;
    private String description;
}
