package com.admin.system.aspect;

import com.admin.system.annotation.OperationLog;
import com.admin.system.dto.UpdateRoleRequest;
import com.admin.system.dto.UpdateStatusRequest;
import com.admin.system.entity.OperationLog;
import com.admin.system.entity.User;
import com.admin.system.enums.OperationType;
import com.admin.system.repository.UserRepository;
import com.admin.system.service.AuthService;
import com.admin.system.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 操作审计日志AOP切面
 */
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogAspect.class);

    private final OperationLogService operationLogService;
    private final UserRepository userRepository;
    private final AuthService authService;

    public OperationLogAspect(OperationLogService operationLogService,
                              UserRepository userRepository,
                              AuthService authService) {
        this.operationLogService = operationLogService;
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Around("@annotation(com.admin.system.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        // 获取注解
        OperationLog operationLogAnnotation = method.getAnnotation(OperationLog.class);
        OperationType operationType = operationLogAnnotation.type();

        // 获取请求参数
        Object[] args = joinPoint.getArgs();
        HttpServletRequest request = getRequest();
        String token = request != null ? request.getHeader("Authorization") : null;

        // 获取操作人信息
        Long operatorId = authService.validateToken(token);
        if (operatorId == null) {
            return joinPoint.proceed();
        }

        User operator = userRepository.findById(operatorId).orElse(null);
        if (operator == null) {
            return joinPoint.proceed();
        }

        // 获取目标用户ID和旧值
        Long targetUserId = null;
        String oldValue = null;
        String newValue = null;
        String operationDetail = null;

        for (Object arg : args) {
            if (arg instanceof UpdateRoleRequest) {
                UpdateRoleRequest roleRequest = (UpdateRoleRequest) arg;
                targetUserId = roleRequest.getUserId();
                newValue = roleRequest.getRole();
                
                // 查询旧值
                User targetUser = userRepository.findById(targetUserId).orElse(null);
                if (targetUser != null) {
                    oldValue = targetUser.getRole();
                    operationDetail = String.format("将用户 [%s] 的角色从 [%s] 修改为 [%s]",
                            targetUser.getUsername(), getRoleDesc(oldValue), getRoleDesc(newValue));
                }
            } else if (arg instanceof UpdateStatusRequest) {
                UpdateStatusRequest statusRequest = (UpdateStatusRequest) arg;
                targetUserId = statusRequest.getUserId();
                newValue = String.valueOf(statusRequest.getStatus());
                
                // 查询旧值
                User targetUser = userRepository.findById(targetUserId).orElse(null);
                if (targetUser != null) {
                    oldValue = String.valueOf(targetUser.getStatus());
                    operationDetail = String.format("将用户 [%s] 的状态从 [%s] 修改为 [%s]",
                            targetUser.getUsername(), getStatusDesc(oldValue), getStatusDesc(newValue));
                }
            }
        }

        // 执行目标方法
        Object result = joinPoint.proceed();

        // 记录操作日志
        try {
            User targetUser = targetUserId != null ? userRepository.findById(targetUserId).orElse(null) : null;
            
            OperationLog log = new OperationLog();
            log.setOperatorId(operatorId);
            log.setOperatorName(operator.getUsername());
            log.setTargetUserId(targetUserId);
            log.setTargetUsername(targetUser != null ? targetUser.getUsername() : null);
            log.setOperationType(operationType.getCode());
            log.setOperationDetail(operationDetail);
            log.setOldValue(oldValue);
            log.setNewValue(newValue);
            log.setIp(getClientIp(request));

            operationLogService.saveLog(log);
        } catch (Exception e) {
            logger.error("记录操作审计日志失败", e);
        }

        return result;
    }

    /**
     * 获取HttpServletRequest
     */
    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    /**
     * 获取角色描述
     */
    private String getRoleDesc(String role) {
        if ("admin".equals(role)) {
            return "管理员";
        } else if ("user".equals(role)) {
            return "普通用户";
        }
        return role;
    }

    /**
     * 获取状态描述
     */
    private String getStatusDesc(String status) {
        if ("1".equals(status)) {
            return "启用";
        } else if ("0".equals(status)) {
            return "禁用";
        }
        return status;
    }
}
