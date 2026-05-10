package com.admin.system.controller;

import com.admin.system.dto.ApiResponse;
import com.admin.system.dto.OperationLogDTO;
import com.admin.system.dto.OperationLogQueryRequest;
import com.admin.system.dto.PageResult;
import com.admin.system.enums.OperationType;
import com.admin.system.service.AuthService;
import com.admin.system.service.OperationLogService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 操作审计日志控制器
 */
@RestController
@RequestMapping("/operation-logs")
public class OperationLogController {

    private final OperationLogService operationLogService;
    private final AuthService authService;

    public OperationLogController(OperationLogService operationLogService, AuthService authService) {
        this.operationLogService = operationLogService;
        this.authService = authService;
    }

    /**
     * 分页查询操作审计日志
     */
    @GetMapping
    public ApiResponse<PageResult<OperationLogDTO>> queryLogs(
            @RequestHeader(value = "Authorization", required = false) String token,
            OperationLogQueryRequest request) {
        Long userId = authService.validateToken(token);
        if (userId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }

        Page<OperationLogDTO> page = operationLogService.queryLogs(request);
        return ApiResponse.success(PageResult.of(page));
    }

    /**
     * 获取操作类型列表
     */
    @GetMapping("/types")
    public ApiResponse<Map<String, String>> getOperationTypes(
            @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = authService.validateToken(token);
        if (userId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }

        Map<String, String> types = new HashMap<>();
        for (OperationType type : OperationType.values()) {
            types.put(type.getCode(), type.getDesc());
        }
        return ApiResponse.success(types);
    }
}
