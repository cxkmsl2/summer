package com.factory.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BomVO {
    private Long id;
    private Long parentMaterialId;
    private String parentMaterialName;
    private String parentMaterialCode;
    private String version;
    private Integer status;
    private List<BomDetailVO> items;

    @Data
    public static class BomDetailVO {
        private Long id;
        private Long childMaterialId;
        private String childMaterialName;
        private String childMaterialCode;
        private String childMaterialUnit;
        private BigDecimal quantity;
        private String position;
    }
}
