package com.admin.system.aspect;

import com.admin.system.annotation.AuditLog;
import com.admin.system.dto.UpdateRoleRequest;
import com.admin.system.dto.UpdateStatusRequest;
import com.admin.system.entity.OperationLog;
import com.admin.system.entity.User;
import com.admin.system.repository.OperationLogRepository;
import com.admin.system.repository.UserRepository;
import com.admin.system.service.AuthService;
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

@Aspect
@Component
public class AuditLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(AuditLogAspect.class);

    private final OperationLogRepository operationLogRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    public AuditLogAspect(OperationLogRepository operationLogRepository, 
                          UserRepository userRepository,
                          AuthService authService) {
        this.operationLogRepository = operationLogRepository;
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getName();
        
        logger.info("开始记录操作日志: {}", methodName);

        HttpServletRequest request = getRequest();
        String encryptedToken = request != null ? request.getHeader("Authorization") : null;
        String ipAddress = request != null ? getClientIp(request) : "unknown";

        Object[] args = joinPoint.getArgs();
        Long operatorId = null;
        Long targetUserId = null;
        String oldValue = null;
        String newValue = null;

        for (Object arg : args) {
            if (arg instanceof String && arg.toString().startsWith("Bearer ")) {
                encryptedToken = (String) arg;
            }
        }

        if (encryptedToken != null && !encryptedToken.isEmpty()) {
            operatorId = authService.validateToken(encryptedToken);
        }

        for (Object arg : args) {
            if (arg instanceof UpdateRoleRequest) {
                UpdateRoleRequest updateRoleRequest = (UpdateRoleRequest) arg;
                targetUserId = updateRoleRequest.getUserId();
                newValue = updateRoleRequest.getRole();
                User targetUser = userRepository.findById(targetUserId).orElse(null);
                if (targetUser != null) {
                    oldValue = targetUser.getRole();
                }
            } else if (arg instanceof UpdateStatusRequest) {
                UpdateStatusRequest updateStatusRequest = (UpdateStatusRequest) arg;
                targetUserId = updateStatusRequest.getUserId();
                newValue = String.valueOf(updateStatusRequest.getStatus());
                User targetUser = userRepository.findById(targetUserId).orElse(null);
                if (targetUser != null) {
                    oldValue = String.valueOf(targetUser.getStatus());
                }
            }
        }

        Object result = joinPoint.proceed();

        try {
            saveOperationLog(auditLog, operatorId, targetUserId, oldValue, newValue, ipAddress);
            logger.info("操作日志记录成功: {}", methodName);
        } catch (Exception e) {
            logger.error("保存操作日志失败: ", e);
        }

        return result;
    }

    private void saveOperationLog(AuditLog auditLog, Long operatorId, Long targetUserId,
                                   String oldValue, String newValue, String ipAddress) {
        if (operatorId == null) {
            logger.warn("无法获取操作人ID，跳过日志记录");
            return;
        }

        User operator = userRepository.findById(operatorId).orElse(null);
        if (operator == null) {
            logger.warn("操作人不存在: {}", operatorId);
            return;
        }

        OperationLog log = new OperationLog();
        log.setOperatorId(operatorId);
        log.setOperatorUsername(operator.getUsername());
        log.setTargetUserId(targetUserId);
        
        if (targetUserId != null) {
            User targetUser = userRepository.findById(targetUserId).orElse(null);
            if (targetUser != null) {
                log.setTargetUsername(targetUser.getUsername());
            }
        }

        log.setOperationType(auditLog.operationType());
        log.setOperationDesc(auditLog.operationDesc());
        log.setOldValue(oldValue);
        log.setNewValue(newValue);
        log.setIpAddress(ipAddress);

        operationLogRepository.save(log);
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
