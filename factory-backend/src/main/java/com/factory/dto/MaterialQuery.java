package com.factory.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class MaterialQuery extends PageQuery {
    private String materialCode;
    private String name;
    private Integer category;
}
