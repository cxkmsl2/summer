package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("routing_step")
public class RoutingStep {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long routingId;
    private Integer stepSeq;
    private String stepName;
    private String workCenter;
    private BigDecimal defaultManHours;
}
