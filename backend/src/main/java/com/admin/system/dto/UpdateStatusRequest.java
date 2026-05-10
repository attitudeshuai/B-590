package com.admin.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新用户状态请求DTO
 */
@Data
public class UpdateStatusRequest {
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "状态不能为空")
    private Integer status;
}
