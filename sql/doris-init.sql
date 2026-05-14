-- Doris 初始化脚本
CREATE DATABASE IF NOT EXISTS demo;

USE demo;

-- Doris 订单表 (UNIQUE KEY 保证消费幂等)
CREATE TABLE IF NOT EXISTS dwd_order (
  `order_id` VARCHAR(64) NOT NULL COMMENT '订单号',
  `id` BIGINT NOT NULL COMMENT 'MySQL 主键 ID',
  `user_id` BIGINT NOT NULL COMMENT '用户 ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
  `status` TINYINT NOT NULL COMMENT '订单状态: 0=CREATED, 1=PAID, 2=SHIPPED, 3=COMPLETED',
  `create_time` DATETIME COMMENT '创建时间',
  `update_time` DATETIME COMMENT '更新时间'
) UNIQUE KEY(`order_id`)
DISTRIBUTED BY HASH(`order_id`) BUCKETS 1
PROPERTIES (
  "replication_num" = "1"
);
