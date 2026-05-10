# 管理系统登录模块

一个基于 Vue2 + SpringBoot3 的前后端分离管理系统，支持图形验证码和国密加密（SM2/SM4）。

## 🛠 技术栈

- **Frontend**: Vue2 + VueRouter + Element UI + Axios
- **Backend**: Spring Boot 3 + Spring Data JPA + Maven
- **Database**: MySQL 8.0
- **Security**: 国密算法 SM2（非对称加密）+ SM4（对称加密）
- **Containerization**: Docker + Docker Compose

## ✨ 功能特性

- 🔐 用户登录/登出功能
- 🖼️ 图形验证码验证
- 🔒 国密 SM2/SM4 加密传输
- 📱 响应式布局，支持 PC 和移动端
- 🎨 现代化 UI 设计

## 🚀 启动指南 (How to Run)

1. 确保 Docker Desktop 已启动
2. 在根目录执行：

```bash
docker compose up --build
```

3. 等待容器启动完成（首次构建约需 3-5 分钟）

## 🔗 服务地址 (Services)

| 服务 | 地址 |
|------|------|
| Frontend | http://localhost:3000 |
| Backend API | http://localhost:8080/api |
| Database | localhost:3306 |

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user | 123456 |

## 📁 项目结构

```
taskId590/
├── docker-compose.yml      # Docker 编排配置
├── frontend/               # Vue2 前端项目
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── src/
│       ├── views/          # 页面组件
│       ├── api/            # API 接口
│       ├── router/         # 路由配置
│       └── utils/          # 工具函数（含国密加密）
├── backend/                # SpringBoot3 后端项目
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/com/admin/system/
│       ├── controller/     # 控制器
│       ├── service/        # 业务逻辑
│       ├── entity/         # 实体类
│       └── util/           # 工具类（含国密加密）
└── mysql/                  # 数据库初始化脚本
    └── init.sql
```

## 🔐 国密加密说明

### SM2 非对称加密
- 用于加密敏感数据（如密码）
- 前端使用公钥加密，后端使用私钥解密

### SM4 对称加密
- 用于加密请求/响应数据
- 前后端使用相同密钥

## 🐳 Docker 配置说明

- MySQL 使用 UTF-8mb4 编码
- 后端依赖数据库健康检查后启动
- 前端使用 Nginx 作为静态服务器并代理 API 请求
