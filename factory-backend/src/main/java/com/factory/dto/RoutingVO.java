package com.factory.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class RoutingVO {
    private Long id;
    private Long materialId;
    private String materialName;
    private String materialCode;
    private String name;
    private List<RoutingStepVO> steps;

    @Data
    public static class RoutingStepVO {
        private Long id;
        private Integer stepSeq;
        private String stepName;
        private String workCenter;
        private BigDecimal defaultManHours;
    }
}
