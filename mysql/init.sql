-- 管理系统数据库初始化脚本
-- 字符集：UTF-8mb4

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS admin_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE admin_system;

-- 创建用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（SM3加密）',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色：admin-管理员，user-普通用户',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    last_login_time DATETIME COMMENT '最后登录时间',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 插入初始数据
-- 密码使用SM3加密，原密码为：123456
-- Hutool SmUtil.sm3('123456') = '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb'

INSERT INTO sys_user (username, password, nickname, email, phone, role, status) VALUES
('admin', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '系统管理员', 'admin@example.com', '13800138000', 'admin', 1),
('user', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '普通用户', 'user@example.com', '13800138001', 'user', 1),
('zhangsan', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '张三', 'zhangsan@example.com', '13800138002', 'user', 1),
('lisi', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '李四', 'lisi@example.com', '13800138003', 'user', 1),
('wangwu', '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb', '王五', 'wangwu@example.com', '13800138004', 'user', 0);

-- 创建操作日志表（可选扩展）
CREATE TABLE IF NOT EXISTS sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) COMMENT '操作',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 插入一些演示日志
INSERT INTO sys_log (user_id, username, operation, method, ip) VALUES
(1, 'admin', '用户登录', 'POST /api/auth/login', '127.0.0.1'),
(1, 'admin', '查看用户列表', 'GET /api/users', '127.0.0.1'),
(2, 'user', '用户登录', 'POST /api/auth/login', '192.168.1.100');

-- 创建操作审计日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作人用户名',
    target_user_id BIGINT COMMENT '被操作账号ID',
    target_username VARCHAR(50) COMMENT '被操作账号用户名',
    operation_type VARCHAR(50) NOT NULL COMMENT '操作类型：UPDATE_ROLE-修改角色，UPDATE_STATUS-修改状态',
    operation_detail VARCHAR(500) COMMENT '操作详情',
    old_value VARCHAR(500) COMMENT '变更前值',
    new_value VARCHAR(500) COMMENT '变更后值',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_operator_id (operator_id),
    INDEX idx_target_user_id (target_user_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作审计日志表';
