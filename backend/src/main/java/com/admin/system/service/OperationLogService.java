package com.admin.system.service;

import com.admin.system.dto.OperationLogDTO;
import com.admin.system.dto.PageResult;
import com.admin.system.entity.OperationLog;
import com.admin.system.entity.User;
import com.admin.system.repository.OperationLogRepository;
import com.admin.system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OperationLogService {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogService.class);

    private final OperationLogRepository operationLogRepository;
    private final UserRepository userRepository;

    public OperationLogService(OperationLogRepository operationLogRepository, UserRepository userRepository) {
        this.operationLogRepository = operationLogRepository;
        this.userRepository = userRepository;
    }

    public PageResult<OperationLogDTO> getOperationLogs(String operationType, LocalDateTime startTime, 
                                                        LocalDateTime endTime, int pageNum, int pageSize,
                                                        Long operatorId) {
        User operator = userRepository.findById(operatorId).orElse(null);
        if (operator == null || !"admin".equals(operator.getRole())) {
            throw new RuntimeException("无权限查看操作日志");
        }

        Pageable pageable = PageRequest.of(pageNum - 1, pageSize);
        Page<OperationLog> page = operationLogRepository.findByConditions(operationType, startTime, endTime, pageable);
        
        List<OperationLogDTO> dtoList = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(dtoList, page.getTotalElements(), pageNum, pageSize);
    }

    private OperationLogDTO convertToDTO(OperationLog log) {
        OperationLogDTO dto = new OperationLogDTO();
        dto.setId(log.getId());
        dto.setOperatorId(log.getOperatorId());
        dto.setOperatorUsername(log.getOperatorUsername());
        dto.setTargetUserId(log.getTargetUserId());
        dto.setTargetUsername(log.getTargetUsername());
        dto.setOperationType(log.getOperationType());
        dto.setOperationDesc(log.getOperationDesc());
        dto.setOldValue(log.getOldValue());
        dto.setNewValue(log.getNewValue());
        dto.setIpAddress(log.getIpAddress());
        dto.setCreateTime(log.getCreateTime());
        return dto;
    }
}
