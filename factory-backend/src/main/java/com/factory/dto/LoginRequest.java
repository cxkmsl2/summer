package com.factory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Username cannot be empty")
    private String username;
    @NotBlank(message = "Password cannot be empty")
    private String password;
    @NotBlank(message = "Captcha key cannot be empty")
    private String captchaKey;
    @NotBlank(message = "Captcha code cannot be empty")
    private String captchaCode;
}
