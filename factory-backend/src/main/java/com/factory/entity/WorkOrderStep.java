package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("work_order_step")
public class WorkOrderStep {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workOrderId;
    private Integer stepSeq;
    private String stepName;
    private String workCenter;
    private BigDecimal planHours;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
