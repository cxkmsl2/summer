package com.factory.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderQuery extends PageQuery {
    private String woNo;
    private Integer status;
    private Long materialId;
}
