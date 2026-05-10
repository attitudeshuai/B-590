package com.admin.system.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuditLogDTO {
    private Long id;
    private Long operatorId;
    private String operatorName;
    private Long targetUserId;
    private String targetUsername;
    private String actionType;
    private String detail;
    private LocalDateTime createTime;
}
