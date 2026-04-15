# 阶段 9 联调记录

## 验证日期

- 2026-04-13

## 本次联调环境

- 后端：`Spring Boot 4.0.4`
- 前端：`Angular 18`
- 数据库：临时容器 `MySQL 8.4`，映射端口 `3307`
- Redis：本机已有 `Redis 7`，端口 `6379`
- RabbitMQ：代码已接入，但本次环境联调未完成 Broker 级验证

## 已完成的实际验证

- 后端 `mvn -q -DskipTests package` 通过
- 前端 `npm run build` 通过
- 后端在 `8081` 端口以 `--app.features.rabbitmq-enabled=false` 成功启动
- 数据库建表脚本成功初始化，包括：
  - `user`
  - `product`
  - `stock`
  - `order`
  - `order_item`
  - `seckill_activity`
  - `notification_log`

## Smoke Test 结果

已实际调用并验证：

1. 用户注册
2. 用户登录并获取 JWT
3. 新增商品
4. 初始化库存
5. 创建普通订单
6. 查询订单列表
7. 取消订单
8. 创建秒杀活动
9. 查询秒杀活动
10. 提交秒杀请求
11. 查询排行榜

## 关键结果

- 普通订单创建成功
- 订单取消成功，状态变为 `2`
- 排行榜在订单创建后增加，在订单取消后正确回滚
- 秒杀活动接口可以成功受理请求

## 当前环境限制

- `RabbitMQ` 运行时代码已完成，但 2026-04-13 在当前机器上拉取 `rabbitmq:3.12-management` 镜像时出现 Docker Hub TLS 握手超时，因此未完成 Broker 实际启动与消息消费链路的在线验证
- 对应影响：
  - 秒杀异步下单消费者
  - 订单通知消费者
  - 死信队列在线验证

## 在 RabbitMQ 可用后的补充验证命令

```powershell
cd deploy
docker compose up -d

cd ..\backend
mvn spring-boot:run

cd ..\frontend
npm start
```

补充验证项：

1. 调用秒杀接口后，确认 `order.create.queue` 收到消息
2. 确认异步订单成功写入数据库
3. 确认 `order.notify.queue` 触发通知日志写入
4. 人为制造消费者异常，验证 3 次重试后消息进入 `order.dead.queue`

