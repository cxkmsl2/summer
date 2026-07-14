package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserForm {
    @NotBlank(message = "Username cannot be empty")
    private String username;
    private String password;
    @NotBlank(message = "Real name cannot be empty")
    private String realName;
    @NotNull(message = "Role cannot be empty")
    private Long roleId;
    private String phone;
    private Integer status;
}
