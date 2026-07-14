package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("defect_record")
public class DefectRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long workReportId;
    private String defectCode;
    private Integer quantity;
}
