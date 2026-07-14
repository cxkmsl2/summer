package com.factory.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class InventoryVO {
    private Long id;
    private Long materialId;
    private String materialCode;
    private String materialName;
    private String materialUnit;
    private String batchNo;
    private BigDecimal quantity;
    private BigDecimal lockedQty;
    private BigDecimal availableQty;
}
