package com.factory.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AndonCallVO {
    private Long id;
    private String workCenter;
    private String callType;
    private String description;
    private Integer status;
    private String statusText;
    private Long callerId;
    private String callerName;
    private Long handlerId;
    private String handlerName;
    private LocalDateTime createTime;
    private LocalDateTime resolveTime;
}
