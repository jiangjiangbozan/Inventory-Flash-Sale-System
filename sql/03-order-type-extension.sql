USE `inventory_flash_sale`;

SET @add_order_type = (
  SELECT IF(
    EXISTS (
      SELECT 1
      FROM information_schema.columns
      WHERE table_schema = 'inventory_flash_sale'
        AND table_name = 'order'
        AND column_name = 'order_type'
    ),
    'SELECT 1',
    'ALTER TABLE `order` ADD COLUMN `order_type` TINYINT NOT NULL DEFAULT 0 COMMENT ''order type'' AFTER `total_price`'
  )
);
PREPARE stmt FROM @add_order_type;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_seckill_activity = (
  SELECT IF(
    EXISTS (
      SELECT 1
      FROM information_schema.columns
      WHERE table_schema = 'inventory_flash_sale'
        AND table_name = 'order'
        AND column_name = 'seckill_activity_id'
    ),
    'SELECT 1',
    'ALTER TABLE `order` ADD COLUMN `seckill_activity_id` BIGINT NULL COMMENT ''seckill activity id'' AFTER `order_type`'
  )
);
PREPARE stmt FROM @add_seckill_activity;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_order_type_index = (
  SELECT IF(
    EXISTS (
      SELECT 1
      FROM information_schema.statistics
      WHERE table_schema = 'inventory_flash_sale'
        AND table_name = 'order'
        AND index_name = 'idx_order_seckill_activity_id'
    ),
    'SELECT 1',
    'ALTER TABLE `order` ADD INDEX `idx_order_seckill_activity_id` (`seckill_activity_id`)'
  )
);
PREPARE stmt FROM @add_order_type_index;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
