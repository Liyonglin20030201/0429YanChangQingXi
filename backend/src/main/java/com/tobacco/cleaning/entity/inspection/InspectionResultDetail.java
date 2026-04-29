package com.tobacco.cleaning.entity.inspection;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inspection_result_detail")
public class InspectionResultDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long inspectionId;
    private Long itemId;
    private String itemName;
    private String inspectionValue;
    private Integer inspectionResult;
    private String remark;
    private LocalDateTime createTime;
}
