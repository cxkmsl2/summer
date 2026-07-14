package com.factory.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QcInspectionVO {
    private Long id;
    private Integer inspectionType;
    private String inspectionTypeText;
    private Long sourceId;
    private String sourceNo;
    private Integer sampleQty;
    private Integer defectQty;
    private Integer result;
    private String resultText;
    private Long inspectorId;
    private String inspectorName;
    private LocalDateTime createTime;
}
