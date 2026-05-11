package com.admin.system.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationLogDTO {

    private Long id;

    private Long operatorId;

    private String operatorUsername;

    private Long targetUserId;

    private String targetUsername;

    private String operationType;

    private String operationDesc;

    private String oldValue;

    private String newValue;

    private String ipAddress;

    private LocalDateTime createTime;
}
