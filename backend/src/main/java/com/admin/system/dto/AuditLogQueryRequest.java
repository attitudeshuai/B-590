package com.admin.system.dto;

import lombok.Data;

@Data
public class AuditLogQueryRequest {
    private String actionType;
    private String startTime;
    private String endTime;
    private Integer page = 1;
    private Integer size = 10;
}
