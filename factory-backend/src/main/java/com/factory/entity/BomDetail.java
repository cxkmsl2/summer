package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("bom_detail")
public class BomDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long bomId;
    private Long childMaterialId;
    private BigDecimal quantity;
    private String position;
}
