package com.factory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("bom")
public class Bom {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long parentMaterialId;
    private String version;
    private Integer status;
    private LocalDateTime createTime;
}
