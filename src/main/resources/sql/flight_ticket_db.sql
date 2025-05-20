

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号（主键，代码生成，字符串）',
    `user_id` VARCHAR(64) NOT NULL COMMENT '用户ID',
    `ticket_order_no` VARCHAR(64) COMMENT '票务侧订单号',
    `supplier_order_no` VARCHAR(64) COMMENT '供应商订单号',
    `parent_order_no` VARCHAR(64) COMMENT '父订单号',
    `total_price` DECIMAL(10,2) NOT NULL COMMENT '总价',
    `status` VARCHAR(2) NOT NULL COMMENT '状态（CC-已取消 WP-待支付 WT-待出票 AT-已出票 AU-已使用 RI-退票中 AR-已退票 RM-已退款，CI-改升中，AC-已改升）',
    `trip_type` VARCHAR(10) NOT NULL COMMENT '行程类型（单程，往返，中转）',
    `trip_start_time` DATETIME COMMENT '行程起始时间',
    `trip_end_time` DATETIME COMMENT '行程结束时间',
    `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
    `booking_time` DATETIME NOT NULL COMMENT '预定时间',
    `is_changed` TINYINT(1) DEFAULT 0 COMMENT '是否改期',
    `is_refunded` TINYINT(1) DEFAULT 0 COMMENT '是否退票',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`order_no`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_ticket_order_no` (`ticket_order_no`),
    INDEX `idx_supplier_order_no` (`supplier_order_no`),
    INDEX `idx_parent_order_no` (`parent_order_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_trip_start_time` (`trip_start_time`),
    INDEX `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 机票表
CREATE TABLE IF NOT EXISTS `ticket` (
                                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID（主键，自增）',
                                        `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `ticket_order_no` VARCHAR(64) COMMENT '票务侧订单号',
    `supplier_order_no` VARCHAR(64) COMMENT '供应商订单号',
    `status` VARCHAR(2) NOT NULL COMMENT '状态（订单状态 CC-已取消 WP-待支付 WT-待出票 AT-已出票 AU-已使用 RI-退票中 AR-已退票 RM-已退款， CI-改升中， AC-已改升）',
    `face_price` DECIMAL(10,2) NOT NULL COMMENT '票面价',
    `sale_price` DECIMAL(10,2) NOT NULL COMMENT '销售价',
    `fuel_surcharge` DECIMAL(10,2) NOT NULL COMMENT '燃油',
    `airport_tax` DECIMAL(10,2) NOT NULL COMMENT '机建',
    `flight_type` VARCHAR(10) NOT NULL COMMENT '航程类型（去程，返程）',
    `flight_seq` INT NOT NULL COMMENT '航程序号',
    `is_changed` TINYINT(1) DEFAULT 0 COMMENT '是否改期',
    `is_refunded` TINYINT(1) DEFAULT 0 COMMENT '是否退票',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_ticket_order_no` (`ticket_order_no`),
    INDEX `idx_supplier_order_no` (`supplier_order_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='机票表';

-- 支付表
CREATE TABLE IF NOT EXISTS `payment` (
                                         `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID（主键，自增）',
                                         `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `expected_amount` DECIMAL(10,2) NOT NULL COMMENT '预计支付价格',
    `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实际支付价格',
    `status` TINYINT NOT NULL COMMENT '状态（1-取消 0-待支付 1-已支付 2-支付失败）',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付表';

-- 退票表
CREATE TABLE IF NOT EXISTS `refund` (
                                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID（主键，自增）',
                                        `is_voluntary` TINYINT(1) NOT NULL COMMENT '是否自愿',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `status` TINYINT NOT NULL COMMENT '状态（-1-已取消 0-申请 1-待退票 2-已退票 3-已退票退款）',
    `refund_fee` DECIMAL(10,2) NOT NULL COMMENT '退票费',
    `expected_refund_amount` DECIMAL(10,2) NOT NULL COMMENT '预计退还金额',
    `actual_refund_amount` DECIMAL(10,2) NOT NULL COMMENT '实际退款金额',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退票表';

-- 退票明细表
CREATE TABLE IF NOT EXISTS `refund_detail` (
                                               `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID（主键，自增）',
                                               `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `refund_id` BIGINT NOT NULL COMMENT '退票表ID',
    `ticket_id` BIGINT NOT NULL COMMENT '机票ID',
    `refund_fee` DECIMAL(10,2) NOT NULL COMMENT '退票费',
    `status` TINYINT NOT NULL COMMENT '状态（-1-已取消 0-申请 1-待退票 2-已退票 3-已退票退款）',
    `expected_refund_amount` DECIMAL(10,2) NOT NULL COMMENT '预计退还金额',
    `actual_refund_amount` DECIMAL(10,2) NOT NULL COMMENT '实际退款金额',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_refund_id` (`refund_id`),
    INDEX `idx_ticket_id` (`ticket_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退票明细表';

-- 改期表
CREATE TABLE IF NOT EXISTS `change` (
                                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID（主键，自增）',
                                        `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `new_order_no` VARCHAR(64) COMMENT '改期新单订单号',
    `status` TINYINT NOT NULL COMMENT '状态（-1-已取消 0-申请 1-待改期 2-已改期）',
    `change_fee` DECIMAL(10,2) NOT NULL COMMENT '改期费',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_new_order_no` (`new_order_no`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='改期表';

-- 改期明细表
CREATE TABLE IF NOT EXISTS `change_detail` (
                                               `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID（主键，自增）',
                                               `order_no` VARCHAR(64) NOT NULL COMMENT '订单号',
    `change_id` BIGINT NOT NULL COMMENT '改期表ID',
    `ticket_id` BIGINT NOT NULL COMMENT '机票ID',
    `new_ticket_id` BIGINT COMMENT '改期新单机票ID',
    `status` TINYINT NOT NULL COMMENT '状态（-1-已取消 0-申请 1-待改期 2-已改期）',
    `change_fee` DECIMAL(10,2) NOT NULL COMMENT '改期费',
    `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_order_no` (`order_no`),
    INDEX `idx_change_id` (`change_id`),
    INDEX `idx_ticket_id` (`ticket_id`),
    INDEX `idx_new_ticket_id` (`new_ticket_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='改期明细表';