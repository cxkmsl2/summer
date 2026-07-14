package com.factory.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class InspectionQuery extends PageQuery {
    private Integer inspectionType;
    private Integer result;
}
