package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("andon_call")
public class AndonCall {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String workCenter;
    private String callType;
    private String description;
    private Integer status;
    private Long callerId;
    private Long handlerId;
    private LocalDateTime createTime;
    private LocalDateTime resolveTime;
}
