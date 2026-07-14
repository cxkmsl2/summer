package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PickingRequest {
    @NotNull
    private Long workOrderId;
    @NotNull
    private Long materialId;
    @NotBlank
    private String batchNo;
    private java.math.BigDecimal quantity;
}
