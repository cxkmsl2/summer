package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class SalesOrderForm {
    @NotBlank
    private String customerName;
    @NotNull
    private LocalDate deliveryDate;
    @NotEmpty
    private List<SalesOrderItemForm> items;
}
