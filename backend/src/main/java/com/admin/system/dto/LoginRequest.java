package com.admin.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求DTO
 */
@Data
public class LoginRequest {

    /**
     * 用户名（SM4加密后的）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /**
     * 密码（SM2加密后的）
     */
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String captcha;

    /**
     * 验证码唯一标识
     */
    @NotBlank(message = "验证码标识不能为空")
    private String captchaKey;
}
