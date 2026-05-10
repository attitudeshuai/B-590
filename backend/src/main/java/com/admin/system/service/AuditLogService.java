package com.admin.system.service;

import com.admin.system.dto.AuditLogDTO;
import com.admin.system.dto.AuditLogQueryRequest;
import com.admin.system.entity.AuditLog;
import com.admin.system.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuditLogService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public Map<String, Object> queryAuditLogs(AuditLogQueryRequest request) {
        int page = request.getPage() != null ? request.getPage() - 1 : 0;
        int size = request.getSize() != null ? request.getSize() : 10;
        Pageable pageable = PageRequest.of(page, size);

        String actionType = (request.getActionType() != null && !request.getActionType().isEmpty())
                ? request.getActionType() : null;

        LocalDateTime startTime = null;
        LocalDateTime endTime = null;

        if (request.getStartTime() != null && !request.getStartTime().isEmpty()) {
            startTime = LocalDateTime.parse(request.getStartTime(), FORMATTER);
        }
        if (request.getEndTime() != null && !request.getEndTime().isEmpty()) {
            endTime = LocalDateTime.parse(request.getEndTime(), FORMATTER);
        }

        Page<AuditLog> pageResult = auditLogRepository.findByFilters(actionType, startTime, endTime, pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("content", pageResult.getContent().stream().map(this::convertToDTO).toList());
        result.put("totalElements", pageResult.getTotalElements());
        result.put("totalPages", pageResult.getTotalPages());
        result.put("currentPage", pageResult.getNumber() + 1);
        result.put("pageSize", pageResult.getSize());

        return result;
    }

    private AuditLogDTO convertToDTO(AuditLog auditLog) {
        AuditLogDTO dto = new AuditLogDTO();
        dto.setId(auditLog.getId());
        dto.setOperatorId(auditLog.getOperatorId());
        dto.setOperatorName(auditLog.getOperatorName());
        dto.setTargetUserId(auditLog.getTargetUserId());
        dto.setTargetUsername(auditLog.getTargetUsername());
        dto.setActionType(auditLog.getActionType());
        dto.setDetail(auditLog.getDetail());
        dto.setCreateTime(auditLog.getCreateTime());
        return dto;
    }
}
