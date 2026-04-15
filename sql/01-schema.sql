CREATE DATABASE IF NOT EXISTS `inventory_flash_sale`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE `inventory_flash_sale`;

CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
  `username` VARCHAR(64) NOT NULL COMMENT '用户名',
  `password` VARCHAR(128) NOT NULL COMMENT '加密密码',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品 ID',
  `name` VARCHAR(128) NOT NULL COMMENT '商品名称',
  `price` BIGINT NOT NULL COMMENT '商品单价（分）',
  `description` TEXT NULL COMMENT '商品描述',
  `status` TINYINT NOT NULL COMMENT '商品状态：0-下架，1-上架',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品表';

CREATE TABLE IF NOT EXISTS `stock` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '库存 ID',
  `product_id` BIGINT NOT NULL COMMENT '关联商品 ID',
  `quantity` INT NOT NULL COMMENT '库存数量',
  `version` INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stock_product_id` (`product_id`),
  CONSTRAINT `fk_stock_product_id` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存表';

CREATE TABLE IF NOT EXISTS `order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单 ID',
  `user_id` BIGINT NOT NULL COMMENT '关联用户 ID',
  `total_price` BIGINT NOT NULL COMMENT '订单总金额（分）',
  `order_type` TINYINT NOT NULL DEFAULT 0 COMMENT '订单类型：0-普通订单，1-秒杀订单',
  `seckill_activity_id` BIGINT NULL COMMENT '关联秒杀活动ID',
  `status` TINYINT NOT NULL COMMENT '订单状态：0-待支付，1-已支付，2-已取消',
  `created_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_user_id` (`user_id`),
  KEY `idx_order_seckill_activity_id` (`seckill_activity_id`),
  CONSTRAINT `fk_order_user_id` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  CONSTRAINT `fk_order_seckill_activity_id` FOREIGN KEY (`seckill_activity_id`) REFERENCES `seckill_activity` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单主表';


CREATE TABLE IF NOT EXISTS `order_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单项 ID',
  `order_id` BIGINT NOT NULL COMMENT '关联订单 ID',
  `product_id` BIGINT NOT NULL COMMENT '关联商品 ID',
  `quantity` INT NOT NULL COMMENT '购买数量',
  `price` BIGINT NOT NULL COMMENT '购买单价（分）',
  PRIMARY KEY (`id`),
  KEY `idx_order_item_order_id` (`order_id`),
  KEY `idx_order_item_product_id` (`product_id`),
  CONSTRAINT `fk_order_item_order_id` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`),
  CONSTRAINT `fk_order_item_product_id` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单项表';

CREATE TABLE IF NOT EXISTS `seckill_activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动 ID',
  `product_id` BIGINT NOT NULL COMMENT '关联商品 ID',
  `start_time` DATETIME NOT NULL COMMENT '活动开始时间',
  `end_time` DATETIME NOT NULL COMMENT '活动结束时间',
  `seckill_price` BIGINT NOT NULL COMMENT '秒杀单价（分）',
  `stock` INT NOT NULL COMMENT '秒杀库存数量',
  `status` TINYINT NOT NULL COMMENT '活动状态：0-未开始，1-进行中，2-已结束',
  PRIMARY KEY (`id`),
  KEY `idx_seckill_activity_product_id` (`product_id`),
  CONSTRAINT `fk_seckill_activity_product_id` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='秒杀活动表';
