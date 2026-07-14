package com.factory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WorkOrderForm {
    @NotNull
    private Long materialId;
    @NotNull
    private Integer quantity;
    private Long salesOrderId;
}
