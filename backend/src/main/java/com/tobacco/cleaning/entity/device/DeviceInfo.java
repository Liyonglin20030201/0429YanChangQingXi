package com.tobacco.cleaning.entity.device;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("device_info")
public class DeviceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String deviceCode;
    private String deviceName;
    private Integer deviceType;
    private String deviceTypeText;
    private String workshop;
    private String workshopCode;
    private String location;
    private Integer status;
    private LocalDateTime lastCleaningTime;
    private LocalDateTime nextCleaningTime;
    private String cleaningCycle;
    private LocalDateTime installDate;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
