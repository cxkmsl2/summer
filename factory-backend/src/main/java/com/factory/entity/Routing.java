package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("routing")
public class Routing {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long materialId;
    private String name;
}
