-- =====================================================
-- sca_product 数据库脚本
-- 商品服务：商品/分类
-- =====================================================

DROP DATABASE IF EXISTS sca_product;
CREATE DATABASE sca_product DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE sca_product;

-- ----------------------------
-- 1. 商品分类表 sca_category
-- ----------------------------
DROP TABLE IF EXISTS sca_category;
CREATE TABLE sca_category (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    parent_id   BIGINT(20)   DEFAULT 0 COMMENT '父分类ID',
    sort        INT(4)       DEFAULT 0 COMMENT '显示顺序',
    status      TINYINT(1)   DEFAULT 0 COMMENT '状态（0正常 1停用）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ----------------------------
-- 2. 商品表 sca_product
-- ----------------------------
DROP TABLE IF EXISTS sca_product;
CREATE TABLE sca_product (
    id          BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    name        VARCHAR(100) NOT NULL COMMENT '商品名称',
    code        VARCHAR(50)  NOT NULL COMMENT '商品编码',
    category_id BIGINT(20)   DEFAULT NULL COMMENT '分类ID',
    price       DECIMAL(10,2) DEFAULT 0 COMMENT '价格',
    stock       INT(11)      DEFAULT 0 COMMENT '库存数量',
    status      TINYINT(1)   DEFAULT 1 COMMENT '状态（0上架 1下架）',
    description VARCHAR(500) DEFAULT '' COMMENT '描述',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ======================== 初始化数据 ========================

-- 分类数据
INSERT INTO sca_category(id, name, parent_id, sort, status) VALUES
(1, '电子产品', 0,   1, 0),
(2, '手机',     1,   1, 0),
(3, '电脑',     1,   2, 0),
(4, '办公用品', 0,   2, 0),
(5, '文具',     4,   1, 0);

-- 商品数据
INSERT INTO sca_product(id, name, code, category_id, price, stock, status, description) VALUES
(1, 'iPhone 15 Pro',     'P001', 2, 7999.00, 100, 0, '苹果新款旗舰手机'),
(2, 'MacBook Pro 14',    'P002', 3, 14999.00, 50, 0, '苹果专业笔记本'),
(3, '小米14',             'P003', 2, 3999.00, 200, 0, '小米旗舰手机'),
(4, 'ThinkPad X1 Carbon', 'P004', 3, 12999.00, 30, 1, '联想商务笔记本'),
(5, '晨光中性笔',         'P005', 5, 2.50, 1000, 0, '晨光黑色中性笔');
