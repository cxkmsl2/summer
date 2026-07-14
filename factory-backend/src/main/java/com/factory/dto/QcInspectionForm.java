package com.factory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QcInspectionForm {
    @NotNull
    private Integer inspectionType;
    @NotNull
    private Long sourceId;
    @NotNull
    private Integer sampleQty;
    private Integer defectQty;
    @NotNull
    private Integer result;
}
