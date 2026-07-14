package com.factory.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private Long roleId;
    private String roleName;
    private String phone;
    private Integer status;
    private LocalDateTime createTime;
}
