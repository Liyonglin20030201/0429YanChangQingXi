package com.tobacco.cleaning.entity.task;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cleaning_task")
public class CleaningTask extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String taskName;
    private String taskCode;
    private Long planId;
    private Long deviceId;
    private String deviceName;
    private Integer cleaningType;
    private Integer taskType;
    private Integer priority;
    private LocalDateTime plannedStartTime;
    private LocalDateTime plannedEndTime;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private Long executorId;
    private String executorName;
    private Integer status;
    private Integer progress;
    private String description;
}
