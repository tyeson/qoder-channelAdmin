---
name: fullstack-java-architecture
description:
  '提供 Vite + Vue3 前端与 Java Spring Boot 后端的全栈项目架构指导。适用于新建全栈项目、设计前后端分离架构、组织 Monorepo 目录结构、搭建 Spring Boot 模块、配置 Vite 代理或制定团队开发规范时使用。'
---

# 全栈项目架构指南

Vite + Vue3 前端与 Spring Boot 后端的标准化项目架构方案。

## 适用场景

- 新建全栈项目初始化
- 前后端分离架构设计
- 团队协作开发规范制定
- 微服务项目脚手架搭建

---

## 1. 项目目录总览

```
project-root/
├── frontend/                    # Vite + Vue3 前端
│   ├── src/
│   │   ├── api/                 # API 接口模块
│   │   ├── assets/              # 静态资源（图片、样式）
│   │   ├── components/          # 公共组件（通用 + 业务）
│   │   ├── composables/         # Vue3 组合函数
│   │   ├── directives/          # 自定义指令
│   │   ├── layouts/             # 布局组件
│   │   ├── locales/             # 国际化翻译
│   │   ├── pages/               # 页面组件（按路由组织）
│   │   ├── router/              # 路由配置 + 守卫
│   │   ├── stores/              # Pinia 状态模块
│   │   ├── types/               # TypeScript 类型定义
│   │   └── utils/               # 工具函数
│   ├── .env.*                   # 环境变量配置
│   └── vite.config.ts
│
├── backend/                     # Spring Boot 后端
│   └── src/main/java/com/example/project/
│       ├── config/              # 配置类
│       ├── common/              # 常量、枚举、异常、工具类
│       ├── security/            # JWT 认证、过滤器、处理器
│       ├── modules/             # 业务模块（controller/service/mapper/entity）
│       └── aspect/              # AOP 切面（日志、限流）
│
├── shared/                      # 前后端共享资源（可选）
│   └── api-contracts/           # OpenAPI 规范
│
├── docs/                        # 项目文档
├── scripts/                     # 开发/构建/部署脚本
├── nginx/                       # Nginx 配置 + SSL
├── docker-compose.yml
└── .github/workflows/           # CI/CD 流水线
```

---

## 2. 模块摘要

### 前端 (frontend/)

| 目录                   | 用途         | 关键模式                            |
| ---------------------- | ------------ | ----------------------------------- |
| `api/modules/`         | API 调用     | 每个业务模块一个文件，带类型响应    |
| `components/common/`   | 通用 UI 组件 | BaseButton、BaseTable、BaseForm     |
| `components/business/` | 业务组件     | 领域相关的复合组件                  |
| `composables/`         | 逻辑复用     | useAuth、usePermission、useTable    |
| `pages/`               | 路由页面     | 按模块嵌套：`system/user/index.vue` |
| `stores/modules/`      | Pinia 状态   | user、app、permission               |
| `router/guards/`       | 路由守卫     | 权限检查、认证重定向                |

### 后端 (backend/)

| 目录                | 用途     | 关键模式                                   |
| ------------------- | -------- | ------------------------------------------ |
| `config/`           | 应用配置 | WebConfig、SecurityConfig、RedisConfig     |
| `common/constant/`  | 常量定义 | CommonConstant、CacheConstant              |
| `common/enums/`     | 枚举类   | ResultCode、UserStatus                     |
| `common/exception/` | 异常处理 | BusinessException + GlobalExceptionHandler |
| `common/result/`    | 响应包装 | Result\<T\>、PageResult\<T\>               |
| `security/`         | 安全认证 | JWT 过滤器、UserDetailsService             |
| `modules/{name}/`   | 业务逻辑 | controller/service/mapper/entity/param     |

---

## 3. 技术栈

### 前端

| 类别        | 选型                          |
| ----------- | ----------------------------- |
| 构建工具    | Vite ^5.x                     |
| 框架        | Vue 3 ^3.4.x                  |
| 路由        | Vue Router ^4.x               |
| 状态管理    | Pinia ^2.x                    |
| UI 组件库   | Element Plus / Ant Design Vue |
| HTTP 客户端 | Axios ^1.x                    |
| 样式方案    | SCSS + CSS Variables          |
| 国际化      | Vue I18n ^9.x                 |

### 后端

| 类别     | 选型                  |
| -------- | --------------------- |
| 框架     | Spring Boot 3.x       |
| ORM      | MyBatis Plus 3.5.x    |
| 数据库   | MySQL / PostgreSQL    |
| 缓存     | Redis                 |
| 安全认证 | Spring Security + JWT |
| 接口文档 | SpringDoc OpenAPI 2.x |
| 构建工具 | Maven 3.x             |

---

## 4. 统一响应格式

后端使用 `Result<T>` 包装所有响应：

```java
{
  "code": 200,
  "message": "success",
  "data": { ... },
  "timestamp": 1700000000000
}
```

前端拦截器自动解包 `data` 字段，全局处理错误码。

---

## 5. 业务模块结构

每个后端业务模块遵循以下结构：

```
modules/{模块名}/
├── controller/          # REST 接口
├── service/
│   ├── {Name}Service.java       # 接口
│   ├── impl/
│   │   └── {Name}ServiceImpl.java
│   └── dto/             # DTO/VO 对象
├── mapper/
│   ├── {Name}Mapper.java        # MyBatis 接口
│   └── xml/
│       └── {Name}Mapper.xml
├── entity/              # 数据库实体
└── param/               # 请求参数
    ├── {Name}CreateParam.java
    ├── {Name}UpdateParam.java
    └── {Name}QueryParam.java
```

每个前端页面模块遵循以下结构：

```
pages/{模块名}/{功能}/
├── index.vue            # 主页面组件
├── components/          # 页面专属组件
└── composables/         # 页面专属组合函数
```

---

## 6. 快速启动

```bash
# 启动后端（端口 8080）
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 启动前端（端口 3000）
cd frontend && npm install && npm run dev

# 生产环境构建
cd frontend && npm run build
cd backend && ./mvnw clean package -DskipTests

# Docker 部署
docker-compose up -d
```

---

## 7. 关键约定

1. **API 路径**：RESTful 风格，以模块名为前缀：`/system/user`、`/business/order`
2. **权限注解**：使用 `@PreAuthorize("@ss.hasPermi('模块:资源:操作')")`
3. **前端 API 文件**：每个后端模块对应一个文件，存放在 `api/modules/`
4. **环境变量**：前端使用 `VITE_APP_` 前缀
5. **代理配置**：Vite 开发服务器将 `/api` 代理到后端
6. **实体命名**：数据库下划线命名，Java 驼峰命名（自动映射）
7. **组件命名**：PascalCase 目录名 + `index.vue` 入口

---

## 详细参考

- 前端目录详情、配置与代码示例，参见 [frontend-reference.md](frontend-reference.md)
- 后端目录详情、配置与代码示例，参见 [backend-reference.md](backend-reference.md)
- API 集成、部署与微服务方案，参见 [integration-guide.md](integration-guide.md)
