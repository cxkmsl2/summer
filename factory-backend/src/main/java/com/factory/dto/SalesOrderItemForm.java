package com.factory.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SalesOrderItemForm {
    private Long materialId;
    private Integer quantity;
    private BigDecimal price;
}
