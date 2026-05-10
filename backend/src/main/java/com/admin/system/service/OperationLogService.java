package com.admin.system.service;

import com.admin.system.dto.OperationLogDTO;
import com.admin.system.dto.OperationLogQueryRequest;
import com.admin.system.entity.OperationLog;
import com.admin.system.enums.OperationType;
import com.admin.system.repository.OperationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 操作审计日志服务
 */
@Service
public class OperationLogService {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogService.class);

    private final OperationLogRepository operationLogRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public OperationLogService(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    /**
     * 保存操作日志
     */
    @Transactional
    public void saveLog(OperationLog log) {
        operationLogRepository.save(log);
        logger.info("操作审计日志保存成功: operator={}, target={}, type={}", 
                log.getOperatorName(), log.getTargetUsername(), log.getOperationType());
    }

    /**
     * 分页查询操作日志
     */
    public Page<OperationLogDTO> queryLogs(OperationLogQueryRequest request) {
        // 处理操作类型
        String operationType = request.getOperationType();
        if (operationType != null && operationType.isEmpty()) {
            operationType = null;
        }

        // 处理时间范围
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        if (request.getStartTime() != null && !request.getStartTime().isEmpty()) {
            startTime = LocalDateTime.parse(request.getStartTime(), FORMATTER);
        }
        if (request.getEndTime() != null && !request.getEndTime().isEmpty()) {
            endTime = LocalDateTime.parse(request.getEndTime(), FORMATTER);
        }

        // 处理分页
        int pageNum = request.getPageNum() != null ? request.getPageNum() - 1 : 0;
        int pageSize = request.getPageSize() != null ? request.getPageSize() : 10;
        Pageable pageable = PageRequest.of(pageNum, pageSize);

        Page<OperationLog> page = operationLogRepository.findByConditions(operationType, startTime, endTime, pageable);
        
        return page.map(this::convertToDTO);
    }

    /**
     * 转换为DTO
     */
    private OperationLogDTO convertToDTO(OperationLog log) {
        OperationLogDTO dto = new OperationLogDTO();
        dto.setId(log.getId());
        dto.setOperatorId(log.getOperatorId());
        dto.setOperatorName(log.getOperatorName());
        dto.setTargetUserId(log.getTargetUserId());
        dto.setTargetUsername(log.getTargetUsername());
        dto.setOperationType(log.getOperationType());
        dto.setOperationTypeDesc(OperationType.getDescByCode(log.getOperationType()));
        dto.setOperationDetail(log.getOperationDetail());
        dto.setOldValue(log.getOldValue());
        dto.setNewValue(log.getNewValue());
        dto.setIp(log.getIp());
        dto.setCreateTime(log.getCreateTime());
        return dto;
    }
}
