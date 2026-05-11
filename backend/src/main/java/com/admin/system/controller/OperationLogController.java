package com.admin.system.controller;

import com.admin.system.dto.ApiResponse;
import com.admin.system.dto.OperationLogDTO;
import com.admin.system.dto.PageResult;
import com.admin.system.service.AuthService;
import com.admin.system.service.OperationLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/operation-logs")
public class OperationLogController {

    private final OperationLogService operationLogService;
    private final AuthService authService;

    public OperationLogController(OperationLogService operationLogService, AuthService authService) {
        this.operationLogService = operationLogService;
        this.authService = authService;
    }

    @GetMapping
    public ApiResponse<PageResult<OperationLogDTO>> getOperationLogs(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        Long operatorId = authService.validateToken(token);
        if (operatorId == null) {
            return ApiResponse.error(401, "未登录或登录已过期");
        }

        try {
            PageResult<OperationLogDTO> result = operationLogService.getOperationLogs(
                    operationType, startTime, endTime, pageNum, pageSize, operatorId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(403, e.getMessage());
        }
    }
}
