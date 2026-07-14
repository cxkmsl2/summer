package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MaterialForm {
    @NotBlank
    private String materialCode;
    @NotBlank
    private String name;
    @NotNull
    private Integer category;
    private String unit;
    private String spec;
    private Integer enableSerial;
}
