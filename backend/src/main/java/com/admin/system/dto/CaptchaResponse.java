package com.admin.system.dto;

import lombok.Data;

/**
 * 验证码响应DTO
 */
@Data
public class CaptchaResponse {

    /**
     * 验证码唯一标识
     */
    private String captchaKey;

    /**
     * 验证码图片Base64
     */
    private String captchaImage;
}
