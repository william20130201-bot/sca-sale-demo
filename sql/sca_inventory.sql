-- =====================================================
-- sca_inventory 数据库脚本
-- 库存服务：库存/库存变动日志
-- =====================================================

DROP DATABASE IF EXISTS sca_inventory;
CREATE DATABASE sca_inventory DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE sca_inventory;

-- ----------------------------
-- 1. 库存表 sca_inventory
-- ----------------------------
DROP TABLE IF EXISTS sca_inventory;
CREATE TABLE sca_inventory (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '库存记录ID',
    product_id  BIGINT(20)   NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    quantity    INT(11)      DEFAULT 0 COMMENT '库存数量',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- ----------------------------
-- 2. 库存变动日志表 sca_inventory_log
-- ----------------------------
DROP TABLE IF EXISTS sca_inventory_log;
CREATE TABLE sca_inventory_log (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    product_id  BIGINT(20)   NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    type        TINYINT(1)   NOT NULL COMMENT '类型（1入库 2出库）',
    quantity    INT(11)      NOT NULL COMMENT '变动数量',
    operator    VARCHAR(50)  DEFAULT '' COMMENT '操作人',
    remark      VARCHAR(500) DEFAULT '' COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存变动日志表';

-- ======================== 初始化数据 ========================

-- 库存数据（与 sca_product 库中的商品对应）
INSERT INTO sca_inventory(id, product_id, product_name, quantity) VALUES
(1, 1, 'iPhone 15 Pro',     100),
(2, 2, 'MacBook Pro 14',    50),
(3, 3, '小米14',             200),
(4, 5, '晨光中性笔',         1000);

-- 库存变动日志（初始入库记录）
INSERT INTO sca_inventory_log(product_id, product_name, type, quantity, operator, remark) VALUES
(1, 'iPhone 15 Pro', 1, 100, 'admin', '初始入库'),
(2, 'MacBook Pro 14', 1, 50, 'admin', '初始入库'),
(3, '小米14', 1, 200, 'admin', '初始入库'),
(5, '晨光中性笔', 1, 1000, 'admin', '初始入库');
