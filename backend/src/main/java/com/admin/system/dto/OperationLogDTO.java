package com.admin.system.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作审计日志DTO
 */
@Data
public class OperationLogDTO {

    private Long id;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人用户名
     */
    private String operatorName;

    /**
     * 被操作账号ID
     */
    private Long targetUserId;

    /**
     * 被操作账号用户名
     */
    private String targetUsername;

    /**
     * 操作类型
     */
    private String operationType;

    /**
     * 操作类型描述
     */
    private String operationTypeDesc;

    /**
     * 操作详情
     */
    private String operationDetail;

    /**
     * 变更前值
     */
    private String oldValue;

    /**
     * 变更后值
     */
    private String newValue;

    /**
     * IP地址
     */
    private String ip;

    /**
     * 操作时间
     */
    private LocalDateTime createTime;
}
