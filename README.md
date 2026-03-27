# qoder-channelAdmin

渠道后台管理

## 项目简介

基于前后端分离架构的渠道后台管理系统，采用 Vue3 + Spring Boot 技术栈。

## 技术架构

### 前端技术栈

- **框架**: Vue 3.4.x + TypeScript 5.4.x
- **构建工具**: Vite 5.4.x
- **路由**: Vue Router 4.3.x
- **状态管理**: Pinia 2.1.x + pinia-plugin-persistedstate
- **UI 组件库**: Element Plus 2.7.x
- **HTTP 客户端**: Axios 1.7.x
- **样式**: SCSS / Sass

### 后端技术栈

- **框架**: Spring Boot 3.2.x
- **JDK 版本**: Java 17
- **安全框架**: Spring Security
- **ORM 框架**: MyBatis Plus 3.5.5
- **数据库**: MySQL
- **认证授权**: JWT (jjwt 0.12.6)
- **工具库**: Lombok、Spring Validation

## 项目结构

```
qoder-channelAdmin/
├── frontend/          # 前端项目
│   ├── src/
│   │   ├── api/       # API 接口
│   │   ├── assets/    # 静态资源
│   │   ├── layouts/   # 布局组件
│   │   ├── pages/     # 页面组件
│   │   ├── router/    # 路由配置
│   │   ├── stores/    # 状态管理
│   │   ├── types/     # TypeScript 类型
│   │   └── utils/     # 工具函数
│   └── package.json
│
├── backend/           # 后端项目
│   ├── src/main/java/com/example/project/
│   │   ├── common/    # 公共组件
│   │   ├── config/    # 配置类
│   │   ├── modules/   # 业务模块
│   │   └── security/  # 安全配置
│   ├── src/main/resources/
│   │   ├── db/        # 数据库脚本
│   │   └── *.yml      # 配置文件
│   └── pom.xml
│
└── docs/archives/     # 文档归档
```

## 快速开始

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

### 后端启动

```bash
cd backend
mvn spring-boot:run
```

## 主要功能

- 用户登录认证（JWT Token）
- 权限控制
- 统一响应封装
- 全局异常处理
