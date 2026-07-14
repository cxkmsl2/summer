package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("work_order")
public class WorkOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String woNo;
    private Long salesOrderId;
    private Long materialId;
    private Integer quantity;
    private Integer completedQty;
    private Integer status;
    private LocalDateTime planStartTime;
    private LocalDateTime planEndTime;
    private LocalDateTime createTime;
}
