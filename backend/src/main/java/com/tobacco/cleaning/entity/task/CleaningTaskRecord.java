package com.tobacco.cleaning.entity.task;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cleaning_task_record")
public class CleaningTaskRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long taskId;
    private Integer recordType;
    private Long operatorId;
    private String operatorName;
    private Integer progress;
    private String operationContent;
    private String cleaningAgentUsed;
    private BigDecimal cleaningAgentQuantity;
    private String cleaningAgentUnit;
    private String cleaningAgentBatchNo;
    private BigDecimal cleaningAgentCost;
    private String toolsUsed;
    private String remark;
    private LocalDateTime createTime;
}
