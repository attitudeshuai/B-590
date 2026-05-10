package com.admin.system.dto;

import lombok.Data;

/**
 * 操作审计日志查询请求DTO
 */
@Data
public class OperationLogQueryRequest {

    /**
     * 操作类型
     */
    private String operationType;

    /**
     * 开始时间 (yyyy-MM-dd HH:mm:ss)
     */
    private String startTime;

    /**
     * 结束时间 (yyyy-MM-dd HH:mm:ss)
     */
    private String endTime;

    /**
     * 页码
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
