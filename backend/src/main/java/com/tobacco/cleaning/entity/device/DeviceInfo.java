package com.tobacco.cleaning.entity.device;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device_info")
public class DeviceInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String deviceName;
    private String deviceCode;
    private Long deviceTypeId;
    private String manufacturer;
    private String model;
    private String serialNumber;
    private LocalDate purchaseDate;
    private Integer warrantyPeriod;
    private String workshop;
    private String location;
    private Integer status;
    private LocalDateTime lastCleaningTime;
    private LocalDateTime nextCleaningTime;
    private Integer cleaningCycle;
    private String description;

    private transient String deviceTypeName;
}
