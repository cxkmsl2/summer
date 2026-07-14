package com.factory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class WorkReportRequest {
    @NotNull
    private Long workOrderStepId;
    @NotNull
    private Integer reportType;
    private Integer goodQty;
    private Integer defectQty;
    private String remark;
    private List<DefectItem> defects;
}
