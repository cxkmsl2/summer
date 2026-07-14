package com.factory.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class InventoryQuery extends PageQuery {
    private Long materialId;
    private String batchNo;
}
