-- =====================================================
-- sca_system 数据库脚本
-- 系统服务：用户/角色/菜单/部门
-- 默认账号：admin / admin123 （密码已用 BCrypt 加密）
-- =====================================================

DROP DATABASE IF EXISTS sca_system;
CREATE DATABASE sca_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE sca_system;

-- ----------------------------
-- 1. 部门表 sys_dept
-- ----------------------------
DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    dept_id     BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '部门ID',
    parent_id   BIGINT(20)   DEFAULT 0 COMMENT '父部门ID',
    dept_name   VARCHAR(30)  NOT NULL COMMENT '部门名称',
    sort        INT(4)       DEFAULT 0 COMMENT '显示顺序',
    status      TINYINT(1)   DEFAULT 0 COMMENT '状态（0正常 1停用）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (dept_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ----------------------------
-- 2. 用户表 sys_user
-- ----------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    user_id     BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(30)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname    VARCHAR(30)  NOT NULL COMMENT '昵称',
    email       VARCHAR(50)  DEFAULT '' COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT '' COMMENT '手机号',
    dept_id     BIGINT(20)   DEFAULT NULL COMMENT '部门ID',
    status      TINYINT(1)   DEFAULT 0 COMMENT '状态（0正常 1停用）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 3. 角色表 sys_role
-- ----------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    role_id     BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name   VARCHAR(30)  NOT NULL COMMENT '角色名称',
    role_key    VARCHAR(100) NOT NULL COMMENT '角色标识',
    status      TINYINT(1)   DEFAULT 0 COMMENT '状态（0正常 1停用）',
    remark      VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 4. 菜单表 sys_menu
-- ----------------------------
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    menu_id     BIGINT(20)   NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
    menu_name   VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    parent_id   BIGINT(20)   DEFAULT 0 COMMENT '父菜单ID',
    perms       VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    type        CHAR(1)      DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
    path        VARCHAR(200) DEFAULT '' COMMENT '路由路径',
    icon        VARCHAR(100) DEFAULT '' COMMENT '图标',
    sort        INT(4)       DEFAULT 0 COMMENT '显示顺序',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ----------------------------
-- 5. 用户-角色关联表 sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    user_id BIGINT(20) NOT NULL COMMENT '用户ID',
    role_id BIGINT(20) NOT NULL COMMENT '角色ID',
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-角色关联表';

-- ----------------------------
-- 6. 角色-菜单关联表 sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT(20) NOT NULL COMMENT '角色ID',
    menu_id BIGINT(20) NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-菜单关联表';

-- ======================== 初始化数据 ========================

-- 部门数据
INSERT INTO sys_dept(dept_id, parent_id, dept_name, sort, status) VALUES
(100, 0,   '若依科技',   0, 0),
(101, 100, '研发部',     1, 0),
(102, 100, '市场部',     2, 0),
(103, 100, '财务部',     3, 0);

-- 用户数据（admin / admin123，密码为 BCrypt 加密后的密文）
INSERT INTO sys_user(user_id, username, password, nickname, email, phone, dept_id, status) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '管理员', 'admin@sca.com', '15888888888', 103, 0),
(2, 'test',  '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '测试员', 'test@sca.com',  '15666666666', 102, 0);

-- 角色数据
INSERT INTO sys_role(role_id, role_name, role_key, status, remark) VALUES
(1, '超级管理员', 'admin', 0, '拥有所有权限'),
(2, '普通角色',   'common', 0, '普通用户角色');

-- 用户-角色关联
INSERT INTO sys_user_role(user_id, role_id) VALUES
(1, 1),
(2, 2);

-- 菜单数据
INSERT INTO sys_menu(menu_id, menu_name, parent_id, perms, type, path, icon, sort) VALUES
-- 一级目录
(1, '系统管理', 0, '', 'M', '/system',   'system',  1),
(2, '商品管理', 0, '', 'M', '/product',  'shopping', 2),
(3, '库存管理', 0, '', 'M', '/inventory', 'chart',   3),
-- 系统管理子菜单
(100, '用户管理', 1, 'system:user:list',  'C', '/system/user', 'user',   1),
(101, '角色管理', 1, 'system:role:list',  'C', '/system/role', 'peoples', 2),
(102, '菜单管理', 1, 'system:menu:list',  'C', '/system/menu', 'menu',   3),
(103, '部门管理', 1, 'system:dept:list',  'C', '/system/dept', 'tree',   4),
-- 用户管理按钮
(1001, '用户新增', 100, 'system:user:add',    'F', '', '', 1),
(1002, '用户修改', 100, 'system:user:edit',   'F', '', '', 2),
(1003, '用户删除', 100, 'system:user:remove', 'F', '', '', 3),
(1004, '用户重置密码', 100, 'system:user:resetPwd', 'F', '', '', 4),
-- 角色管理按钮
(1011, '角色新增', 101, 'system:role:add',    'F', '', '', 1),
(1012, '角色修改', 101, 'system:role:edit',   'F', '', '', 2),
(1013, '角色删除', 101, 'system:role:remove', 'F', '', '', 3),
-- 商品管理子菜单
(200, '商品列表', 2, 'product:list',          'C', '/product/index',    'list',    1),
(201, '分类管理', 2, 'product:category:list', 'C', '/product/category', 'tree',    2),
-- 商品按钮
(2001, '商品新增', 200, 'product:add',    'F', '', '', 1),
(2002, '商品修改', 200, 'product:edit',   'F', '', '', 2),
(2003, '商品删除', 200, 'product:remove', 'F', '', '', 3),
(2004, '商品上架', 200, 'product:onShelf',  'F', '', '', 4),
(2005, '商品下架', 200, 'product:offShelf', 'F', '', '', 5),
-- 库存管理子菜单
(300, '库存查询', 3, 'inventory:list', 'C', '/inventory/index', 'list', 1),
(301, '库存日志', 3, 'inventory:log',  'C', '/inventory/log',   'log',  2),
-- 库存按钮
(3001, '入库', 300, 'inventory:in',  'F', '', '', 1),
(3002, '出库', 300, 'inventory:out', 'F', '', '', 2);

-- 角色-菜单关联（admin 角色拥有所有菜单权限）
INSERT INTO sys_role_menu(role_id, menu_id)
SELECT 1, menu_id FROM sys_menu;
