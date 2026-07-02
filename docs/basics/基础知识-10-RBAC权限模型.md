# 基础知识-10-RBAC权限模型

> **学习目标**：理解RBAC权限控制原理，掌握用户权限校验拦截技能
> **适用人群**：零基础小白老爹，每行代码都有详细注解
> **学习时长**：建议1天（理解权限模型 + 掌握权限校验实现）
> **前置知识**：第4册MySQL数据库基础、第9册JWT认证安全

---

## 📖 本章导读

### 为什么学习RBAC权限模型？

**传统权限管理痛点**：
```
传统方案：直接给用户分配权限

痛点1：权限管理混乱
├── 用户张三：直接分配"商品查询"、"订单创建"、"用户删除"权限
├── 用户李四：直接分配"商品查询"、"订单创建"权限
├── 用户王五：直接分配"商品查询"、"订单删除"权限
└── 问题：每个用户单独分配权限，管理混乱（用户多了无法管理）

痛点2：权限变更困难
├── 新员工入职：需要逐个分配权限（耗时）
├── 员工离职：需要逐个回收权限（耗时）
├── 员工晋升：需要逐个修改权限（耗时）
└── 问题：权限变更频繁，维护成本高

痛点3：权限冗余重复
├── 普通员工1：分配"商品查询"、"订单创建"权限
├── 普通员工2：分配"商品查询"、"订单创建"权限
├── 普通员工100：分配"商品查询"、"订单创建"权限
└── 问题：每个普通员工分配相同权限，冗余重复（浪费存储）
```

**RBAC权限模型解决方案**：
```
RBAC方案：用户关联角色，角色关联权限

解决方案1：角色统一管理权限
├── 普通员工角色：统一分配"商品查询"、"订单创建"权限
├── 管理员角色：统一分配"商品查询"、"订单创建"、"用户删除"权限
└── 好处：角色统一管理权限，清晰有序（易于管理）

解决方案2：权限变更简单
├── 新员工入职：分配"普通员工"角色（一步完成）
├── 员工离职：回收"普通员工"角色（一步完成）
├── 员工晋升：修改为"管理员"角色（一步完成）
└── 好处：权限变更简单，维护成本低

解决方案3：权限避免冗余
├── 普通员工角色：分配"商品查询"、"订单创建"权限（角色存储权限）
├── 普通员工1：关联"普通员工"角色（用户关联角色）
├── 普通员工100：关联"普通员工"角色（用户关联角色）
└── 好处：用户关联角色，避免权限冗余（节省存储）

RBAC权限模型核心思想：
用户 ←→ 角色 ←→ 权限
├── 用户关联角色（用户张三关联"管理员"角色）
├── 角色关联权限（管理员角色关联"用户删除"权限）
└── 用户最终获得权限（张三获得"用户删除"权限）
```

---

## 第1章：RBAC权限模型基础概念

### 1.1 RBAC权限模型定义

#### RBAC权限模型定义

**RBAC（Role-Based Access Control）**：基于角色的访问控制，用户通过关联角色获得权限。

**小白类比**：**公司职位权限管理**
```
RBAC权限模型 ←→ 公司职位权限管理

├── 用户 ←→ 公司员工（张三、李四、王五）
├── 角色 ←→ 公司职位（普通员工、部门经理、总经理）
├── 权限 ←→ 工作权限（查看文档、审批请假、招聘员工）
└── 关系 ←→ 员工担任职位获得权限

类比对应关系：
├── 用户张三 ←→ 公司员工张三
├── 角色"管理员" ←→ 职位"部门经理"
├── 权限"用户删除" ←→ 工作权限"审批请假"
├── 用户关联角色 ←→ 员工担任职位（张三担任部门经理）
├── 角色关联权限 ←→ 职位拥有权限（部门经理拥有审批请假权限）
└── 用户获得权限 ←→ 员工获得工作权限（张三获得审批请假权限）

RBAC权限模型核心关系：
┌─────────────────────────────────────┐
│   用户（张三）                        │
└─────────────────┬───────────────────┘
                  │ 用户关联角色（张三担任部门经理）
┌─────────────────▼───────────────────┐
│   角色（部门经理）                    │
└─────────────────┬───────────────────┘
                  │ 角色关联权限（部门经理拥有审批请假权限）
┌─────────────────▼───────────────────┐
│   权限（审批请假）                    │
└─────────────────────────────────────┘

用户最终获得权限：
张三担任部门经理 → 部门经理拥有审批请假权限 → 张三获得审批请假权限
```

#### RBAC权限模型核心要素

**RBAC核心要素详解**：
```
要素1：用户（User）
├── 定义：系统操作人员（登录系统的用户）
├── 属性：用户ID、用户名、密码、邮箱、状态
├── 示例：张三（userId=1001, username="张三"）
└── 作用：关联角色获得权限

要素2：角色（Role）
├── 定义：职位或岗位标识（权限集合）
├── 属性：角色ID、角色名、角色描述、状态
├── 示例：管理员（roleId=1, roleName="管理员"）
└── 作用：关联权限统一管理

要素3：权限（Permission）
├── 定义：系统操作许可（菜单、按钮、接口权限）
├── 属性：权限ID、权限名、权限标识、权限类型
├── 示例：用户删除（permissionId=1, permissionName="用户删除", permissionKey="user:delete"）
└── 作用：控制用户操作许可

要素4：用户-角色关联（User-Role）
├── 定义：用户与角色关联关系（用户担任职位）
├── 属性：用户ID、角色ID
├── 示例：张三关联管理员（userId=1001, roleId=1）
└── 作用：用户获得角色权限

要素5：角色-权限关联（Role-Permission）
├── 定义：角色与权限关联关系（职位拥有权限）
├── 属性：角色ID、权限ID
├── 示例：管理员关联用户删除权限（roleId=1, permissionId=1）
└── 作用：角色统一管理权限
```

---

### 1.2 RBAC权限模型优势

#### RBAC权限模型优势详解

**优势1：权限管理清晰有序**
```
传统方案：直接给用户分配权限
├── 用户张三：分配"商品查询"、"订单创建"、"用户删除"权限
├── 用户李四：分配"商品查询"、"订单创建"权限
├── 用户王五：分配"商品查询"、"订单删除"权限
└── 问题：每个用户单独分配权限，权限管理混乱

RBAC方案：角色统一管理权限
├── 普通员工角色：统一管理"商品查询"、"订单创建"权限
├── 管理员角色：统一管理"商品查询"、"订单创建"、"用户删除"权限
├── 用户张三：关联管理员角色（获得管理员所有权限）
├── 用户李四：关联普通员工角色（获得普通员工所有权限）
└── 好处：角色统一管理权限，权限管理清晰有序
```

**优势2：权限变更简单高效**
```
传统方案：用户权限变更需要逐个修改
├── 新员工入职：需要逐个分配"商品查询"、"订单创建"权限（耗时10分钟）
├── 员工离职：需要逐个回收"商品查询"、"订单创建"权限（耗时10分钟）
├── 员工晋升：需要逐个修改权限（添加"用户删除"权限，耗时5分钟）
└── 问题：权限变更频繁，维护成本高

RBAC方案：用户权限变更只需修改角色关联
├── 新员工入职：分配"普通员工"角色（一步完成，耗时1分钟）
├── 员工离职：回收"普通员工"角色（一步完成，耗时1分钟）
├── 员工晋升：修改为"管理员"角色（一步完成，耗时1分钟）
└── 好处：权限变更简单高效，维护成本低
```

**优势3：权限避免冗余重复**
```
传统方案：每个用户单独存储权限
├── 普通员工1：存储"商品查询"、"订单创建"权限（占用存储空间）
├── 普通员工2：存储"商品查询"、"订单创建"权限（冗余重复）
├── 普通员工100：存储"商品查询"、"订单创建"权限（冗余重复）
└── 问题：每个用户存储相同权限，冗余重复浪费存储

RBAC方案：角色存储权限，用户关联角色
├── 普通员工角色：存储"商品查询"、"订单创建"权限（角色存储权限）
├── 普通员工1：关联"普通员工"角色（用户只存储角色关联关系）
├── 普通员工100：关联"普通员工"角色（用户只存储角色关联关系）
└── 好处：用户关联角色，避免权限冗余（节省存储空间）
```

**优势4：权限分层管理**
```
RBAC方案：角色分层管理权限
├── 系统管理员角色：拥有所有权限（最高级别）
├── 部门管理员角色：拥有部门权限（中级级别）
├── 普通员工角色：拥有基础权限（低级级别）
└── 好处：权限分层管理，职责分明（符合组织架构）

权限分层示例：
┌─────────────────────────────────────┐
│   系统管理员角色（最高级别）           │
│   ├── 所有权限                        │
│   ├── 用户管理、角色管理、权限管理     │
│   └── 商品管理、订单管理               │
└─────────────────┬───────────────────┘
                  │ 继承关系（部门管理员继承系统管理员部分权限）
┌─────────────────▼───────────────────┐
│   部门管理员角色（中级级别）           │
│   ├── 部门权限                        │
│   ├── 用户管理、角色管理               │
│   └── 商品管理、订单管理               │
└─────────────────┬───────────────────┘
                  │ 继承关系（普通员工继承部门管理员部分权限）
┌─────────────────▼───────────────────┐
│   普通员工角色（低级级别）             │
│   ├── 基础权限                        │
│   ├── 商品查询、订单创建               │
│   └── 无管理权限                       │
└─────────────────────────────────────┘
```

---

### 1.3 RBAC权限模型应用场景

#### RBAC权限模型典型应用场景

**场景1：企业内部管理系统**
```
企业内部管理系统权限设计：

角色设计：
├── 系统管理员角色：拥有所有权限（最高级别）
│   ├── 用户管理权限（用户查询、用户添加、用户修改、用户删除）
│   ├── 角色管理权限（角色查询、角色添加、角色修改、角色删除）
│   ├── 权限管理权限（权限查询、权限添加、权限修改、权限删除）
│   └── 商品管理权限、订单管理权限、数据统计权限
├── 部门管理员角色：拥有部门权限（中级级别）
│   ├── 用户管理权限（用户查询、用户添加）
│   ├── 商品管理权限（商品查询、商品添加、商品修改）
│   └── 订单管理权限（订单查询、订单修改）
└── 普通员工角色：拥有基础权限（低级级别）
    ├── 商品查询权限（商品查询）
    └── 订单创建权限（订单创建）

用户角色分配：
├── 用户张三（IT部门经理）：分配"系统管理员"角色（最高权限）
├── 用户李四（销售部门经理）：分配"部门管理员"角色（部门权限）
└── 用户王五（销售员工）：分配"普通员工"角色（基础权限）

权限校验：
├── 张三登录：查询所有用户、添加用户、删除用户（系统管理员权限）
├── 李四登录：查询部门用户、添加用户、查询商品、修改商品（部门管理员权限）
└── 王五登录：查询商品、创建订单（普通员工权限）
```

**场景2：商城后台管理系统**
```
商城后台管理系统权限设计：

角色设计：
├── 超级管理员角色：拥有所有权限（最高级别）
│   ├── 用户管理权限、角色管理权限、权限管理权限
│   ├── 商品管理权限（商品上架、商品下架、商品删除）
│   ├── 订单管理权限（订单发货、订单取消、订单删除）
│   └── 数据统计权限、系统配置权限
├── 商品管理员角色：拥有商品管理权限（中级级别）
│   ├── 商品查询权限、商品添加权限、商品修改权限、商品上架权限
│   └── 商品分类管理权限、商品品牌管理权限
├── 订单管理员角色：拥有订单管理权限（中级级别）
│   ├── 订单查询权限、订单发货权限、订单取消权限
│   └── 退款管理权限、售后管理权限
└── 客服角色：拥有客服权限（低级级别）
    ├── 商品查询权限（查询商品信息）
    ├── 订单查询权限（查询订单信息）
    └── 用户查询权限（查询用户信息）

用户角色分配：
├── 用户张三（商城运营总监）：分配"超级管理员"角色（最高权限）
├── 用户李四（商品运营专员）：分配"商品管理员"角色（商品权限）
├── 用户王五（订单处理专员）：分配"订单管理员"角色（订单权限）
└── 用户赵六（客服专员）：分配"客服"角色（客服权限）
```

---

## 第2章：RBAC权限表结构设计

### 2.1 RBAC权限表结构总览

#### RBAC权限表结构总览

**RBAC权限表结构总览图**：
```
RBAC权限表结构（5张核心表）：

┌─────────────────────────────────────┐
│   sys_user（用户表）                  │
│   ├── user_id（用户ID，主键）         │
│   ├── username（用户名）              │
│   ├── password（密码）                │
│   ├── email（邮箱）                   │
│   └── status（状态）                  │
└─────────────────┬───────────────────┘
                  │ 用户关联角色（多对多关系）
┌─────────────────▼───────────────────┐
│   sys_user_role（用户角色关联表）      │
│   ├── user_id（用户ID，外键）         │
│   └── role_id（角色ID，外键）         │
└─────────────────┬───────────────────┘
                  │ 角色关联权限（多对多关系）
┌─────────────────▼───────────────────┐
│   sys_role（角色表）                  │
│   ├── role_id（角色ID，主键）         │
│   ├── role_name（角色名）             │
│   ├── role_key（角色标识）            │
│   └── status（状态）                  │
└─────────────────┬───────────────────┘
                  │ 角色关联权限（多对多关系）
┌─────────────────▼───────────────────┐
│   sys_role_permission（角色权限关联表） │
│   ├── role_id（角色ID，外键）         │
│   └── permission_id（权限ID，外键）   │
└─────────────────┬───────────────────┘
                  │ 权限表
┌─────────────────▼───────────────────┐
│   sys_permission（权限表）            │
│   ├── permission_id（权限ID，主键）   │
│   ├── permission_name（权限名）       │
│   ├── permission_key（权限标识）      │
│   ├── permission_type（权限类型）     │
│   └── parent_id（父权限ID）           │
└─────────────────────────────────────┘

表关系说明：
├── sys_user ←→ sys_user_role ←→ sys_role：用户关联角色（多对多）
├── sys_role ←→ sys_role_permission ←→ sys_permission：角色关联权限（多对多）
└── sys_permission：权限表（菜单权限、按钮权限、接口权限）
```

---

### 2.2 用户表sys_user设计

#### sys_user用户表SQL设计

**sys_user用户表SQL创建语句**：
```sql
-- 文件位置：sca-sale-demo/sql/sys_user.sql

-- 创建用户表（sys_user）
CREATE TABLE sys_user (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID（主键，自增）',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（唯一，不能重复）',
    password VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密存储）',
    email VARCHAR(100) COMMENT '邮箱（可选）',
    phone VARCHAR(20) COMMENT '手机号（可选）',
    status TINYINT DEFAULT 1 COMMENT '状态（1正常，2禁用）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（默认当前时间）',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动更新）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 解释：
CREATE TABLE sys_user：
├── CREATE TABLE：创建表语句
├── sys_user：表名（sys_前缀表示系统表）
├── ENGINE=InnoDB：存储引擎（InnoDB支持事务）
├── DEFAULT CHARSET=utf8mb4：字符集（utf8mb4支持中文）
└── COMMENT='用户表'：表注释

字段设计：
├── user_id BIGINT AUTO_INCREMENT PRIMARY KEY：
│   ├── BIGINT：大整数类型（支持亿级用户ID）
│   ├── AUTO_INCREMENT：自增（用户ID自动递增）
│   ├── PRIMARY KEY：主键（唯一标识用户）
│   └── COMMENT '用户ID'：字段注释
├── username VARCHAR(50) NOT NULL UNIQUE：
│   ├── VARCHAR(50)：可变长度字符串（最多50字符）
│   ├── NOT NULL：不能为空（用户名必填）
│   ├── UNIQUE：唯一约束（用户名不能重复）
│   └── COMMENT '用户名'：字段注释
├── password VARCHAR(100) NOT NULL：
│   ├── VARCHAR(100)：可变长度字符串（最多100字符）
│   ├── NOT NULL：不能为空（密码必填）
│   ├── BCrypt加密：密码存储BCrypt加密字符串
│   └── COMMENT '密码'：字段注释
├── status TINYINT DEFAULT 1：
│   ├── TINYINT：小整数类型（占用1字节）
│   ├── DEFAULT 1：默认值1（用户正常状态）
│   ├── 1=正常，2=禁用：状态枚举值
│   └── COMMENT '状态'：字段注释
└── create_time DATETIME DEFAULT CURRENT_TIMESTAMP：
    ├── DATETIME：日期时间类型
    ├── DEFAULT CURRENT_TIMESTAMP：默认当前时间（插入时自动填充）
    └── COMMENT '创建时间'：字段注释
```

**sys_user用户表插入测试数据**：
```sql
-- 插入用户测试数据
INSERT INTO sys_user(username, password, email, phone, status) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU.qQbfJ/0', 'admin@qq.com', '13800138000', 1),
('zhangsan', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU.qQbfJ/0', 'zhangsan@qq.com', '13800138001', 1),
('lisi', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU.qQbfJ/0', 'lisi@qq.com', '13800138002', 1),
('wangwu', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU.qQbfJ/0', 'wangwu@qq.com', '13800138003', 1);

-- 解释：
INSERT INTO sys_user：
├── INSERT INTO：插入数据语句
├── sys_user：表名
├── username, password, email, phone, status：插入字段列表
└── VALUES：插入值列表

测试用户数据：
├── admin：超级管理员用户（拥有所有权限）
├── zhangsan：管理员用户（拥有管理员权限）
├── lisi：普通员工用户（拥有普通员工权限）
└── wangwu：普通员工用户（拥有普通员工权限）

密码加密：
├── BCrypt加密：$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU.qQbfJ/0
├── 原始密码：123456（BCrypt加密后的字符串）
└── BCrypt加密详解：第9册JWT认证安全已详细讲解
```

---

### 2.3 角色表sys_role设计

#### sys_role角色表SQL设计

**sys_role角色表SQL创建语句**：
```sql
-- 文件位置：sca-sale-demo/sql/sys_role.sql

-- 创建角色表（sys_role）
CREATE TABLE sys_role (
    role_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID（主键，自增）',
    role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名（唯一，不能重复）',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识（唯一，用于权限校验）',
    role_desc VARCHAR(200) COMMENT '角色描述（可选）',
    status TINYINT DEFAULT 1 COMMENT '状态（1正常，2禁用）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（默认当前时间）',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动更新）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 解释：
CREATE TABLE sys_role：
├── sys_role：表名（sys_前缀表示系统表）
├── ENGINE=InnoDB：存储引擎（InnoDB支持事务）
├── DEFAULT CHARSET=utf8mb4：字符集（utf8mb4支持中文）
└── COMMENT='角色表'：表注释

字段设计：
├── role_id BIGINT AUTO_INCREMENT PRIMARY KEY：
│   ├── BIGINT：大整数类型（支持亿级角色ID）
│   ├── AUTO_INCREMENT：自增（角色ID自动递增）
│   ├── PRIMARY KEY：主键（唯一标识角色）
│   └── COMMENT '角色ID'：字段注释
├── role_name VARCHAR(50) NOT NULL UNIQUE：
│   ├── VARCHAR(50)：可变长度字符串（最多50字符）
│   ├── NOT NULL：不能为空（角色名必填）
│   ├── UNIQUE：唯一约束（角色名不能重复）
│   └── 示例：超级管理员、普通员工
│   └── COMMENT '角色名'：字段注释
├── role_key VARCHAR(50) NOT NULL UNIQUE：
│   ├── VARCHAR(50)：可变长度字符串（最多50字符）
│   ├── NOT NULL：不能为空（角色标识必填）
│   ├── UNIQUE：唯一约束（角色标识不能重复）
│   ├── 示例：admin、employee
│   ├── 作用：权限校验时使用role_key判断用户角色
│   └── COMMENT '角色标识'：字段注释
└── status TINYINT DEFAULT 1：
    ├── TINYINT：小整数类型（占用1字节）
    ├── DEFAULT 1：默认值1（角色正常状态）
    ├── 1=正常，2=禁用：状态枚举值
    └── COMMENT '状态'：字段注释
```

**sys_role角色表插入测试数据**：
```sql
-- 插入角色测试数据
INSERT INTO sys_role(role_name, role_key, role_desc, status) VALUES
('超级管理员', 'admin', '拥有所有权限的系统管理员', 1),
('商品管理员', 'product_manager', '拥有商品管理权限的管理员', 1),
('订单管理员', 'order_manager', '拥有订单管理权限的管理员', 1),
('普通员工', 'employee', '拥有基础查询和创建权限的员工', 1);

-- 解释：
INSERT INTO sys_role：
├── INSERT INTO：插入数据语句
├── sys_role：表名
├── role_name, role_key, role_desc, status：插入字段列表
└── VALUES：插入值列表

测试角色数据：
├── 超级管理员（role_key=admin）：拥有所有权限
├── 商品管理员（role_key=product_manager）：拥有商品管理权限
├── 订单管理员（role_key=order_manager）：拥有订单管理权限
└── 普通员工（role_key=employee）：拥有基础查询和创建权限

角色标识role_key作用：
├── 权限校验时使用：判断用户是否拥有某个角色
├── 示例：判断用户是否是管理员（role_key=admin）
└── 代码示例：if (user.getRoleKey().equals("admin")) { ... }
```

---

### 2.4 权限表sys_permission设计

#### sys_permission权限表SQL设计

**sys_permission权限表SQL创建语句**：
```sql
-- 文件位置：sca-sale-demo/sql/sys_permission.sql

-- 创建权限表（sys_permission）
CREATE TABLE sys_permission (
    permission_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '权限ID（主键，自增）',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名（菜单名、按钮名、接口名）',
    permission_key VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识（唯一，用于权限校验）',
    permission_type TINYINT NOT NULL COMMENT '权限类型（1菜单权限，2按钮权限，3接口权限）',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID（0表示顶级权限，菜单树形结构）',
    menu_url VARCHAR(200) COMMENT '菜单路径（菜单权限的跳转路径）',
    api_url VARCHAR(200) COMMENT '接口路径（接口权限的API路径）',
    sort_order INT DEFAULT 0 COMMENT '排序号（菜单显示顺序）',
    status TINYINT DEFAULT 1 COMMENT '状态（1正常，2禁用）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（默认当前时间）',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间（自动更新）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 解释：
CREATE TABLE sys_permission：
├── sys_permission：表名（sys_前缀表示系统表）
├── ENGINE=InnoDB：存储引擎（InnoDB支持事务）
├── DEFAULT CHARSET=utf8mb4：字符集（utf8mb4支持中文）
└── COMMENT='权限表'：表注释

字段设计：
├── permission_id BIGINT AUTO_INCREMENT PRIMARY KEY：
│   ├── BIGINT：大整数类型（支持亿级权限ID）
│   ├── AUTO_INCREMENT：自增（权限ID自动递增）
│   ├── PRIMARY KEY：主键（唯一标识权限）
│   └── COMMENT '权限ID'：字段注释
├── permission_name VARCHAR(50) NOT NULL：
│   ├── VARCHAR(50)：可变长度字符串（最多50字符）
│   ├── NOT NULL：不能为空（权限名必填）
│   ├── 示例：用户管理、用户查询、用户删除
│   └── COMMENT '权限名'：字段注释
├── permission_key VARCHAR(100) NOT NULL UNIQUE：
│   ├── VARCHAR(100)：可变长度字符串（最多100字符）
│   ├── NOT NULL：不能为空（权限标识必填）
│   ├── UNIQUE：唯一约束（权限标识不能重复）
│   ├── 示例：user:manage、user:query、user:delete
│   ├── 作用：权限校验时使用permission_key判断用户权限
│   └── COMMENT '权限标识'：字段注释
├── permission_type TINYINT NOT NULL：
│   ├── TINYINT：小整数类型（占用1字节）
│   ├── NOT NULL：不能为空（权限类型必填）
│   ├── 1=菜单权限，2=按钮权限，3=接口权限：权限类型枚举
│   ├── 菜单权限：控制菜单显示隐藏（用户管理菜单）
│   ├── 按钮权限：控制按钮显示隐藏（用户查询按钮）
│   ├── 接口权限：控制接口访问许可（GET /api/user）
│   └── COMMENT '权限类型'：字段注释
├── parent_id BIGINT DEFAULT 0：
│   ├── BIGINT：大整数类型
│   ├── DEFAULT 0：默认值0（顶级权限）
│   ├── 作用：菜单树形结构（父菜单-子菜单）
│   ├── 示例：用户管理菜单（parent_id=0）→ 用户查询按钮（parent_id=1）
│   └── COMMENT '父权限ID'：字段注释
├── menu_url VARCHAR(200)：
│   ├── VARCHAR(200)：可变长度字符串（最多200字符）
│   ├── 示例：/system/user（用户管理菜单跳转路径）
│   ├── 作用：菜单权限的跳转路径（点击菜单跳转页面）
│   └── COMMENT '菜单路径'：字段注释
└── api_url VARCHAR(200)：
    ├── VARCHAR(200)：可变长度字符串（最多200字符）
    ├── 示例：GET /api/user/{userId}（用户查询接口路径）
    ├── 作用：接口权限的API路径（权限校验接口路径）
    └── COMMENT '接口路径'：字段注释
```

**sys_permission权限表插入测试数据**：
```sql
-- 插入菜单权限测试数据（一级菜单）
INSERT INTO sys_permission(permission_name, permission_key, permission_type, parent_id, menu_url, sort_order, status) VALUES
('系统管理', 'system:manage', 1, 0, '/system', 1, 1),
('商品管理', 'product:manage', 1, 0, '/product', 2, 1),
('订单管理', 'order:manage', 1, 0, '/order', 3, 1);

-- 插入菜单权限测试数据（二级菜单，parent_id指向一级菜单）
INSERT INTO sys_permission(permission_name, permission_key, permission_type, parent_id, menu_url, sort_order, status) VALUES
('用户管理', 'user:manage', 1, 1, '/system/user', 1, 1),
('角色管理', 'role:manage', 1, 1, '/system/role', 2, 1),
('权限管理', 'permission:manage', 1, 1, '/system/permission', 3, 1),
('商品列表', 'product:list', 1, 2, '/product/list', 1, 1),
('订单列表', 'order:list', 1, 3, '/order/list', 1, 1);

-- 插入按钮权限测试数据（按钮权限，permission_type=2）
INSERT INTO sys_permission(permission_name, permission_key, permission_type, parent_id, sort_order, status) VALUES
('用户查询', 'user:query', 2, 4, 1, 1),
('用户添加', 'user:add', 2, 4, 2, 1),
('用户修改', 'user:update', 2, 4, 3, 1),
('用户删除', 'user:delete', 2, 4, 4, 1),
('商品查询', 'product:query', 2, 7, 1, 1),
('商品添加', 'product:add', 2, 7, 2, 1),
('订单查询', 'order:query', 2, 8, 1, 1),
('订单创建', 'order:create', 2, 8, 2, 1);

-- 插入接口权限测试数据（接口权限，permission_type=3）
INSERT INTO sys_permission(permission_name, permission_key, permission_type, parent_id, api_url, status) VALUES
('用户查询接口', 'api:user:query', 3, 9, 'GET /api/user/{userId}', 1),
('用户添加接口', 'api:user:add', 3, 10, 'POST /api/user', 1),
('用户修改接口', 'api:user:update', 3, 11, 'PUT /api/user', 1),
('用户删除接口', 'api:user:delete', 3, 12, 'DELETE /api/user/{userId}', 1),
('商品查询接口', 'api:product:query', 3, 13, 'GET /api/product/{productId}', 1),
('商品添加接口', 'api:product:add', 3, 14, 'POST /api/product', 1),
('订单查询接口', 'api:order:query', 3, 15, 'GET /api/order/{orderId}', 1),
('订单创建接口', 'api:order:create', 3, 16, 'POST /api/order', 1);

-- 解释：
菜单权限设计：
├── 一级菜单：系统管理、商品管理、订单管理（parent_id=0）
├── 二级菜单：用户管理、角色管理、商品列表、订单列表（parent_id指向一级菜单）
├── permission_type=1：菜单权限类型
└── menu_url：菜单跳转路径

按钮权限设计：
├── 用户查询、用户添加、用户修改、用户删除按钮权限
├── 商品查询、商品添加按钮权限
├── 订单查询、订单创建按钮权限
├── permission_type=2：按钮权限类型
└── parent_id：指向所属菜单权限

接口权限设计：
├── 用户查询接口、用户添加接口、用户修改接口、用户删除接口
├── 商品查询接口、商品添加接口
├── 订单查询接口、订单创建接口
├── permission_type=3：接口权限类型
├── api_url：接口路径（GET /api/user/{userId}）
└── parent_id：指向所属按钮权限

权限标识permission_key作用：
├── 权限校验时使用：判断用户是否拥有某个权限
├── 示例：判断用户是否拥有"用户删除"权限（permission_key=user:delete）
└── 代码示例：if (user.getPermissionKeys().contains("user:delete")) { ... }
```

---

### 2.5 用户角色关联表sys_user_role设计

#### sys_user_role用户角色关联表SQL设计

**sys_user_role用户角色关联表SQL创建语句**：
```sql
-- 文件位置：sca-sale-demo/sql/sys_user_role.sql

-- 创建用户角色关联表（sys_user_role）
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID（外键，关联sys_user表）',
    role_id BIGINT NOT NULL COMMENT '角色ID（外键，关联sys_role表）',
    PRIMARY KEY (user_id, role_id) COMMENT '联合主键（用户ID+角色ID唯一）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 解释：
CREATE TABLE sys_user_role：
├── sys_user_role：表名（sys_前缀表示系统表）
├── ENGINE=InnoDB：存储引擎（InnoDB支持事务）
├── DEFAULT CHARSET=utf8mb4：字符集（utf8mb4支持中文）
└── COMMENT='用户角色关联表'：表注释

字段设计：
├── user_id BIGINT NOT NULL：
│   ├── BIGINT：大整数类型
│   ├── NOT NULL：不能为空（用户ID必填）
│   ├── 外键：关联sys_user表的user_id字段
│   └── COMMENT '用户ID'：字段注释
├── role_id BIGINT NOT NULL：
│   ├── BIGINT：大整数类型
│   ├── NOT NULL：不能为空（角色ID必填）
│   ├── 外键：关联sys_role表的role_id字段
│   └── COMMENT '角色ID'：字段注释
└── PRIMARY KEY (user_id, role_id)：
    ├── 联合主键：user_id + role_id组合唯一（一个用户只能关联一个角色一次）
    ├── 示例：(user_id=1, role_id=1)唯一（张三关联超级管理员）
    ├── 示例：(user_id=1, role_id=2)唯一（张三关联商品管理员）
    └── COMMENT '联合主键'：字段注释

用户角色关联表作用：
├── 用户关联角色：记录用户与角色关联关系
├── 多对多关系：一个用户可以关联多个角色，一个角色可以关联多个用户
├── 示例：张三关联超级管理员、张三关联商品管理员（张三拥有多个角色）
└── 示例：超级管理员关联张三、超级管理员关联李四（多个用户拥有超级管理员角色）
```

**sys_user_role用户角色关联表插入测试数据**：
```sql
-- 插入用户角色关联测试数据
INSERT INTO sys_user_role(user_id, role_id) VALUES
(1, 1),  ← admin用户关联超级管理员角色
(2, 1),  ← zhangsan用户关联超级管理员角色
(3, 2),  ← lisi用户关联商品管理员角色
(4, 4);  ← wangwu用户关联普通员工角色

-- 解释：
INSERT INTO sys_user_role：
├── INSERT INTO：插入数据语句
├── sys_user_role：表名
├── user_id, role_id：插入字段列表
└── VALUES：插入值列表

测试用户角色关联数据：
├── admin用户（user_id=1）关联超级管理员角色（role_id=1）
├── zhangsan用户（user_id=2）关联超级管理员角色（role_id=1）
├── lisi用户（user_id=3）关联商品管理员角色（role_id=2）
└── wangwu用户（user_id=4）关联普通员工角色（role_id=4）

用户角色关联关系：
├── admin用户：超级管理员角色（拥有所有权限）
├── zhangsan用户：超级管理员角色（拥有所有权限）
├── lisi用户：商品管理员角色（拥有商品管理权限）
└── wangwu用户：普通员工角色（拥有基础查询和创建权限）
```

---

### 2.6 角色权限关联表sys_role_permission设计

#### sys_role_permission角色权限关联表SQL设计

**sys_role_permission角色权限关联表SQL创建语句**：
```sql
-- 文件位置：sca-sale-demo/sql/sys_role_permission.sql

-- 创建角色权限关联表（sys_role_permission）
CREATE TABLE sys_role_permission (
    role_id BIGINT NOT NULL COMMENT '角色ID（外键，关联sys_role表）',
    permission_id BIGINT NOT NULL COMMENT '权限ID（外键，关联sys_permission表）',
    PRIMARY KEY (role_id, permission_id) COMMENT '联合主键（角色ID+权限ID唯一）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 解释：
CREATE TABLE sys_role_permission：
├── sys_role_permission：表名（sys_前缀表示系统表）
├── ENGINE=InnoDB：存储引擎（InnoDB支持事务）
├── DEFAULT CHARSET=utf8mb4：字符集（utf8mb4支持中文）
└── COMMENT='角色权限关联表'：表注释

字段设计：
├── role_id BIGINT NOT NULL：
│   ├── BIGINT：大整数类型
│   ├── NOT NULL：不能为空（角色ID必填）
│   ├── 外键：关联sys_role表的role_id字段
│   └── COMMENT '角色ID'：字段注释
├── permission_id BIGINT NOT NULL：
│   ├── BIGINT：大整数类型
│   ├── NOT NULL：不能为空（权限ID必填）
│   ├── 外键：关联sys_permission表的permission_id字段
│   └── COMMENT '权限ID'：字段注释
└── PRIMARY KEY (role_id, permission_id)：
    ├── 联合主键：role_id + permission_id组合唯一（一个角色只能关联一个权限一次）
    ├── 示例：(role_id=1, permission_id=1)唯一（超级管理员关联系统管理权限）
    ├── 示例：(role_id=1, permission_id=2)唯一（超级管理员关联商品管理权限）
    └── COMMENT '联合主键'：字段注释

角色权限关联表作用：
├── 角色关联权限：记录角色与权限关联关系
├── 多对多关系：一个角色可以关联多个权限，一个权限可以关联多个角色
├── 示例：超级管理员关联所有权限（超级管理员拥有所有权限）
└── 示例：普通员工关联商品查询、订单创建权限（普通员工拥有基础权限）
```

**sys_role_permission角色权限关联表插入测试数据**：
```sql
-- 插入角色权限关联测试数据（超级管理员角色关联所有权限）
INSERT INTO sys_role_permission(role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8),  ← 超级管理员关联菜单权限
(1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16),  ← 超级管理员关联按钮权限
(1, 17), (1, 18), (1, 19), (1, 20), (1, 21), (1, 22), (1, 23), (1, 24);  ← 超级管理员关联接口权限

-- 插入角色权限关联测试数据（商品管理员角色关联商品相关权限）
INSERT INTO sys_role_permission(role_id, permission_id) VALUES
(2, 2), (2, 7),  ← 商品管理员关联商品管理菜单权限
(2, 13), (2, 14),  ← 商品管理员关联商品查询、商品添加按钮权限
(2, 21), (2, 22);  ← 商品管理员关联商品查询接口、商品添加接口权限

-- 插入角色权限关联测试数据（普通员工角色关联基础权限）
INSERT INTO sys_role_permission(role_id, permission_id) VALUES
(4, 7), (4, 8),  ← 普通员工关联商品列表、订单列表菜单权限
(4, 13), (4, 16),  ← 普通员工关联商品查询、订单创建按钮权限
(4, 21), (4, 24);  ← 普通员工关联商品查询接口、订单创建接口权限

-- 解释：
INSERT INTO sys_role_permission：
├── INSERT INTO：插入数据语句
├── sys_role_permission：表名
├── role_id, permission_id：插入字段列表
└── VALUES：插入值列表

测试角色权限关联数据：
├── 超级管理员角色（role_id=1）：关联所有权限（菜单权限+按钮权限+接口权限）
├── 商品管理员角色（role_id=2）：关联商品相关权限（商品管理权限）
└── 普通员工角色（role_id=4）：关联基础权限（商品查询、订单创建权限）

角色权限关联关系：
├── 超级管理员角色：所有权限（系统管理、商品管理、订单管理+所有按钮权限+所有接口权限）
├── 商品管理员角色：商品管理权限（商品列表、商品查询、商品添加+商品接口权限）
└── 普通员工角色：基础权限（商品查询、订单创建+商品查询接口、订单创建接口）
```

---

## 第3章：RBAC权限查询实现

### 3.1 用户角色查询实现

#### 用户角色查询SQL语句

**用户角色查询SQL语句详解**：
```sql
-- 文件位置：sca-sale-demo/sql/query_user_role.sql

-- 查询用户关联的角色信息（三表内连接查询）
SELECT 
    u.user_id,  ← 用户ID（sys_user表）
    u.username,  ← 用户名（sys_user表）
    r.role_id,  ← 角色ID（sys_role表）
    r.role_name,  ← 角色名（sys_role表）
    r.role_key  ← 角色标识（sys_role表）
FROM sys_user u  ← 用户表（主表）
INNER JOIN sys_user_role ur ON u.user_id = ur.user_id  ← 用户角色关联表（内连接）
INNER JOIN sys_role r ON ur.role_id = r.role_id  ← 角色表（内连接）
WHERE u.user_id = 1;  ← 查询条件（查询user_id=1的用户角色）

-- 解释：
SELECT ... FROM ... INNER JOIN ... WHERE：
├── SELECT：查询字段列表
├── FROM sys_user u：主表用户表（别名u）
├── INNER JOIN sys_user_role ur：内连接用户角色关联表（别名ur）
├── ON u.user_id = ur.user_id：连接条件（用户ID相等）
├── INNER JOIN sys_role r：内连接角色表（别名r）
├── ON ur.role_id = r.role_id：连接条件（角色ID相等）
└── WHERE u.user_id = 1：查询条件（查询用户ID=1的用户）

查询结果示例：
┌──────────┬──────────┬──────────┬──────────────┬──────────┐
│ user_id  │ username │ role_id  │ role_name    │ role_key │
├──────────┼──────────┼──────────┼──────────────┼──────────┤
│ 1        │ admin    │ 1        │ 超级管理员    │ admin    │
└──────────┴──────────┴──────────┴──────────────┴──────────┘

解释：
├── admin用户（user_id=1）关联超级管理员角色（role_id=1）
├── 角色名：超级管理员
└── 角色标识：admin（权限校验时使用role_key判断用户角色）
```

#### 用户角色查询代码实现

**UserRoleMapper用户角色查询代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/mapper/UserRoleMapper.java

package com.zhangsan.sca.mapper;  ← 包名（Mapper接口包）

import com.zhangsan.sca.entity.SysRole;  ← 角色实体类
import org.apache.ibatis.annotations.Param;  ← Param注解（参数绑定）
import java.util.List;  ← List集合类

/**
 * 用户角色Mapper接口
 * 作用：用户角色关联查询（用户关联的角色）
 */
public interface UserRoleMapper {

    /**
     * 根据用户ID查询用户关联的角色列表
     * @param userId 用户ID
     * @return 角色列表（一个用户可能关联多个角色）
     */
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);
    
    // 解释：
    // selectRolesByUserId：根据用户ID查询用户关联的角色列表
    // @Param("userId")：参数绑定（SQL语句中使用#{userId}获取参数）
    // List<SysRole>：返回角色列表（一个用户可能关联多个角色）
    // 例如：张三关联超级管理员、商品管理员角色（返回2个角色）
}
```

**UserRoleMapper.xml用户角色查询SQL映射**：
```xml
<!-- 文件位置：sca-sale-demo/src/main/resources/mapper/UserRoleMapper.xml -->

<?xml version="1.0" encoding="UTF-8" ?>  ← XML文件头（版本+编码）
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">  ← MyBatis Mapper DTD约束
<mapper namespace="com.zhangsan.sca.mapper.UserRoleMapper">  ← Mapper接口全类名（命名空间）

    <!-- 根据用户ID查询用户关联的角色列表 -->
    <select id="selectRolesByUserId" resultType="com.zhangsan.sca.entity.SysRole">  ← SQL查询语句
        SELECT 
            r.role_id,  ← 角色ID（sys_role表）
            r.role_name,  ← 角色名（sys_role表）
            r.role_key,  ← 角色标识（sys_role表）
            r.role_desc,  ← 角色描述（sys_role表）
            r.status  ← 状态（sys_role表）
        FROM sys_user u  ← 用户表（主表）
        INNER JOIN sys_user_role ur ON u.user_id = ur.user_id  ← 用户角色关联表（内连接）
        INNER JOIN sys_role r ON ur.role_id = r.role_id  ← 角色表（内连接）
        WHERE u.user_id = #{userId}  ← 查询条件（#{userId}参数绑定）
    </select>
    
    <!-- 解释：
    <select id="selectRolesByUserId" resultType="SysRole">：
    ├── id="selectRolesByUserId"：SQL语句ID（对应Mapper接口方法名）
    ├── resultType="com.zhangsan.sca.entity.SysRole"：返回结果类型（角色实体类）
    ├── SELECT ... FROM ... INNER JOIN ... WHERE：SQL查询语句
    ├── #{userId}：参数绑定（@Param("userId")参数）
    └── MyBatisPlus自动映射：role_id → roleId, role_name → roleName（驼峰映射）
    -->
    
</mapper>
```

---

### 3.2 角色权限查询实现

#### 角色权限查询SQL语句

**角色权限查询SQL语句详解**：
```sql
-- 文件位置：sca-sale-demo/sql/query_role_permission.sql

-- 查询角色关联的权限信息（三表内连接查询）
SELECT 
    r.role_id,  ← 角色ID（sys_role表）
    r.role_name,  ← 角色名（sys_role表）
    p.permission_id,  ← 权限ID（sys_permission表）
    p.permission_name,  ← 权限名（sys_permission表）
    p.permission_key,  ← 权限标识（sys_permission表）
    p.permission_type  ← 权限类型（sys_permission表）
FROM sys_role r  ← 角色表（主表）
INNER JOIN sys_role_permission rp ON r.role_id = rp.role_id  ← 角色权限关联表（内连接）
INNER JOIN sys_permission p ON rp.permission_id = p.permission_id  ← 权限表（内连接）
WHERE r.role_id = 1;  ← 查询条件（查询role_id=1的角色权限）

-- 解释：
SELECT ... FROM ... INNER JOIN ... WHERE：
├── SELECT：查询字段列表
├── FROM sys_role r：主表角色表（别名r）
├── INNER JOIN sys_role_permission rp：内连接角色权限关联表（别名rp）
├── ON r.role_id = rp.role_id：连接条件（角色ID相等）
├── INNER JOIN sys_permission p：内连接权限表（别名p）
├── ON rp.permission_id = p.permission_id：连接条件（权限ID相等）
└── WHERE r.role_id = 1：查询条件（查询角色ID=1的角色）

查询结果示例：
┌──────────┬──────────────┬───────────────┬────────────────┬────────────────┬─────────────────┐
│ role_id  │ role_name    │ permission_id │ permission_name│ permission_key │ permission_type │
├──────────┼──────────────┼───────────────┼────────────────┼────────────────┼─────────────────┤
│ 1        │ 超级管理员    │ 1             │ 系统管理        │ system:manage  │ 1               │
│ 1        │ 超级管理员    │ 2             │ 商品管理        │ product:manage │ 1               │
│ 1        │ 超级管理员    │ 9             │ 用户查询        │ user:query     │ 2               │
│ 1        │ 超级管理员    │ 10            │ 用户添加        │ user:add       │ 2               │
│ 1        │ 超级管理员    │ 17            │ 用户查询接口    │ api:user:query │ 3               │
│ 1        │ 超级管理员    │ 18            │ 用户添加接口    │ api:user:add   │ 3               │
└──────────┴──────────────┴───────────────┴────────────────┴────────────────┴─────────────────┘

解释：
├── 超级管理员角色（role_id=1）关联所有权限（菜单权限+按钮权限+接口权限）
├── permission_type=1：菜单权限（系统管理、商品管理）
├── permission_type=2：按钮权限（用户查询、用户添加）
├── permission_type=3：接口权限（用户查询接口、用户添加接口）
└── permission_key：权限标识（权限校验时使用permission_key判断用户权限）
```

#### 角色权限查询代码实现

**RolePermissionMapper角色权限查询代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/mapper/RolePermissionMapper.java

package com.zhangsan.sca.mapper;  ← 包名（Mapper接口包）

import com.zhangsan.sca.entity.SysPermission;  ← 权限实体类
import org.apache.ibatis.annotations.Param;  ← Param注解（参数绑定）
import java.util.List;  ← List集合类

/**
 * 角色权限Mapper接口
 * 作用：角色权限关联查询（角色关联的权限）
 */
public interface RolePermissionMapper {

    /**
     * 根据角色ID查询角色关联的权限列表
     * @param roleId 角色ID
     * @return 权限列表（一个角色关联多个权限）
     */
    List<SysPermission> selectPermissionsByRoleId(@Param("roleId") Long roleId);
    
    // 解释：
    // selectPermissionsByRoleId：根据角色ID查询角色关联的权限列表
    // @Param("roleId")：参数绑定（SQL语句中使用#{roleId}获取参数）
    // List<SysPermission>：返回权限列表（一个角色关联多个权限）
    // 例如：超级管理员角色关联所有权限（返回所有权限）
}
```

**RolePermissionMapper.xml角色权限查询SQL映射**：
```xml
<!-- 文件位置：sca-sale-demo/src/main/resources/mapper/RolePermissionMapper.xml -->

<?xml version="1.0" encoding="UTF-8" ?>  ← XML文件头
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">  ← MyBatis Mapper DTD约束
<mapper namespace="com.zhangsan.sca.mapper.RolePermissionMapper">  ← Mapper接口全类名

    <!-- 根据角色ID查询角色关联的权限列表 -->
    <select id="selectPermissionsByRoleId" resultType="com.zhangsan.sca.entity.SysPermission">  ← SQL查询语句
        SELECT 
            p.permission_id,  ← 权限ID（sys_permission表）
            p.permission_name,  ← 权限名（sys_permission表）
            p.permission_key,  ← 权限标识（sys_permission表）
            p.permission_type,  ← 权限类型（sys_permission表）
            p.parent_id,  ← 父权限ID（sys_permission表）
            p.menu_url,  ← 菜单路径（sys_permission表）
            p.api_url,  ← 接口路径（sys_permission表）
            p.status  ← 状态（sys_permission表）
        FROM sys_role r  ← 角色表（主表）
        INNER JOIN sys_role_permission rp ON r.role_id = rp.role_id  ← 角色权限关联表（内连接）
        INNER JOIN sys_permission p ON rp.permission_id = p.permission_id  ← 权限表（内连接）
        WHERE r.role_id = #{roleId}  ← 查询条件（#{roleId}参数绑定）
    </select>
    
    <!-- 解释：
    <select id="selectPermissionsByRoleId" resultType="SysPermission">：
    ├── id="selectPermissionsByRoleId"：SQL语句ID（对应Mapper接口方法名）
    ├── resultType="com.zhangsan.sca.entity.SysPermission"：返回结果类型（权限实体类）
    ├── SELECT ... FROM ... INNER JOIN ... WHERE：SQL查询语句
    ├── #{roleId}：参数绑定（@Param("roleId")参数）
    └── MyBatisPlus自动映射：permission_id → permissionId（驼峰映射）
    -->
    
</mapper>
```

---

### 3.3 用户权限查询实现（核心查询）

#### 用户权限查询SQL语句

**用户权限查询SQL语句详解**：
```sql
-- 文件位置：sca-sale-demo/sql/query_user_permission.sql

-- 查询用户最终获得的权限信息（五表内连接查询）
SELECT 
    u.user_id,  ← 用户ID（sys_user表）
    u.username,  ← 用户名（sys_user表）
    p.permission_id,  ← 权限ID（sys_permission表）
    p.permission_name,  ← 权限名（sys_permission表）
    p.permission_key,  ← 权限标识（sys_permission表）
    p.permission_type,  ← 权限类型（sys_permission表）
    p.menu_url,  ← 菜单路径（sys_permission表）
    p.api_url  ← 接口路径（sys_permission表）
FROM sys_user u  ← 用户表（主表）
INNER JOIN sys_user_role ur ON u.user_id = ur.user_id  ← 用户角色关联表（内连接）
INNER JOIN sys_role r ON ur.role_id = r.role_id  ← 角色表（内连接）
INNER JOIN sys_role_permission rp ON r.role_id = rp.role_id  ← 角色权限关联表（内连接）
INNER JOIN sys_permission p ON rp.permission_id = p.permission_id  ← 权限表（内连接）
WHERE u.user_id = 1;  ← 查询条件（查询user_id=1的用户权限）

-- 解释：
SELECT ... FROM ... INNER JOIN ... WHERE：
├── SELECT：查询字段列表
├── FROM sys_user u：主表用户表（别名u）
├── INNER JOIN sys_user_role ur：内连接用户角色关联表（别名ur）
├── ON u.user_id = ur.user_id：连接条件（用户ID相等）
├── INNER JOIN sys_role r：内连接角色表（别名r）
├── ON ur.role_id = r.role_id：连接条件（角色ID相等）
├── INNER JOIN sys_role_permission rp：内连接角色权限关联表（别名rp）
├── ON r.role_id = rp.role_id：连接条件（角色ID相等）
├── INNER JOIN sys_permission p：内连接权限表（别名p）
├── ON rp.permission_id = p.permission_id：连接条件（权限ID相等）
└── WHERE u.user_id = 1：查询条件（查询用户ID=1的用户）

查询流程：
用户（sys_user）→ 用户角色关联（sys_user_role）→ 角色（sys_role）
→ 角色权限关联（sys_role_permission）→ 权限（sys_permission）

查询结果示例：
┌──────────┬──────────┬───────────────┬────────────────┬────────────────┬─────────────────┬───────────┬───────────────────────┐
│ user_id  │ username │ permission_id │ permission_name│ permission_key │ permission_type │ menu_url  │ api_url               │
├──────────┼──────────┼───────────────┼────────────────┼────────────────┼─────────────────┼───────────┼───────────────────────┤
│ 1        │ admin    │ 1             │ 系统管理        │ system:manage  │ 1               │ /system   │ NULL                  │
│ 1        │ admin    │ 9             │ 用户查询        │ user:query     │ 2               │ NULL      │ NULL                  │
│ 1        │ admin    │ 17            │ 用户查询接口    │ api:user:query │ 3               │ NULL      │ GET /api/user/{userId}│
└──────────┴──────────┴───────────────┴────────────────┴────────────────┴─────────────────┴───────────┴───────────────────────┘

解释：
├── admin用户（user_id=1）通过超级管理员角色获得所有权限
├── permission_type=1：菜单权限（系统管理，menu_url=/system）
├── permission_type=2：按钮权限（用户查询，无menu_url和api_url）
├── permission_type=3：接口权限（用户查询接口，api_url=GET /api/user/{userId}）
└── permission_key：权限标识（权限校验时使用permission_key判断用户权限）
```

#### 用户权限查询代码实现

**UserPermissionMapper用户权限查询代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/mapper/UserPermissionMapper.java

package com.zhangsan.sca.mapper;  ← 包名（Mapper接口包）

import com.zhangsan.sca.entity.SysPermission;  ← 权限实体类
import org.apache.ibatis.annotations.Param;  ← Param注解（参数绑定）
import java.util.List;  ← List集合类

/**
 * 用户权限Mapper接口
 * 作用：用户权限关联查询（用户最终获得的权限）
 */
public interface UserPermissionMapper {

    /**
     * 根据用户ID查询用户最终获得的权限列表（核心查询）
     * @param userId 用户ID
     * @return 权限列表（用户通过角色获得的权限）
     */
    List<SysPermission> selectPermissionsByUserId(@Param("userId") Long userId);
    
    // 解释：
    // selectPermissionsByUserId：根据用户ID查询用户最终获得的权限列表（核心查询）
    // @Param("userId")：参数绑定（SQL语句中使用#{userId}获取参数）
    // List<SysPermission>：返回权限列表（用户通过角色获得的权限）
    // 例如：admin用户通过超级管理员角色获得所有权限（返回所有权限）
}
```

**UserPermissionMapper.xml用户权限查询SQL映射**：
```xml
<!-- 文件位置：sca-sale-demo/src/main/resources/mapper/UserPermissionMapper.xml -->

<?xml version="1.0" encoding="UTF-8" ?>  ← XML文件头
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd">  ← MyBatis Mapper DTD约束
<mapper namespace="com.zhangsan.sca.mapper.UserPermissionMapper">  ← Mapper接口全类名

    <!-- 根据用户ID查询用户最终获得的权限列表（五表内连接查询） -->
    <select id="selectPermissionsByUserId" resultType="com.zhangsan.sca.entity.SysPermission">  ← SQL查询语句
        SELECT 
            p.permission_id,  ← 权限ID（sys_permission表）
            p.permission_name,  ← 权限名（sys_permission表）
            p.permission_key,  ← 权限标识（sys_permission表）
            p.permission_type,  ← 权限类型（sys_permission表）
            p.parent_id,  ← 父权限ID（sys_permission表）
            p.menu_url,  ← 菜单路径（sys_permission表）
            p.api_url,  ← 接口路径（sys_permission表）
            p.status  ← 状态（sys_permission表）
        FROM sys_user u  ← 用户表（主表）
        INNER JOIN sys_user_role ur ON u.user_id = ur.user_id  ← 用户角色关联表（内连接）
        INNER JOIN sys_role r ON ur.role_id = r.role_id  ← 角色表（内连接）
        INNER JOIN sys_role_permission rp ON r.role_id = rp.role_id  ← 角色权限关联表（内连接）
        INNER JOIN sys_permission p ON rp.permission_id = p.permission_id  ← 权限表（内连接）
        WHERE u.user_id = #{userId}  ← 查询条件（#{userId}参数绑定）
    </select>
    
    <!-- 解释：
    <select id="selectPermissionsByUserId" resultType="SysPermission">：
    ├── id="selectPermissionsByUserId"：SQL语句ID（对应Mapper接口方法名）
    ├── resultType="com.zhangsan.sca.entity.SysPermission"：返回结果类型（权限实体类）
    ├── SELECT ... FROM ... INNER JOIN ... WHERE：五表内连接SQL查询语句
    ├── #{userId}：参数绑定（@Param("userId")参数）
    └── 用户权限查询流程：用户 → 用户角色关联 → 角色 → 角色权限关联 → 权限
    -->
    
</mapper>
```

---

## 第4章：RBAC权限校验拦截实现

### 4.1 Gateway权限过滤器实现

#### Gateway权限过滤器设计思路

**Gateway权限过滤器设计思路**：
```
Gateway权限过滤器流程：

用户请求 → Gateway网关 → JWT Token解析 → 权限校验 → 转发微服务
         ↓              ↓              ↓              ↓
     携带Token       解析用户ID     查询用户权限    权限校验成功转发
                     ↓              ↓
                  用户ID=1001     权限列表=["user:query","user:delete"]
                                  ↓
                             校验请求接口权限
                                  ↓
                          权限校验成功：转发微服务
                          权限校验失败：返回403错误

权限校验核心逻辑：
├── 第一步：解析JWT Token获取用户ID（Gateway JWT过滤器）
├── 第二步：查询用户权限列表（Redis缓存用户权限）
├── 第三步：校验请求接口权限（请求接口是否在用户权限列表）
├── 第四步：权限校验成功：转发请求到微服务
└── 第五步：权限校验失败：返回403 Forbidden错误
```

#### Gateway权限过滤器代码实现

**PermissionAuthFilter Gateway权限过滤器代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/gateway/filter/PermissionAuthFilter.java

package com.zhangsan.sca.gateway.filter;  ← 包名（Gateway过滤器包）

import com.zhangsan.sca.gateway.service.PermissionService;  ← 权限业务类
import org.springframework.beans.factory.annotation.Autowired;  ← Autowired注解
import org.springframework.cloud.gateway.filter.GatewayFilterChain;  ← Gateway过滤器链
import org.springframework.cloud.gateway.filter.GlobalFilter;  ← Gateway全局过滤器
import org.springframework.core.Ordered;  ← Ordered接口（过滤器顺序）
import org.springframework.http.HttpStatus;  ← HTTP状态码
import org.springframework.http.server.reactive.ServerHttpRequest;  ← ServerHttpRequest请求对象
import org.springframework.stereotype.Component;  ← Component注解（Spring组件）
import org.springframework.web.server.ServerWebExchange;  ← ServerWebExchange交换对象
import reactor.core.publisher.Mono;  ← Mono响应式编程返回值

/**
 * Gateway权限过滤器
 * 作用：校验用户请求接口权限（用户是否有权限访问请求接口）
 */
@RequiredArgsConstructor  ← Lombok注解（自动生成构造器注入）
@Component  ← 标记为Spring组件（SpringBoot自动扫描注册）
public class PermissionAuthFilter implements GlobalFilter, Ordered {  ← 实现GlobalFilter和Ordered接口

    private final PermissionService permissionService;  ← 权限业务类（查询用户权限，构造器注入最佳实践）
    
    /**
     * Gateway权限过滤器核心方法
     * @param exchange ServerWebExchange交换对象（包含请求和响应）
     * @param chain GatewayFilterChain过滤器链（继续执行后续过滤器）
     * @return Mono<Void> 响应式编程返回值（异步返回结果）
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 第一步：获取请求对象
        ServerHttpRequest request = exchange.getRequest();  ← 获取请求对象
        
        // 第二步：获取请求路径和请求方法
        String requestPath = request.getURI().getPath();  ← 获取请求路径（例如：/api/user/1001）
        String requestMethod = request.getMethod().name();  ← 获取请求方法（例如：GET）
        String apiUrl = requestMethod + " " + requestPath;  ← 组合接口路径（例如：GET /api/user/1001）
        
        // 第三步：判断请求是否需要权限校验（白名单接口不需要校验）
        if (isWhiteListApi(apiUrl)) {
            // 白名单接口：直接转发（不需要权限校验）
            return chain.filter(exchange);  ← 继续执行后续过滤器
        }
        
        // 第四步：从请求头获取JWT Token
        String token = request.getHeaders().getFirst("Authorization");  ← 从请求头获取Token
        if (token == null || !token.startsWith("Bearer ")) {
            // Token不存在或格式错误：返回401 Unauthorized错误
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);  ← 设置响应状态码401
            return exchange.getResponse().setComplete();  ← 返回401错误响应
        }
        
        // 第五步：解析JWT Token获取用户ID（去除"Bearer "前缀）
        String jwtToken = token.substring(7);  ← 去除"Bearer "前缀（获取纯JWT Token）
        Long userId = JwtUtil.getUserIdFromToken(jwtToken);  ← 解析JWT Token获取用户ID
        
        // 第六步：查询用户权限列表（Redis缓存）
        List<String> permissionKeys = permissionService.getPermissionKeysByUserId(userId);  ← 查询用户权限标识列表
        
        // 第七步：校验请求接口权限（请求接口是否在用户权限列表）
        boolean hasPermission = permissionService.checkApiPermission(apiUrl, permissionKeys);  ← 校验接口权限
        
        // 第八步：权限校验判断
        if (!hasPermission) {
            // 权限校验失败：返回403 Forbidden错误
            exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);  ← 设置响应状态码403
            return exchange.getResponse().setComplete();  ← 返回403错误响应
        }
        
        // 第九步：权限校验成功：转发请求到微服务
        return chain.filter(exchange);  ← 继续执行后续过滤器（转发请求）
        
        // 解释：
        // Gateway权限过滤器流程：
        // ├── 第一步：获取请求路径和请求方法（组合接口路径）
        // ├── 第二步：判断是否白名单接口（白名单接口不需要权限校验）
        // ├── 第三步：从请求头获取JWT Token（解析用户ID）
        // ├── 第四步：查询用户权限列表（Redis缓存）
        // ├── 第五步：校验请求接口权限（请求接口是否在用户权限列表）
        // ├── 第六步：权限校验失败：返回403 Forbidden错误
        // └── 第七步：权限校验成功：转发请求到微服务
    }
    
    /**
     * 判断请求是否白名单接口（白名单接口不需要权限校验）
     * @param apiUrl 接口路径（例如：GET /api/user/login）
     * @return true=白名单接口，false=需要权限校验
     */
    private boolean isWhiteListApi(String apiUrl) {
        // 白名单接口列表（登录接口、注册接口不需要权限校验）
        List<String> whiteListApis = Arrays.asList(
            "POST /api/auth/login",  ← 登录接口（不需要权限）
            "POST /api/auth/register",  ← 注册接口（不需要权限）
            "GET /api/product/list"  ← 商品列表接口（公开接口，不需要权限）
        );
        
        // 判断请求接口是否在白名单列表
        return whiteListApis.contains(apiUrl);  ← 白名单接口返回true
    }
    
    /**
     * Gateway过滤器顺序（优先级）
     * @return 过滤器顺序（数字越小优先级越高）
     */
    @Override
    public int getOrder() {
        return 2;  ← 过滤器顺序2（JWT过滤器顺序1，权限过滤器顺序2）
        // 解释：
        // JWT过滤器先执行：解析JWT Token获取用户ID（顺序1）
        // 权限过滤器后执行：校验用户权限（顺序2）
    }
}
```

---

### 4.2 权限业务类实现

#### PermissionService权限业务类代码

**PermissionService权限业务类代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/gateway/service/PermissionService.java

package com.zhangsan.sca.gateway.service;  ← 包名（Gateway业务类包）

import com.zhangsan.sca.gateway.mapper.PermissionMapper;  ← 权限Mapper接口
import org.springframework.beans.factory.annotation.Autowired;  ← Autowired注解
import org.springframework.data.redis.core.RedisTemplate;  ← RedisTemplate核心类
import org.springframework.stereotype.Service;  ← Service注解（业务类）
import java.util.List;  ← List集合类
import java.util.concurrent.TimeUnit;  ← TimeUnit时间单位类

/**
 * 权限业务类
 * 作用：查询用户权限、校验接口权限
 */
@RequiredArgsConstructor  ← Lombok注解（自动生成构造器注入）
@Service  ← 标记为业务类（SpringBoot自动扫描注册）
public class PermissionService {

    private final RedisTemplate<String, Object> redisTemplate;  ← Redis操作模板（构造器注入最佳实践）

    private final PermissionMapper permissionMapper;  ← 权限Mapper接口（查询用户权限，构造器注入最佳实践）
    
    // 用户权限缓存Key前缀
    private static final String USER_PERMISSION_KEY = "user:permission:";  ← 用户权限缓存Key前缀
    
    // 用户权限缓存过期时间（1小时）
    private static final long USER_PERMISSION_EXPIRE = 3600;  ← 用户权限缓存过期时间（秒）
    
    /**
     * 根据用户ID查询用户权限标识列表
     * @param userId 用户ID
     * @return 权限标识列表（permission_key列表）
     */
    public List<String> getPermissionKeysByUserId(Long userId) {
        // 第一步：构建Redis缓存Key
        String cacheKey = USER_PERMISSION_KEY + userId;  ← 缓存Key：user:permission:1001
        
        // 第二步：查询Redis缓存用户权限列表
        List<Object> cachePermissions = redisTemplate.opsForList().range(cacheKey, 0, -1);  ← 查询List所有元素
        
        // 第三步：缓存命中判断
        if (cachePermissions != null && !cachePermissions.isEmpty()) {
            // 缓存命中：将List<Object>转换为List<String>返回
            return cachePermissions.stream()
                .map(Object::toString)  ← Object转换为String
                .collect(Collectors.toList());  ← 收集为List<String>
        }
        
        // 第四步：缓存未命中：查询MySQL数据库用户权限列表
        List<SysPermission> dbPermissions = permissionMapper.selectPermissionsByUserId(userId);  ← 查询数据库
        
        // 第五步：数据库查询成功：提取权限标识permission_key列表
        List<String> permissionKeys = dbPermissions.stream()
            .map(SysPermission::getPermissionKey)  ← 提取permission_key字段
            .collect(Collectors.toList());  ← 收集为List<String>
        
        // 第六步：将权限标识列表存入Redis缓存（List类型）
        if (permissionKeys != null && !permissionKeys.isEmpty()) {
            // 清空旧缓存（避免重复存储）
            redisTemplate.delete(cacheKey);  ← 删除旧缓存
            
            // 批量存入Redis缓存（List类型）
            permissionKeys.forEach(permissionKey -> {
                redisTemplate.opsForList().rightPush(cacheKey, permissionKey);  ← 从尾部插入元素
            });
            
            // 设置缓存过期时间（1小时）
            redisTemplate.expire(cacheKey, USER_PERMISSION_EXPIRE, TimeUnit.SECONDS);  ← 设置过期时间
        }
        
        // 第七步：返回权限标识列表
        return permissionKeys;  ← 返回权限标识列表
    }
    
    /**
     * 校验接口权限（请求接口是否在用户权限列表）
     * @param apiUrl 接口路径（例如：GET /api/user/1001）
     * @param permissionKeys 用户权限标识列表（例如：["api:user:query","api:user:delete"]）
     * @return true=有权限，false=无权限
     */
    public boolean checkApiPermission(String apiUrl, List<String> permissionKeys) {
        // 第一步：查询所有接口权限（接口权限permission_type=3）
        List<SysPermission> apiPermissions = permissionMapper.selectApiPermissions();  ← 查询所有接口权限
        
        // 第二步：查找请求接口对应的权限标识
        String permissionKey = null;  ← 权限标识（初始化null）
        for (SysPermission permission : apiPermissions) {
            // 判断请求接口是否匹配权限接口路径
            if (apiUrl.equals(permission.getApiUrl())) {
                // 匹配成功：获取权限标识
                permissionKey = permission.getPermissionKey();  ← 获取权限标识（例如：api:user:query）
                break;  ← 找到权限标识，跳出循环
            }
        }
        
        // 第三步：权限标识判断
        if (permissionKey == null) {
            // 权限标识不存在：接口未配置权限（默认允许访问）
            return true;  ← 返回true（允许访问）
        }
        
        // 第四步：判断用户权限列表是否包含权限标识
        boolean hasPermission = permissionKeys.contains(permissionKey);  ← 判断用户是否拥有权限
        
        // 第五步：返回权限校验结果
        return hasPermission;  ← 返回权限校验结果（true=有权限，false=无权限）
        
        // 解释：
        // 校验接口权限流程：
        // ├── 第一步：查询所有接口权限（permission_type=3的权限）
        // ├── 第二步：查找请求接口对应的权限标识（根据api_url匹配）
        // ├── 第三步：判断用户权限列表是否包含权限标识（permissionKeys.contains(permissionKey)）
        // ├── 第四步：权限校验成功：返回true（用户有权限）
        // └── 第五步：权限校验失败：返回false（用户无权限）
    }
}
```

---

## 第5章：RBAC权限管理实战

### 5.1 角色分配权限实现

#### 角色分配权限设计思路

**角色分配权限设计思路**：
```
角色分配权限流程：

管理员创建角色 → 分配权限给角色 → 角色关联权限记录
               ↓                  ↓
          创建"商品管理员"角色   关联权限：商品查询、商品添加、商品修改

角色分配权限SQL语句：
├── 第一步：创建角色（INSERT INTO sys_role）
├── 第二步：分配权限给角色（INSERT INTO sys_role_permission）
└── 第三步：角色关联权限记录（role_id + permission_id）

角色分配权限业务流程：
├── 管理员登录：登录管理后台
├── 进入角色管理页面：点击"创建角色"按钮
├── 填写角色信息：角色名"商品管理员"、角色标识"product_manager"
├── 选择权限列表：勾选"商品查询"、"商品添加"、"商品修改"权限
├── 提交创建角色：调用创建角色API
└── 后端保存角色权限：INSERT sys_role + INSERT sys_role_permission
```

#### 角色分配权限代码实现

**RoleService角色分配权限代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/RoleService.java

package com.zhangsan.sca.service;  ← 包名（业务类包）

import com.zhangsan.sca.entity.SysRole;  ← 角色实体类
import com.zhangsan.sca.entity.SysPermission;  ← 权限实体类
import com.zhangsan.sca.mapper.RoleMapper;  ← 角色Mapper接口
import com.zhangsan.sca.mapper.RolePermissionMapper;  ← 角色权限Mapper接口
import org.springframework.beans.factory.annotation.Autowired;  ← Autowired注解
import org.springframework.stereotype.Service;  ← Service注解（业务类）
import org.springframework.transaction.annotation.Transactional;  ← Transactional注解（事务）
import java.util.List;  ← List集合类

/**
 * 角色业务类
 * 作用：角色管理、角色分配权限
 */
@RequiredArgsConstructor  ← Lombok注解（自动生成构造器注入）
@Service  ← 标记为业务类（SpringBoot自动扫描注册）
public class RoleService {

    private final RoleMapper roleMapper;  ← 角色Mapper接口（构造器注入最佳实践）

    private final RolePermissionMapper rolePermissionMapper;  ← 角色权限Mapper接口（构造器注入最佳实践）
    
    /**
     * 创建角色并分配权限（事务控制）
     * @param role 角色信息对象（角色名、角色标识）
     * @param permissionIds 权限ID列表（分配给角色的权限）
     * @return 创建成功返回true，失败返回false
     */
    @Transactional  ← 开启事务控制（保证角色创建和权限分配一致性）
    public Boolean createRoleWithPermissions(SysRole role, List<Long> permissionIds) {
        // 第一步：创建角色（INSERT sys_role）
        int insertResult = roleMapper.insert(role);  ← 插入角色到数据库
        
        // 第二步：角色创建成功判断
        if (insertResult > 0) {
            // 角色创建成功：获取角色ID（自增ID）
            Long roleId = role.getRoleId();  ← 获取角色ID（MyBatisPlus自动回填ID）
            
            // 第三步：分配权限给角色（批量INSERT sys_role_permission）
            for (Long permissionId : permissionIds) {
                // 创建角色权限关联记录
                rolePermissionMapper.insertRolePermission(roleId, permissionId);  ← 插入角色权限关联记录
            }
            
            // 第四步：返回创建成功
            return true;  ← 返回创建成功
        }
        
        // 第五步：角色创建失败返回false
        return false;  ← 返回创建失败
        
        // 解释：
        // @Transactional事务控制：保证角色创建和权限分配一致性
        // ├── 角色创建成功 + 权限分配成功：提交事务（持久化数据）
        // ├── 角色创建失败 或 权限分配失败：回滚事务（撤销所有操作）
        // └── 避免：角色创建成功但权限分配失败（数据不一致）
    }
}

/**
 * 角色权限Mapper接口
 * 作用：角色权限关联记录插入
 */
public interface RolePermissionMapper {

    /**
     * 插入角色权限关联记录
     * @param roleId 角色ID
     * @param permissionId 权限ID
     * @return 插入成功返回1，失败返回0
     */
    int insertRolePermission(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);
}

/**
 * RolePermissionMapper.xml SQL映射
 */
<mapper namespace="com.zhangsan.sca.mapper.RolePermissionMapper">
    <!-- 插入角色权限关联记录 -->
    <insert id="insertRolePermission">
        INSERT INTO sys_role_permission(role_id, permission_id)
        VALUES(#{roleId}, #{permissionId})
    </insert>
</mapper>
```

---

### 5.2 用户分配角色实现

#### 用户分配角色设计思路

**用户分配角色设计思路**：
```
用户分配角色流程：

管理员创建用户 → 分配角色给用户 → 用户关联角色记录
               ↓                 ↓
          创建"李四"用户        关联角色：商品管理员角色

用户分配角色SQL语句：
├── 第一步：创建用户（INSERT INTO sys_user）
├── 第二步：分配角色给用户（INSERT INTO sys_user_role）
└── 第三步：用户关联角色记录（user_id + role_id）

用户分配角色业务流程：
├── 管理员登录：登录管理后台
├── 进入用户管理页面：点击"创建用户"按钮
├── 填写用户信息：用户名"李四"、密码"123456"、邮箱"lisi@qq.com"
├── 选择角色列表：勾选"商品管理员"角色
├── 提交创建用户：调用创建用户API
└── 后端保存用户角色：INSERT sys_user + INSERT sys_user_role
```

#### 用户分配角色代码实现

**UserService用户分配角色代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/UserService.java

package com.zhangsan.sca.service;  ← 包名（业务类包）

import com.zhangsan.sca.entity.SysUser;  ← 用户实体类
import com.zhangsan.sca.mapper.UserMapper;  ← 用户Mapper接口
import com.zhangsan.sca.mapper.UserRoleMapper;  ← 用户角色Mapper接口
import org.springframework.beans.factory.annotation.Autowired;  ← Autowired注解
import org.springframework.stereotype.Service;  ← Service注解（业务类）
import org.springframework.transaction.annotation.Transactional;  ← Transactional注解（事务）
import java.util.List;  ← List集合类

/**
 * 用户业务类
 * 作用：用户管理、用户分配角色
 */
@RequiredArgsConstructor  ← Lombok注解（自动生成构造器注入）
@Service  ← 标记为业务类（SpringBoot自动扫描注册）
public class UserService {

    private final UserMapper userMapper;  ← 用户Mapper接口（构造器注入最佳实践）

    private final UserRoleMapper userRoleMapper;  ← 用户角色Mapper接口（构造器注入最佳实践）
    
    /**
     * 创建用户并分配角色（事务控制）
     * @param user 用户信息对象（用户名、密码、邮箱）
     * @param roleIds 角色ID列表（分配给用户的角色）
     * @return 创建成功返回true，失败返回false
     */
    @Transactional  ← 开启事务控制（保证用户创建和角色分配一致性）
    public Boolean createUserWithRoles(SysUser user, List<Long> roleIds) {
        // 第一步：创建用户（INSERT sys_user）
        int insertResult = userMapper.insert(user);  ← 插入用户到数据库
        
        // 第二步：用户创建成功判断
        if (insertResult > 0) {
            // 用户创建成功：获取用户ID（自增ID）
            Long userId = user.getUserId();  ← 获取用户ID（MyBatisPlus自动回填ID）
            
            // 第三步：分配角色给用户（批量INSERT sys_user_role）
            for (Long roleId : roleIds) {
                // 创建用户角色关联记录
                userRoleMapper.insertUserRole(userId, roleId);  ← 插入用户角色关联记录
            }
            
            // 第四步：返回创建成功
            return true;  ← 返回创建成功
        }
        
        // 第五步：用户创建失败返回false
        return false;  ← 返回创建失败
        
        // 解释：
        // @Transactional事务控制：保证用户创建和角色分配一致性
        // ├── 用户创建成功 + 角色分配成功：提交事务（持久化数据）
        // ├── 用户创建失败 或 角色分配失败：回滚事务（撤销所有操作）
        // └── 避免：用户创建成功但角色分配失败（数据不一致）
    }
}

/**
 * 用户角色Mapper接口
 * 作用：用户角色关联记录插入
 */
public interface UserRoleMapper {

    /**
     * 插入用户角色关联记录
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 插入成功返回1，失败返回0
     */
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}

/**
 * UserRoleMapper.xml SQL映射
 */
<mapper namespace="com.zhangsan.sca.mapper.UserRoleMapper">
    <!-- 插入用户角色关联记录 -->
    <insert id="insertUserRole">
        INSERT INTO sys_user_role(user_id, role_id)
        VALUES(#{userId}, #{roleId})
    </insert>
</mapper>
```

---

## 第6章：小白避坑指南

### 6.1 RBAC权限常见错误详解

#### 错误1：用户权限查询性能慢

**错误现象**：
```
错误场景：
├── 查询用户权限列表：耗时500ms（慢）
├── 五表内连接查询：sys_user → sys_user_role → sys_role → sys_role_permission → sys_permission
├── 查询性能瓶颈：五表内连接查询复杂（慢）
└── 问题：用户每次请求都查询权限列表（性能慢）

错误原因：
├── 未使用Redis缓存：每次请求都查询数据库（慢）
├── 五表内连接查询复杂：查询语句复杂（慢）
└── 未优化查询SQL：未建立索引、未优化SQL语句（慢）
```

**解决方法**：
```java
// 解决方法1：使用Redis缓存用户权限列表（推荐）
public List<String> getPermissionKeysByUserId(Long userId) {
    // 第一步：查询Redis缓存（快，1ms）
    String cacheKey = USER_PERMISSION_KEY + userId;
    List<Object> cachePermissions = redisTemplate.opsForList().range(cacheKey, 0, -1);
    
    // 第二步：缓存命中判断
    if (cachePermissions != null && !cachePermissions.isEmpty()) {
        // 缓存命中：直接返回缓存数据（快，1ms）
        return cachePermissions.stream().map(Object::toString).collect(Collectors.toList());
    }
    
    // 第三步：缓存未命中：查询数据库（慢，500ms）
    List<SysPermission> dbPermissions = permissionMapper.selectPermissionsByUserId(userId);
    
    // 第四步：存入Redis缓存（下次查询快）
    List<String> permissionKeys = dbPermissions.stream()
        .map(SysPermission::getPermissionKey)
        .collect(Collectors.toList());
    
    // 存入Redis缓存
    permissionKeys.forEach(permissionKey -> {
        redisTemplate.opsForList().rightPush(cacheKey, permissionKey);
    });
    redisTemplate.expire(cacheKey, USER_PERMISSION_EXPIRE, TimeUnit.SECONDS);
    
    // 第五步：返回权限列表
    return permissionKeys;
}

// 解决方法2：建立索引优化查询性能
CREATE INDEX idx_user_id ON sys_user_role(user_id);  ← 用户角色关联表索引
CREATE INDEX idx_role_id ON sys_role_permission(role_id);  ← 角色权限关联表索引
CREATE INDEX idx_permission_id ON sys_role_permission(permission_id);  ← 角色权限关联表索引

// 解释：
// Redis缓存解决性能问题：
// ├── 第一次查询：查询数据库（慢，500ms）+ 存入Redis缓存
// ├── 第二次查询：查询Redis缓存（快，1ms）
// ├── 性能提升：Redis缓存查询速度提升500倍（1ms vs 500ms）
// └── 避免问题：避免每次请求都查询数据库（性能慢）
```

---

#### 错误2：权限数据不一致

**错误现象**：
```
错误场景：
├── 管理员修改用户角色：用户张三角色从"普通员工"修改为"管理员"
├── Redis缓存未更新：Redis缓存仍存储"普通员工"权限
├── 用户请求接口：查询Redis缓存返回"普通员工"权限
└── 问题：用户实际是"管理员"角色，但缓存返回"普通员工"权限（数据不一致）

错误原因：
├── 修改用户角色未同步更新Redis缓存：缓存数据过期
├── 缓存过期时间过长：缓存未及时失效
└── 缓存更新策略错误：未及时更新缓存
```

**解决方法**：
```java
// 解决方法：修改用户角色删除旧缓存（缓存失效策略）
public Boolean updateUserRole(Long userId, Long newRoleId) {
    // 第一步：删除旧用户角色关联记录
    userRoleMapper.deleteUserRole(userId);  ← 删除旧角色关联
    
    // 第二步：插入新用户角色关联记录
    userRoleMapper.insertUserRole(userId, newRoleId);  ← 插入新角色关联
    
    // 第三步：删除用户权限缓存（缓存失效）
    String cacheKey = USER_PERMISSION_KEY + userId;
    redisTemplate.delete(cacheKey);  ← 删除旧缓存（下次查询重新缓存最新权限）
    
    // 第四步：返回更新成功
    return true;  ← 返回更新成功
    
    // 解释：
    // 缓存失效策略：
    // ├── 修改用户角色 → 删除旧缓存（缓存失效）
    // ├── 下次查询 → 重新缓存最新权限（缓存重建）
    // ├── 避免：修改用户角色未更新缓存（数据不一致）
    // └── 确保：用户权限缓存与数据库一致（数据一致性）
}
```

---

### 6.2 RBAC权限设计最佳实践

#### 最佳实践1：权限分层设计

**权限分层设计详解**：
```
权限分层设计原则：

层级1：菜单权限（一级菜单、二级菜单）
├── 一级菜单：系统管理、商品管理、订单管理（parent_id=0）
├── 二级菜单：用户管理、角色管理、商品列表、订单列表（parent_id指向一级菜单）
├── permission_type=1：菜单权限类型
└── 作用：控制菜单显示隐藏（用户看到自己有权限的菜单）

层级2：按钮权限（菜单下的按钮）
├── 用户管理菜单下的按钮：用户查询、用户添加、用户修改、用户删除
├── 商品列表菜单下的按钮：商品查询、商品添加、商品修改、商品删除
├── permission_type=2：按钮权限类型
└── 作用：控制按钮显示隐藏（用户看到自己有权限的按钮）

层级3：接口权限（按钮对应的API接口）
├── 用户查询按钮对应的接口：GET /api/user/{userId}
├── 用户添加按钮对应的接口：POST /api/user
├── permission_type=3：接口权限类型
└── 作用：控制接口访问许可（用户只能访问自己有权限的接口）

权限层级关系：
┌─────────────────────────────────────┐
│   一级菜单权限（系统管理）             │
│   ├── parent_id=0                     │
│   ├── permission_type=1               │
└─────────────────┬───────────────────┘
                  │ 父子关系（二级菜单parent_id指向一级菜单）
┌─────────────────▼───────────────────┐
│   二级菜单权限（用户管理）             │
│   ├── parent_id=1                     │
│   ├── permission_type=1               │
└─────────────────┬───────────────────┘
                  │ 父子关系（按钮权限parent_id指向二级菜单）
┌─────────────────▼───────────────────┐
│   按钮权限（用户查询）                 │
│   ├── parent_id=4                     │
│   ├── permission_type=2               │
└─────────────────┬───────────────────┘
                  │ 父子关系（接口权限parent_id指向按钮权限）
┌─────────────────▼───────────────────┐
│   接口权限（用户查询接口）             │
│   ├── parent_id=9                     │
│   ├── permission_type=3               │
│   ├── api_url=GET /api/user/{userId} │
└─────────────────────────────────────┘
```

---

#### 最佳实践2：角色权限继承设计

**角色权限继承设计详解**：
```
角色权限继承设计原则：

原则1：高级角色继承低级角色权限
├── 系统管理员角色：继承部门管理员权限 + 拥有额外权限
├── 部门管理员角色：继承普通员工权限 + 拥有额外权限
├── 普通员工角色：拥有基础权限（最低级别）
└── 好处：权限继承避免冗余（高级角色自动拥有低级角色权限）

原则2：角色权限最小化原则
├── 普通员工角色：只分配基础查询和创建权限（最小权限）
├── 部门管理员角色：分配部门管理权限（必要权限）
├── 系统管理员角色：分配所有权限（完整权限）
└── 好处：权限最小化保证安全（避免权限过大）

原则3：角色权限分离原则
├── 商品管理员角色：只分配商品相关权限（职责分离）
├── 订单管理员角色：只分配订单相关权限（职责分离）
├── 系统管理员角色：分配所有权限（职责完整）
└── 好处：职责分离避免越权（避免管理员跨职责操作）
```

---

### 6.3 RBAC权限SQL语句速查表

#### RBAC权限查询SQL语句速查表

| 查询类型 | SQL语句 | 说明 |
|---------|---------|------|
| **用户角色查询** | SELECT u.user_id, u.username, r.role_id, r.role_name FROM sys_user u INNER JOIN sys_user_role ur ON u.user_id=ur.user_id INNER JOIN sys_role r ON ur.role_id=r.role_id WHERE u.user_id=#{userId} | 查询用户关联的角色 |
| **角色权限查询** | SELECT r.role_id, r.role_name, p.permission_id, p.permission_name FROM sys_role r INNER JOIN sys_role_permission rp ON r.role_id=rp.role_id INNER JOIN sys_permission p ON rp.permission_id=p.permission_id WHERE r.role_id=#{roleId} | 查询角色关联的权限 |
| **用户权限查询** | SELECT u.user_id, u.username, p.permission_id, p.permission_name FROM sys_user u INNER JOIN sys_user_role ur ON u.user_id=ur.user_id INNER JOIN sys_role r ON ur.role_id=r.role_id INNER JOIN sys_role_permission rp ON r.role_id=rp.role_id INNER JOIN sys_permission p ON rp.permission_id=p.permission_id WHERE u.user_id=#{userId} | 查询用户最终获得的权限（核心查询） |

---

## 第7章：知识扩展与最佳实践

### 7.1 RBAC权限模型扩展知识

#### RBAC1权限模型（角色继承）

**RBAC1权限模型详解**：
```
RBAC1权限模型：角色继承关系

角色继承定义：
├── 高级角色继承低级角色权限
├── 系统管理员角色继承部门管理员权限
├── 部门管理员角色继承普通员工权限
└── 好处：权限继承避免冗余（高级角色自动拥有低级角色权限）

角色继承表结构设计：
CREATE TABLE sys_role_hierarchy (
    parent_role_id BIGINT NOT NULL COMMENT '父角色ID（高级角色）',
    child_role_id BIGINT NOT NULL COMMENT '子角色ID（低级角色）',
    PRIMARY KEY (parent_role_id, child_role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色继承关系表';

角色继承关系：
┌─────────────────────────────────────┐
│   系统管理员角色（parent_role_id=1） │
└─────────────────┬───────────────────┘
                  │ 继承关系（parent_role_id=1, child_role_id=2）
┌─────────────────▼───────────────────┐
│   部门管理员角色（child_role_id=2）  │
└─────────────────┬───────────────────┘
                  │ 继承关系（parent_role_id=2, child_role_id=3）
┌─────────────────▼───────────────────┐
│   普通员工角色（child_role_id=3）    │
└─────────────────────────────────────┘

权限继承查询：
├── 系统管理员角色：查询直接权限 + 查询继承权限（部门管理员权限 + 普通员工权限）
└── 查询SQL：递归查询角色继承关系（复杂SQL）
```

---

### 7.2 RBAC权限模型最佳实践

#### 最佳实践：权限校验前置设计

**权限校验前置设计详解**：
```
权限校验前置设计原则：

原则1：Gateway网关统一权限校验（前置校验）
├── 所有请求先经过Gateway网关
├── Gateway网关统一校验用户权限
├── 权限校验成功：转发请求到微服务
├── 权限校验失败：返回403 Forbidden错误
└── 好处：权限校验前置，避免微服务重复校验（统一拦截）

原则2：微服务内部权限校验（双重校验）
├── Gateway网关权限校验（第一层校验）
├── 微服务内部权限校验（第二层校验）
├── 双重权限校验保证安全（防止绕过Gateway）
└── 好处：双重校验保证安全（防止权限校验被绕过）

权限校验前置流程：
用户请求 → Gateway网关 → JWT Token解析 → 权限校验 → 转发微服务 → 微服务内部权限校验 → 执行业务逻辑
         ↓              ↓              ↓              ↓              ↓
     携带Token       解析用户ID     查询用户权限    校验接口权限    微服务内部校验
                     ↓              ↓              ↓              ↓
                  用户ID=1001     权限列表       权限校验成功    业务逻辑执行
                                  ↓
                          权限校验失败 → 返回403错误（前置拦截）
```

---

## 📖 本章总结

### RBAC权限模型核心知识点回顾

**RBAC权限模型基础概念**：
- ✅ 理解RBAC权限模型定义（用户-角色-权限关系）
- ✅ 理解RBAC权限模型优势（权限管理清晰、权限变更简单、权限避免冗余）
- ✅ 理解RBAC权限模型应用场景（企业内部管理系统、商城后台管理系统）

**RBAC权限表结构设计**：
- ✅ 掌握sys_user用户表设计（用户ID、用户名、密码、状态）
- ✅ 掌握sys_role角色表设计（角色ID、角色名、角色标识）
- ✅ 掌握sys_permission权限表设计（权限ID、权限名、权限标识、权限类型）
- ✅ 掌握sys_user_role用户角色关联表设计（用户ID、角色ID）
- ✅ 掌握sys_role_permission角色权限关联表设计（角色ID、权限ID）

**RBAC权限查询实现**：
- ✅ 掌握用户角色查询实现（三表内连接查询）
- ✅ 掌握角色权限查询实现（三表内连接查询）
- ✅ 掌握用户权限查询实现（五表内连接查询，核心查询）

**RBAC权限校验拦截实现**：
- ✅ 掌握Gateway权限过滤器实现（JWT Token解析 + 权限校验）
- ✅ 掌握权限业务类实现（查询用户权限、校验接口权限）

**RBAC权限管理实战**：
- ✅ 掌握角色分配权限实现（创建角色 + 分配权限）
- ✅ 掌握用户分配角色实现（创建用户 + 分配角色）

**RBAC权限最佳实践**：
- ✅ 掌握权限分层设计（菜单权限、按钮权限、接口权限）
- ✅ 掌握角色权限继承设计（高级角色继承低级角色权限）
- ✅ 掌握权限校验前置设计（Gateway网关统一权限校验）

---

## 🎯 学习建议

### 立即验证RBAC权限表结构

**1. 打开Navicat连接MySQL**：
```
双击Navicat桌面图标 → 打开"sca_sale_local"连接 → 双击"sca_sale"数据库
```

**2. 执行RBAC权限表创建SQL语句**：
```sql
-- 创建用户表sys_user
CREATE TABLE sys_user (...);

-- 创建角色表sys_role
CREATE TABLE sys_role (...);

-- 创建权限表sys_permission
CREATE TABLE sys_permission (...);

-- 创建用户角色关联表sys_user_role
CREATE TABLE sys_user_role (...);

-- 创建角色权限关联表sys_role_permission
CREATE TABLE sys_role_permission (...);
```

**3. 验证用户权限查询SQL语句**：
```sql
-- 查询admin用户的权限列表
SELECT u.user_id, u.username, p.permission_id, p.permission_name, p.permission_key
FROM sys_user u
INNER JOIN sys_user_role ur ON u.user_id=ur.user_id
INNER JOIN sys_role r ON ur.role_id=r.role_id
INNER JOIN sys_role_permission rp ON r.role_id=rp.role_id
INNER JOIN sys_permission p ON rp.permission_id=p.permission_id
WHERE u.user_id=1;

-- 验证查询结果：admin用户通过超级管理员角色获得所有权限
```

### 准备学习第13册Vue2前端框架

下一册将学习：
- Vue2基础概念（MVVM架构、双向数据绑定）
- Vue2指令详解（v-if、v-for、v-bind、v-on）
- Vue2组件详解（组件定义、组件通信、组件生命周期）
- Vue2路由详解（Vue Router路由配置、路由跳转）
- Vue2实战案例（用户管理页面、商品列表页面）

**核心技能**：理解Vue2前端框架原理，实现前端页面交互

---

**老爹，第10册RBAC权限模型已完美完成！**

**RBAC权限模型是权限控制核心知识，掌握用户权限校验拦截技能！**

**本册内容涵盖RBAC全部核心知识点！**

**下一册将学习Vue2前端框架，理解前端框架原理！**

**是否继续编写第13册Vue2前端框架？** 😊