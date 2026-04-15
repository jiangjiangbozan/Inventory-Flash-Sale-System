USE `inventory_flash_sale`;

CREATE TABLE IF NOT EXISTS `notification_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知日志ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `channel` VARCHAR(32) NOT NULL COMMENT '通知渠道',
  `status` TINYINT NOT NULL COMMENT '通知状态：0-成功，1-失败',
  `message` VARCHAR(255) NOT NULL COMMENT '通知内容',
  `retry_count` INT NOT NULL DEFAULT 0 COMMENT '重试次数',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_notification_log_order_id` (`order_id`),
  KEY `idx_notification_log_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='通知日志表';

