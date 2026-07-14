package com.factory.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SalesOrderVO {
    private Long id;
    private String orderNo;
    private String customerName;
    private LocalDateTime orderDate;
    private LocalDate deliveryDate;
    private Integer status;
    private String statusText;
    private List<SalesOrderItemVO> items;
    private LocalDateTime createTime;

    @Data
    public static class SalesOrderItemVO {
        private Long id;
        private Long materialId;
        private String materialName;
        private String materialCode;
        private Integer quantity;
        private BigDecimal price;
    }
}
