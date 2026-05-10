package com.admin.system.aspect;

import com.admin.system.annotation.Auditable;
import com.admin.system.dto.UpdateRoleRequest;
import com.admin.system.dto.UpdateStatusRequest;
import com.admin.system.entity.AuditLog;
import com.admin.system.entity.User;
import com.admin.system.repository.AuditLogRepository;
import com.admin.system.repository.UserRepository;
import com.admin.system.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Optional;

@Aspect
@Component
public class AuditAspect {

    private static final Logger logger = LoggerFactory.getLogger(AuditAspect.class);

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    public AuditAspect(AuditLogRepository auditLogRepository,
                       UserRepository userRepository,
                       AuthService authService) {
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Pointcut("@annotation(com.admin.system.annotation.Auditable)")
    public void auditablePointcut() {
    }

    @AfterReturning("auditablePointcut()")
    public void afterReturning(JoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Auditable auditable = method.getAnnotation(Auditable.class);

            String actionType = auditable.actionType();

            Long operatorId = extractOperatorId();
            if (operatorId == null) {
                logger.warn("无法获取操作人ID，跳过审计日志记录");
                return;
            }

            Optional<User> operatorOpt = userRepository.findById(operatorId);
            String operatorName = operatorOpt.map(User::getUsername).orElse("unknown");

            Object[] args = joinPoint.getArgs();
            Long targetUserId = null;
            String targetUsername = null;
            String detail = auditable.detail();

            for (Object arg : args) {
                if (arg instanceof UpdateRoleRequest req) {
                    targetUserId = req.getUserId();
                    detail = "将角色修改为: " + req.getRole();
                } else if (arg instanceof UpdateStatusRequest req) {
                    targetUserId = req.getUserId();
                    detail = "将状态修改为: " + (req.getStatus() == 1 ? "启用" : "禁用");
                }
            }

            if (targetUserId != null) {
                Optional<User> targetOpt = userRepository.findById(targetUserId);
                targetUsername = targetOpt.map(User::getUsername).orElse("unknown");
            }

            AuditLog auditLog = new AuditLog();
            auditLog.setOperatorId(operatorId);
            auditLog.setOperatorName(operatorName);
            auditLog.setTargetUserId(targetUserId);
            auditLog.setTargetUsername(targetUsername);
            auditLog.setActionType(actionType);
            auditLog.setDetail(detail);

            auditLogRepository.save(auditLog);
            logger.info("审计日志已记录: operator={}, target={}, action={}, detail={}",
                    operatorName, targetUsername, actionType, detail);
        } catch (Exception e) {
            logger.error("记录审计日志失败", e);
        }
    }

    private Long extractOperatorId() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            return null;
        }
        return authService.validateToken(token);
    }
}
