package com.admin.system.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作审计日志实体类
 */
@Data
@Entity
@Table(name = "sys_operation_log")
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 操作人ID
     */
    @Column(name = "operator_id", nullable = false)
    private Long operatorId;

    /**
     * 操作人用户名
     */
    @Column(name = "operator_name", nullable = false, length = 50)
    private String operatorName;

    /**
     * 被操作账号ID
     */
    @Column(name = "target_user_id")
    private Long targetUserId;

    /**
     * 被操作账号用户名
     */
    @Column(name = "target_username", length = 50)
    private String targetUsername;

    /**
     * 操作类型
     */
    @Column(name = "operation_type", nullable = false, length = 50)
    private String operationType;

    /**
     * 操作详情
     */
    @Column(name = "operation_detail", length = 500)
    private String operationDetail;

    /**
     * 变更前值
     */
    @Column(name = "old_value", length = 500)
    private String oldValue;

    /**
     * 变更后值
     */
    @Column(name = "new_value", length = 500)
    private String newValue;

    /**
     * IP地址
     */
    @Column(length = 50)
    private String ip;

    /**
     * 操作时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
    }
}
