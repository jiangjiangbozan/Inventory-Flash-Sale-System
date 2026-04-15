# Inventory & Flash Sale System

基于《库存订单与秒杀系统》需求文档实现的前后端分离项目。

## 当前状态

项目主功能已完成，包含用户、商品、库存、订单、秒杀、通知、排行榜、Angular 前端和基础部署配置。

## 技术选型

- 后端：Spring Boot 4、Spring Security、Spring Data JPA
- 前端：Angular 18、TypeScript、Bootstrap 4
- 中间件：MySQL 8、Redis 7、RabbitMQ 3.12、Nginx

## 目录结构

```text
backend/                 Spring Boot 后端
frontend/                Angular 前端
sql/                     数据库建表脚本
deploy/docker-compose.yml 本地中间件启动编排
deploy/nginx/            Nginx 代理配置
```

## 本地启动顺序

1. 启动基础中间件：

   ```powershell
   cd deploy
   docker compose up -d
   ```

2. 构建前端静态资源：

   ```powershell
   cd frontend
   npm install
   npm run build
   ```

3. 启动后端：

   ```powershell
   cd backend
   java -jar target/inventory-flash-sale-backend-0.0.1-SNAPSHOT.jar --server.port=8081
   ```

4. 使用 Nginx 统一代理访问：

   ```powershell
   访问 http://localhost:8088
   ```

## 数据库说明

- 默认数据库名：`inventory_flash_sale`
- 建表脚本：`sql/01-schema.sql`
- 增量脚本：`sql/02-notification-log.sql`、`sql/03-order-type-extension.sql`
- `application.yml` 已关闭 JPA 自动建表，后续严格以 SQL 脚本为准

## Nginx 说明

- Nginx 容器会直接托管 `frontend/dist/inventory-flash-sale-web/browser`
- `/api` 会被统一代理到宿主机后端 `8081`
- 当前反向代理配置文件：`deploy/nginx/default.conf`
