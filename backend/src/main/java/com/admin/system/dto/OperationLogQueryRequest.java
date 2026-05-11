package com.admin.system.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OperationLogQueryRequest {

    private String operationType;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer pageNum = 1;

    private Integer pageSize = 10;
}
