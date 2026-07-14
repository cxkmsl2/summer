package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AndonCallForm {
    @NotBlank
    private String workCenter;
    @NotBlank
    private String callType;
    private String description;
}
