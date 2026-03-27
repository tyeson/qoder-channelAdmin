# 集成与部署指南

## Docker Compose 编排

```yaml
# docker-compose.yml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: project-mysql
    environment:
      MYSQL_ROOT_PASSWORD: ${DB_PASSWORD:-password}
      MYSQL_DATABASE: project_db
    ports:
      - '3306:3306'
    volumes:
      - mysql-data:/var/lib/mysql
      - ./backend/src/main/resources/db:/docker-entrypoint-initdb.d
    command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci

  redis:
    image: redis:7-alpine
    container_name: project-redis
    ports:
      - '6379:6379'
    volumes:
      - redis-data:/data

  backend:
    build: ./backend
    container_name: project-backend
    ports:
      - '8080:8080'
    environment:
      SPRING_PROFILES_ACTIVE: prod
      DB_USERNAME: root
      DB_PASSWORD: ${DB_PASSWORD:-password}
      REDIS_PASSWORD: ''
      JWT_SECRET: ${JWT_SECRET:-change-me-in-production}
    depends_on:
      - mysql
      - redis

  frontend:
    build: ./frontend
    container_name: project-frontend
    ports:
      - '80:80'
    depends_on:
      - backend

  nginx:
    image: nginx:alpine
    container_name: project-nginx
    ports:
      - '443:443'
      - '80:80'
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/conf.d:/etc/nginx/conf.d
      - ./nginx/ssl:/etc/nginx/ssl
    depends_on:
      - frontend
      - backend

volumes:
  mysql-data:
  redis-data:
```

---

## Nginx 配置

```nginx
# nginx/conf.d/default.conf
upstream backend {
    server backend:8080;
}

server {
    listen 80;
    server_name localhost;

    # 前端静态文件
    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # API 代理
    location /api/ {
        proxy_pass http://backend/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # WebSocket 支持（按需启用）
    location /ws/ {
        proxy_pass http://backend/ws/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }
}
```

---

## 前端 Dockerfile

```dockerfile
# frontend/dockerfile
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
```

## 后端 Dockerfile

```dockerfile
# backend/dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh
EXPOSE 8080
ENTRYPOINT ["/docker-entrypoint.sh"]
```

---

## CI/CD 流水线 (GitHub Actions)

```yaml
# .github/workflows/ci.yml
name: CI 流水线

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: 20
          cache: npm
          cache-dependency-path: frontend/package-lock.json
      - run: cd frontend && npm ci
      - run: cd frontend && npm run lint
      - run: cd frontend && npm run build

  backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: 17
          distribution: temurin
          cache: maven
      - run: cd backend && ./mvnw verify
```

---

## 微服务扩展方案

当需要扩展为微服务架构时：

```
project-root/
├── frontend/
├── gateway/                    # Spring Cloud Gateway API 网关
├── auth-service/               # 认证服务
├── user-service/               # 用户管理服务
├── system-service/             # 系统配置服务
├── message-service/            # 消息通知服务
└── infrastructure/
    ├── nacos/                  # 注册中心与配置中心
    ├── sentinel/               # 限流熔断
    └── seata/                  # 分布式事务
```

---

## Kubernetes 部署方案

```
project-root/
├── k8s/
│   ├── base/
│   │   ├── deployment.yaml
│   │   ├── service.yaml
│   │   └── configmap.yaml
│   └── overlays/
│       ├── dev/
│       ├── staging/
│       └── prod/
├── helm/                       # Helm Charts
└── terraform/                  # 基础设施即代码
```

---

## 开发常用命令

```bash
# 初始化数据库
mysql -u root -p < backend/src/main/resources/db/schema.sql
mysql -u root -p < backend/src/main/resources/db/data.sql

# 启动开发环境
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
cd frontend && npm run dev

# 生产环境构建
cd frontend && npm run build
cd backend && ./mvnw clean package -DskipTests

# Docker 构建与部署
docker-compose build
docker-compose up -d

# 查看日志
docker-compose logs -f backend
docker-compose logs -f frontend
```

## 新增业务模块

```bash
# 1. 后端：创建模块目录
mkdir -p backend/src/main/java/com/example/project/modules/{模块名}/controller
mkdir -p backend/src/main/java/com/example/project/modules/{模块名}/service/impl
mkdir -p backend/src/main/java/com/example/project/modules/{模块名}/mapper/xml
mkdir -p backend/src/main/java/com/example/project/modules/{模块名}/entity
mkdir -p backend/src/main/java/com/example/project/modules/{模块名}/param

# 2. 前端：创建页面模块
mkdir -p frontend/src/pages/{模块名}/{功能}/components
mkdir -p frontend/src/pages/{模块名}/{功能}/composables

# 3. 前端：创建 API 模块文件
touch frontend/src/api/modules/{模块名}.ts

# 4. 前端：添加路由模块
touch frontend/src/router/modules/{模块名}.ts
```
