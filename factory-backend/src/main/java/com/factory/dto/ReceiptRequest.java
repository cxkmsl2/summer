package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ReceiptRequest {
    @NotNull
    private Long workOrderId;
    @NotBlank
    private String batchNo;
    @NotNull
    private BigDecimal quantity;
}
