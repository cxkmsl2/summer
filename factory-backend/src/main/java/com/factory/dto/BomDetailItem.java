package com.factory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class BomDetailItem {
    @NotNull
    private Long childMaterialId;
    private BigDecimal quantity;
    private String position;
}
