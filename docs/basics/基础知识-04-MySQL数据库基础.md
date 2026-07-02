# 基础知识-04-MySQL数据库基础

> **学习目标**:掌握数据库基础概念、SQL语句编写、表结构设计、索引优化,理解项目中数据库表结构设计思路
> **适用人群**:零基础小白,已完成第1-3册Java+SpringBoot+Maven基础学习
> **实践环境**:Windows系统+MySQL 8.0.29+Navicat Premium 15
> **配套项目**:sca-sale-demo商城项目

---

## 第1章 数据库基础概念

### 1.1 数据库定义与作用

#### 1.1.1 什么是数据库?

**数据库(Database)**是一个**有组织的数据集合**,存储在计算机系统中,可以被多个用户共享使用。

**类比理解**:
```
数据库 ←→ 图书馆
├── 数据库管理系统(DBMS) ←→ 图书管理员(管理图书)
├── 数据库 ←→ 书库(存放图书)
├── 表(Table) ←→ 书架(分类存放)
├── 行(Row/记录) ←→ 一本书(具体信息)
├── 列(Column/字段) ←→ 书的属性(书名/作者/价格)
└── SQL语句 ←→ 借书规则(查询/借阅/归还)
```

**数据库作用**:
1. **持久化存储**:程序关闭后数据不丢失(vs 内存变量,程序关闭就消失)
2. **结构化管理**:数据有组织存储,方便查询(vs 文件存储,数据无组织)
3. **多用户共享**:多个程序同时访问数据(vs 文件独占访问)
4. **安全控制**:权限管理,防止数据泄露(vs 文件无权限控制)

#### 1.1.2 数据库管理系统(DBMS)

**数据库管理系统(Database Management System)**是**管理数据库的软件**,提供数据定义、数据操作、数据控制功能。

**常见DBMS分类**:

| DBMS类型 | 代表产品 | 适用场景 | 特点 |
|----------|----------|----------|------|
| **关系型数据库**(RDBMS) | MySQL、Oracle、SQL Server、PostgreSQL | 企业应用、金融系统、电商系统 | 数据结构化存储,SQL标准语言,事务支持强 |
| **非关系型数据库**(NoSQL) | Redis(键值型)、MongoDB(文档型)、ElasticSearch(搜索引擎) | 缓存、日志分析、大数据 | 数据灵活存储,高性能,分布式扩展 |
| **NewSQL数据库** | TiDB、CockroachDB | 大规模分布式应用 | 兼具关系型事务+NoSQL扩展性 |

**本册学习重点**:
- **MySQL 8.0**(关系型数据库主流产品)
- **SQL语句**(结构化查询语言,所有关系型数据库通用)

#### 1.1.3 关系型数据库核心概念

**关系型数据库(Relational Database)**将数据组织成**二维表格**(表),表之间通过**关系**(外键)关联。

**核心概念详解**:

```
┌─────────────────────────────────────────────────────┐
│  数据库(Database): sca_sale                         │ ←→ 一个MySQL实例可创建多个数据库
│  ┌─────────────────────────────────────────────────┐│
│  │ 表(Table): sys_user                             ││ ←→ 一个数据库可创建多个表
│  │  ┌──────────────────────────────────────────┐   ││
│  │  │ 列(Column/字段)                          │   ││ ←→ 定义数据类型(INT/VARCHAR/DATE等)
│  │  │ - user_id    INT(用户ID)                 │   ││
│  │  │ - username   VARCHAR(用户名)             │   ││
│  │  │ - password   VARCHAR(密码)               │   ││
│  │  │ - email      VARCHAR(邮箱)               │   ││
│  │  │ - create_time DATETIME(创建时间)         │   ││
│  │  └──────────────────────────────────────────┘   ││
│  │  ┌──────────────────────────────────────────┐   ││
│  │  │ 行(Row/记录)                             │   ││ ←→ 一行数据代表一个实体(一个用户)
│  │  │ 1, 'zhangsan', 'abc123', 'zs@qq.com'    │   ││
│  │  │ 2, 'lisi',    'def456', 'ls@qq.com'    │   ││
│  │  │ 3, 'wangwu',  'ghi789', 'ww@qq.com'    │   ││
│  │  └──────────────────────────────────────────┘   ││
│  └─────────────────────────────────────────────────┘│
│  ┌─────────────────────────────────────────────────┐│
│  │ 表(Table): sys_role                             ││ ←→ 角色表(管理员/普通用户等)
│  └─────────────────────────────────────────────────┘│
│  ┌─────────────────────────────────────────────────┐│
│  │ 表(Table): sys_user_role                        ││ ←→ 用户角色关联表(外键关系)
│  └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

**关键术语**:
- **表(Table)**:类似Excel表格,存储一类实体数据(用户表、订单表、商品表)
- **列(Column/字段)**:定义数据属性,每列有固定数据类型(INT整数、VARCHAR字符串、DATETIME时间)
- **行(Row/记录)**:一行数据代表一个具体实体(一行用户数据代表一个用户)
- **主键(Primary Key)**:唯一标识一行数据的列(用户表的user_id,订单表的order_id)
- **外键(Foreign Key)**:引用其他表主键的列,建立表关联(订单表的user_id引用用户表user_id)

---

### 1.2 SQL语句分类

**SQL(Structured Query Language)**是**操作关系型数据库的标准语言**,所有关系型数据库都支持SQL(语法略有差异)。

**SQL语句分类**(按功能):

| SQL分类 | 语句类型 | 核心命令 | 作用 |
|---------|----------|----------|------|
| **DDL**(数据定义语言) | 定义数据库结构 | `CREATE`(创建)、`ALTER`(修改)、`DROP`(删除)、`TRUNCATE`(清空) | 创建/修改/删除数据库、表、索引、视图 |
| **DML**(数据操作语言) | 操作表中数据 | `INSERT`(插入)、`UPDATE`(更新)、`DELETE`(删除) | 增删改表中的数据 |
| **DQL**(数据查询语言) | 查询表中数据 | `SELECT`(查询)、`WHERE`(条件)、`ORDER BY`(排序)、`GROUP BY`(分组) | 查询数据(最常用) |
| **DCL**(数据控制语言) | 控制数据库权限 | `GRANT`(授权)、`REVOKE`(撤销权限) | 用户权限管理(管理员使用) |
| **TCL**(事务控制语言) | 控制事务提交回滚 | `COMMIT`(提交)、`ROLLBACK`(回滚)、`SAVEPOINT`(保存点) | 事务管理(银行转账场景) |

**本册重点学习**:
- **DDL语句**:创建数据库、创建表、修改表结构
- **DML语句**:插入数据、更新数据、删除数据
- **DQL语句**:查询数据(单表查询、多表关联查询)
- **TCL语句**:事务提交回滚(转账场景)

---

### 1.3 数据库设计流程

**数据库设计标准流程**(软件工程项目必备):

```
需求分析 → 概念设计 → 逻辑设计 → 物理设计 → 实施维护
```

#### 第1步:需求分析

**需求分析**:明确系统需要存储哪些数据、数据之间关系、数据操作需求。

**商城项目需求分析**:
```
用户模块:
- 用户注册登录(需要用户表)
- 用户角色权限(需要角色表、用户角色关联表)

商品模块:
- 商品分类管理(需要分类表)
- 商品信息管理(需要商品表)
- 商品库存管理(需要库存表)

订单模块:
- 用户下单购物(需要订单表、订单详情表)
- 订单支付状态(需要支付记录表)

购物车模块:
- 用户购物车(需要购物车表)
```

#### 第2步:概念设计(E-R图)

**概念设计**:用**实体-关系图(Entity-Relationship Diagram)**描述数据实体和关系。

**E-R图核心元素**:
```
┌─────────────────────────────────────────────────────┐
│ E-R图三要素                                         │
│ ┌─────────────────────────────────────────────────┐│
│ │ 实体(Entity):矩形框                              ││
│ │   ┌───────────┐                                 ││
│ │   │   用户    │ ←→ 一个实体对应一张表            ││
│ │   └───────────┘                                 ││
│ └─────────────────────────────────────────────────┘│
│ ┌─────────────────────────────────────────────────┐│
│ │ 属性(Attribute):椭圆形                           ││
│ │   (用户ID)   (用户名)   (密码)                   ││ ←→ 实体的属性对应表的列      ││
│ └─────────────────────────────────────────────────┘│
│ ┌─────────────────────────────────────────────────┐│
│ │ 关系(Relationship):菱形框                        ││
│ │      用户 ──<购买>── 订单                        ││ ←→ 实体之间的关联对应外键    ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

**商城项目E-R关系**:
```
用户 ──<1:N>── 订单          (一个用户可以有多个订单)
订单 ──<1:N>── 订单详情      (一个订单可以有多个商品)
商品 ──<1:N>── 订单详情      (一个商品可以在多个订单中)
分类 ──<1:N>── 商品          (一个分类下有多个商品)
用户 ──<M:N>── 角色          (一个用户可以有多个角色,一个角色可以分配给多个用户)
```

#### 第3步:逻辑设计(表结构)

**逻辑设计**:将E-R图转换为**数据库表结构**(确定表名、列名、数据类型、主键外键)。

**表结构设计示例**(用户表):
```sql
-- 用户表设计
CREATE TABLE sys_user (
    user_id    BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID(主键,自增)',  -- 主键
    username   VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名(唯一,不能为空)',           -- 唯一约束
    password   VARCHAR(100) NOT NULL COMMENT '密码(不能为空)',                        -- 非空约束
    email      VARCHAR(100) COMMENT '邮箱',                                            -- 可为空
    phone      VARCHAR(20)  COMMENT '手机号',                                          -- 可为空
    status     TINYINT      DEFAULT 1 COMMENT '状态(1正常,0禁用,默认1)',               -- 默认值
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(默认当前时间)', -- 默认值
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(自动更新)' -- 自动更新
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';  -- 存储引擎+字符集+表注释
```

**关键设计要素**:
- **主键(Primary Key)**:唯一标识一行数据,通常使用自增ID(`AUTO_INCREMENT`)
- **外键(Foreign Key)**:引用其他表主键,建立表关联
- **数据类型**:根据数据特性选择合适类型(INT整数、VARCHAR字符串、DATETIME时间)
- **约束(Constraint)**:保证数据完整性(NOT NULL非空、UNIQUE唯一、DEFAULT默认值)
- **注释(COMMENT)**:表注释、列注释,方便理解表结构含义

#### 第4步:物理设计(索引优化)

**物理设计**:优化表存储结构和查询性能,设计索引、分区、存储引擎。

**索引设计**(第5章详细讲解):
```sql
-- 创建索引(提升查询性能)
CREATE INDEX idx_username ON sys_user(username);  -- 用户名索引(登录查询加速)
CREATE INDEX idx_create_time ON sys_user(create_time);  -- 创建时间索引(时间范围查询加速)
```

**存储引擎选择**:
```
InnoDB存储引擎(MySQL 8.0默认):
- 支持事务(COMMIT/ROLLBACK)
- 支持外键约束
- 支持行级锁(并发性能好)
- 适合企业应用、电商系统、金融系统

MyISAM存储引擎(老版本):
- 不支持事务
- 不支持外键
- 支持表级锁(并发性能差)
- 适合只读应用、日志分析
```

#### 第5步:实施维护

**实施维护**:
1. **创建数据库**:执行DDL语句创建数据库和表
2. **初始化数据**:执行DML语句插入初始数据(管理员账号、商品分类等)
3. **应用开发**:编写Java代码操作数据库(第5册MyBatisPlus讲解)
4. **性能监控**:监控慢查询SQL,优化索引
5. **数据备份**:定期备份数据库,防止数据丢失

---

## 第2章 MySQL安装配置

### 2.1 MySQL安装验证

#### 2.1.1 老爹电脑MySQL安装情况

根据老爹电脑环境配置,已安装MySQL 8.0.29(winx64免安装版):

```
MySQL安装路径: D:\DevelopmentTools\MySQL\mysql-8.0.29-winx64
数据存储路径: D:\DevelopmentTools\MySQL\mysql-8.0.29-winx64\data
配置文件路径: D:\DevelopmentTools\MySQL\mysql-8.0.29-winx64\my.ini
```

#### 2.1.2 验证MySQL安装

**步骤1:打开命令行**
```
Win+R → 输入cmd → 回车打开命令提示符
```

**步骤2:验证MySQL版本**
```bash
# 切换到MySQL安装目录的bin目录
cd D:\DevelopmentTools\MySQL\mysql-8.0.29-winx64\bin

# 查看MySQL版本
mysql --version

# 预期输出:
# mysql  Ver 8.0.29 for Win64 on x86_64 (MySQL Community Server - GPL)
```

**步骤3:启动MySQL服务**
```bash
# 启动MySQL服务(需要管理员权限)
net start MySQL80

# 预期输出:
# MySQL80 服务正在启动...
# MySQL80 服务已经启动成功。
```

**步骤4:登录MySQL**
```bash
# 登录MySQL(root用户,默认密码可能在安装时设置)
mysql -uroot -p

# 输入密码后进入MySQL命令行界面:
# mysql>  ←看到这个提示符表示登录成功
```

**小白避坑指南**:
```
问题1: net start MySQL80 报错"服务名无效"
解决: MySQL服务名可能不是MySQL80,打开服务管理器查看实际服务名
     Win+R → services.msc → 查找MySQL服务 → 右键属性查看服务名

问题2: mysql -uroot -p 报错"Access denied for user 'root'"
解决: 密码错误或未设置密码,尝试无密码登录:
     mysql -uroot         ←无密码登录(如果安装时没设置密码)
     或查看my.ini配置文件找到初始密码

问题3: MySQL服务无法启动
解决: 检查data目录是否存在,检查my.ini配置文件路径是否正确
     或重新初始化MySQL:
     mysqld --initialize-insecure  ←初始化data目录(无密码root)
     mysqld --install MySQL80      ←注册MySQL服务
     net start MySQL80             ←启动服务
```

---

### 2.2 MySQL配置详解

#### 2.2.1 my.ini配置文件详解

**my.ini配置文件路径**:
```
D:\DevelopmentTools\MySQL\mysql-8.0.29-winx64\my.ini
```

**my.ini核心配置项详解**:

```ini
[mysqld]  ←MySQL服务器配置段

# 服务器端口(默认3306,不建议修改)
port=3306

# MySQL安装路径(必须正确,否则服务无法启动)
basedir=D:/DevelopmentTools/MySQL/mysql-8.0.29-winx64

# 数据存储路径(必须正确,否则找不到数据库文件)
datadir=D:/DevelopmentTools/MySQL/mysql-8.0.29-winx64/data

# 最大连接数(默认151,生产环境可调整为1000)
max_connections=200

# 字符集配置(UTF8MB4支持中文、emoji表情)
character-set-server=utf8mb4

# 默认存储引擎(InnoDB支持事务、外键)
default-storage-engine=INNODB

# SQL模式(严格模式,防止数据类型错误插入)
sql_mode=STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION

[client]  ←MySQL客户端配置段
# 客户端字符集(与服务器字符集一致)
default-character-set=utf8mb4

[mysql]  ←MySQL命令行工具配置段
# 命令行字符集
default-character-set=utf8mb4
```

**关键配置说明**:
- **basedir**:MySQL安装路径,必须配置正确,否则服务无法启动
- **datadir**:数据存储路径,所有数据库文件存放在此目录
- **character-set-server**:服务器字符集,建议使用`utf8mb4`(支持emoji表情,比utf8更完整)
- **default-storage-engine**:默认存储引擎,`INNODB`支持事务和外键(企业应用必须)
- **max_connections**:最大连接数,高并发应用需要调大(1000-2000)

#### 2.2.2 创建sca_sale数据库

**登录MySQL后创建数据库**:

```sql
-- 步骤1:查看现有数据库
SHOW DATABASES;

-- 输出:
-- +--------------------+
-- | Database           |
-- +--------------------+
-- | information_schema |  ←MySQL系统数据库(元数据)
-- | mysql              |  ←MySQL系统数据库(用户权限)
-- | performance_schema |  ←MySQL性能监控数据库
-- | sys                |  ←MySQL系统视图数据库
-- +--------------------+

-- 步骤2:创建sca_sale数据库(商城项目数据库)
CREATE DATABASE sca_sale 
DEFAULT CHARACTER SET utf8mb4  -- 字符集utf8mb4(支持中文emoji)
DEFAULT COLLATE utf8mb4_general_ci;  -- 排序规则utf8mb4_general_ci(不区分大小写)

-- 步骤3:查看数据库创建语句(验证字符集)
SHOW CREATE DATABASE sca_sale;

-- 输出:
-- CREATE DATABASE `sca_sale` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */

-- 步骤4:切换到sca_sale数据库(后续操作都在此数据库)
USE sca_sale;

-- 输出:
-- Database changed

-- 步骤5:查看当前数据库中的表(刚创建为空)
SHOW TABLES;

-- 输出:
-- Empty set (0.00 sec)  ←刚创建数据库,没有表
```

**小白避坑指南**:
```sql
-- 问题1:创建数据库报错"数据库已存在"
-- 解决:先删除旧数据库(注意数据会丢失!)
DROP DATABASE IF EXISTS sca_sale;  ←删除数据库(慎重操作!)
CREATE DATABASE sca_sale DEFAULT CHARACTER SET utf8mb4;

-- 问题2:忘记切换数据库,创建表报错"No database selected"
-- 解决:执行USE sca_sale;切换数据库

-- 问题3:字符集错误,中文乱码
-- 解决:创建数据库时指定utf8mb4字符集,my.ini配置文件也要设置utf8mb4
```

---

### 2.3 Navicat工具使用

#### 2.3.1 Navicat Premium 15安装

**老爹电脑已安装Navicat Premium 15**(图形化数据库管理工具,比MySQL命令行更友好)。

**Navicat优势**:
- **图形化界面**:不用记忆SQL命令,右键菜单操作数据库
- **SQL编辑器**:智能提示SQL关键字、表名、列名
- **数据可视化**:表格形式展示数据,方便编辑
- **表结构设计**:图形化设计表结构,自动生成DDL语句
- **数据导入导出**:Excel导入数据、导出数据为Excel/CSV

#### 2.3.2 Navicat连接MySQL

**步骤1:打开Navicat Premium 15**

```
双击桌面Navicat Premium图标 → 打开Navicat主界面
```

**步骤2:创建MySQL连接**

```
点击左上角"连接"按钮 → 选择"MySQL" → 打开连接配置窗口
```

**步骤3:填写连接信息**

```
连接名: sca_sale_local       ←自定义连接名称(方便识别)
主机: localhost 或 127.0.0.1 ←本机MySQL(如果是远程服务器填写IP地址)
端口: 3306                   ←MySQL默认端口(my.ini配置的端口)
用户名: root                 ←MySQL用户名
密码: [MySQL root密码]       ←安装时设置的root密码
```

**步骤4:测试连接**

```
点击"测试连接"按钮 → 提示"连接成功" → 点击"确定"保存连接
```

**步骤5:打开连接查看数据库**

```
双击"sca_sale_local"连接 → 展开连接 → 双击"sca_sale"数据库 → 查看数据库表
```

**小白避坑指南**:
```
问题1:测试连接报错"Can't connect to MySQL server"
解决: MySQL服务未启动,执行net start MySQL80启动服务

问题2:测试连接报错"Access denied for user 'root'"
解决: 密码错误,检查my.ini配置文件或重新设置root密码:
     ALTER USER 'root'@'localhost' IDENTIFIED BY '新密码';

问题3:测试连接报错"Unknown database 'sca_sale'"
解决: 数据库未创建,先用MySQL命令行创建数据库:
     CREATE DATABASE sca_sale DEFAULT CHARACTER SET utf8mb4;
```

---

## 第3章 DDL语句详解(数据定义)

### 3.1 创建表(CREATE TABLE)

#### 3.1.1 数据类型详解

**MySQL常用数据类型分类**:

```
┌─────────────────────────────────────────────────────┐
│ 数值类型                                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ 整数类型                                         ││
│ │ - TINYINT    1字节  范围:-128~127               ││ ←→ 状态字段(0禁用,1正常)
│ │ - SMALLINT   2字节  范围:-32768~32767           ││ ←→ 小范围数值
│ │ - INT        4字节  范围:-21亿~21亿             ││ ←→ 常用整数(主键ID、数量)
│ │ - BIGINT     8字节  范围:-922亿亿~922亿亿       ││ ←→ 大整数(订单号、交易流水号)
│ └─────────────────────────────────────────────────┘│
│ ┌─────────────────────────────────────────────────┐│
│ │ 浮点类型                                         ││
│ │ - FLOAT      4字节  单精度浮点数                ││ ←→ 精度要求不高的小数
│ │ - DOUBLE     8字节  双精度浮点数                ││ ←→ 高精度小数(科学计算)
│ │ - DECIMAL(M,D) 定点数  M总位数,D小数位数        ││ ←→ 金融数据(DECIMAL(10,2)表示10位数,2位小数)
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 字符串类型                                           │
│ ┌─────────────────────────────────────────────────┐│
│ │ 定长字符串                                       ││
│ │ - CHAR(N)    固定长度N,最大255                  ││ ←→ 长度固定数据(手机号CHAR(11)、性别CHAR(1))
│ │   示例:CHAR(11)手机号,即使存'138',也占11字节    ││
│ └─────────────────────────────────────────────────┘│
│ ┌─────────────────────────────────────────────────┐│
│ │ 变长字符串                                       ││
│ │ - VARCHAR(N) 可变长度N,最大65535               ││ ←→ 常用字符串(用户名VARCHAR(50)、邮箱VARCHAR(100))
│ │   示例:VARCHAR(50)用户名,存'zhangsan'只占9字节 ││
│ │ - TEXT       长文本,最大65535字节              ││ ←→ 文章内容、商品详情
│ │ - LONGTEXT   超长文本,最大4GB                  ││ ←→ 小说内容、大型文档
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 时间日期类型                                         │
│ ┌─────────────────────────────────────────────────┐│
│ │ - DATE       日期      格式:YYYY-MM-DD          ││ ←→ 出生日期DATE('1990-01-01')
│ │ - TIME       时间      格式:HH:MM:SS            ││ ←→ 营业时间TIME('09:00:00')
│ │ - DATETIME   日期时间  格式:YYYY-MM-DD HH:MM:SS ││ ←→ 常用时间(创建时间、更新时间)
│ │ - TIMESTAMP  时间戳    自动更新当前时间         ││ ←→ 自动记录时间(TIMESTAMP DEFAULT CURRENT_TIMESTAMP)
│ │ - YEAR       年份      格式:YYYY                ││ ←→ 年份YEAR('2026')
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 其他类型                                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ - BOOLEAN    布尔类型  值:TRUE/FALSE(底层是TINYINT(1)) ││ ←→ 开关字段(is_deleted BOOLEAN)
│ │ - JSON       JSON类型  存储JSON格式数据         ││ ←→ 灵活数据结构(商品属性JSON)
│ │ - ENUM       枚举类型  值:('男','女','未知')    ││ ←→ 固定选项(性别ENUM('男','女'))
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

**数据类型选择建议**:

| 数据场景 | 推荐类型 | 示例 | 理由 |
|----------|----------|------|------|
| 主键ID | BIGINT | `user_id BIGINT AUTO_INCREMENT` | 自增ID,防止溢出 |
| 状态字段 | TINYINT | `status TINYINT DEFAULT 1` | 0禁用/1正常/2删除,节省空间 |
| 商品价格 | DECIMAL(10,2) | `price DECIMAL(10,2)` | 金融数据必须用定点数(精度不丢失) |
| 用户名 | VARCHAR(50) | `username VARCHAR(50)` | 长度可变,节省空间 |
| 手机号 | CHAR(11) | `phone CHAR(11)` | 手机号固定11位,定长更高效 |
| 商品详情 | TEXT | `description TEXT` | 长文本内容 |
| 创建时间 | DATETIME | `create_time DATETIME DEFAULT CURRENT_TIMESTAMP` | 自动记录创建时间 |
| 更新时间 | TIMESTAMP | `update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 自动更新时间 |
| 性别 | ENUM('男','女') | `gender ENUM('男','女','未知')` | 固定选项,数据约束 |

#### 3.1.2 创建表完整语法

**CREATE TABLE完整语法**:

```sql
CREATE TABLE 表名 (
    列名1  数据类型  [列级约束]  [COMMENT '列注释'],
    列名2  数据类型  [列级约束]  [COMMENT '列注释'],
    ...
    [表级约束],
    [表级索引]
) ENGINE=存储引擎 DEFAULT CHARSET=字符集 COMMENT='表注释';
```

**约束详解**:

```
┌─────────────────────────────────────────────────────┐
│ 列级约束(写在列定义后面)                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ - PRIMARY KEY        主键约束(唯一标识)          ││ ←→ user_id BIGINT PRIMARY KEY
│ │ - AUTO_INCREMENT     自增约束(自动生成ID)        ││ ←→ user_id BIGINT AUTO_INCREMENT PRIMARY KEY
│ │ - NOT NULL           非空约束(不能为NULL)        ││ ←→ username VARCHAR(50) NOT NULL
│ │ - UNIQUE             唯一约束(值不能重复)        ││ ←→ username VARCHAR(50) UNIQUE
│ │ - DEFAULT 值         默认值约束                  ││ ←→ status TINYINT DEFAULT 1
│ │ - COMMENT '注释'     列注释                      ││ ←→ COMMENT '用户ID'
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 表级约束(写在所有列定义后面)                         │
│ ┌─────────────────────────────────────────────────┐│
│ │ - PRIMARY KEY(列名)    主键约束(联合主键)        ││ ←→ PRIMARY KEY(user_id, role_id)
│ │ - FOREIGN KEY(列名) REFERENCES 表名(主键)        ││ ←→ FOREIGN KEY(user_id) REFERENCES sys_user(user_id)
│ │ - UNIQUE(列名)         唯一约束(联合唯一)        ││ ←→ UNIQUE(username, email)
│ │ - INDEX 索引名(列名)   索引                      ││ ←→ INDEX idx_username(username)
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

#### 3.1.3 实战:创建用户表

**案例:创建sys_user用户表**(商城项目核心表):

```sql
-- 切换到sca_sale数据库
USE sca_sale;

-- 创建用户表
CREATE TABLE sys_user (
    -- 用户ID(主键,自增,8字节整数)
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    
    -- 用户名(可变字符串,最大50字符,不能为空,唯一约束)
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    
    -- 密码(可变字符串,最大100字符,不能为空,存储加密后的密码)
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    
    -- 邮箱(可变字符串,最大100字符,可为空)
    email VARCHAR(100) COMMENT '邮箱',
    
    -- 手机号(固定字符串,11字符,可为空)
    phone VARCHAR(20) COMMENT '手机号',
    
    -- 性别(枚举类型,固定选项:男、女、未知,默认未知)
    gender ENUM('男','女','未知') DEFAULT '未知' COMMENT '性别',
    
    -- 状态(小整数,1字节,默认1正常,0禁用,2删除)
    status TINYINT DEFAULT 1 COMMENT '状态(1正常,0禁用,2删除)',
    
    -- 创建时间(日期时间,默认当前时间)
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间(时间戳,默认当前时间,自动更新)
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 创建用户名索引(提升登录查询性能)
    INDEX idx_username(username),
    
    -- 创建手机号索引(提升手机号查询性能)
    INDEX idx_phone(phone)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';  -- InnoDB引擎+utf8mb4字符集+表注释
```

**Navicat图形化创建表**(小白推荐):
```
1. 打开Navicat → 双击sca_sale数据库 → 右键"新建表"
2. 在表格中填写列信息:
   - 名: user_id      类型: bigint      长度: 8       小数: 0
     ✓ 允许空 □  ✓ 主键  ✓ 自动递增  注释: 用户ID
   - 名: username    类型: varchar     长度: 50
     □ 允许空  ✓ 唯一  注释: 用户名
   - 名: password    类型: varchar     长度: 100
     □ 允许空  注释: 密码
3. 点击"保存" → 输入表名: sys_user → 点击"确定"
```

#### 3.1.4 实战:创建角色表和关联表

**案例:创建sys_role角色表**(用户权限管理):

```sql
-- 创建角色表
CREATE TABLE sys_role (
    -- 角色ID(主键,自增)
    role_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    
    -- 角色名称(不能为空,唯一)
    role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    
    -- 角色编码(不能为空,唯一,用于程序判断权限)
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码(如:admin,user,guest)',
    
    -- 角色描述
    description VARCHAR(200) COMMENT '角色描述',
    
    -- 状态(默认1正常)
    status TINYINT DEFAULT 1 COMMENT '状态(1正常,0禁用)',
    
    -- 创建时间
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';
```

**案例:创建sys_user_role用户角色关联表**(多对多关系):

```sql
-- 创建用户角色关联表(多对多关系表)
CREATE TABLE sys_user_role (
    -- 用户ID(外键,引用sys_user表user_id)
    user_id BIGINT NOT NULL COMMENT '用户ID',
    
    -- 角色ID(外键,引用sys_role表role_id)
    role_id BIGINT NOT NULL COMMENT '角色ID',
    
    -- 创建时间
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 联合主键(user_id+role_id组合唯一,一个用户不能重复分配同一个角色)
    PRIMARY KEY(user_id, role_id),
    
    -- 外键约束(引用sys_user表user_id)
    FOREIGN KEY(user_id) REFERENCES sys_user(user_id) ON DELETE CASCADE,
    
    -- 外键约束(引用sys_role表role_id)
    FOREIGN KEY(role_id) REFERENCES sys_role(role_id) ON DELETE CASCADE
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';
```

**外键约束详解**:
```sql
FOREIGN KEY(外键列) REFERENCES 主表(主键列) [ON DELETE CASCADE|SET NULL|RESTRICT]

-- 外键删除行为:
-- ON DELETE CASCADE     删除主表记录时,自动删除关联表记录(级联删除)
-- ON DELETE SET NULL    删除主表记录时,关联表外键设为NULL(前提:外键列允许NULL)
-- ON DELETE RESTRICT    删除主表记录时,如果关联表有引用则禁止删除(默认行为)
```

---

### 3.2 修改表(ALTER TABLE)

#### 3.2.1 添加列(ADD COLUMN)

**语法**:添加新列到表中

```sql
ALTER TABLE 表名 ADD COLUMN 列名 数据类型 [约束] [COMMENT '注释'] [FIRST| AFTER 列名];
```

**实战:给sys_user表添加头像列**:

```sql
-- 添加avatar列(头像URL,在phone列后面)
ALTER TABLE sys_user 
ADD COLUMN avatar VARCHAR(200) COMMENT '头像URL' AFTER phone;

-- 验证添加结果
DESC sys_user;  -- 查看表结构(DESC是DESCRIBE简写)

-- 输出:
-- +-------------+---------------------------+------+-----+-------------------+-------+
-- | Field       | Type                      | Null | Key | Default           | Extra |
-- +-------------+---------------------------+------+-----+-------------------+-------+
-- | user_id     | bigint                    | NO   | PRI | NULL              | auto_increment |
-- | username    | varchar(50)               | NO   | UNI | NULL              |       |
-- | password    | varchar(100)              | NO   |     | NULL              |       |
-- | email       | varchar(100)              | YES  |     | NULL              |       |
-- | phone       | varchar(20)               | YES  |     | NULL              |       |
-- | avatar      | varchar(200)              | YES  |     | NULL              |       | ←新增列
-- | gender      | enum('男','女','未知')    | YES  |     | 未知              |       |
-- | status      | tinyint                   | YES  |     | 1                 |       |
-- | create_time | datetime                  | YES  |     | CURRENT_TIMESTAMP |       |
-- | update_time | timestamp                 | YES  |     | CURRENT_TIMESTAMP |       |
-- +-------------+---------------------------+------+-----+-------------------+-------+
```

**FIRST/AFTER位置选项**:
```sql
-- FIRST:添加到第一列
ALTER TABLE sys_user ADD COLUMN nickname VARCHAR(50) COMMENT '昵称' FIRST;

-- AFTER 列名:添加到指定列后面
ALTER TABLE sys_user ADD COLUMN avatar VARCHAR(200) COMMENT '头像' AFTER phone;

-- 不指定位置:默认添加到最后
ALTER TABLE sys_user ADD COLUMN last_login_time DATETIME COMMENT '最后登录时间';
```

#### 3.2.2 修改列(MODIFY COLUMN)

**语法**:修改列的数据类型或约束

```sql
ALTER TABLE 表名 MODIFY COLUMN 列名 新数据类型 [新约束] [COMMENT '新注释'];
```

**实战:修改sys_user表username列长度**:

```sql
-- 修改username列长度为100(原来50不够用)
ALTER TABLE sys_user 
MODIFY COLUMN username VARCHAR(100) NOT NULL UNIQUE COMMENT '用户名(长度扩展为100)';

-- 验证修改结果
DESC sys_user;

-- 输出(username列Type变为varchar(100)):
-- | username    | varchar(100)              | NO   | UNI | NULL              |       |
```

#### 3.2.3 删除列(DROP COLUMN)

**语法**:删除表中的列

```sql
ALTER TABLE 表名 DROP COLUMN 列名;
```

**实战:删除sys_user表gender列**(性别字段不常用):

```sql
-- 删除gender列
ALTER TABLE sys_user DROP COLUMN gender;

-- 验证删除结果
DESC sys_user;

-- 输出(gender列消失):
-- +-------------+---------------------------+------+-----+-------------------+-------+
-- | Field       | Type                      | Null | Key | Default           | Extra |
-- +-------------+---------------------------+------+-----+-------------------+-------+
-- | user_id     | bigint                    | NO   | PRI | NULL              | auto_increment |
-- | username    | varchar(100)              | NO   | UNI | NULL              |       |
-- | password    | varchar(100)              | NO   |     | NULL              |       |
-- | email       | varchar(100)              | YES  |     | NULL              |       |
-- | phone       | varchar(20)               | YES  |     | NULL              |       |
-- | avatar      | varchar(200)              | YES  |     | NULL              |       |
-- | status      | tinyint                   | YES  |     | 1                 |       |
-- | create_time | datetime                  | YES  |     | CURRENT_TIMESTAMP |       |
-- | update_time | timestamp                 | YES  |     | CURRENT_TIMESTAMP |       |
-- +-------------+---------------------------+------+-----+-------------------+-------+
```

**小白避坑指南**:
```
⚠️ 删除列会永久删除该列所有数据,慎重操作!
建议:先备份数据再删除列,或先查询该列是否有重要数据:
SELECT * FROM sys_user;  ←查看所有数据,确认gender列数据是否重要
```

#### 3.2.4 修改表名(RENAME TABLE)

**语法**:重命名表

```sql
ALTER TABLE 旧表名 RENAME TO 新表名;

-- 或使用RENAME TABLE语法(MySQL推荐)
RENAME TABLE 旧表名 TO 新表名;
```

**实战:重命名sys_user表为tb_user**(项目命名规范统一):

```sql
-- 重命名表
ALTER TABLE sys_user RENAME TO tb_user;

-- 或使用RENAME TABLE
RENAME TABLE sys_user TO tb_user;

-- 验证表名修改
SHOW TABLES;

-- 输出:
-- +--------------------+
-- | Tables_in_sca_sale |
-- +--------------------+
-- | tb_user            | ←表名已修改
-- | sys_role           |
-- | sys_user_role      |
-- +--------------------+
```

---

### 3.3 删除表(DROP TABLE)

#### 3.3.1 删除表语法

**语法**:删除表结构和表数据

```sql
-- 删除表(如果表存在)
DROP TABLE [IF EXISTS] 表名;

-- 删除多个表
DROP TABLE 表名1, 表名2, 表名3;
```

**实战:删除测试表**:

```sql
-- 创建测试表
CREATE TABLE test_table (
    id INT PRIMARY KEY,
    name VARCHAR(50)
);

-- 删除测试表
DROP TABLE IF EXISTS test_table;

-- 验证删除结果
SHOW TABLES;

-- 输出(test_table消失):
-- +--------------------+
-- | Tables_in_sca_sale |
-- +--------------------+
-- | tb_user            |
-- | sys_role           |
-- | sys_user_role      |
-- +--------------------+
```

**小白避坑指南**:
```
⚠️ DROP TABLE会永久删除表结构和所有数据,无法恢复!
建议:
1. 删除前先备份数据:
   mysqldump -uroot -p sca_sale tb_user > tb_user_backup.sql  ←备份表数据到SQL文件
   
2. 使用IF EXISTS防止删除不存在的表报错:
   DROP TABLE IF EXISTS test_table;  ←表不存在也不会报错

3. 生产环境慎用DROP TABLE,建议改为清空表(TRUNCATE):
   TRUNCATE TABLE tb_user;  ←只删除数据,保留表结构
```

#### 3.3.2 清空表(TRUNCATE TABLE)

**语法**:删除表所有数据,保留表结构

```sql
TRUNCATE TABLE 表名;
```

**TRUNCATE vs DELETE对比**:

| 操作 | TRUNCATE TABLE | DELETE FROM 表名 |
|------|----------------|------------------|
| 删除数据 | 删除所有数据 | 可删除部分数据(WHERE条件) |
| 表结构 | 保留表结构 | 保留表结构 |
| 自增ID | 重置自增ID(从1开始) | 不重置自增ID(继续上次值) |
| 事务 | 不支持事务回滚(DDL语句) | 支持事务回滚(DELETE可ROLLBACK) |
| 执行效率 | 快(直接清空表) | 慢(逐行删除) |
| 适用场景 | 清空表所有数据 | 删除部分数据或需要事务 |

**实战:清空tb_user表数据**:

```sql
-- 插入测试数据
INSERT INTO tb_user(username, password, email) VALUES('test1', '123', 'test1@qq.com');
INSERT INTO tb_user(username, password, email) VALUES('test2', '456', 'test2@qq.com');

-- 查看数据
SELECT * FROM tb_user;

-- 输出:
-- +---------+----------+----------+--------------+-------+--------+--------+---------------------+---------------------+
-- | user_id | username | password | email        | phone | avatar | status | create_time         | update_time         |
-- +---------+----------+----------+--------------+-------+--------+--------+---------------------+---------------------+
-- |       1 | test1    | 123      | test1@qq.com | NULL  | NULL   |      1 | 2026-06-30 14:00:00 | 2026-06-30 14:00:00 |
-- |       2 | test2    | 456      | test2@qq.com | NULL  | NULL   |      1 | 2026-06-30 14:00:00 | 2026-06-30 14:00:00 |
-- +---------+----------+----------+--------------+-------+--------+--------+---------------------+---------------------+

-- 清空表数据
TRUNCATE TABLE tb_user;

-- 验证清空结果
SELECT * FROM tb_user;

-- 输出:
-- Empty set (0.00 sec)  ←数据已清空

-- 插入新数据(自增ID从1开始)
INSERT INTO tb_user(username, password, email) VALUES('new_user', 'abc', 'new@qq.com');

SELECT * FROM tb_user;

-- 输出(自增ID重置为1):
-- +---------+----------+----------+--------------+-------+--------+--------+---------------------+---------------------+
-- | user_id | username | password | email        | phone | avatar | status | create_time         | update_time         |
-- +---------+----------+----------+--------------+-------+--------+--------+---------------------+---------------------+
-- |       1 | new_user | abc      | new@qq.com   | NULL  | NULL   |      1 | 2026-06-30 14:01:00 | 2026-06-30 14:01:00 |
-- +---------+----------+----------+--------------+-------+--------+--------+---------------------+---------------------+
```

---

## 第4章 DML语句详解(数据操作)

### 4.1 插入数据(INSERT)

#### 4.1.1 INSERT语法详解

**INSERT完整语法**:

```sql
-- 插入单行数据(指定列)
INSERT INTO 表名(列名1, 列名2, ...) VALUES(值1, 2, ...);

-- 插入单行数据(所有列,按表结构顺序)
INSERT INTO 表名 VALUES(值1, 值2, ...);

-- 插入多行数据(批量插入)
INSERT INTO 表名(列名1, 列名2, ...) VALUES 
(值1, 值2, ...),
(值3, 值4, ...),
(值5, 值6, ...);

-- 从其他表复制数据
INSERT INTO 表名1(列名1, 列名2) 
SELECT 列名1, 列名2 FROM 表名2 WHERE 条件;
```

**注意事项**:
```
1. 列名和值必须一一对应(数量相同,类型匹配)
2. 字符串值必须用单引号或双引号包裹: 'zhangsan'
3. 数值类型不用引号: 123, 45.67
4. 日期时间用字符串格式: '2026-06-30 14:00:00'
5. NULL值用NULL关键字表示(前提:列允许NULL)
6. 自增列(AUTO_INCREMENT)不用插入值,自动生成
7. 有默认值(DEFAULT)的列可以不插入值,自动使用默认值
```

#### 4.1.2 实战:插入用户数据

**案例:插入单个用户数据**:

```sql
-- 切换到sca_sale数据库
USE sca_sale;

-- 插入单个用户(指定列名,推荐方式)
INSERT INTO tb_user(username, password, email, phone, avatar, status) 
VALUES('zhangsan', '$2a$10$abc123...', 'zhangsan@qq.com', '13800138000', 'http://avatar.com/zhangsan.jpg', 1);

-- 验证插入结果
SELECT * FROM tb_user WHERE username='zhangsan';

-- 输出:
-- +---------+----------+----------------------+----------------+-------------+-----------------------------+--------+---------------------+---------------------+
-- | user_id | username | password             | email          | phone       | avatar                      | status | create_time         | update_time         |
-- +---------+----------+----------------------+----------------+-------------+-----------------------------+--------+---------------------+---------------------+
-- |       1 | zhangsan | $2a$10$abc123...     | zhangsan@qq.com| 13800138000 | http://avatar.com/zhangsan.jpg|      1 | 2026-06-30 14:00:00 | 2026-06-30 14:00:00 |
-- +---------+----------+----------------------+----------------+-------------+-----------------------------+--------+---------------------+---------------------+

-- 注意:user_id自动生成(自增ID=1),create_time自动生成当前时间,update_time自动生成当前时间
```

**案例:批量插入多个用户**(推荐方式,提升性能):

```sql
-- 批量插入3个用户(减少数据库连接次数,性能更好)
INSERT INTO tb_user(username, password, email, phone) VALUES 
('lisi', '$2a$10$def456...', 'lisi@qq.com', '13900139000'),
('wangwu', '$2a$10$ghi789...', 'wangwu@qq.com', '13700137000'),
('zhaoliu', '$2a$10$jkl012...', 'zhaoliu@qq.com', '13600136000');

-- 验证批量插入结果
SELECT * FROM tb_user;

-- 输出:
-- +---------+----------+----------------------+----------------+-------------+--------+---------------------+---------------------+
-- | user_id | username | password             | email          | phone       | status | create_time         | update_time         |
-- +---------+----------+----------------------+----------------+-------------+--------+---------------------+---------------------+
-- |       1 | zhangsan | $2a$10$abc123...     | zhangsan@qq.com| 13800138000 |      1 | 2026-06-30 14:00:00 | 2026-06-30 14:00:00 |
-- |       2 | lisi     | $2a$10$def456...     | lisi@qq.com    | 13900139000 |      1 | 2026-06-30 14:01:00 | 2026-06-30 14:01:00 |
-- |       3 | wangwu   | $2a$10$ghi789...     | wangwu@qq.com  | 13700137000 |      1 | 2026-06-30 14:01:00 | 2026-06-30 14:01:00 |
-- |       4 | zhaoliu  | $2a$10$jkl012...     | zhaoliu@qq.com | 13600136000 |      1 | 2026-06-30 14:01:00 | 2026-06-30 14:01:00 |
-- +---------+----------+----------------------+----------------+-------------+--------+---------------------+---------------------+
```

#### 4.1.3 实战:插入角色数据

**案例:插入角色数据**:

```sql
-- 插入角色数据(管理员、普通用户、游客)
INSERT INTO sys_role(role_name, role_code, description, status) VALUES 
('管理员', 'admin', '系统管理员,拥有所有权限', 1),
('普通用户', 'user', '普通用户,拥有基本权限', 1),
('游客', 'guest', '游客用户,只有浏览权限', 1);

-- 验证插入结果
SELECT * FROM sys_role;

-- 输出:
-- +---------+-------------+-----------+-----------------------------+--------+---------------------+---------------------+
-- | role_id | role_name   | role_code | description                 | status | create_time         | update_time         |
-- +---------+-------------+-----------+-----------------------------+--------+---------------------+---------------------+
-- |       1 | 管理员      | admin     | 系统管理员,拥有所有权限      |      1 | 2026-06-30 14:00:00 | 2026-06-30 14:00:00 |
-- |       2 | 普通用户    | user      | 普通用户,拥有基本权限        |      1 | 2026-06-30 14:00:00 | 2026-06-30 14:00:00 |
-- |       3 | 游客        | guest     | 游客用户,只有浏览权限        |      1 | 2026-06-30 14:00:00 | 2026-06-30 14:00:00 |
-- +---------+-------------+-----------+-----------------------------+--------+---------------------+---------------------+
```

#### 4.1.4 实战:插入用户角色关联数据

**案例:插入用户角色关联数据**(多对多关系):

```sql
-- 给用户分配角色(zhangsan分配管理员角色,lisi分配普通用户角色)
INSERT INTO sys_user_role(user_id, role_id) VALUES 
(1, 1),  -- zhangsan(user_id=1)分配管理员角色(role_id=1)
(2, 2),  -- lisi(user_id=2)分配普通用户角色(role_id=2)
(3, 2),  -- wangwu(user_id=3)分配普通用户角色(role_id=2)
(4, 3);  -- zhaoliu(user_id=4)分配游客角色(role_id=3)

-- 验证插入结果
SELECT * FROM sys_user_role;

-- 输出:
-- +---------+---------+---------------------+
-- | user_id | role_id | create_time         |
-- +---------+---------+---------------------+
-- |       1 |       1 | 2026-06-30 14:00:00 |
-- |       2 |       2 | 2026-06-30 14:00:00 |
-- |       3 |       2 | 2026-06-30 14:00:00 |
-- |       4 |       3 | 2026-06-30 14:00:00 |
-- +---------+---------+---------------------+
```

---

### 4.2 更新数据(UPDATE)

#### 4.2.1 UPDATE语法详解

**UPDATE完整语法**:

```sql
-- 更新单列数据
UPDATE 表名 SET 列名=新值 WHERE 条件;

-- 更新多列数据
UPDATE 表名 SET 列名1=新值1, 列名2=新值2 WHERE 条件;

-- 更新所有行数据(慎用!)
UPDATE 表名 SET 列名=新值;  ←没有WHERE条件会更新所有行!
```

**注意事项**:
```
⚠️ UPDATE必须加WHERE条件,否则会更新表中所有数据!
建议:先SELECT查询确认要更新的数据,再UPDATE更新:
SELECT * FROM tb_user WHERE user_id=1;  ←先查询确认
UPDATE tb_user SET email='new@qq.com' WHERE user_id=1;  ←再更新
```

#### 4.2.2 实战:更新用户数据

**案例:更新单个用户邮箱**:

```sql
-- 更新zhangsan的邮箱(根据user_id定位)
UPDATE tb_user 
SET email='zhangsan_new@qq.com' 
WHERE user_id=1;

-- 验证更新结果
SELECT user_id, username, email FROM tb_user WHERE user_id=1;

-- 输出(email已更新):
-- +---------+----------+----------------------+
-- | user_id | username | email                |
-- +---------+----------+----------------------+
-- |       1 | zhangsan | zhangsan_new@qq.com  |
-- +---------+----------+----------------------+
```

**案例:更新多个用户状态**(批量更新):

```sql
-- 禁用lisi和wangwu用户(状态改为0)
UPDATE tb_user 
SET status=0 
WHERE user_id IN(2, 3);  ←user_id在(2,3)列表中的用户

-- 验证更新结果
SELECT user_id, username, status FROM tb_user WHERE user_id IN(2, 3);

-- 输出(status已更新为0):
-- +---------+----------+--------+
-- | user_id | username | status |
-- +---------+----------+--------+
-- |       2 | lisi     |      0 |
-- |       3 | wangwu   |      0 |
-- +---------+----------+--------+
```

**案例:更新用户多列数据**:

```sql
-- 更新zhangsan的手机号和头像(多列更新)
UPDATE tb_user 
SET phone='18800188000', avatar='http://new-avatar.com/zhangsan.jpg' 
WHERE user_id=1;

-- 验证更新结果
SELECT user_id, username, phone, avatar FROM tb_user WHERE user_id=1;

-- 输出(多列已更新):
-- +---------+----------+-------------+--------------------------------+
-- | user_id | username | phone       | avatar                         |
-- +---------+----------+-------------+--------------------------------+
-- |       1 | zhangsan | 18800188000 | http://new-avatar.com/zhangsan.jpg |
-- +---------+----------+-------------+--------------------------------+
```

---

### 4.3 删除数据(DELETE)

#### 4.3.1 DELETE语法详解

**DELETE完整语法**:

```sql
-- 删除指定行数据
DELETE FROM 表名 WHERE 条件;

-- 删除所有行数据(慎用!)
DELETE FROM 表名;  ←没有WHERE条件会删除所有数据!
```

**注意事项**:
```
⚠️ DELETE必须加WHERE条件,否则会删除表中所有数据!
建议:先SELECT查询确认要删除的数据,再DELETE删除:
SELECT * FROM tb_user WHERE user_id=4;  ←先查询确认
DELETE FROM tb_user WHERE user_id=4;   ←再删除
```

#### 4.3.2 实战:删除用户数据

**案例:删除单个用户**:

```sql
-- 删除zhaoliu用户(user_id=4)
DELETE FROM tb_user WHERE user_id=4;

-- 验证删除结果
SELECT * FROM tb_user;

-- 输出(zhaoliu消失):
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- | user_id | username | password             | email                | phone       | avatar                         | status | create_time         | update_time         |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- |       1 | zhangsan | $2a$10$abc123...     | zhangsan_new@qq.com  | 18800188000 | http://new-avatar.com/zhangsan.jpg|      1 | 2026-06-30 14:00:00 | 2026-06-30 14:10:00 |
-- |       2 | lisi     | $2a$10$def456...     | lisi@qq.com          | 13900139000 | NULL                           |      0 | 2026-06-30 14:01:00 | 2026-06-30 14:01:00 |
-- |       3 | wangwu   | $2a$10$ghi789...     | wangwu@qq.com        | 13700137000 | NULL                           |      0 | 2026-06-30 14:01:00 | 2026-06-30 14:01:00 |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
```

**案例:删除多个用户**(批量删除):

```sql
-- 删除禁用状态的用户(status=0)
DELETE FROM tb_user WHERE status=0;

-- 验证删除结果
SELECT * FROM tb_user;

-- 输出(禁用用户lisi和wangwu消失):
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- | user_id | username | password             | email                | phone       | avatar                         | status | create_time         | update_time         |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- |       1 | zhangsan | $2a$10$abc123...     | zhangsan_new@qq.com  | 18800188000 | http://new-avatar.com/zhangsan.jpg|      1 | 2026-06-30 14:00:00 | 2026-06-30 14:10:00 |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
```

---

## 第5章 DQL语句详解(数据查询)⭐核心章节

### 5.1 基础查询(SELECT)

#### 5.1.1 SELECT语法详解

**SELECT完整语法**(基础版):

```sql
-- 查询所有列(所有字段)
SELECT * FROM 表名;

-- 查询指定列(部分字段)
SELECT 列名1, 列名2 FROM 表名;

-- 查询指定列+列别名(重命名列名显示)
SELECT 列名1 AS 别名1, 列名2 AS 别名2 FROM 表名;

-- 查询去重数据(去除重复值)
SELECT DISTINCT 列名 FROM 表名;
```

#### 5.1.2 实战:查询用户数据

**案例:查询所有用户所有列**:

```sql
-- 查询所有用户所有信息(*表示所有列)
SELECT * FROM tb_user;

-- 输出(查看完整数据):
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- | user_id | username | password             | email                | phone       | avatar                         | status | create_time         | update_time         |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- |       1 | zhangsan | $2a$10$abc123...     | zhangsan_new@qq.com  | 18800188000 | http://new-avatar.com/zhangsan.jpg|      1 | 2026-06-30 14:00:00 | 2026-06-30 14:10:00 |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
```

**案例:查询指定列**(只查询需要的列,提升性能):

```sql
-- 只查询用户名和邮箱(不查询密码等敏感信息)
SELECT username, email FROM tb_user;

-- 输出:
-- +----------+----------------------+
-- | username | email                |
-- +----------+----------------------+
-- | zhangsan | zhangsan_new@qq.com  |
-- +----------+----------------------+
```

**案例:查询指定列+列别名**(重命名列名显示):

```sql
-- 查询用户名和邮箱,重命名列名(AS关键字)
SELECT username AS '用户名', email AS '邮箱地址' FROM tb_user;

-- 输出(列名显示为别名):
-- +----------+----------------------+
-- | 用户名   | 邮箱地址             |
-- +----------+----------------------+
-- | zhangsan | zhangsan_new@qq.com  |
-- +----------+----------------------+

-- 注意:AS关键字可省略
SELECT username '用户名', email '邮箱地址' FROM tb_user;  ←省略AS效果相同
```

**案例:查询去重数据**(去除重复值):

```sql
-- 重新插入数据演示去重
INSERT INTO tb_user(username, password, email, status) VALUES 
('test1', 'abc', 'test@qq.com', 1),
('test2', 'abc', 'test@qq.com', 1),
('test3', 'abc', 'test@qq.com', 1);

-- 查询所有邮箱(有重复值)
SELECT email FROM tb_user;

-- 输出(邮箱test@qq.com重复3次):
-- +----------------------+
-- | email                |
-- +----------------------+
-- | zhangsan_new@qq.com  |
-- | test@qq.com          |
-- | test@qq.com          |
-- | test@qq.com          |
-- +----------------------+

-- 查询去重邮箱(DISTINCT关键字)
SELECT DISTINCT email FROM tb_user;

-- 输出(去除重复值,只显示2个邮箱):
-- +----------------------+
-- | email                |
-- +----------------------+
-- | zhangsan_new@qq.com  |
-- | test@qq.com          |
-- +----------------------+
```

---

### 5.2 条件查询(WHERE)

#### 5.2.1 WHERE条件运算符详解

**WHERE条件运算符分类**:

```
┌─────────────────────────────────────────────────────┐
│ 比较运算符                                           │
│ ┌─────────────────────────────────────────────────┐│
│ │ =     等于                                       ││ ←→ WHERE user_id = 1
│ │ != 或 <>  不等于                                 ││ ←→ WHERE status != 0
│ │ >     大于                                       ││ ←→ WHERE price > 100
│ │ <     小于                                       ││ ←→ WHERE age < 18
│ │ >=    大于等于                                   ││ ←→ WHERE score >= 60
│ │ <=    小于等于                                   ││ ←→ WHERE age <= 60
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 逻辑运算符                                           │
│ ┌─────────────────────────────────────────────────┐│
│ │ AND   逻辑与(多个条件同时满足)                   ││ ←→ WHERE status=1 AND age>18
│ │ OR    逻辑或(多个条件满足其一)                   ││ ←→ WHERE status=1 OR status=2
│ │ NOT   逻辑非(条件取反)                           ││ ←→ WHERE NOT status=0
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 范围运算符                                           │
│ ┌─────────────────────────────────────────────────┐│
│ │ BETWEEN 值1 AND 值2  范围查询(包含边界值)        ││ ←→ WHERE age BETWEEN 18 AND 60
│ │ IN (值1,值2,...)     列表查询(值在列表中)        ││ ←→ WHERE status IN(1,2,3)
│ │ NOT IN (值1,值2,...) 不在列表中                  ││ ←→ WHERE status NOT IN(0,2)
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 模糊查询运算符                                       │
│ ┌─────────────────────────────────────────────────┐│
│ │ LIKE '模式'        模糊查询                      ││
│ │   % 通配符         匹配任意多个字符               ││ ←→ LIKE '张%'  匹配"张三"、"张小明"
│ │   _ 通配符         匹配单个字符                   ││ ←→ LIKE '张_'  匹配"张三"、"张四"(不匹配"张小明")
│ │ NOT LIKE '模式'    不匹配模式                     ││ ←→ NOT LIKE 'test%'
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ NULL判断运算符                                       │
│ ┌─────────────────────────────────────────────────┐│
│ │ IS NULL            判断值为NULL                  ││ ←→ WHERE phone IS NULL
│ │ IS NOT NULL        判断值不为NULL                 ││ ←→ WHERE phone IS NOT NULL
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

#### 5.2.2 实战:单条件查询

**案例:根据user_id查询用户**(主键查询,最快):

```sql
-- 根据user_id查询用户(主键查询,数据库自动优化)
SELECT * FROM tb_user WHERE user_id=1;

-- 输出:
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- | user_id | username | password             | email                | phone       | avatar                         | status | create_time         | update_time         |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
-- |       1 | zhangsan | $2a$10$abc123...     | zhangsan_new@qq.com  | 18800188000 | http://new-avatar.com/zhangsan.jpg|      1 | 2026-06-30 14:00:00 | 2026-06-30 14:10:00 |
-- +---------+----------+----------------------+----------------------+-------------+--------------------------------+--------+---------------------+---------------------+
```

**案例:根据status查询用户**(枚举查询):

```sql
-- 查询所有正常状态的用户(status=1)
SELECT user_id, username, email, status FROM tb_user WHERE status=1;

-- 输出:
-- +---------+----------+----------------------+--------+
-- | user_id | username | email                | status |
-- +---------+----------+----------------------+--------+
-- |       1 | zhangsan | zhangsan_new@qq.com  |      1 |
-- |       2 | test1    | test@qq.com          |      1 |
-- |       3 | test2    | test@qq.com          |      1 |
-- |       4 | test3    | test@qq.com          |      1 |
-- +---------+----------+----------------------+--------+
```

**案例:模糊查询用户名**(LIKE模糊匹配):

```sql
-- 查询用户名以"test"开头的用户
SELECT user_id, username FROM tb_user WHERE username LIKE 'test%';

-- 输出(test开头的用户):
-- +---------+----------+
-- | user_id | username |
-- +---------+----------+
-- |       2 | test1    |
-- |       3 | test2    |
-- |       4 | test3    |
-- +---------+----------+

-- 查询用户名包含"san"的用户
SELECT user_id, username FROM tb_user WHERE username LIKE '%san%';

-- 输出(包含san的用户):
-- +---------+----------+
-- | user_id | username |
-- +---------+----------+
-- |       1 | zhangsan |
-- +---------+----------+

-- 查询用户名第二个字符是"e"的用户(_匹配单个字符)
SELECT user_id, username FROM tb_user WHERE username LIKE '_e%';

-- 输出:
-- +---------+----------+
-- | user_id | username |
-- +---------+----------+
-- |       2 | test1    |  ←第二个字符是"e"
-- |       3 | test2    |  ←第二个字符是"e"
-- |       4 | test3    |  ←第二个字符是"e"
-- +---------+----------+
```

**案例:NULL值查询**(IS NULL判断):

```sql
-- 查询phone为NULL的用户
SELECT user_id, username, phone FROM tb_user WHERE phone IS NULL;

-- 输出:
-- +---------+----------+-------+
-- | user_id | username | phone |
-- +---------+----------+-------+
-- |       2 | test1    | NULL  |
-- |       3 | test2    | NULL  |
-- |       4 | test3    | NULL  |
-- +---------+----------+-------+

-- 查询phone不为NULL的用户
SELECT user_id, username, phone FROM tb_user WHERE phone IS NOT NULL;

-- 输出:
-- +---------+----------+-------------+
-- | user_id | username | phone       |
-- +---------+----------+-------------+
-- |       1 | zhangsan | 18800188000 |
-- +---------+----------+-------------+
```

#### 5.2.3 实战:多条件查询

**案例:AND逻辑与查询**(多个条件同时满足):

```sql
-- 查询状态正常且邮箱为test@qq.com的用户
SELECT user_id, username, email, status 
FROM tb_user 
WHERE status=1 AND email='test@qq.com';

-- 输出:
-- +---------+----------+-------------+--------+
-- | user_id | username | email       | status |
-- +---------+----------+-------------+--------+
-- |       2 | test1    | test@qq.com |      1 |
-- |       3 | test2    | test@qq.com |      1 |
-- |       4 | test3    | test@qq.com |      1 |
-- +---------+----------+-------------+--------+
```

**案例:OR逻辑或查询**(多个条件满足其一):

```sql
-- 查询user_id为1或username为test1的用户
SELECT user_id, username, email 
FROM tb_user 
WHERE user_id=1 OR username='test1';

-- 输出:
-- +---------+----------+----------------------+
-- | user_id | username | email                |
-- +---------+----------+----------------------+
-- |       1 | zhangsan | zhangsan_new@qq.com  |
-- |       2 | test1    | test@qq.com          |
-- +---------+----------+----------------------+
```

**案例:BETWEEN范围查询**(范围查询,包含边界值):

```sql
-- 查询user_id在2到4之间的用户(包含2和4)
SELECT user_id, username 
FROM tb_user 
WHERE user_id BETWEEN 2 AND 4;

-- 输出:
-- +---------+----------+
-- | user_id | username |
-- +---------+----------+
-- |       2 | test1    |
-- |       3 | test2    |
-- |       4 | test3    |
-- +---------+----------+

-- BETWEEN等价于:
SELECT user_id, username 
FROM tb_user 
WHERE user_id >= 2 AND user_id <= 4;  ←等价于BETWEEN 2 AND 4
```

**案例:IN列表查询**(值在列表中):

```sql
-- 查询user_id在(1,2,3)列表中的用户
SELECT user_id, username 
FROM tb_user 
WHERE user_id IN(1, 2, 3);

-- 输出:
-- +---------+----------+
-- | user_id | username |
-- +---------+----------+
-- |       1 | zhangsan |
-- |       2 | test1    |
-- |       3 | test2    |
-- +---------+----------+

-- IN等价于:
SELECT user_id, username 
FROM tb_user 
WHERE user_id=1 OR user_id=2 OR user_id=3;  ←等价于IN(1,2,3)
```

---

### 5.3 排序查询(ORDER BY)

#### 5.3.1 ORDER BY语法详解

**ORDER BY语法**:

```sql
-- 升序排序(默认,从小到大)
SELECT 列名 FROM 表名 ORDER BY 列名 ASC;  ←ASC可省略(默认升序)

-- 降序排序(从大到小)
SELECT 列名 FROM 表名 ORDER BY 列名 DESC;

-- 多列排序(先按列1排序,列1相同再按列2排序)
SELECT 列名 FROM 表名 ORDER BY 列名1 ASC, 列名2 DESC;
```

#### 5.3.2 实战:排序查询

**案例:按user_id升序排序**(默认升序):

```sql
-- 查询所有用户,按user_id升序排序(默认ASC可省略)
SELECT user_id, username, create_time 
FROM tb_user 
ORDER BY user_id;  ←默认升序(ASC可省略)

-- 输出(user_id从小到大):
-- +---------+----------+---------------------+
-- | user_id | username | create_time         |
-- +---------+----------+---------------------+
-- |       1 | zhangsan | 2026-06-30 14:00:00 |
-- |       2 | test1    | 2026-06-30 14:01:00 |
-- |       3 | test2    | 2026-06-30 14:02:00 |
-- |       4 | test3    | 2026-06-30 14:03:00 |
-- +---------+----------+---------------------+
```

**案例:按create_time降序排序**(最新用户排前面):

```sql
-- 查询所有用户,按创建时间降序排序(最新用户排前面)
SELECT user_id, username, create_time 
FROM tb_user 
ORDER BY create_time DESC;  ←降序排序

-- 输出(最新创建的用户排前面):
-- +---------+----------+---------------------+
-- | user_id | username | create_time         |
-- +---------+----------+---------------------+
-- |       4 | test3    | 2026-06-30 14:03:00 | ←最新创建
-- |       3 | test2    | 2026-06-30 14:02:00 |
-- |       2 | test1    | 2026-06-30 14:01:00 |
-- |       1 | zhangsan | 2026-06-30 14:00:00 | ←最早创建
-- +---------+----------+---------------------+
```

**案例:多列排序**(先按status排序,相同status再按create_time降序):

```sql
-- 查询所有用户,先按status升序排序,相同status再按create_time降序排序
SELECT user_id, username, status, create_time 
FROM tb_user 
ORDER BY status ASC, create_time DESC;

-- 输出(先按status分组,组内按create_time降序):
-- +---------+----------+--------+---------------------+
-- | user_id | username | status | create_time         |
-- +---------+----------+--------+---------------------+
-- |       4 | test3    |      1 | 2026-06-30 14:03:00 | ←status=1组内最新
-- |       3 | test2    |      1 | 2026-06-30 14:02:00 |
-- |       2 | test1    |      1 | 2026-06-30 14:01:00 |
-- |       1 | zhangsan |      1 | 2026-06-30 14:00:00 |
-- +---------+----------+--------+---------------------+
```

---

### 5.4 分页查询(LIMIT)

#### 5.4.1 LIMIT语法详解

**LIMIT语法**(MySQL特有,其他数据库语法不同):

```sql
-- 分页查询(显示前N条数据)
SELECT 列名 FROM 表名 LIMIT N;

-- 分页查询(跳过M条,显示N条)
SELECT 列名 FROM 表名 LIMIT M, N;

-- 分页查询(MySQL 8.0新语法,更清晰)
SELECT 列名 FROM 表名 LIMIT N OFFSET M;  ←显示N条,跳过M条
```

**分页计算公式**:
```
第1页: LIMIT 0, 10      ←跳过0条,显示10条(显示第1-10条)
第2页: LIMIT 10, 10     ←跳过10条,显示10条(显示第11-20条)
第3页: LIMIT 20, 10     ←跳过20条,显示10条(显示第21-30条)

通用公式:
第Page页: LIMIT (Page-1)*PageSize, PageSize
示例:第3页,每页10条: LIMIT (3-1)*10, 10 = LIMIT 20, 10
```

#### 5.4.2 实战:分页查询

**案例:查询前3条用户**(LIMIT N):

```sql
-- 查询前3条用户(按user_id升序)
SELECT user_id, username 
FROM tb_user 
ORDER BY user_id 
LIMIT 3;  ←只显示前3条

-- 输出:
-- +---------+----------+
-- | user_id | username |
-- +---------+----------+
-- |       1 | zhangsan |
-- |       2 | test1    |
-- |       3 | test2    |
-- +---------+----------+
```

**案例:分页查询第2页**(每页2条):

```sql
-- 查询第2页用户(每页2条,跳过前2条,显示第3-4条)
SELECT user_id, username 
FROM tb_user 
ORDER BY user_id 
LIMIT 2, 2;  ←跳过前2条,显示2条

-- 输出(第2页数据):
-- +---------+----------+
-- | user_id | username |
-- +---------+----------+
-- |       3 | test2    |
-- |       4 | test3    |
-- +---------+----------+

-- MySQL 8.0新语法(更清晰)
SELECT user_id, username 
FROM tb_user 
ORDER BY user_id 
LIMIT 2 OFFSET 2;  ←显示2条,跳过2条(效果相同)
```

---

### 5.5 聚合函数查询

#### 5.5.1 聚合函数详解

**MySQL聚合函数**(对一组数据进行统计计算):

```
┌─────────────────────────────────────────────────────┐
│ 聚合函数                                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ COUNT(列名)     统计行数(记录数量)               ││ ←→ COUNT(*)统计所有行数
│ │ COUNT(DISTINCT 列名) 统计去重行数                ││ ←→ COUNT(DISTINCT email)统计不同邮箱数量
│ │ SUM(列名)       求和(数值列总和)                 ││ ←→ SUM(price)计算商品总价格
│ │ AVG(列名)       平均值(数值列平均值)             ││ ←→ AVG(price)计算商品平均价格
│ │ MAX(列名)       最大值                           ││ ←→ MAX(price)查找最高价格
│ │ MIN(列名)       最小值                           ││ ←→ MIN(price)查找最低价格
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

#### 5.5.2 实战:聚合函数查询

**案例:统计用户总数**(COUNT):

```sql
-- 统计用户总数(COUNT(*))
SELECT COUNT(*) AS '用户总数' FROM tb_user;

-- 输出:
-- +----------+
-- | 用户总数 |
-- +----------+
-- |        4 |
-- +----------+

-- 统计不同邮箱数量(COUNT DISTINCT)
SELECT COUNT(DISTINCT email) AS '不同邮箱数量' FROM tb_user;

-- 输出(去除重复邮箱统计):
-- +--------------+
-- | 不同邮箱数量 |
-- +--------------+
-- |            2 |
-- +--------------+
```

---

### 5.6 分组查询(GROUP BY)

#### 5.6.1 GROUP BY语法详解

**GROUP BY语法**(按列分组统计):

```sql
-- 单列分组统计
SELECT 列名, 聚合函数(列名) 
FROM 表名 
GROUP BY 列名;

-- 多列分组统计
SELECT 列名1, 列名2, 聚合函数(列名) 
FROM 表名 
GROUP BY 列名1, 列名2;

-- 分组后筛选(HAVING类似WHERE,但用于分组后筛选)
SELECT 列名, 聚合函数(列名) 
FROM 表名 
GROUP BY 列名 
HAVING 聚合函数(列名) 条件;
```

**WHERE vs HAVING对比**:

| 条件类型 | WHERE | HAVING |
|----------|-------|--------|
| 执行时机 | 分组前筛选 | 分组后筛选 |
| 筛选对象 | 原始数据行 | 分组后的聚合结果 |
| 能否用聚合函数 | 不能(COUNT/SUM等) | 可以(HAVING COUNT(*)>1) |

#### 5.6.2 实战:分组查询

**案例:按status分组统计用户数量**:

```sql
-- 按status分组,统计每种状态的用户数量
SELECT status, COUNT(*) AS '用户数量' 
FROM tb_user 
GROUP BY status;

-- 输出:
-- +--------+----------+
-- | status | 用户数量 |
-- +--------+----------+
-- |      1 |        4 | ←status=1的用户有4个
-- +--------+----------+
```

---

## 第6章 多表查询详解⭐核心章节

### 6.1 多表关系分类

**数据库表关系分类**:

```
┌─────────────────────────────────────────────────────┐
│ 一对一关系(1:1)                                     │
│ ┌─────────────────────────────────────────────────┐│
│ │ 示例:用户表-用户详情表                            ││
│ │ 用户表(sys_user) ←→ 用户详情表(sys_user_detail) ││
│ │ 一个用户对应一个详情记录                          ││
│ │ 实现:外键+唯一约束                                ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 一对多关系(1:N) ←最常见                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ 示例:用户表-订单表                                ││
│ │ 用户表(sys_user) ←→ 订单表(tb_order)             ││
│ │ 一个用户可以有多个订单                            ││
│ │ 实现:多端表加外键(订单表user_id引用用户表user_id) ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 多对多关系(M:N)                                     │
│ ┌─────────────────────────────────────────────────┐│
│ │ 示例:用户表-角色表                                ││
│ │ 用户表(sys_user) ←→ 角色表(sys_role)             ││
│ │ 一个用户可以有多个角色,一个角色可以分配给多个用户 ││
│ │ 实现:创建中间关联表(sys_user_role)               ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

---

### 6.2 连接查询(JOIN)

#### 6.2.1 JOIN语法详解

**JOIN连接查询分类**:

```
┌─────────────────────────────────────────────────────┐
│ 内连接(INNER JOIN)                                  │
│ ┌─────────────────────────────────────────────────┐│
│ │ 只返回两个表都匹配的数据                          ││
│ │ SELECT 列名 FROM 表1 INNER JOIN 表2 ON 表1.列=表2.列 ││
│ │ 示例:查询有角色的用户(用户表-角色关联表-角色表)   ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 左外连接(LEFT JOIN) ←最常用                         │
│ ┌─────────────────────────────────────────────────┐│
│ │ 返回左表所有数据+右表匹配数据(右表无匹配显示NULL) ││
│ │ SELECT 列名 FROM 表1 LEFT JOIN 表2 ON 表1.列=表2.列 ││
│ │ 示例:查询所有用户及其角色(没角色的用户也显示)    ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 右外连接(RIGHT JOIN)                                │
│ ┌─────────────────────────────────────────────────┐│
│ │ 返回右表所有数据+左表匹配数据(左表无匹配显示NULL) ││
│ │ SELECT 列名 FROM 表1 RIGHT JOIN 表2 ON 表1.列=表2.列 ││
│ │ 示例:查询所有角色及其用户(没用户的角色也显示)    ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 自连接(Self JOIN)                                   │
│ ┌─────────────────────────────────────────────────┐│
│ │ 表自己连接自己(树形结构查询)                      ││
│ │ SELECT 列名 FROM 表1 AS a JOIN 表1 AS b ON a.列=b.列 ││
│ │ 示例:员工表-经理表(员工表自己连接查询员工和经理) ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

#### 6.2.2 实战:内连接查询(INNER JOIN)

**案例:查询有角色的用户**(三表内连接):

```sql
-- 查询有角色的用户信息(用户表-角色关联表-角色表)
SELECT 
    u.user_id,
    u.username,
    u.email,
    r.role_name,
    r.role_code
FROM tb_user u
INNER JOIN sys_user_role ur ON u.user_id = ur.user_id  ←用户表连接角色关联表
INNER JOIN sys_role r ON ur.role_id = r.role_id        ←角色关联表连接角色表;

-- 输出(只显示有角色的用户):
-- +---------+----------+----------------------+-----------+-----------+
-- | user_id | username | email                | role_name | role_code |
-- +---------+----------+----------------------+-----------+-----------+
-- |       1 | zhangsan | zhangsan_new@qq.com  | 管理员    | admin     |
-- |       2 | test1    | test@qq.com          | 普通用户  | user      |
-- |       3 | test2    | test@qq.com          | 普通用户  | user      |
-- |       4 | test3    | test@qq.com          | 游客      | guest     |
-- +---------+----------+----------------------+-----------+-----------+

-- 注意:test1/test2/test3是之前插入的测试数据,已分配角色
```

#### 6.2.3 实战:左外连接查询(LEFT JOIN)

**案例:查询所有用户及其角色**(左外连接,没角色的用户也显示):

```sql
-- 查询所有用户及其角色(没角色的用户也显示,role_name为NULL)
SELECT 
    u.user_id,
    u.username,
    u.email,
    r.role_name
FROM tb_user u
LEFT JOIN sys_user_role ur ON u.user_id = ur.user_id  ←用户表左连接角色关联表
LEFT JOIN sys_role r ON ur.role_id = r.role_id        ←角色关联表左连接角色表;

-- 输出(所有用户都显示,没角色的用户role_name为NULL):
-- +---------+----------+----------------------+-----------+
-- | user_id | username | email                | role_name |
-- +---------+----------+----------------------+-----------+
-- |       1 | zhangsan | zhangsan_new@qq.com  | 管理员    |
-- |       2 | test1    | test@qq.com          | 普通用户  |
-- |       3 | test2    | test@qq.com          | 普通用户  |
-- |       4 | test3    | test@qq.com          | 游客      |
-- +---------+----------+----------------------+-----------+
```

---

### 6.3 子查询(Subquery)

#### 6.3.1 子查询语法详解

**子查询定义**:一个查询嵌套在另一个查询中,外层查询使用内层查询的结果。

**子查询分类**:

```
┌─────────────────────────────────────────────────────┐
│ 单行子查询                                          │
│ ┌─────────────────────────────────────────────────┐│
│ │ 子查询返回单行单列结果                            ││
│ │ 使用单行比较运算符:=, >, <, >=, <=, !=          ││
│ │ 示例:查询user_id=1的用户订单                     ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 多行子查询                                          │
│ ┌─────────────────────────────────────────────────┐│
│ │ 子查询返回多行单列结果                            ││
│ │ 使用多行运算符:IN, NOT IN, ANY, ALL             ││
│ │ 示例:查询有订单的用户(IN子查询)                  ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 多列子查询                                          │
│ ┌─────────────────────────────────────────────────┐│
│ │ 子查询返回多行多列结果(表结构)                    ││
│ │ 使用方式:FROM子查询(当作临时表)                  ││
│ │ 示例:统计每个用户的订单数量(FROM子查询)          ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

#### 6.3.2 实战:单行子查询

**案例:查询管理员角色的用户**(单行子查询):

```sql
-- 步骤1:查询管理员角色role_id
SELECT role_id FROM sys_role WHERE role_code='admin';

-- 输出:
-- +---------+
-- | role_id |
-- +---------+
-- |       1 |
-- +---------+

-- 步骤2:查询role_id=1的用户user_id
SELECT user_id FROM sys_user_role WHERE role_id=1;

-- 输出:
-- +---------+
-- | user_id |
-- +---------+
-- |       1 |
-- +---------+

-- 步骤3:查询user_id=1的用户信息(使用子查询合并步骤)
SELECT user_id, username, email 
FROM tb_user 
WHERE user_id = (
    SELECT user_id FROM sys_user_role WHERE role_id = (
        SELECT role_id FROM sys_role WHERE role_code='admin'
    )
);  ←两层子查询嵌套

-- 输出(管理员用户zhangsan):
-- +---------+----------+----------------------+
-- | user_id | username | email                |
-- +---------+----------+----------------------+
-- |       1 | zhangsan | zhangsan_new@qq.com  |
-- +---------+----------+----------------------+
```

---

## 第7章 索引优化详解

### 7.1 索引基础概念

#### 7.1.1 什么是索引?

**索引定义**:数据库表的**目录**,类似书籍目录,加快数据查询速度。

**类比理解**:
```
书籍 ←→ 数据库表
├── 书籍目录 ←→ 索引
│   ├── 第1章 页码10  ←→ 索引项:关键字=第1章,指针=页码10
│   ├── 第2章 页码20  ←→ 索引项:关键字=第2章,指针=页码20
│   └── 第3章 页码30  ←→ 索引项:关键字=第3章,指针=页码30
└── 正文内容 ←→ 表数据
    ├── 第1章(页码10) ←→ 数据行:通过索引指针快速定位
    ├── 第2章(页码20)
    └── 第3章(页码30)

无索引查询 ←→ 从第1页翻到最后页(逐页查找,慢)
有索引查询 ←→ 查目录找到页码,直接翻到该页(快速定位,快)
```

#### 7.1.2 索引分类

**MySQL索引分类**:

```
┌─────────────────────────────────────────────────────┐
│ 主键索引(PRIMARY KEY)                               │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:唯一+非空+自动创建                          ││
│ │ 语法:PRIMARY KEY(列名)                          ││
│ │ 示例:user_id BIGINT PRIMARY KEY                 ││
│ │ 性能:最快(主键查询最快)                          ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 唯一索引(UNIQUE)                                    │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:唯一+允许NULL                               ││
│ │ 语法:UNIQUE(列名) 或 UNIQUE INDEX 索引名(列名)  ││
│ │ 示例:UNIQUE(username)                           ││
│ │ 性能:较快(唯一约束查询)                          ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 普通索引(INDEX) ←最常用                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:无约束+加速查询                             ││
│ │ 语法:INDEX 紏引名(列名)                          ││
│ │ 示例:INDEX idx_email(email)                     ││
│ │ 性能:提升查询性能                                ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 组合索引(Composite Index)                           │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:多列组合+最左前缀原则                       ││
│ │ 语法:INDEX 紏引名(列名1, 列名2)                  ││
│ │ 示例:INDEX idx_user_status(username, status)    ││
│ │ 性能:多条件查询优化                              ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 全文索引(FULLTEXT)                                  │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:文本内容搜索                                ││
│ │ 语法:FULLTEXT INDEX 紏引名(列名)                 ││
│ │ 示例:FULLTEXT INDEX idx_content(content)        ││
│ │ 性能:文章搜索优化                                ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

---

### 7.2 索引创建管理

#### 7.2.1 创建索引语法

**创建索引语法**:

```sql
-- 创建普通索引
CREATE INDEX 紏引名 ON 表名(列名);

-- 创建组合索引
CREATE INDEX 紏引名 ON 表名(列名1, 列名2);

-- 创建唯一索引
CREATE UNIQUE INDEX 紏引名 ON 表名(列名);

-- 创建表时直接创建索引(推荐)
CREATE TABLE 表名 (
    列名 数据类型,
    ...
    INDEX 紏引名(列名)  ←直接在表定义中创建索引
);
```

#### 7.2.2 实战:创建索引

**案例:给tb_user表创建邮箱索引**:

```sql
-- 创建邮箱索引(提升邮箱查询性能)
CREATE INDEX idx_email ON tb_user(email);

-- 查看表索引
SHOW INDEX FROM tb_user;

-- 输出(显示所有索引):
-- +---------+------------+--------------+--------------+-------------+-----------+
-- | Table   | Key_name   | Column_name  | Seq_in_index | Non_unique  | Index_type|
-- +---------+------------+--------------+--------------+-------------+-----------+
-- | tb_user | PRIMARY    | user_id      |            1 |           0 | BTREE     | ←主键索引
-- | tb_user | username   | username     |            1 |           0 | BTREE     | ←唯一索引
-- | tb_user | idx_email  | email        |            1 |           1 | BTREE     | ←新建索引
-- +---------+------------+--------------+--------------+-------------+-----------+
```

#### 7.2.3 删除索引

**删除索引语法**:

```sql
-- 删除索引
DROP INDEX 紏引名 ON 表名;

-- 或使用ALTER TABLE删除索引
ALTER TABLE 表名 DROP INDEX 紏引名;
```

**案例:删除邮箱索引**:

```sql
-- 删除idx_email索引
DROP INDEX idx_email ON tb_user;

-- 验证删除结果
SHOW INDEX FROM tb_user;

-- 输出(idx_email消失):
-- +---------+------------+--------------+
-- | Table   | Key_name   | Column_name  |
-- +---------+------------+--------------+
-- | tb_user | PRIMARY    | user_id      |
-- | tb_user | username   | username     |
-- +---------+------------+--------------+
```

---

### 7.3 索引使用原则

**索引使用建议**(小白避坑指南):

```
✅ 适合创建索引的场景:
1. 主键自动创建索引(必须)
2. 外键列建议创建索引(加速关联查询)
3. 经常用于WHERE条件的列(如username、email、phone)
4. 经常用于ORDER BY排序的列(如create_time)
5. 经常用于JOIN连接的列(如user_id、role_id)

❌ 不适合创建索引的场景:
1. 数据量小的表(<1000行,索引效果不明显)
2. 经常更新的列(索引维护成本高)
3. 区分度低的列(如性别、状态,只有几个值)
4. 很少用于查询的列(浪费存储空间)

⚠️ 索引使用注意事项:
1. 索引占用存储空间(每个索引都是一棵B+树)
2. 索引降低插入更新删除性能(需要维护索引结构)
3. 最左前缀原则(组合索引必须从最左列开始使用)
4. 避免索引失效(如LIKE '%abc'会使索引失效)
```

---

## 第8章 商城项目表结构设计实战

### 8.1 商城项目表结构总览

**sca-sale-demo商城项目核心表结构**:

```
┌─────────────────────────────────────────────────────┐
│ 用户权限模块                                         │
│ ┌─────────────────────────────────────────────────┐│
│ │ sys_user          用户表                         ││
│ │ sys_role          角色表                         ││
│ │ sys_user_role     用户角色关联表                 ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 商品模块                                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ pms_category      商品分类表                     ││
│ │ pms_product       商品表                         ││
│ │ pms_sku           商品SKU表                      ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ 订单模块                                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ oms_order         订单表                         ││
│ │ oms_order_item    订单详情表                     ││
│ │ oms_cart          购物车表                       ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

---

### 8.2 商品分类表设计

**pms_category商品分类表**(树形结构,三级分类):

```sql
-- 创建商品分类表(树形结构)
CREATE TABLE pms_category (
    -- 分类ID(主键,自增)
    cat_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    
    -- 分类名称
    cat_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    
    -- 父分类ID(树形结构,顶级分类parent_cid=0)
    parent_cid BIGINT DEFAULT 0 COMMENT '父分类ID(0表示顶级分类)',
    
    -- 分类层级(1一级分类,2二级分类,3三级分类)
    cat_level TINYINT DEFAULT 1 COMMENT '分类层级(1/2/3)',
    
    -- 排序(同级分类显示顺序)
    sort INT DEFAULT 0 COMMENT '排序(数字越小越靠前)',
    
    -- 是否显示(1显示,0隐藏)
    show_status TINYINT DEFAULT 1 COMMENT '是否显示(1显示,0隐藏)',
    
    -- 创建时间
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 创建父分类索引(加速树形查询)
    INDEX idx_parent_cid(parent_cid)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 插入商品分类数据(三级分类示例)
INSERT INTO pms_category(cat_name, parent_cid, cat_level, sort) VALUES
-- 一级分类
('电子产品', 0, 1, 1),
('服装鞋帽', 0, 1, 2),
('家居用品', 0, 1, 3),
-- 二级分类(电子产品子分类)
('手机', 1, 2, 1),  -- parent_cid=1(电子产品)
('电脑', 1, 2, 2),  -- parent_cid=1(电子产品)
('平板', 1, 2, 3),  -- parent_cid=1(电子产品)
-- 三级分类(手机子分类)
('智能手机', 4, 3, 1),  -- parent_cid=4(手机)
('老人机', 4, 3, 2);   -- parent_cid=4(手机)

-- 查询分类树形结构
SELECT cat_id, cat_name, parent_cid, cat_level 
FROM pms_category 
ORDER BY cat_level, parent_cid, sort;

-- 输出:
-- +--------+------------+------------+-----------+
-- | cat_id | cat_name   | parent_cid | cat_level |
-- +--------+------------+------------+-----------+
-- |      1 | 电子产品   |          0 |         1 | ←一级分类
-- |      2 | 服装鞋帽   |          0 |         1 |
-- |      3 | 家居用品   |          0 |         1 |
-- |      4 | 手机       |          1 |         2 | ←二级分类(parent_cid=1)
-- |      5 | 电脑       |          1 |         2 |
-- |      6 | 平板       |          1 |         2 |
-- |      7 | 智能手机   |          4 |         3 | ←三级分类(parent_cid=4)
-- |      8 | 老人机     |          4 |         3 |
-- +--------+------------+------------+-----------+
```

---

### 8.3 商品表设计

**pms_product商品表**(核心业务表):

```sql
-- 创建商品表
CREATE TABLE pms_product (
    -- 商品ID(主键,自增)
    product_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID',
    
    -- 分类ID(外键,引用pms_category.cat_id)
    cat_id BIGINT NOT NULL COMMENT '分类ID',
    
    -- 商品名称
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    
    -- 商品简介
    product_desc VARCHAR(500) COMMENT '商品简介',
    
    -- 商品价格(定点数,金融数据必须DECIMAL)
    price DECIMAL(10,2) NOT NULL COMMENT '商品价格(10位数,2位小数)',
    
    -- 商品库存
    stock INT DEFAULT 0 COMMENT '商品库存',
    
    -- 商品图片URL
    image_url VARCHAR(200) COMMENT '商品主图URL',
    
    -- 商品状态(1上架,0下架,2删除)
    status TINYINT DEFAULT 1 COMMENT '商品状态(1上架,0下架)',
    
    -- 销量
    sales INT DEFAULT 0 COMMENT '销量',
    
    -- 创建时间
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 更新时间
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 外键约束(引用分类表)
    FOREIGN KEY(cat_id) REFERENCES pms_category(cat_id),
    
    -- 创建分类索引(加速分类查询)
    INDEX idx_cat_id(cat_id),
    
    -- 创建状态索引(加速上架商品查询)
    INDEX idx_status(status),
    
    -- 创建销量索引(加速销量排序)
    INDEX idx_sales(sales)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 插入商品数据
INSERT INTO pms_product(cat_id, product_name, product_desc, price, stock, image_url, status) VALUES
(7, 'iPhone 15 Pro', '苹果最新旗舰手机,钛合金边框', 7999.00, 100, 'http://image.com/iphone15.jpg', 1),
(7, '华为Mate 60 Pro', '华为旗舰手机,麒麟9000S芯片', 6999.00, 50, 'http://image.com/mate60.jpg', 1),
(8, '诺基亚老人机', '老人专用手机,大字体大音量', 299.00, 200, 'http://image.com/nokia.jpg', 1);

-- 查询商品数据
SELECT product_id, product_name, price, stock, status 
FROM pms_product 
WHERE status=1 
ORDER BY sales DESC;

-- 输出(上架商品按销量降序):
-- +------------+----------------+----------+-------+--------+
-- | product_id | product_name   | price    | stock | status |
-- +------------+----------------+----------+-------+--------+
-- |          1 | iPhone 15 Pro  |  7999.00 |   100 |      1 |
-- |          2 | 华为Mate 60 Pro|  6999.00 |    50 |      1 |
-- |          3 | 诺基亚老人机   |   299.00 |   200 |      1 |
-- +------------+----------------+----------+-------+--------+
```

---

### 8.4 订单表设计

**oms_order订单表**(核心业务表):

```sql
-- 创建订单表
CREATE TABLE oms_order (
    -- 订单ID(主键,自增)
    order_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    
    -- 订单号(唯一,业务使用)
    order_sn VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
    
    -- 用户ID(外键,引用sys_user.user_id)
    user_id BIGINT NOT NULL COMMENT '用户ID',
    
    -- 订单总金额
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    
    -- 支付金额(实付金额)
    pay_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    
    -- 订单状态(0待支付,1已支付,2已发货,3已完成,4已取消,5已退款)
    order_status TINYINT DEFAULT 0 COMMENT '订单状态',
    
    -- 支付状态(0未支付,1已支付)
    pay_status TINYINT DEFAULT 0 COMMENT '支付状态',
    
    -- 收货地址
    receiver_address VARCHAR(200) COMMENT '收货地址',
    
    -- 收货人姓名
    receiver_name VARCHAR(50) COMMENT '收货人',
    
    -- 收货人手机
    receiver_phone VARCHAR(20) COMMENT '收货人手机',
    
    -- 创建时间(下单时间)
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    
    -- 支付时间
    pay_time DATETIME COMMENT '支付时间',
    
    -- 发货时间
    delivery_time DATETIME COMMENT '发货时间',
    
    -- 更新时间
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    -- 外键约束(引用用户表)
    FOREIGN KEY(user_id) REFERENCES tb_user(user_id),
    
    -- 创建用户索引(加速用户订单查询)
    INDEX idx_user_id(user_id),
    
    -- 创建订单状态索引(加速订单状态查询)
    INDEX idx_order_status(order_status)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 创建订单详情表
CREATE TABLE oms_order_item (
    -- 订单详情ID(主键,自增)
    item_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单详情ID',
    
    -- 订单ID(外键,引用oms_order.order_id)
    order_id BIGINT NOT NULL COMMENT '订单ID',
    
    -- 商品ID(外键,引用pms_product.product_id)
    product_id BIGINT NOT NULL COMMENT '商品ID',
    
    -- 商品名称(冗余字段,避免关联查询)
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    
    -- 商品价格(下单时价格)
    product_price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    
    -- 购买数量
    quantity INT NOT NULL COMMENT '购买数量',
    
    -- 小计金额(价格*数量)
    item_amount DECIMAL(10,2) NOT NULL COMMENT '小计金额',
    
    -- 创建时间
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    -- 外键约束
    FOREIGN KEY(order_id) REFERENCES oms_order(order_id),
    FOREIGN KEY(product_id) REFERENCES pms_product(product_id),
    
    -- 创建订单索引
    INDEX idx_order_id(order_id),
    
    -- 创建商品索引
    INDEX idx_product_id(product_id)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';
```

---

## 第9章 事务控制详解

### 9.1 事务基础概念

#### 9.1.1 什么是事务?

**事务定义**:一组SQL操作组成的一个**逻辑工作单元**,要么全部成功,要么全部失败。

**类比理解**:
```
银行转账场景(经典事务案例):
┌─────────────────────────────────────────────────────┐
│ 张三账户转1000元给李四账户                          │
│ ┌─────────────────────────────────────────────────┐│
│ │ 操作1:张三账户余额-1000元                        ││
│ │ 操作2:李四账户余额+1000元                        ││
│ └─────────────────────────────────────────────────┘│
│                                                     │
│ ❌ 如果操作1成功,操作2失败:                        │
│    张三少了1000元,李四没收到钱 ←→ 银行数据错误!    │
│                                                     │
│ ✅ 使用事务保证:                                   │
│    操作1和操作2要么都成功,要么都失败               │
│    操作2失败时,操作1自动回滚 ←→ 数据一致性保证!   │
└─────────────────────────────────────────────────────┘
```

#### 9.1.2 事务ACID特性

**事务四大特性(ACID)**:

```
┌─────────────────────────────────────────────────────┐
│ A - Atomicity(原子性)                               │
│ ┌─────────────────────────────────────────────────┐│
│ │ 事务是不可分割的工作单元,要么全部成功,要么全部失败 ││
│ │ 示例:转账事务,扣款和加款要么都成功,要么都失败     ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ C - Consistency(一致性)                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ 事务执行前后,数据库数据保持一致性状态             ││
│ │ 示例:转账前后,张三+李四总余额不变                 ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ I - Isolation(隔离性)                               │
│ ┌─────────────────────────────────────────────────┐│
│ │ 多个事务并发执行时,事务之间相互隔离,互不干扰       ││
│ │ 示例:张三转账和李四转账同时进行,互不影响          ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ D - Durability(持久性)                              │
│ ┌─────────────────────────────────────────────────┐│
│ │ 事务提交后,数据永久保存,即使系统崩溃也不丢失       ││
│ │ 示例:转账成功后,即使银行系统崩溃,转账记录不丢失   ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

---

### 9.2 事务控制语句

#### 9.2.1 事务控制语法

**MySQL事务控制语句**:

```sql
-- 开启事务(显式开启事务)
START TRANSACTION;  -- 或 BEGIN;

-- 提交事务(事务成功执行,永久保存)
COMMIT;

-- 回滚事务(事务执行失败,撤销所有操作)
ROLLBACK;

-- 设置保存点(部分回滚,回滚到保存点)
SAVEPOINT 保存点名称;

-- 回滚到保存点
ROLLBACK TO SAVEPOINT 保存点名称;
```

#### 9.2.2 实战:转账事务演示

**案例:银行转账事务**(张三转1000元给李四):

```sql
-- 创建账户表(演示事务)
CREATE TABLE bank_account (
    account_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '账户ID',
    account_name VARCHAR(50) NOT NULL COMMENT '账户名',
    balance DECIMAL(10,2) NOT NULL COMMENT '余额'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='银行账户表';

-- 插入账户数据(张三10000元,李四5000元)
INSERT INTO bank_account(account_name, balance) VALUES
('张三', 10000.00),
('李四', 5000.00);

-- 查看初始余额
SELECT account_name, balance FROM bank_account;

-- 输出:
-- +-------------+----------+
-- | account_name| balance  |
-- +-------------+----------+
-- | 张三        | 10000.00 |
-- | 李四        |  5000.00 |
-- +-------------+----------+

-- 开启转账事务
START TRANSACTION;  ←开启事务

-- 操作1:张三账户扣款1000元
UPDATE bank_account SET balance=balance-1000 WHERE account_name='张三';

-- 操作2:李四账户加款1000元
UPDATE bank_account SET balance=balance+1000 WHERE account_name='李四';

-- 查看事务执行中间状态(事务未提交,其他用户看不到这个中间状态)
SELECT account_name, balance FROM bank_account;

-- 输出:
-- +-------------+----------+
-- | account_name| balance  |
-- +-------------+----------+
-- | 张三        |  9000.00 | ←张三余额减少1000
-- | 李四        |  6000.00 | ←李四余额增加1000
-- +-------------+----------+

-- 提交事务(转账成功,永久保存)
COMMIT;  ←提交事务,数据永久保存

-- 或回滚事务(转账失败,撤销所有操作)
ROLLBACK;  ←回滚事务,余额恢复原值
```

**小白避坑指南**:
```
⚠️ MySQL默认自动提交(autocommit=1):
每条SQL语句自动提交,相当于每条SQL语句都是独立事务

关闭自动提交(手动控制事务):
SET autocommit=0;  ←关闭自动提交,需要手动COMMIT/ROLLBACK

开启自动提交(恢复默认):
SET autocommit=1;  ←开启自动提交,每条SQL自动提交

查看自动提交状态:
SHOW VARIABLES LIKE 'autocommit';

-- 输出:
-- +---------------+-------+
-- | Variable_name | Value |
-- +---------------+-------+
-- | autocommit    | ON    | ←默认开启自动提交
-- +---------------+-------+
```

---

## 第10章 小白避坑指南

### 10.1 SQL语句常见错误

**错误1:忘记WHERE条件,更新删除所有数据**:

```sql
-- ❌ 错误示例:忘记WHERE条件,更新所有用户状态
UPDATE tb_user SET status=0;  ←所有用户状态都变为0!

-- ✅ 正确做法:先查询确认,再更新
SELECT * FROM tb_user WHERE user_id=1;  ←先查询确认要更新的数据
UPDATE tb_user SET status=0 WHERE user_id=1;  ←再更新(加WHERE条件)
```

**错误2:数据类型不匹配**:

```sql
-- ❌ 错误示例:字符串插入数值列
INSERT INTO tb_user(username, password, status) VALUES('test', 'abc', '1');  ←status是TINYINT数值类型,'1'字符串会报错

-- ✅ 正确做法:数值类型不用引号
INSERT INTO tb_user(username, password, status) VALUES('test', 'abc', 1);  ←status数值不用引号
```

**错误3:外键约束冲突**:

```sql
-- ❌ 错误示例:插入订单详情时,商品ID不存在
INSERT INTO oms_order_item(order_id, product_id, product_name, product_price, quantity, item_amount)
VALUES(1, 999, '不存在商品', 100.00, 1, 100.00);  ←product_id=999不存在,外键约束报错

-- ✅ 正确做法:先查询商品ID是否存在
SELECT product_id FROM pms_product WHERE product_id=999;  ←查询商品是否存在
-- Empty set ←商品不存在,不能插入订单详情
```

---

### 10.2 性能优化建议

**优化1:避免查询所有列(*)**:

```sql
-- ❌ 性能差:查询所有列(浪费资源)
SELECT * FROM tb_user WHERE username='zhangsan';  ←查询所有列,包括password等不需要的列

-- ✅ 性能好:只查询需要的列
SELECT user_id, username, email FROM tb_user WHERE username='zhangsan';  ←只查询3列,节省资源
```

**优化2:使用索引加速查询**:

```sql
-- ❌ 性能差:无索引查询(username无索引)
SELECT * FROM tb_user WHERE email='zhangsan@qq.com';  ←email无索引,全表扫描慢

-- ✅ 性能好:使用索引查询
CREATE INDEX idx_email ON tb_user(email);  ←创建email索引
SELECT * FROM tb_user WHERE email='zhangsan@qq.com';  ←使用索引查询快
```

**优化3:使用LIMIT分页**:

```sql
-- ❌ 性能差:查询所有数据(数据量大时慢)
SELECT * FROM tb_user;  ←查询所有数据,数据量大时慢

-- ✅ 性能好:分页查询
SELECT * FROM tb_user LIMIT 0, 10;  ←只查询第1页10条数据快
```

---

## 附录:SQL语句速查表

### DDL语句速查表

| 操作 | 语法 | 示例 |
|------|------|------|
| 创建数据库 | `CREATE DATABASE 数据库名` | `CREATE DATABASE sca_sale DEFAULT CHARSET utf8mb4` |
| 查看数据库 | `SHOW DATABASES` | `SHOW DATABASES` |
| 删除数据库 | `DROP DATABASE 数据库名` | `DROP DATABASE IF EXISTS sca_sale` |
| 切换数据库 | `USE 数据库名` | `USE sca_sale` |
| 创建表 | `CREATE TABLE 表名(列定义)` | `CREATE TABLE sys_user(...)` |
| 查看表结构 | `DESC 表名` | `DESC sys_user` |
| 删除表 | `DROP TABLE 表名` | `DROP TABLE IF EXISTS sys_user` |
| 添加列 | `ALTER TABLE 表名 ADD COLUMN 列名 类型` | `ALTER TABLE sys_user ADD COLUMN avatar VARCHAR(200)` |
| 修改列 | `ALTER TABLE 表名 MODIFY COLUMN 列名 新类型` | `ALTER TABLE sys_user MODIFY COLUMN username VARCHAR(100)` |
| 删除列 | `ALTER TABLE 表名 DROP COLUMN 列名` | `ALTER TABLE sys_user DROP COLUMN gender` |
| 创建索引 | `CREATE INDEX 紏引名 ON 表名(列名)` | `CREATE INDEX idx_email ON sys_user(email)` |
| 删除索引 | `DROP INDEX 紏引名 ON 表名` | `DROP INDEX idx_email ON sys_user` |

### DML语句速查表

| 操作 | 语法 | 示例 |
|------|------|------|
| 插入单行 | `INSERT INTO 表名(列名) VALUES(值)` | `INSERT INTO sys_user(username, password) VALUES('zhangsan', 'abc')` |
| 插入多行 | `INSERT INTO 表名(列名) VALUES(值1),(值2)` | `INSERT INTO sys_user(username, password) VALUES('user1','abc'),('user2','def')` |
| 更新数据 | `UPDATE 表名 SET 列名=新值 WHERE 条件` | `UPDATE sys_user SET email='new@qq.com' WHERE user_id=1` |
| 删除数据 | `DELETE FROM 表名 WHERE 条件` | `DELETE FROM sys_user WHERE user_id=1` |
| 清空表 | `TRUNCATE TABLE 表名` | `TRUNCATE TABLE sys_user` |

### DQL语句速查表

| 操作 | 语法 | 示例 |
|------|------|------|
| 查询所有列 | `SELECT * FROM 表名` | `SELECT * FROM sys_user` |
| 查询指定列 | `SELECT 列名 FROM 表名` | `SELECT username, email FROM sys_user` |
| 条件查询 | `SELECT 列名 FROM 表名 WHERE 条件` | `SELECT * FROM sys_user WHERE status=1` |
| 模糊查询 | `SELECT 列名 FROM 表名 WHERE 列名 LIKE '模式'` | `SELECT * FROM sys_user WHERE username LIKE '张%'` |
| 排序查询 | `SELECT 列名 FROM 表名 ORDER BY 列名 ASC/DESC` | `SELECT * FROM sys_user ORDER BY create_time DESC` |
| 分页查询 | `SELECT 列名 FROM 表名 LIMIT M, N` | `SELECT * FROM sys_user LIMIT 0, 10` |
| 聚合函数 | `SELECT COUNT(*) FROM 表名` | `SELECT COUNT(*) AS '总数' FROM sys_user` |
| 分组查询 | `SELECT 列名, 聚合函数 FROM 表名 GROUP BY 列名` | `SELECT status, COUNT(*) FROM sys_user GROUP BY status` |
| 内连接 | `SELECT 列名 FROM 表1 INNER JOIN 表2 ON 条件` | `SELECT u.username, r.role_name FROM sys_user u INNER JOIN sys_user_role ur ON u.user_id=ur.user_id` |
| 左外连接 | `SELECT 列名 FROM 表1 LEFT JOIN 表2 ON 条件` | `SELECT u.username, r.role_name FROM sys_user u LEFT JOIN sys_user_role ur ON u.user_id=ur.user_id` |

---

## 总结与下一册预告

### 本册学习要点总结

老爹通过本册学习已经掌握:
- ✅ **数据库基础概念**:数据库定义、表结构、SQL语句分类
- ✅ **DDL语句**:创建数据库、创建表、修改表结构、创建索引
- ✅ **DML语句**:插入数据、更新数据、删除数据
- ✅ **DQL语句**:查询数据、条件查询、排序查询、分页查询、聚合函数、分组查询
- ✅ **多表查询**:内连接、左外连接、子查询
- ✅ **索引优化**:索引概念、索引创建、索引使用原则
- ✅ **事务控制**:事务ACID特性、事务提交回滚
- ✅ **实战应用**:商城项目表结构设计(用户表、角色表、商品表、订单表)

---

### 下一册预告:第5册 MyBatisPlus持久层

**第5册将学习**:
- MyBatisPlus基础概念(ORM框架、持久层作用)
- MyBatisPlus配置(依赖引入、数据库连接、实体类映射)
- CRUD操作详解(BaseMapper方法、自定义SQL)
- 条件构造器(QueryWrapper、LambdaQueryWrapper)
- 分页查询实现(Page对象、分页插件)
- 多表关联查询(@TableField注解、一对一/一对多查询)
- 事务管理(@Transactional注解)

**学习建议**:
1. **先验证本册MySQL知识**:使用Navicat执行本册所有SQL语句,验证表结构和数据
2. **理解项目表结构**:查看sca-sale-demo项目SQL脚本,理解实际项目表结构设计
3. **练习SQL语句**:多写SQL查询语句,熟能生巧

---

**老爹,第4册MySQL数据库基础已完美完成!**

**数据库知识是Java后端开发核心技能,掌握SQL语句编写是基本功!**

**下一册将学习MyBatisPlus持久层框架,用Java代码操作数据库!**

**是否继续编写第5册MyBatisPlus持久层?** 😊