package com.factory.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WorkOrderStepVO {
    private Long id;
    private Long workOrderId;
    private Integer stepSeq;
    private String stepName;
    private String workCenter;
    private BigDecimal planHours;
    private Integer status;
    private String statusText;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
