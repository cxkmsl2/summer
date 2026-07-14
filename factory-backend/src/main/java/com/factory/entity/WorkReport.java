package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("work_report")
public class WorkReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workOrderStepId;
    private Long userId;
    private Integer reportType;
    private Integer goodQty;
    private Integer defectQty;
    private LocalDateTime reportTime;
    private String remark;
}
