# 秒杀压测说明

## 目标

- 验证接口：`POST /api/seckill/{activityId}`
- 目标并发：`1000`
- 关键验收点：
  - 无超卖
  - 无重复订单
  - Redis 限流生效
  - 秒杀库存与数据库最终一致

## 前置准备

1. 启动 MySQL、Redis、RabbitMQ
2. 启动后端服务
3. 准备一个已开始的秒杀活动
4. 准备测试用户 JWT

## JMeter 建议配置

- Thread Group：
  - Number of Threads：`1000`
  - Ramp-up Period：`1`
  - Loop Count：`1`
- HTTP Header Manager：
  - `Authorization: Bearer <token>`
  - `Content-Type: application/json`
- HTTP Request：
  - Method：`POST`
  - Path：`/api/seckill/{activityId}`
  - Body：`{}`

## 观测项

- Redis：
  - `seckill:stock:{activityId}`
  - `seckill:user:{activityId}:{userId}`
  - `rate:limit:user:{userId}`
- MySQL：
  - `seckill_activity.stock`
  - `order`
  - `order_item`
- RabbitMQ：
  - `order.create.queue`
  - `order.notify.queue`
  - `order.dead.queue`

## 判定标准

- 数据库实际生成的秒杀订单数不得大于活动库存
- 同一用户最多 1 笔秒杀订单
- Redis 库存不应出现负数
- 秒杀失败请求应返回明确错误信息
- 消费异常时消息进入死信队列

## 推荐压测后核对 SQL

```sql
SELECT stock FROM seckill_activity WHERE id = ?;

SELECT COUNT(*) FROM `order` WHERE seckill_activity_id = ?;

SELECT user_id, COUNT(*)
FROM `order`
WHERE seckill_activity_id = ?
GROUP BY user_id
HAVING COUNT(*) > 1;
```

