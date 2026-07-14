package com.factory.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorkOrderVO {
    private Long id;
    private String woNo;
    private Long salesOrderId;
    private String salesOrderNo;
    private Long materialId;
    private String materialName;
    private String materialCode;
    private Integer quantity;
    private Integer completedQty;
    private Integer status;
    private String statusText;
    private LocalDateTime planStartTime;
    private LocalDateTime planEndTime;
    private LocalDateTime createTime;
    private List<WorkOrderStepVO> steps;
}
