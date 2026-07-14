package com.factory.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SalesOrderQuery extends PageQuery {
    private String orderNo;
    private String customerName;
    private Integer status;
}
