package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("qc_inspection")
public class QcInspection {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer inspectionType;
    private Long sourceId;
    private Integer sampleQty;
    private Integer defectQty;
    private Integer result;
    private Long inspectorId;
    private LocalDateTime createTime;
}
