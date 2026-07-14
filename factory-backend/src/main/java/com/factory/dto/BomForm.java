package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class BomForm {
    @NotNull
    private Long parentMaterialId;
    @NotBlank
    private String version;
    @NotEmpty
    private List<BomDetailItem> items;
}
