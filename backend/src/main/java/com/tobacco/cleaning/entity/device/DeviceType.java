package com.tobacco.cleaning.entity.device;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tobacco.cleaning.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("device_type")
public class DeviceType extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String typeName;
    private String typeCode;
    private String description;
}
