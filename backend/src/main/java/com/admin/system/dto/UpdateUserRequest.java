package com.admin.system.dto;

import lombok.Data;

/**
 * 更新用户请求DTO
 */
@Data
public class UpdateUserRequest {
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
}
