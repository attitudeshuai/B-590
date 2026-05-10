package com.admin.system.controller;

import com.admin.system.dto.ApiResponse;
import com.admin.system.dto.AuditLogQueryRequest;
import com.admin.system.service.AuditLogService;
import com.admin.system.service.AuthService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;
    private final AuthService authService;

    public AuditLogController(AuditLogService auditLogService, AuthService authService) {
        this.auditLogService = auditLogService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> queryAuditLogs(
            @RequestHeader(value = "Authorization", required = false) String token,
            AuditLogQueryRequest request) {
        Long userId = authService.validateToken(token);
        if (userId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }
        Map<String, Object> result = auditLogService.queryAuditLogs(request);
        return ApiResponse.success(result);
    }
}
