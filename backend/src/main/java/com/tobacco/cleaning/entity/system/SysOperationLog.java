package com.tobacco.cleaning.entity.system;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("sys_operation_log")
public class SysOperationLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String username;
    private String operation;
    private String method;
    private String params;
    private String response;
    private String ipAddress;
    private String location;
    private Integer status;
    private String errorMsg;
    private LocalDateTime operationTime;
    private Long takeTime;
}
