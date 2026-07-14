package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class RoutingForm {
    @NotNull
    private Long materialId;
    @NotBlank
    private String name;
    @NotEmpty
    private List<RoutingStepForm> steps;

    @Data
    public static class RoutingStepForm {
        private Integer stepSeq;
        private String stepName;
        private String workCenter;
        private java.math.BigDecimal defaultManHours;
    }
}
