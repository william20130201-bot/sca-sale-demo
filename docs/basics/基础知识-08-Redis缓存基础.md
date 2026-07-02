# 基础知识-08-Redis缓存基础

> **学习目标**：理解缓存提升性能原理，掌握Redis缓存热点数据技能
> **适用人群**：零基础小白老爹，每行代码都有详细注解
> **学习时长**：建议1天（理解缓存原理 + 掌握Redis基础操作）
> **前置知识**：第4册MySQL数据库基础、第5册MyBatisPlus持久层

---

## 📖 本章导读

### 为什么学习Redis缓存？

**传统数据库查询性能瓶颈**：
```
用户请求 → Java后端 → MySQL数据库查询 → 返回数据
                    ↑
                  性能瓶颈
                  （磁盘IO慢、复杂查询慢、并发查询慢）
```

**传统方案痛点**：
- **痛点1：数据库查询慢**：复杂SQL查询需要100ms~1s
- **痛点2：并发压力大**：1000个用户并发查询，MySQL扛不住
- **痛点3：响应体验差**：用户等待1s以上，体验很差

**Redis缓存解决方案**：
```
用户请求 → Java后端 → Redis缓存查询（内存超快，1ms）
                    ↓（缓存未命中）
                 MySQL数据库查询（磁盘慢）
                    ↓（查询结果存入缓存）
                 返回数据（下次查询直接从缓存返回）
```

**Redis缓存优势**：
- **优势1：查询速度超快**：内存缓存，查询速度1ms（比MySQL快100倍）
- **优势2：减轻数据库压力**：热点数据缓存在Redis，MySQL压力减少80%
- **优势3：提升用户体验**：响应时间从1s降到10ms，体验飞快

---

## 第1章：Redis基础概念

### 1.1 缓存定义与作用

#### 缓存定义

**缓存（Cache）**：将数据临时存储在高速存储介质中，加速数据访问的技术。

**小白类比**：**图书馆热门书架**
```
图书馆传统借书流程：
学生 → 图书馆书库（百万册书） → 找书（慢，需要10分钟）
      ↓
    书库管理员 → 仓库找书 → 借书登记 → 返回书籍

图书馆缓存方案：
学生 → 热门书架（畅销书100本） → 找书（快，只需要1分钟）
      ↓
    热门书架管理员 → 直接拿书 → 借书登记 → 返回书籍

类比对应关系：
├── 图书馆书库 ←→ MySQL数据库（百万条数据，查询慢）
├── 热门书架 ←→ Redis缓存（热点数据，查询快）
├── 学生 ←→ 用户请求
├── 热门书 ←→ 热点数据（频繁查询的数据）
└── 书库管理员 ←→ MySQL数据库查询
```

#### 缓存核心作用

**作用1：加速数据访问**
- 磁盘IO慢：MySQL数据库存储在磁盘，查询需要磁盘IO（慢）
- 内存IO快：Redis缓存存储在内存，查询不需要磁盘IO（快）
- 性能提升：Redis查询速度比MySQL快100倍（1ms vs 100ms）

**作用2：减轻数据库压力**
- 传统方案：每次查询都访问MySQL数据库
- 缓存方案：热点数据缓存在Redis，减少MySQL查询次数80%
- 数据库压力减轻：MySQL不再承担全部查询压力

**作用3：提升用户体验**
- 传统方案：用户等待数据库查询，响应时间1s~3s
- 缓存方案：用户直接从缓存获取数据，响应时间10ms~50ms
- 用户体验提升：页面加载飞快，用户满意度提升

---

### 1.2 Redis定义与特点

#### Redis定义

**Redis（Remote Dictionary Server）**：远程字典服务器，基于内存的高性能键值对数据库。

**小白类比**：**图书馆热门书架智能管理系统**
```
Redis ←→ 图书馆热门书架智能管理系统

├── 键Key ←→ 书名《Java编程思想》
├── 值Value ←→ 书籍内容（完整书籍信息）
├── 内存存储 ←→ 热门书架（书架空间有限，只存畅销书）
├── 持久化 ←→ 定期抄录书单（书架书籍信息备份到书库）
└── 键值对存储 ←→ 书名→书籍信息（一本书一条记录）

核心特点：
├── 内存存储：数据存储在内存（查询超快）
├── 键值对结构：Key-Value结构（简单高效）
├── 多数据类型：String/Hash/List/Set/ZSet（丰富数据类型）
└── 持久化：内存数据定期保存到磁盘（防止数据丢失）
```

#### Redis核心特点

**特点1：内存存储（高性能）**
- 内存IO速度：内存读写速度是磁盘的100倍
- Redis查询速度：1ms~10ms（MySQL查询速度100ms~1s）
- 性能提升：Redis查询速度比MySQL快100倍

**特点2：键值对结构（简单高效）**
- 键Key：唯一标识数据（例如：user:1001）
- 值Value：存储数据内容（例如：用户信息JSON）
- 键值对查询：根据Key直接定位Value（不需要复杂SQL）

**特点3：多数据类型支持**
- String类型：存储字符串、数值（例如：用户Token）
- Hash类型：存储对象属性（例如：用户信息）
- List类型：存储列表数据（例如：商品列表）
- Set类型：存储集合数据（例如：用户关注列表）
- ZSet类型：存储有序集合（例如：排行榜）

**特点4：持久化机制**
- RDB持久化：定期将内存数据保存到磁盘（防止数据丢失）
- AOF持久化：记录所有写操作日志（数据恢复更完整）
- 持久化作用：Redis重启后恢复数据（防止缓存数据丢失）

---

### 1.3 Redis vs MySQL对比

#### Redis与MySQL对比表

| 对比维度 | Redis缓存 | MySQL数据库 |
|---------|----------|-----------|
| **存储介质** | 内存（RAM） | 磁盘（Disk） |
| **查询速度** | 1ms~10ms（超快） | 100ms~1s（慢） |
| **数据结构** | 键值对Key-Value | 关系型表结构 |
| **数据类型** | String/Hash/List/Set/ZSet | 表/行/列 |
| **查询语言** | Redis命令（GET/SET） | SQL语句（SELECT） |
| **数据持久化** | RDB/AOF持久化 | 磁盘永久存储 |
| **数据容量** | 内存容量有限（GB级别） | 磁盘容量大（TB级别） |
| **适用场景** | 热点数据缓存、会话存储 | 核心数据持久存储 |
| **数据一致性** | 缓存与数据库可能不一致 | 数据强一致性 |

#### Redis与MySQL分工协作

**分工协作模式**：
```
┌─────────────────────────────────────────────────┐
│               用户请求                            │
└─────────────────┬───────────────────────────────┘
                  │
┌─────────────────▼───────────────────────────────┐
│               Java后端                            │
└─────────────────┬───────────────────────────────┘
                  │
     ┌────────────▼────────────┐
     │   Redis缓存查询（快）     │ ← 第一步：查询缓存
     │   user:1001 → 用户信息    │   （1ms）
     └────────────┬────────────┘
                  │
     缓存未命中？ ↓（缓存没有数据）
     ┌────────────▼────────────┐
     │   MySQL数据库查询（慢）   │ ← 第二步：查询数据库
     │   SELECT * FROM user     │   （100ms）
     │   WHERE user_id=1001     │
     └────────────┬────────────┘
                  │
     ┌────────────▼────────────┐
     │   查询结果存入Redis缓存   │ ← 第三步：缓存数据
     │   SET user:1001 用户信息  │   （下次查询直接从缓存返回）
     └────────────┬────────────┘
                  │
┌─────────────────▼───────────────────────────────┐
│               返回数据给用户                      │
└─────────────────────────────────────────────────┘

Redis缓存职责：
├── 存储热点数据（频繁查询的数据）
├── 加速数据访问（查询速度1ms）
└── 减轻MySQL压力（减少80%查询）

MySQL数据库职责：
├── 存储核心数据（永久存储）
├── 数据强一致性（事务ACID）
└── 复杂查询支持（JOIN连接、子查询）
```

---

### 1.4 Redis应用场景

#### Redis典型应用场景

**场景1：热点数据缓存**
- 商品信息缓存：热门商品信息缓存在Redis（减少MySQL查询）
- 用户信息缓存：登录用户信息缓存在Redis（加速用户信息查询）
- 新闻资讯缓存：热门新闻缓存在Redis（减少数据库压力）

**场景2：会话Session存储**
- 用户登录状态：用户Token缓存在Redis（分布式Session）
- 用户购物车：购物车数据缓存在Redis（跨服务器购物车）
- 用户浏览历史：浏览历史缓存在Redis（跨设备浏览历史）

**场景3：排行榜系统**
- 商品销量排行：使用ZSet有序集合存储销量排行
- 用户积分排行：使用ZSet存储积分排行榜
- 游戏分数排行：使用ZSet存储游戏排行榜

**场景4：计数器系统**
- 文章点赞数：使用String计数器记录点赞数
- 视频播放量：使用String计数器记录播放量
- 商品浏览量：使用String计数器记录浏览量

**场景5：分布式锁**
- 秒杀抢购锁：使用Redis分布式锁防止超卖
- 库存扣减锁：使用Redis锁保证库存一致性
- 订单创建锁：使用Redis锁防止订单重复创建

---

## 第2章：Redis安装与配置

### 2.1 Redis安装验证

#### 老爹电脑Redis安装状态

**Redis安装状态检查**：
```bash
# 老爹电脑Redis版本（Redis 6.2.14 Windows移植版）
# 注意：老爹电脑Redis未安装，需要安装Redis 6.2.14 Windows移植版

# Redis Windows版下载地址
# https://github.com/tporadowski/redis/releases

# Redis安装路径（建议）
# D:\DevelopmentTools\Redis-6.2.14
```

#### Redis安装步骤详解

**步骤1：下载Redis Windows版**
```
打开GitHub下载页面：
https://github.com/tporadowski/redis/releases

下载Redis-x64-6.2.14.msi安装包（推荐）
或下载Redis-x64-6.2.14.zip解压版

推荐选择.msi安装包（自动配置环境变量）
```

**步骤2：安装Redis**
```
双击Redis-x64-6.2.14.msi安装包

安装向导步骤：
├── 点击"Next"下一步
├── 选择安装路径：D:\DevelopmentTools\Redis-6.2.14（推荐）
├── 勾选"Add Redis to PATH"（添加到环境变量，重要！）
├── 勾选"Install Redis as Windows Service"（安装为Windows服务）
├── 点击"Install"安装
└── 点击"Finish"完成安装
```

**步骤3：验证Redis安装**
```bash
# 打开命令提示符（Win+R输入cmd回车）

# 验证Redis版本
redis-server --version
# 输出：Redis server v=6.2.14 sha=00000000:0 malloc=jemalloc-5.2.1 bits=64 build=a0c6e55e19196a1e

# 验证Redis客户端连接
redis-cli ping
# 输出：PONG（Redis服务正常）

# 注意：如果命令报错"redis-server不是内部或外部命令"
# 原因：Redis未添加到环境变量PATH
# 解决：重启命令提示符或手动添加环境变量
```

---

### 2.2 Redis启动与停止

#### Redis服务启动方式

**方式1：Windows服务启动（推荐）**
```bash
# 查看Redis服务状态
net start | findstr Redis

# 启动Redis服务
net start Redis

# 停止Redis服务
net stop Redis

# 注意：安装Redis时勾选"Install Redis as Windows Service"
# Redis会自动安装为Windows服务，开机自动启动
```

**方式2：命令行启动**
```bash
# 进入Redis安装目录
cd D:\DevelopmentTools\Redis-6.2.14

# 启动Redis服务器
redis-server.exe redis.windows.conf

# 输出：
[12345] 01 Jan 12:00:00.000 # Server started
[12345] 01 Jan 12:00:00.000 * Ready to accept connections

# 注意：这种方式需要手动启动Redis服务器
# 每次使用Redis前需要执行redis-server.exe启动
```

#### Redis客户端连接

**Redis客户端连接方式**：
```bash
# 打开Redis客户端
redis-cli

# 连接本地Redis服务器（默认127.0.0.1:6379）
127.0.0.1:6379>

# 验证Redis连接（PING命令）
127.0.0.1:6379> ping
PONG  ← Redis服务正常

# 退出Redis客户端
127.0.0.1:6379> exit
```

---

### 2.3 Redis配置详解

#### redis.windows.conf核心配置

**配置文件位置**：
```
配置文件路径：D:\DevelopmentTools\Redis-6.2.14\redis.windows.conf
```

**核心配置详解**：
```conf
# 绑定IP地址（默认绑定本地）
bind 127.0.0.1
# 解释：绑定本地IP地址，只能本地访问Redis
# 生产环境：bind 0.0.0.0（允许所有IP访问，需配合密码认证）

# 端口号（默认6379）
port 6379
# 解释：Redis服务端口号，默认6379
# 客户端连接：redis-cli -h 127.0.0.1 -p 6379

# 密码认证（默认无密码）
# requirepass yourpassword
# 解释：设置Redis密码（生产环境必须设置密码！）
# 客户端连接：redis-cli -a yourpassword

# 数据库数量（默认16个数据库）
databases 16
# 解释：Redis有16个数据库（0~15），默认使用数据库0
# 切换数据库：SELECT 1（切换到数据库1）

# RDB持久化配置
save 900 1     # 900秒内有1个写操作则保存
save 300 10    # 300秒内有10个写操作则保存
save 60 10000  # 60秒内有10000个写操作则保存
# 解释：RDB快照持久化配置，定期将内存数据保存到磁盘

# RDB快照文件名
dbfilename dump.rdb
# 解释：RDB持久化文件名，默认dump.rdb

# RDB快照保存路径
dir ./
# 解释：RDB持久化文件保存路径，默认Redis安装目录

# AOF持久化配置
appendonly no
# 解释：AOF持久化开关，默认关闭（no）
# 开启AOF：appendonly yes（记录所有写操作日志）

# AOF日志文件名
appendfilename "appendonly.aof"
# 解释：AOF持久化文件名，默认appendonly.aof

# 最大内存限制
# maxmemory 1gb
# 解释：设置Redis最大内存使用量（生产环境必须设置！）
# 超过最大内存：根据淘汰策略删除旧数据
```

---

### 2.4 Redis客户端工具

#### Redis命令行客户端redis-cli

**redis-cli基本操作**：
```bash
# 连接Redis服务器
redis-cli

# 连接指定IP和端口
redis-cli -h 127.0.0.1 -p 6379

# 连接带密码的Redis服务器
redis-cli -h 127.0.0.1 -p 6379 -a yourpassword

# 执行Redis命令（在客户端内）
127.0.0.1:6379> set user:1001 "张三"  ← 设置键值对
OK

127.0.0.1:6379> get user:1001  ← 查询键值对
"张三"

127.0.0.1:6379> del user:1001  ← 删除键值对
(integer) 1

127.0.0.1:6379> keys *  ← 查询所有键
1) "user:1001"
2) "product:2001"
```

#### Redis图形化管理工具

**推荐工具：Another Redis Desktop Manager（ARDM）**
```
下载地址：https://github.com/qishibo/AnotherRedisDesktopManager

工具特点：
├── 图形化管理Redis（可视化界面）
├── 支持Windows/Mac/Linux
├── 支持键值对编辑（修改数据）
├── 支持数据类型展示（String/Hash/List/Set/ZSet）
└── 支持命令执行（执行Redis命令）
```

**安装步骤**：
```
步骤1：下载Another Redis Desktop Manager安装包
步骤2：双击安装包安装
步骤3：打开ARDM工具
步骤4：添加Redis连接：
      ├── Host：127.0.0.1（本地Redis）
      ├── Port：6379（默认端口）
      ├── Auth：空（无密码）
      ├── Name：sca_sale_redis（连接名称）
      └── 点击"Save"保存连接
步骤5：双击连接打开Redis管理界面
```

---

## 第3章：Redis数据类型详解

### 3.1 String字符串类型

#### String类型定义

**String类型**：最基础的Redis数据类型，存储字符串、数值、二进制数据。

**小白类比**：**图书馆单本书籍标签**
```
String类型 ←→ 图书馆单本书籍标签

├── 键Key ←→ 书名标签"user:1001"
├── 值Value ←→ 书籍内容"张三,男,25岁"
└── 特点 ←→ 一本书一条记录（简单高效）

String类型存储内容：
├── 字符串：用户姓名"张三"
├── 数值：商品价格199.99（数值自动转换）
├── JSON字符串：用户信息JSON{"name":"张三","age":25}
└── 二进制数据：图片Base64编码（不推荐）
```

#### String类型常用命令

**String类型常用命令表**：
| 命令 | 语法 | 说明 | 示例 |
|------|------|------|------|
| **SET** | SET key value | 设置键值对 | SET user:1001 "张三" |
| **GET** | GET key | 查询键值对 | GET user:1001 → "张三" |
| **DEL** | DEL key | 删除键值对 | DEL user:1001 → (integer) 1 |
| **MSET** | MSET key1 val1 key2 val2 | 批量设置键值对 | MSET user:1001 "张三" user:1002 "李四" |
| **MGET** | MGET key1 key2 | 批量查询键值对 | MGET user:1001 user:1002 |
| **INCR** | INCR key | 数值自增1 | INCR product:view:2001 → 101 |
| **DECR** | DECR key | 数值自减1 | DECR product:view:2001 → 100 |
| **INCRBY** | INCRBY key increment | 数值增加指定值 | INCRBY product:view:2001 10 → 110 |
| **SETEX** | SETEX key seconds value | 设置键值对并指定过期时间 | SETEX token:user1 3600 "abc123" |
| **SETNX** | SETNX key value | 键不存在时设置（分布式锁） | SETNX lock:order:1001 1 → 1 |

#### String类型实战示例

**示例1：用户信息缓存**
```bash
# 设置用户信息缓存（JSON字符串）
127.0.0.1:6379> set user:1001 '{"userId":1001,"username":"张三","email":"zhangsan@qq.com","status":1}'
OK

# 查询用户信息缓存
127.0.0.1:6379> get user:1001
"{\"userId\":1001,\"username\":\"张三\",\"email\":\"zhangsan@qq.com\",\"status\":1}"

# 删除用户信息缓存
127.0.0.1:6379> del user:1001
(integer) 1

# 注意：Redis存储JSON字符串需要转义双引号
```

**示例2：商品浏览量计数器**
```bash
# 初始化商品浏览量
127.0.0.1:6379> set product:view:2001 0
OK

# 商品浏览量自增（每次用户浏览商品）
127.0.0.1:6379> incr product:view:2001
(integer) 1  ← 浏览量+1

127.0.0.1:6379> incr product:view:2001
(integer) 2  ← 浏览量+1

127.0.0.1:6379> incr product:view:2001
(integer) 3  ← 浏览量+1

# 查询商品浏览量
127.0.0.1:6379> get product:view:2001
"3"

# 商品浏览量增加10（推广活动）
127.0.0.1:6379> incrby product:view:2001 10
(integer) 13  ← 浏览量+10
```

**示例3：用户Token缓存（带过期时间）**
```bash
# 设置用户Token缓存，过期时间3600秒（1小时）
127.0.0.1:6379> setex token:user:1001 3600 "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
OK

# 查询用户Token缓存
127.0.0.1:6379> get token:user:1001
"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

# 查询Token剩余过期时间（秒）
127.0.0.1:6379> ttl token:user:1001
(integer) 3500  ← 剩余3500秒过期

# Token过期后自动删除（Redis自动清理过期键）
# 过期时间到：TTL返回-2（键已过期删除）
127.0.0.1:6379> ttl token:user:1001
(integer) -2  ← 键已过期删除

# 注意：SETEX命令适合缓存会话Token，自动过期清理
```

---

### 3.2 Hash哈希类型

#### Hash类型定义

**Hash类型**：存储对象属性的数据结构，适合存储对象数据。

**小白类比**：**图书馆书籍属性卡片**
```
Hash类型 ←→ 图书馆书籍属性卡片

├── 键Key ←→ 书名"user:1001"（一本书）
├── 字段Field ←→ 属性名"username"、"age"、"email"
├── 值Value ←→ 属性值"张三"、25、"zhangsan@qq.com"
└── 特点 ←→ 一本书多个属性（类似Java对象）

Hash类型存储结构：
user:1001（Redis键）
├── username → "张三"（字段-值）
├── age → 25（字段-值）
├── email → "zhangsan@qq.com"（字段-值）
└── status → 1（字段-值）

类比Java对象：
class SysUser {
    private String username;  ←→ Hash字段username
    private Integer age;      ←→ Hash字段age
    private String email;     ←→ Hash字段email
    private Integer status;   ←→ Hash字段status
}
```

#### Hash类型常用命令

**Hash类型常用命令表**：
| 命令 | 语法 | 说明 | 示例 |
|------|------|------|------|
| **HSET** | HSET key field value | 设置Hash字段值 | HSET user:1001 username "张三" |
| **HGET** | HGET key field | 查询Hash字段值 | HGET user:1001 username → "张三" |
| **HMSET** | HMSET key field1 val1 field2 val2 | 批量设置Hash字段 | HMSET user:1001 username "张三" age 25 |
| **HMGET** | HMGET key field1 field2 | 批量查询Hash字段 | HMGET user:1001 username age |
| **HGETALL** | HGETALL key | 查询Hash所有字段 | HGETALL user:1001 |
| **HDEL** | HDEL key field | 删除Hash字段 | HDEL user:1001 age |
| **HEXISTS** | HEXISTS key field | 判断Hash字段是否存在 | HEXISTS user:1001 username → 1 |
| **HKEYS** | HKEYS key | 查询Hash所有字段名 | HKEYS user:1001 |
| **HVALS** | HVALS key | 查询Hash所有字段值 | HVALS user:1001 |
| **HINCRBY** | HINCRBY key field increment | Hash数值字段自增 | HINCRBY user:1001 age 1 → 26 |

#### Hash类型实战示例

**示例1：用户信息Hash缓存**
```bash
# 设置用户信息Hash缓存（推荐方式）
127.0.0.1:6379> hmset user:1001 username "张三" age 25 email "zhangsan@qq.com" status 1
OK

# 查询用户单个属性
127.0.0.1:6379> hget user:1001 username
"张三"

127.0.0.1:6379> hget user:1001 age
"25"

# 查询用户多个属性
127.0.0.1:6379> hmget user:1001 username age email
1) "张三"
2) "25"
3) "zhangsan@qq.com"

# 查询用户所有属性
127.0.0.1:6379> hgetall user:1001
1) "username"
2) "张三"
3) "age"
4) "25"
5) "email"
6) "zhangsan@qq.com"
7) "status"
8) "1"

# 更新用户单个属性
127.0.0.1:6379> hset user:1001 email "newemail@qq.com"
(integer) 0  ← 字段已存在，更新值

# 删除用户单个属性
127.0.0.1:6379> hdel user:1001 age
(integer) 1  ← 删除字段成功

# 注意：Hash类型比String类型更适合存储对象数据
# Hash可以单独更新单个属性，String需要整体更新JSON
```

**示例2：商品信息Hash缓存**
```bash
# 设置商品信息Hash缓存
127.0.0.1:6379> hmset product:2001 productName "iPhone 15" price 6999 stock 100 category "手机"
OK

# 查询商品价格
127.0.0.1:6379> hget product:2001 price
"6999"

# 查询商品库存
127.0.0.1:6379> hget product:2001 stock
"100"

# 商品库存扣减（购买1件）
127.0.0.1:6379> hincrby product:2001 stock -1
(integer) 99  ← 库存-1

# 商品库存恢复（取消订单）
127.0.0.1:6379> hincrby product:2001 stock 1
(integer) 100  ← 库存+1

# 注意：Hash类型适合存储商品信息，单独更新库存字段
```

---

### 3.3 List列表类型

#### List类型定义

**List类型**：存储有序列表数据，支持从头部或尾部插入删除。

**小白类比**：**图书馆借书记录表**
```
List类型 ←→ 图书馆借书记录表

├── 键Key ←→ 记录表名"borrow:user:1001"
├── 值Value ←→ 借书记录列表["Java编程思想","MySQL必知必会","Redis实战"]
├── 有序 ←→ 借书顺序有序（先借的书在前）
└── 操作 ←→ 从头部或尾部插入删除记录

List类型存储结构：
borrow:user:1001（Redis键）
├── index 0 → "Java编程思想"（第一条记录）
├── index 1 → "MySQL必知必会"（第二条记录）
├── index 2 → "Redis实战"（第三条记录）

类比Java List集合：
List<String> borrowList = new ArrayList<>();
borrowList.add("Java编程思想");  ←→ LPUSH/RPUSH插入
borrowList.get(0);               ←→ LINDEX查询索引位置
```

#### List类型常用命令

**List类型常用命令表**：
| 命令 | 语法 | 说明 | 示例 |
|------|------|------|------|
| **LPUSH** | LPUSH key value | 从头部插入元素 | LPUSH list:user "张三" |
| **RPUSH** | RPUSH key value | 从尾部插入元素 | RPUSH list:user "李四" |
| **LPOP** | LPOP key | 从头部删除元素 | LPOP list:user → "张三" |
| **RPOP** | RPOP key | 从尾部删除元素 | RPOP list:user → "李四" |
| **LINDEX** | LINDEX key index | 查询指定索引元素 | LINDEX list:user 0 → "张三" |
| **LRANGE** | LRANGE key start stop | 查询范围元素 | LRANGE list:user 0 -1（查询所有） |
| **LLEN** | LLEN key | 查询List长度 | LLEN list:user → 5 |
| **LREM** | LREM key count value | 删除指定元素 | LREM list:user 1 "张三" |

#### List类型实战示例

**示例1：商品浏览历史列表**
```bash
# 用户浏览商品历史（最近浏览的商品）
# 从头部插入浏览商品（最新浏览的商品在头部）
127.0.0.1:6379> lpush browse:user:1001 "product:2005"
(integer) 1

127.0.0.1:6379> lpush browse:user:1001 "product:2004"
(integer) 2

127.0.0.1:6379> lpush browse:user:1001 "product:2003"
(integer) 3

127.0.0.1:6379> lpush browse:user:1001 "product:2002"
(integer) 4

127.0.0.1:6379> lpush browse:user:1001 "product:2001"
(integer) 5

# 查询用户最近浏览的5个商品（从头部查询）
127.0.0.1:6379> lrange browse:user:1001 0 4
1) "product:2001"  ← 最近浏览的商品（头部）
2) "product:2002"
3) "product:2003"
4) "product:2004"
5) "product:2005"  ← 较早浏览的商品（尾部）

# 查询浏览历史列表长度
127.0.0.1:6379> llen browse:user:1001
(integer) 5

# 限制浏览历史最多5条（超过5条删除尾部）
127.0.0.1:6379> lpush browse:user:1001 "product:2006"
(integer) 6

# 删除尾部元素（保持5条）
127.0.0.1:6379> rpop browse:user:1001
"product:2005"  ← 删除最早浏览的商品

# 注意：List类型适合存储浏览历史、消息队列等列表数据
```

---

### 3.4 Set集合类型

#### Set类型定义

**Set类型**：存储无序集合数据，元素唯一不重复，支持集合运算。

**小白类比**：**图书馆书籍标签集合**
```
Set类型 ←→ 图书馆书籍标签集合

├── 键Key ←→ 标签集合名"tags:book:1001"
├── 值Value ←→ 标签集合{"Java","编程","技术","必读"}
├── 无序 ←→ 标签无序排列（不保证顺序）
├── 唯一 ←→ 标签唯一不重复（不会重复添加）
└── 运算 ←→ 支持集合交集/并集/差集运算

Set类型存储结构：
tags:book:1001（Redis键）
├── "Java"（标签1）
├── "编程"（标签2）
├── "技术"（标签3）
└── "必读"（标签4）

类比Java Set集合：
Set<String> tags = new HashSet<>();
tags.add("Java");        ←→ SADD添加元素
tags.contains("Java");   ←→ SISMEMBER判断元素存在
```

#### Set类型常用命令

**Set类型常用命令表**：
| 命令 | 语法 | 说明 | 示例 |
|------|------|------|------|
| **SADD** | SADD key member | 添加集合元素 | SADD tags:book "Java" |
| **SREM** | SREM key member | 删除集合元素 | SREM tags:book "Java" |
| **SMEMBERS** | SMEMBERS key | 查询集合所有元素 | SMEMBERS tags:book |
| **SISMEMBER** | SISMEMBER key member | 判断元素是否存在 | SISMEMBER tags:book "Java" → 1 |
| **SCARD** | SCARD key | 查询集合元素个数 | SCARD tags:book → 4 |
| **SINTER** | SINTER key1 key2 | 集合交集运算 | SINTER tags:book1 tags:book2 |
| **SUNION** | SUNION key1 key2 | 集合并集运算 | SUNION tags:book1 tags:book2 |
| **SDIFF** | SDIFF key1 key2 | 集合差集运算 | SDIFF tags:book1 tags:book2 |

#### Set类型实战示例

**示例1：用户关注标签集合**
```bash
# 用户关注的商品标签集合
127.0.0.1:6379> sadd tags:user:1001 "手机"
(integer) 1

127.0.0.1:6379> sadd tags:user:1001 "电脑"
(integer) 1

127.0.0.1:6379> sadd tags:user:1001 "数码"
(integer) 1

# 查询用户关注的所有标签
127.0.0.1:6379> smembers tags:user:1001
1) "手机"
2) "电脑"
3) "数码"

# 判断用户是否关注"手机"标签
127.0.0.1:6379> sismember tags:user:1001 "手机"
(integer) 1  ← 用户关注了"手机"标签

# 删除用户关注标签
127.0.0.1:6379> srem tags:user:1001 "数码"
(integer) 1  ← 删除"数码"标签成功

# 注意：Set类型适合存储标签、关注、点赞等集合数据
```

---

### 3.5 ZSet有序集合类型

#### ZSet类型定义

**ZSet类型**：存储有序集合数据，每个元素关联分数score，根据分数排序。

**小白类比**：**图书馆畅销书排行榜**
```
ZSet类型 ←→ 图书馆畅销书排行榜

├── 键Key ←→ 排行榜名"rank:sales:book"
├── 成员Member ←→ 书名"Java编程思想"、"MySQL必知必会"
├── 分数Score ←→ 销量1000、800（排序依据）
├── 有序 ←→ 根据销量分数降序排列
└── 唯一 ←→ 书名唯一不重复（销量可更新）

ZSet类型存储结构：
rank:sales:book（Redis键）
├── "Java编程思想" → score 1000（排名第1）
├── "MySQL必知必会" → score 800（排名第2）
├── "Redis实战" → score 600（排名第3）
└── "SpringBoot入门" → score 400（排名第4）

类比排行榜：
排行榜根据销量分数排序，销量越高排名越前
```

#### ZSet类型常用命令

**ZSet类型常用命令表**：
| 命令 | 语法 | 说明 | 示例 |
|------|------|------|------|
| **ZADD** | ZADD key score member | 添加有序集合元素 | ZADD rank:sales 1000 "Java编程" |
| **ZREM** | ZREM key member | 删除有序集合元素 | ZREM rank:sales "Java编程" |
| **ZSCORE** | ZSCORE key member | 查询元素分数 | ZSCORE rank:sales "Java编程" → 1000 |
| **ZRANK** | ZRANK key member | 查询元素排名（升序） | ZRANK rank:sales "Java编程" → 0 |
| **ZREVRANK** | ZREVRANK key member | 查询元素排名（降序） | ZREVRANK rank:sales "Java编程" → 3 |
| **ZRANGE** | ZRANGE key start stop | 查询范围元素（升序） | ZRANGE rank:sales 0 -1 |
| **ZREVRANGE** | ZREVRANGE key start stop | 查询范围元素（降序） | ZREVRANGE rank:sales 0 -1 WITHSCORES |
| **ZINCRBY** | ZINCRBY key increment member | 元素分数增加 | ZINCRBY rank:sales 100 "Java编程" |
| **ZCARD** | ZCARD key | 查询有序集合元素个数 | ZCARD rank:sales → 4 |

#### ZSet类型实战示例

**示例1：商品销量排行榜**
```bash
# 添加商品销量排行榜
127.0.0.1:6379> zadd rank:sales:product 1000 "product:2001"
(integer) 1

127.0.0.1:6379> zadd rank:sales:product 800 "product:2002"
(integer) 1

127.0.0.1:6379> zadd rank:sales:product 600 "product:2003"
(integer) 1

127.0.0.1:6379> zadd rank:sales:product 400 "product:2004"
(integer) 1

# 查询商品销量排行榜（降序，销量最高的在前）
127.0.0.1:6379> zrevrange rank:sales:product 0 9 withscores
1) "product:2001"  ← 销量排名第1（销量1000）
2) "1000"
3) "product:2002"  ← 销量排名第2（销量800）
4) "800"
5) "product:2003"  ← 销量排名第3（销量600）
6) "600"
7) "product:2004"  ← 销量排名第4（销量400）
8) "400"

# 查询商品销量分数
127.0.0.1:6379> zscore rank:sales:product "product:2001"
"1000"

# 商品销量增加（卖出10件）
127.0.0.1:6379> zincrby rank:sales:product 10 "product:2001"
"1010"  ← 销量更新为1010

# 查询商品销量排名（降序，第1名）
127.0.0.1:6379> zrevrank rank:sales:product "product:2001"
(integer) 0  ← 销量排名第1（排名从0开始）

# 注意：ZSet类型适合存储排行榜、评分排行等有序数据
```

---

## 第4章：Redis键管理与过期策略

### 4.1 Redis键管理命令

#### Redis键管理常用命令

**Redis键管理命令表**：
| 命令 | 语法 | 说明 | 示例 |
|------|------|------|------|
| **KEYS** | KEYS pattern | 查询匹配键（谨慎使用） | KEYS user:* |
| **EXISTS** | EXISTS key | 判断键是否存在 | EXISTS user:1001 → 1 |
| **DEL** | DEL key | 删除键 | DEL user:1001 → 1 |
| **TYPE** | TYPE key | 查询键数据类型 | TYPE user:1001 → string |
| **TTL** | TTL key | 查询键剩余过期时间（秒） | TTL user:1001 → 3600 |
| **EXPIRE** | EXPIRE key seconds | 设置键过期时间（秒） | EXPIRE user:1001 3600 |
| **PEXPIRE** | PEXPIRE key milliseconds | 设置键过期时间（毫秒） | PEXPIRE user:1001 3600000 |
| **PERSIST** | PERSIST key | 移除键过期时间（永久保存） | PERSIST user:1001 |

#### Redis键管理实战示例

**示例1：查询键是否存在**
```bash
# 查询键是否存在（存在返回1，不存在返回0）
127.0.0.1:6379> exists user:1001
(integer) 1  ← 键存在

127.0.0.1:6379> exists user:9999
(integer) 0  ← 键不存在

# 查询键数据类型
127.0.0.1:6379> type user:1001
string  ← String类型

127.0.0.1:6379> type product:2001
hash  ← Hash类型

127.0.0.1:6379> type browse:user:1001
list  ← List类型
```

**示例2：查询匹配键（谨慎使用）**
```bash
# 查询所有以"user:"开头的键
127.0.0.1:6379> keys user:*
1) "user:1001"
2) "user:1002"
3) "user:1003"

# 查询所有以"product:"开头的键
127.0.0.1:6379> keys product:*
1) "product:2001"
2) "product:2002"
3) "product:2003"

# 查询所有键（谨慎使用，生产环境禁止！）
127.0.0.1:6379> keys *
1) "user:1001"
2) "user:1002"
3) "product:2001"
4) "product:2002"
...

# 注意：KEYS *命令会阻塞Redis服务（查询所有键慢）
# 生产环境禁止使用KEYS *命令！
# 推荐使用SCAN命令增量遍历键（不阻塞Redis）
```

---

### 4.2 Redis键过期策略

#### Redis键过期机制

**键过期机制**：设置键的过期时间，过期后Redis自动删除键。

**小白类比**：**图书馆热门书架临时书**
```
热门书架临时书 ←→ Redis键过期机制

├── 借书登记 ←→ SET命令设置键值对
├── 借书期限 ←→ EXPIRE命令设置过期时间（7天）
├── 超期自动下架 ←→ Redis自动删除过期键
└── 借书记录清理 ←→ 缓存数据自动清理

键过期流程：
├── 设置键：SET user:1001 "张三"
├── 设置过期时间：EXPIRE user:1001 3600（1小时过期）
├── Redis监控过期时间：每隔100ms检查过期键
├── 过期时间到达：Redis自动删除键
└── 查询过期键：GET user:1001 → nil（键不存在）
```

#### Redis键过期策略详解

**Redis过期键删除策略**：
```
Redis采用两种过期键删除策略：

策略1：惰性删除（Lazy Expiration）
├── 查询键时检查过期时间
├── 键过期：立即删除键，返回nil
├── 键未过期：返回键值
└── 优点：减少CPU消耗（只在查询时检查）
└── 缺点：过期键可能长时间占用内存（未查询不删除）

策略2：定期删除（Periodic Expiration）
├── Redis每隔100ms随机检查部分键
├── 发现过期键：立即删除
├── 检查数量限制：每次检查不超过25个键
└── 优点：定期清理过期键，减少内存占用
└── 缺点：可能清理不及时（随机检查部分键）

Redis组合策略：
├── 惰性删除（查询时检查）+ 定期删除（定期检查）
├── 确保过期键最终被删除
└── 平衡CPU消耗和内存清理效率
```

#### Redis键过期实战示例

**示例1：设置键过期时间**
```bash
# 设置键值对
127.0.0.1:6379> set user:1001 "张三"
OK

# 设置键过期时间3600秒（1小时）
127.0.0.1:6379> expire user:1001 3600
(integer) 1  ← 设置成功

# 查询键剩余过期时间（秒）
127.0.0.1:6379> ttl user:1001
(integer) 3500  ← 剩余3500秒过期

# 键过期后查询返回-2（键已过期删除）
127.0.0.1:6379> ttl user:1001
(integer) -2  ← 键已过期删除

# 键未设置过期时间查询返回-1（永久保存）
127.0.0.1:6379> set user:1002 "李四"
OK

127.0.0.1:6379> ttl user:1002
(integer) -1  ← 键永久保存（无过期时间）

# 移除键过期时间（键永久保存）
127.0.0.1:6379> set user:1003 "王五" ex 3600
OK

127.0.0.1:6379> ttl user:1003
(integer) 3600

127.0.0.1:6379> persist user:1003
(integer) 1  ← 移除过期时间成功

127.0.0.1:6379> ttl user:1003
(integer) -1  ← 键永久保存
```

**示例2：SETEX命令设置键值对+过期时间**
```bash
# SETEX命令：设置键值对+过期时间（一步完成）
127.0.0.1:6379> setex token:user:1001 3600 "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
OK

# 查询键值
127.0.0.1:6379> get token:user:1001
"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

# 查询键剩余过期时间
127.0.0.1:6379> ttl token:user:1001
(integer) 3500

# 注意：SETEX命令适合设置会话Token、临时缓存等需要自动过期的数据
```

---

### 4.3 Redis键命名规范

#### Redis键命名规范详解

**键命名规范原则**：
```
原则1：键名使用冒号分隔（业务:模块:ID）
├── user:1001 ← 用户业务（用户ID 1001）
├── product:2001 ← 商品业务（商品ID 2001）
├── order:3001 ← 订单业务（订单ID 3001）
└── token:user:1001 ← Token业务（用户ID 1001）

原则2：键名使用业务前缀（避免键名冲突）
├── user:info:1001 ← 用户信息缓存
├── user:token:1001 ← 用户Token缓存
├── product:info:2001 ← 商品信息缓存
└── product:view:2001 ← 商品浏览量计数器

原则3：键名使用小写字母（统一风格）
├── user:1001 ← 小写字母（推荐）
├── User:1001 ← 大写字母（不推荐）
└── USER:1001 ← 全大写（不推荐）

原则4：键名避免过长（节省内存）
├── user:1001 ← 键名长度短（推荐）
├── user_information_cache_id_1001 ← 键名过长（不推荐）
└── Redis键名过长占用更多内存

原则5：键名包含过期时间标识（可选）
├── session:user:1001:3600 ← 会话键（过期时间3600秒）
└── 提示开发者键有过期时间（方便理解）
```

#### Redis键命名实战示例

**项目实战键命名规范**：
```
sca-sale-demo项目Redis键命名规范：

用户模块：
├── user:info:{userId} ← 用户信息缓存（Hash类型）
├── user:token:{userId} ← 用户Token缓存（String类型）
├── user:permission:{userId} ← 用户权限缓存（Set类型）
└── user:browse:{userId} ← 用户浏览历史（List类型）

商品模块：
├── product:info:{productId} ← 商品信息缓存（Hash类型）
├── product:view:{productId} ← 商品浏览量计数器（String类型）
├── product:stock:{productId} ← 商品库存缓存（Hash字段）
└── product:rank:sales ← 商品销量排行榜（ZSet类型）

订单模块：
├── order:info:{orderId} ← 订单信息缓存（Hash类型）
├── order:item:{orderId} ← 订单详情列表（List类型）
└── order:lock:{orderId} ← 订单分布式锁（String类型）

分布式锁：
├── lock:order:{orderId} ← 订单创建锁（SETNX实现）
├── lock:stock:{productId} ← 库存扣减锁（SETNX实现）
└── lock:seckill:{seckillId} ← 秒杀抢购锁（SETNX实现）

会话Token：
├── token:user:{userId} ← 用户登录Token（SETEX过期）
└── session:user:{userId} ← 用户Session信息（Hash类型）
```

---

## 第5章：SpringBoot整合Redis实战

### 5.1 SpringBoot整合Redis配置

#### pom.xml依赖引入

**pom.xml Redis依赖配置**：
```xml
<!-- pom.xml文件位置：sca-sale-demo/pom.xml -->

<!-- Redis依赖（SpringBoot Starter Redis） -->
<dependency>
    <groupId>org.springframework.boot</groupId>  ← SpringBoot组织
    <artifactId>spring-boot-starter-data-redis</artifactId>  ← Redis Starter依赖
    <version>2.7.18</version>  ← SpringBoot版本（项目统一版本）
</dependency>

<!-- 解释：
spring-boot-starter-data-redis：
├── 包含Redis客户端依赖（Lettuce客户端）
├── 包含Spring Data Redis依赖（RedisTemplate）
├── 包含SpringBoot自动配置（RedisAutoConfiguration）
└── 无需手动配置Redis连接池（自动配置）
-->
```

#### application.yml Redis配置

**application.yml Redis配置详解**：
```yaml
# application.yml文件位置：sca-sale-demo/src/main/resources/application.yml

spring:
  redis:
    host: 127.0.0.1  ← Redis服务器IP地址（本地Redis）
    port: 6379  ← Redis服务器端口号（默认6379）
    password:  ← Redis密码（无密码留空）
    database: 0  ← Redis数据库编号（默认数据库0，范围0~15）
    timeout: 3000  ← Redis连接超时时间（毫秒，默认3000ms）
    
    lettuce:  ← Lettuce连接池配置（Redis客户端）
      pool:
        max-active: 8  ← 最大活跃连接数（默认8）
        max-idle: 8  ← 最大空闲连接数（默认8）
        min-idle: 0  ← 最小空闲连接数（默认0）
        max-wait: -1  ← 最大等待时间（毫秒，默认-1无限等待）

# 解释：
spring.redis配置详解：
├── host：Redis服务器IP地址（本地127.0.0.1）
├── port：Redis服务器端口号（默认6379）
├── password：Redis密码（无密码留空，生产环境必须设置密码）
├── database：Redis数据库编号（默认数据库0）
├── timeout：Redis连接超时时间（毫秒）
└── lettuce.pool：连接池配置（提升性能）

Lettuce连接池配置详解：
├── max-active：最大活跃连接数（并发请求数）
├── max-idle：最大空闲连接数（连接池保留空闲连接）
├── min-idle：最小空闲连接数（连接池最小空闲连接）
└── max-wait：最大等待时间（连接池满时等待时间）
```

---

### 5.2 RedisTemplate配置详解

#### RedisTemplate配置类

**RedisConfig配置类代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/config/RedisConfig.java

package com.zhangsan.sca.config;  ← 包名（配置类包）

import org.springframework.context.annotation.Bean;  ← Bean注解（注册Spring Bean）
import org.springframework.context.annotation.Configuration;  ← Configuration注解（配置类）
import org.springframework.data.redis.connection.RedisConnectionFactory;  ← Redis连接工厂
import org.springframework.data.redis.core.RedisTemplate;  ← RedisTemplate核心类
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;  ← Jackson JSON序列化器
import org.springframework.data.redis.serializer.StringRedisSerializer;  ← String字符串序列化器

/**
 * Redis配置类
 * 作用：配置RedisTemplate序列化方式（解决Redis存储乱码问题）
 */
@Configuration  ← 标记为配置类（SpringBoot启动时加载）
public class RedisConfig {

    /**
     * 配置RedisTemplate
     * 作用：自定义RedisTemplate序列化方式（避免Redis存储乱码）
     * @param connectionFactory Redis连接工厂（SpringBoot自动注入）
     * @return RedisTemplate<String, Object> Redis模板对象
     */
    @Bean  ← 注册为Spring Bean（可@Autowired注入）
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        // 创建RedisTemplate对象
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        
        // 设置Redis连接工厂（必须设置，否则无法连接Redis）
        template.setConnectionFactory(connectionFactory);  ← 注入Redis连接工厂
        
        // 创建String序列化器（键Key序列化）
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        
        // 创建Jackson JSON序列化器（值Value序列化）
        Jackson2JsonRedisSerializer<Object> jsonSerializer = 
            new Jackson2JsonRedisSerializer<>(Object.class);  ← 序列化为JSON格式
        
        // 设置键Key序列化方式（使用String序列化器）
        template.setKeySerializer(stringSerializer);  ← 键序列化为String
        template.setHashKeySerializer(stringSerializer);  ← Hash字段序列化为String
        
        // 设置值Value序列化方式（使用Jackson JSON序列化器）
        template.setValueSerializer(jsonSerializer);  ← 值序列化为JSON
        template.setHashValueSerializer(jsonSerializer);  ← Hash值序列化为JSON
        
        // 初始化RedisTemplate（必须调用afterPropertiesSet）
        template.afterPropertiesSet();  ← 初始化RedisTemplate
        
        // 返回RedisTemplate对象
        return template;  ← 返回配置好的RedisTemplate
    }
}

// 解释：
RedisConfig配置类作用：
├── 配置RedisTemplate序列化方式（避免Redis存储乱码）
├── 键Key序列化：StringRedisSerializer（键存储为String）
├── 值Value序列化：Jackson2JsonRedisSerializer（值存储为JSON）
└── 解决问题：Redis存储中文乱码、对象序列化乱码

序列化方式对比：
├── 默认序列化：JdkSerializationRedisSerializer（Java对象序列化）
│   ├── 优点：支持Java对象序列化
│   └── 缺点：Redis存储乱码（二进制数据）、不支持跨语言
├── String序列化：StringRedisSerializer（字符串序列化）
│   ├── 优点：Redis存储可读字符串、支持跨语言
│   └── 缺点：不支持Java对象序列化
└── JSON序列化：Jackson2JsonRedisSerializer（JSON序列化）
    ├── 优点：Redis存储可读JSON、支持跨语言、支持对象序列化
    └── 缺点：需要Jackson依赖
```

---

### 5.3 RedisTemplate基本操作

#### RedisTemplate注入使用

**RedisTemplate注入示例代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/UserService.java

package com.zhangsan.sca.service;  ← 包名（业务类包）

import org.springframework.beans.factory.annotation.Autowired;  ← Autowired注解（注入Bean）
import org.springframework.data.redis.core.RedisTemplate;  ← RedisTemplate核心类
import org.springframework.stereotype.Service;  ← Service注解（业务类）
import java.util.concurrent.TimeUnit;  ← TimeUnit时间单位类

/**
 * 用户业务类
 * 作用：用户相关业务逻辑（数据库查询+Redis缓存）
 */
@RequiredArgsConstructor  ← Lombok注解（自动生成构造器注入）
@Service  ← 标记为业务类（SpringBoot自动扫描注册）
public class UserService {

    // 注入RedisTemplate（构造器注入最佳实践）
    private final RedisTemplate<String, Object> redisTemplate;  ← Redis操作模板

    // 解释：
    // RedisTemplate<String, Object>泛型：
    // ├── String：键Key类型（String类型）
    // ├── Object：值Value类型（Object类型，支持任意Java对象）
    // └── redisTemplate.opsForValue()：获取String操作对象
    // └── redisTemplate.opsForHash()：获取Hash操作对象
}
```

#### RedisTemplate String操作

**RedisTemplate String操作示例代码**：
```java
// UserService.java续接上面代码

/**
 * 设置String键值对
 * @param key 键名
 * @param value 键值
 */
public void setString(String key, Object value) {
    // 使用redisTemplate.opsForValue()获取String操作对象
    redisTemplate.opsForValue().set(key, value);  ← 设置键值对（无过期时间）
    // 解释：
    // opsForValue()：获取ValueOperations<String, Object>对象（String操作）
    // set(key, value)：设置键值对（等同于Redis命令SET）
}

/**
 * 设置String键值对（带过期时间）
 * @param key 键名
 * @param value 键值
 * @param expireSeconds 过期时间（秒）
 */
public void setStringWithExpire(String key, Object value, long expireSeconds) {
    // 使用redisTemplate.opsForValue()设置键值对+过期时间
    redisTemplate.opsForValue().set(key, value, expireSeconds, TimeUnit.SECONDS);
    // 解释：
    // set(key, value, expireSeconds, TimeUnit.SECONDS)：设置键值对+过期时间
    // TimeUnit.SECONDS：时间单位秒（等同于Redis命令SETEX）
}

/**
 * 查询String键值对
 * @param key 键名
 * @return 键值（不存在返回null）
 */
public Object getString(String key) {
    // 使用redisTemplate.opsForValue()查询键值对
    return redisTemplate.opsForValue().get(key);  ← 查询键值对（等同于Redis命令GET）
    // 解释：
    // get(key)：查询键值对（键不存在返回null）
}

/**
 * 删除String键值对
 * @param key 键名
 * @return 删除成功返回true，失败返回false
 */
public Boolean deleteString(String key) {
    // 使用redisTemplate.delete()删除键值对
    return redisTemplate.delete(key);  ← 删除键值对（等同于Redis命令DEL）
    // 解释：
    // delete(key)：删除键值对（删除成功返回true，失败返回false）
}

/**
 * String数值自增
 * @param key 键名
 * @return 自增后的数值
 */
public Long incrementString(String key) {
    // 使用redisTemplate.opsForValue()数值自增
    return redisTemplate.opsForValue().increment(key);  ← 数值自增1（等同于Redis命令INCR）
    // 解释：
    // increment(key)：数值自增1（键不存在自动初始化为0再自增）
}
```

---

### 5.4 RedisTemplate Hash操作

**RedisTemplate Hash操作示例代码**：
```java
// UserService.java续接上面代码

/**
 * 设置Hash字段值
 * @param key 键名
 * @param field 字段名
 * @param value 字段值
 */
public void setHash(String key, String field, Object value) {
    // 使用redisTemplate.opsForHash()获取Hash操作对象
    redisTemplate.opsForHash().put(key, field, value);  ← 设置Hash字段值（等同于Redis命令HSET）
    // 解释：
    // opsForHash()：获取HashOperations<String, String, Object>对象（Hash操作）
    // put(key, field, value)：设置Hash字段值
}

/**
 * 批量设置Hash字段值
 * @param key 键名
 * @param map 字段-值Map集合
 */
public void setHashAll(String key, Map<String, Object> map) {
    // 使用redisTemplate.opsForHash()批量设置Hash字段值
    redisTemplate.opsForHash().putAll(key, map);  ← 批量设置Hash字段值（等同于Redis命令HMSET）
    // 解释：
    // putAll(key, map)：批量设置Hash字段值（一次性设置多个字段）
}

/**
 * 查询Hash字段值
 * @param key 键名
 * @param field 字段名
 * @return 字段值（不存在返回null）
 */
public Object getHash(String key, String field) {
    // 使用redisTemplate.opsForHash()查询Hash字段值
    return redisTemplate.opsForHash().get(key, field);  ← 查询Hash字段值（等同于Redis命令HGET）
    // 解释：
    // get(key, field)：查询Hash字段值（字段不存在返回null）
}

/**
 * 查询Hash所有字段值
 * @param key 键名
 * @return 字段-值Map集合
 */
public Map<Object, Object> getHashAll(String key) {
    // 使用redisTemplate.opsForHash()查询Hash所有字段值
    return redisTemplate.opsForHash().entries(key);  ← 查询Hash所有字段值（等同于Redis命令HGETALL）
    // 解释：
    // entries(key)：查询Hash所有字段值（返回Map<Object, Object>）
}

/**
 * 删除Hash字段值
 * @param key 键名
 * @param field 字段名
 * @return 删除成功返回true，失败返回false
 */
public Long deleteHash(String key, String field) {
    // 使用redisTemplate.opsForHash()删除Hash字段值
    return redisTemplate.opsForHash().delete(key, field);  ← 删除Hash字段值（等同于Redis命令HDEL）
    // 解释：
    // delete(key, field)：删除Hash字段值（删除成功返回删除字段数量）
}
```

---

### 5.5 RedisTemplate List/Set/ZSet操作

**RedisTemplate List操作示例代码**：
```java
// UserService.java续接上面代码

/**
 * List从头部插入元素
 * @param key 键名
 * @param value 元素值
 * @return 插入后List长度
 */
public Long pushList(String key, Object value) {
    // 使用redisTemplate.opsForList()获取List操作对象
    return redisTemplate.opsForList().leftPush(key, value);  ← 从头部插入元素（等同于Redis命令LPUSH）
    // 解释：
    // opsForList()：获取ListOperations<String, Object>对象（List操作）
    // leftPush(key, value)：从头部插入元素
}

/**
 * List查询范围元素
 * @param key 键名
 * @param start 开始索引
 * @param end 结束索引
 * @return 元素列表
 */
public List<Object> getListRange(String key, long start, long end) {
    // 使用redisTemplate.opsForList()查询范围元素
    return redisTemplate.opsForList().range(key, start, end);  ← 查询范围元素（等同于Redis命令LRANGE）
    // 解释：
    // range(key, start, end)：查询范围元素（start=0, end=-1查询所有元素）
}
```

**RedisTemplate Set操作示例代码**：
```java
// UserService.java续接上面代码

/**
 * Set添加元素
 * @param key 键名
 * @param values 元素值数组
 * @return 添加元素数量
 */
public Long addSet(String key, Object... values) {
    // 使用redisTemplate.opsForSet()获取Set操作对象
    return redisTemplate.opsForSet().add(key, values);  ← 添加元素（等同于Redis命令SADD）
    // 解释：
    // opsForSet()：获取SetOperations<String, Object>对象（Set操作）
    // add(key, values)：添加元素（支持批量添加多个元素）
}

/**
 * Set查询所有元素
 * @param key 键名
 * @return 元素集合
 */
public Set<Object> getSetMembers(String key) {
    // 使用redisTemplate.opsForSet()查询所有元素
    return redisTemplate.opsForSet().members(key);  ← 查询所有元素（等同于Redis命令SMEMBERS）
    // 解释：
    // members(key)：查询所有元素（返回Set<Object>）
}
```

**RedisTemplate ZSet操作示例代码**：
```java
// UserService.java续接上面代码

/**
 * ZSet添加元素
 * @param key 键名
 * @param value 元素值
 * @param score 分数
 * @return 添加成功返回true，失败返回false
 */
public Boolean addZSet(String key, Object value, double score) {
    // 使用redisTemplate.opsForZSet()获取ZSet操作对象
    return redisTemplate.opsForZSet().add(key, value, score);  ← 添加元素+分数（等同于Redis命令ZADD）
    // 解释：
    // opsForZSet()：获取ZSetOperations<String, Object>对象（ZSet操作）
    // add(key, value, score)：添加元素+分数
}

/**
 * ZSet查询排行榜（降序）
 * @param key 键名
 * @param start 开始排名
 * @param end 结束排名
 * @return 元素集合（降序）
 */
public Set<Object> getZSetReverseRange(String key, long start, long end) {
    // 使用redisTemplate.opsForZSet()查询排行榜（降序）
    return redisTemplate.opsForZSet().reverseRange(key, start, end);  ← 查询排行榜降序（等同于Redis命令ZREVRANGE）
    // 解释：
    // reverseRange(key, start, end)：查询排行榜降序（start=0, end=9查询前10名）
}
```

---

## 第6章：Redis缓存实战应用

### 6.1 用户信息缓存实战

#### 用户信息缓存方案设计

**用户信息缓存方案**：
```
用户信息缓存流程：

用户请求查询用户信息（userId=1001）
      ↓
┌─────────────────────────────────────┐
│   Java后端Service查询用户信息        │
└─────────────────┬───────────────────┘
                  │
     ┌────────────▼────────────┐
     │   Redis缓存查询用户信息   │ ← 第一步：查询缓存
     │   GET user:info:1001     │   （快，1ms）
     └────────────┬────────────┘
                  │
     缓存命中？   ├─ YES → 直接返回缓存数据（1ms）
                  │
     缓存未命中？ ↓ NO
     ┌────────────▼────────────┐
     │   MySQL数据库查询用户    │ ← 第二步：查询数据库
     │   SELECT * FROM user     │   （慢，100ms）
     │   WHERE user_id=1001     │
     └────────────┬────────────┘
                  │
     ┌────────────▼────────────┐
     │   查询结果存入Redis缓存   │ ← 第三步：缓存数据
     │   HSET user:info:1001    │   （下次查询从缓存返回）
     │   username "张三"        │
     │   email "..."           │
     └────────────┬────────────┘
                  │
┌─────────────────▼───────────────────┐
│   返回用户信息给前端                  │
└─────────────────────────────────────┘

缓存Key设计：
user:info:{userId} ← 用户信息缓存（Hash类型）

缓存Value设计：
Hash字段：
├── userId ← 用户ID
├── username ← 用户名
├── email ← 邮箱
├── status ← 状态
└── createTime ← 创建时间

缓存过期时间：
3600秒（1小时） ← 用户信息缓存1小时过期
```

#### 用户信息缓存代码实现

**UserService用户信息缓存代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/UserService.java

package com.zhangsan.sca.service;  ← 包名（业务类包）

import com.zhangsan.sca.entity.SysUser;  ← 用户实体类
import com.zhangsan.sca.mapper.UserMapper;  ← 用户Mapper接口
import org.springframework.beans.factory.annotation.Autowired;  ← Autowired注解
import org.springframework.data.redis.core.RedisTemplate;  ← RedisTemplate核心类
import org.springframework.stereotype.Service;  ← Service注解
import java.util.HashMap;  ← HashMap集合类
import java.util.Map;  ← Map集合接口
import java.util.concurrent.TimeUnit;  ← TimeUnit时间单位类

/**
 * 用户业务类
 * 作用：用户信息查询+Redis缓存
 */
@RequiredArgsConstructor  ← Lombok注解（自动生成构造器注入）
@Service  ← 标记为业务类
public class UserService {

    private final RedisTemplate<String, Object> redisTemplate;  ← Redis操作模板（构造器注入最佳实践）
    
    private final UserMapper userMapper;  ← 用户Mapper接口（数据库查询，构造器注入最佳实践）
    
    // 用户信息缓存Key前缀
    private static final String USER_INFO_KEY = "user:info:";  ← 用户信息缓存Key前缀
    
    // 用户信息缓存过期时间（1小时）
    private static final long USER_INFO_EXPIRE = 3600;  ← 用户信息缓存过期时间（秒）
    
    /**
     * 查询用户信息（带Redis缓存）
     * @param userId 用户ID
     * @return 用户信息对象
     */
    public SysUser getUserById(Long userId) {
        // 第一步：构建Redis缓存Key
        String cacheKey = USER_INFO_KEY + userId;  ← 缓存Key：user:info:1001
        
        // 第二步：查询Redis缓存用户信息
        Map<Object, Object> cacheUser = redisTemplate.opsForHash().entries(cacheKey);  ← 查询Hash所有字段
        
        // 第三步：缓存命中判断
        if (cacheUser != null && !cacheUser.isEmpty()) {
            // 缓存命中：将Map转换为SysUser对象返回
            SysUser user = new SysUser();  ← 创建用户对象
            user.setUserId(Long.parseLong(cacheUser.get("userId").toString()));  ← 设置用户ID
            user.setUsername(cacheUser.get("username").toString());  ← 设置用户名
            user.setEmail(cacheUser.get("email").toString());  ← 设置邮箱
            user.setStatus(Integer.parseInt(cacheUser.get("status").toString()));  ← 设置状态
            
            // 返回缓存用户信息（查询耗时1ms）
            return user;  ← 直接返回缓存数据（快）
        }
        
        // 第四步：缓存未命中：查询MySQL数据库
        SysUser dbUser = userMapper.selectById(userId);  ← 查询数据库（慢，100ms）
        
        // 第五步：数据库查询结果判断
        if (dbUser != null) {
            // 数据库查询成功：将用户信息存入Redis缓存
            Map<String, Object> userMap = new HashMap<>();  ← 创建Map集合
            userMap.put("userId", dbUser.getUserId());  ← 设置用户ID字段
            userMap.put("username", dbUser.getUsername());  ← 设置用户名字段
            userMap.put("email", dbUser.getEmail());  ← 设置邮箱字段
            userMap.put("status", dbUser.getStatus());  ← 设置状态字段
            
            // 存入Redis缓存（Hash类型）
            redisTemplate.opsForHash().putAll(cacheKey, userMap);  ← 批量设置Hash字段
            
            // 设置缓存过期时间（1小时）
            redisTemplate.expire(cacheKey, USER_INFO_EXPIRE, TimeUnit.SECONDS);  ← 设置过期时间
            
            // 返回数据库查询用户信息
            return dbUser;  ← 返回数据库查询结果
        }
        
        // 第六步：用户不存在返回null
        return null;  ← 用户不存在返回null
    }
    
    /**
     * 更新用户信息（同步更新缓存）
     * @param user 用户信息对象
     * @return 更新成功返回true，失败返回false
     */
    public Boolean updateUser(SysUser user) {
        // 第一步：更新MySQL数据库
        int updateResult = userMapper.updateById(user);  ← 更新数据库
        
        // 第二步：数据库更新成功判断
        if (updateResult > 0) {
            // 数据库更新成功：同步更新Redis缓存
            String cacheKey = USER_INFO_KEY + user.getUserId();  ← 构建缓存Key
            
            // 删除旧缓存（缓存失效）
            redisTemplate.delete(cacheKey);  ← 删除旧缓存（下次查询重新缓存最新数据）
            
            // 返回更新成功
            return true;  ← 更新成功
        }
        
        // 第三步：数据库更新失败返回false
        return false;  ← 更新失败
    }
    
    // 解释：
    // 缓存查询流程：
    // ├── 第一步：查询Redis缓存（快，1ms）
    // ├── 第二步：缓存命中 → 直接返回缓存数据
    // ├── 第三步：缓存未命中 → 查询MySQL数据库（慢，100ms）
    // ├── 第四步：数据库查询成功 → 存入Redis缓存
    // └── 第五步：下次查询 → 直接从缓存返回（快）
    
    // 缓存更新策略：
    // ├── 更新数据库 → 删除旧缓存（缓存失效）
    // └── 下次查询 → 重新缓存最新数据（缓存重建）
    // └── 避免：更新数据库+更新缓存（可能出现数据不一致）
}
```

---

### 6.2 商品信息缓存实战

#### 商品信息缓存方案设计

**商品信息缓存方案**：
```
商品信息缓存流程：

用户请求查询商品信息（productId=2001）
      ↓
┌─────────────────────────────────────┐
│   Java后端Service查询商品信息        │
└─────────────────┬───────────────────┘
                  │
     ┌────────────▼────────────┐
     │   Redis缓存查询商品信息   │ ← 第一步：查询缓存
     │   GET product:info:2001  │   （快，1ms）
     └────────────┬────────────┘
                  │
     缓存命中？   ├─ YES → 直接返回缓存数据（1ms）
                  │
     缓存未命中？ ↓ NO
     ┌────────────▼────────────┐
     │   MySQL数据库查询商品    │ ← 第二步：查询数据库
     │   SELECT * FROM product  │   （慢，100ms）
     │   WHERE product_id=2001  │
     └────────────┬────────────┘
                  │
     ┌────────────▼────────────┐
     │   查询结果存入Redis缓存   │ ← 第三步：缓存数据
     │   HSET product:info:2001 │   （下次查询从缓存返回）
     │   productName "iPhone"   │
     │   price 6999            │
     │   stock 100             │
     └────────────┬────────────┘
                  │
┌─────────────────▼───────────────────┐
│   返回商品信息给前端                  │
└─────────────────────────────────────┘

缓存Key设计：
product:info:{productId} ← 商品信息缓存（Hash类型）

缓存Value设计：
Hash字段：
├── productId ← 商品ID
├── productName ← 商品名称
├── price ← 商品价格
├── stock ← 商品库存
├── category ← 商品分类
└── status ← 商品状态

缓存过期时间：
7200秒（2小时） ← 商品信息缓存2小时过期（商品信息更新频率低）
```

#### 商品信息缓存代码实现

**ProductService商品信息缓存代码**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/ProductService.java

package com.zhangsan.sca.service;  ← 包名（业务类包）

import com.zhangsan.sca.entity.PmsProduct;  ← 商品实体类
import com.zhangsan.sca.mapper.ProductMapper;  ← 商品Mapper接口
import org.springframework.beans.factory.annotation.Autowired;  ← Autowired注解
import org.springframework.data.redis.core.RedisTemplate;  ← RedisTemplate核心类
import org.springframework.stereotype.Service;  ← Service注解
import java.util.HashMap;  ← HashMap集合类
import java.util.Map;  ← Map集合接口
import java.util.concurrent.TimeUnit;  ← TimeUnit时间单位类

/**
 * 商品业务类
 * 作用：商品信息查询+Redis缓存
 */
@RequiredArgsConstructor  ← Lombok注解（自动生成构造器注入）
@Service  ← 标记为业务类
public class ProductService {

    private final RedisTemplate<String, Object> redisTemplate;  ← Redis操作模板（构造器注入最佳实践）
    
    private final ProductMapper productMapper;  ← 商品Mapper接口（构造器注入最佳实践）
    
    // 商品信息缓存Key前缀
    private static final String PRODUCT_INFO_KEY = "product:info:";  ← 商品信息缓存Key前缀
    
    // 商品信息缓存过期时间（2小时）
    private static final long PRODUCT_INFO_EXPIRE = 7200;  ← 商品信息缓存过期时间（秒）
    
    /**
     * 查询商品信息（带Redis缓存）
     * @param productId 商品ID
     * @return 商品信息对象
     */
    public PmsProduct getProductById(Long productId) {
        // 第一步：构建Redis缓存Key
        String cacheKey = PRODUCT_INFO_KEY + productId;  ← 缓存Key：product:info:2001
        
        // 第二步：查询Redis缓存商品信息
        Map<Object, Object> cacheProduct = redisTemplate.opsForHash().entries(cacheKey);  ← 查询Hash所有字段
        
        // 第三步：缓存命中判断
        if (cacheProduct != null && !cacheProduct.isEmpty()) {
            // 缓存命中：将Map转换为PmsProduct对象返回
            PmsProduct product = new PmsProduct();  ← 创建商品对象
            product.setProductId(Long.parseLong(cacheProduct.get("productId").toString()));  ← 设置商品ID
            product.setProductName(cacheProduct.get("productName").toString());  ← 设置商品名称
            product.setPrice(Double.parseDouble(cacheProduct.get("price").toString()));  ← 设置商品价格
            product.setStock(Integer.parseInt(cacheProduct.get("stock").toString()));  ← 设置商品库存
            
            // 返回缓存商品信息（查询耗时1ms）
            return product;  ← 直接返回缓存数据（快）
        }
        
        // 第四步：缓存未命中：查询MySQL数据库
        PmsProduct dbProduct = productMapper.selectById(productId);  ← 查询数据库（慢，100ms）
        
        // 第五步：数据库查询结果判断
        if (dbProduct != null) {
            // 数据库查询成功：将商品信息存入Redis缓存
            Map<String, Object> productMap = new HashMap<>();  ← 创建Map集合
            productMap.put("productId", dbProduct.getProductId());  ← 设置商品ID字段
            productMap.put("productName", dbProduct.getProductName());  ← 设置商品名称字段
            productMap.put("price", dbProduct.getPrice());  ← 设置商品价格字段
            productMap.put("stock", dbProduct.getStock());  ← 设置商品库存字段
            
            // 存入Redis缓存（Hash类型）
            redisTemplate.opsForHash().putAll(cacheKey, productMap);  ← 批量设置Hash字段
            
            // 设置缓存过期时间（2小时）
            redisTemplate.expire(cacheKey, PRODUCT_INFO_EXPIRE, TimeUnit.SECONDS);  ← 设置过期时间
            
            // 返回数据库查询商品信息
            return dbProduct;  ← 返回数据库查询结果
        }
        
        // 第六步：商品不存在返回null
        return null;  ← 商品不存在返回null
    }
}
```

---

## 第7章：Redis缓存三大问题详解

### 7.1 缓存穿透问题详解

#### 缓存穿透定义

**缓存穿透**：查询不存在的数据，缓存和数据库都没有数据，每次查询都穿透缓存直接访问数据库。

**小白类比**：**图书馆找不存在书**
```
缓存穿透 ←→ 图书馆找不存在书

传统方案：
学生 → 热门书架查询《不存在书》（书架没有）
      ↓
    书库查询《不存在书》（书库也没有）
      ↓
    返回"书不存在"（每次查询都查书库）

问题：
├── 学生频繁查询《不存在书》（恶意查询）
├── 热门书架没有这本书（缓存没有）
├── 书库也没有这本书（数据库没有）
└── 每次查询都穿透书架直接查书库（缓存穿透）

类比对应关系：
├── 学生查询《不存在书》 ←→ 用户查询不存在数据
├── 热门书架没有书 ←→ Redis缓存没有数据
├── 书库没有书 ←→ MySQL数据库没有数据
└── 每次都查书库 ←→ 每次查询都穿透缓存访问数据库
```

#### 缓存穿透解决方案

**方案1：缓存空对象（Cache Null Object）**
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/UserService.java

/**
 * 查询用户信息（解决缓存穿透：缓存空对象）
 * @param userId 用户ID
 * @return 用户信息对象
 */
public SysUser getUserById(Long userId) {
    // 第一步：构建Redis缓存Key
    String cacheKey = USER_INFO_KEY + userId;  ← 缓存Key：user:info:1001
    
    // 第二步：查询Redis缓存用户信息
    Map<Object, Object> cacheUser = redisTemplate.opsForHash().entries(cacheKey);  ← 查询Hash所有字段
    
    // 第三步：缓存命中判断
    if (cacheUser != null && !cacheUser.isEmpty()) {
        // 缓存命中：检查是否为空对象标记
        if (cacheUser.containsKey("isNull")) {
            // 空对象标记：返回null（用户不存在）
            return null;  ← 返回null（用户不存在，但缓存有标记）
        }
        
        // 缓存命中：将Map转换为SysUser对象返回
        SysUser user = new SysUser();  ← 创建用户对象
        user.setUserId(Long.parseLong(cacheUser.get("userId").toString()));  ← 设置用户ID
        user.setUsername(cacheUser.get("username").toString());  ← 设置用户名
        
        // 返回缓存用户信息
        return user;  ← 直接返回缓存数据
    }
    
    // 第四步：缓存未命中：查询MySQL数据库
    SysUser dbUser = userMapper.selectById(userId);  ← 查询数据库
    
    // 第五步：数据库查询结果判断
    if (dbUser != null) {
        // 数据库查询成功：将用户信息存入Redis缓存
        Map<String, Object> userMap = new HashMap<>();  ← 创建Map集合
        userMap.put("userId", dbUser.getUserId());  ← 设置用户ID字段
        userMap.put("username", dbUser.getUsername());  ← 设置用户名字段
        
        // 存入Redis缓存
        redisTemplate.opsForHash().putAll(cacheKey, userMap);  ← 批量设置Hash字段
        redisTemplate.expire(cacheKey, USER_INFO_EXPIRE, TimeUnit.SECONDS);  ← 设置过期时间
        
        // 返回数据库查询用户信息
        return dbUser;  ← 返回数据库查询结果
    } else {
        // 数据库查询失败：缓存空对象标记（解决缓存穿透）
        Map<String, Object> nullMap = new HashMap<>();  ← 创建空对象Map
        nullMap.put("isNull", "true");  ← 设置空对象标记字段
        
        // 存入Redis缓存（空对象标记）
        redisTemplate.opsForHash().putAll(cacheKey, nullMap);  ← 缓存空对象标记
        redisTemplate.expire(cacheKey, 300, TimeUnit.SECONDS);  ← 设置过期时间5分钟（避免长期占用内存）
        
        // 返回null
        return null;  ← 用户不存在返回null
    }
    
    // 解释：
    // 缓存空对象解决缓存穿透：
    // ├── 数据库查询失败：缓存空对象标记（isNull=true）
    // ├── 下次查询：从缓存返回空对象标记（不查询数据库）
    // ├── 过期时间：5分钟（避免长期占用内存）
    // └── 解决问题：避免恶意查询不存在数据频繁访问数据库
}
```

**方案2：布隆过滤器（Bloom Filter）**
```
布隆过滤器原理：
├── 预热阶段：将所有存在的用户ID加载到布隆过滤器
├── 查询阶段：先查询布隆过滤器判断用户ID是否存在
├── 布隆过滤器判断不存在：直接返回（不查询数据库）
├── 布隆过滤器判断存在：查询缓存和数据库（可能误判）
└── 解决问题：过滤掉大部分不存在数据查询

布隆过滤器特点：
├── 高效判断元素是否存在（内存占用小）
├── 可能误判：判断存在但实际不存在（概率很小）
├── 不会漏判：判断不存在则一定不存在
└── 适合场景：海量数据过滤（亿级数据）

实现方式：
├── Google Guava布隆过滤器（单机版）
├── RedisBloom布隆过滤器（Redis插件）
└── 实现复杂：本项目暂不采用布隆过滤器方案
```

---

### 7.2 缓存击穿问题详解

#### 缓存击穿定义

**缓存击穿**：热点数据缓存过期，大量并发请求同时查询该数据，瞬间穿透缓存访问数据库。

**小白类比**：**畅销书刚下架瞬间大量借书**
```
缓存击穿 ←→ 畅销书刚下架瞬间大量借书

传统方案：
畅销书《Java编程思想》在热门书架（缓存存在）
      ↓
借书期限到期，书架下架这本书（缓存过期）
      ↓
瞬间100个学生同时来借这本书（并发请求）
      ↓
100个学生全部去书库查询这本书（缓存穿透）
      ↓
书库瞬间承受100个查询请求（数据库压力）

问题：
├── 热点数据缓存过期（畅销书下架）
├── 大量并发请求查询该数据（100个学生借书）
├── 缓存失效瞬间大量请求穿透缓存（缓存击穿）
└── 数据库瞬间承受大量查询压力（数据库崩溃风险）

类比对应关系：
├── 畅销书 ←→ 热点数据（频繁查询的数据）
├── 书架下架 ←→ 缓存过期（热点数据缓存失效）
├── 100个学生借书 ←→ 大量并发请求查询热点数据
└── 书库承受压力 ←→ 数据库承受大量查询压力
```

#### 缓存击穿解决方案

**方案1：热点数据永不过期**
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/ProductService.java

/**
 * 查询热点商品信息（解决缓存击穿：热点数据永不过期）
 * @param productId 商品ID
 * @return 商品信息对象
 */
public PmsProduct getHotProductById(Long productId) {
    // 第一步：构建Redis缓存Key
    String cacheKey = PRODUCT_INFO_KEY + productId;  ← 缓存Key：product:info:2001
    
    // 第二步：查询Redis缓存商品信息
    Map<Object, Object> cacheProduct = redisTemplate.opsForHash().entries(cacheKey);  ← 查询Hash所有字段
    
    // 第三步：缓存命中判断
    if (cacheProduct != null && !cacheProduct.isEmpty()) {
        // 缓存命中：返回缓存数据（热点数据永不过期）
        PmsProduct product = new PmsProduct();  ← 创建商品对象
        product.setProductId(Long.parseLong(cacheProduct.get("productId").toString()));  ← 设置商品ID
        product.setProductName(cacheProduct.get("productName").toString());  ← 设置商品名称
        
        // 返回缓存商品信息
        return product;  ← 直接返回缓存数据（热点数据永不过期）
    }
    
    // 第四步：缓存未命中：查询MySQL数据库
    PmsProduct dbProduct = productMapper.selectById(productId);  ← 查询数据库
    
    // 第五步：数据库查询结果判断
    if (dbProduct != null) {
        // 数据库查询成功：将商品信息存入Redis缓存（不设置过期时间）
        Map<String, Object> productMap = new HashMap<>();  ← 创建Map集合
        productMap.put("productId", dbProduct.getProductId());  ← 设置商品ID字段
        productMap.put("productName", dbProduct.getProductName());  ← 设置商品名称字段
        
        // 存入Redis缓存（不设置过期时间，热点数据永不过期）
        redisTemplate.opsForHash().putAll(cacheKey, productMap);  ← 批量设置Hash字段
        // 注意：不调用expire()方法，热点数据永不过期
        
        // 返回数据库查询商品信息
        return dbProduct;  ← 返回数据库查询结果
    }
    
    // 第六步：商品不存在返回null
    return null;  ← 商品不存在返回null
    
    // 解释：
    // 热点数据永不过期解决缓存击穿：
    // ├── 热点数据缓存不设置过期时间（永不过期）
    // ├── 避免热点数据缓存失效瞬间大量请求穿透缓存
    // ├── 数据更新时同步更新缓存（保持数据一致性）
    // └── 解决问题：避免热点数据缓存击穿导致数据库崩溃
}
```

**方案2：分布式锁互斥更新**
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/ProductService.java

/**
 * 查询商品信息（解决缓存击穿：分布式锁互斥更新）
 * @param productId 商品ID
 * @return 商品信息对象
 */
public PmsProduct getProductByIdWithLock(Long productId) {
    // 第一步：构建Redis缓存Key
    String cacheKey = PRODUCT_INFO_KEY + productId;  ← 缓存Key：product:info:2001
    
    // 第二步：查询Redis缓存商品信息
    Map<Object, Object> cacheProduct = redisTemplate.opsForHash().entries(cacheKey);  ← 查询Hash所有字段
    
    // 第三步：缓存命中判断
    if (cacheProduct != null && !cacheProduct.isEmpty()) {
        // 缓存命中：返回缓存数据
        PmsProduct product = new PmsProduct();  ← 创建商品对象
        product.setProductId(Long.parseLong(cacheProduct.get("productId").toString()));  ← 设置商品ID
        
        // 返回缓存商品信息
        return product;  ← 直接返回缓存数据
    }
    
    // 第四步：缓存未命中：获取分布式锁（解决缓存击穿）
    String lockKey = "lock:product:" + productId;  ← 分布式锁Key：lock:product:2001
    
    // 尝试获取分布式锁（SETNX实现）
    Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);
    // 解释：
    // setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS)：SETNX命令
    // ├── lockKey：分布式锁Key
    // ├── "1"：锁值（任意值）
    // ├── 10：锁过期时间10秒（防止死锁）
    // ├── TimeUnit.SECONDS：时间单位秒
    // └── 返回true：获取锁成功，返回false：获取锁失败（其他线程持有锁）
    
    // 第五步：分布式锁获取判断
    if (lockAcquired) {
        // 获取锁成功：查询数据库重建缓存
        try {
            // 查询MySQL数据库
            PmsProduct dbProduct = productMapper.selectById(productId);  ← 查询数据库
            
            // 数据库查询成功：将商品信息存入Redis缓存
            if (dbProduct != null) {
                Map<String, Object> productMap = new HashMap<>();  ← 创建Map集合
                productMap.put("productId", dbProduct.getProductId());  ← 设置商品ID字段
                productMap.put("productName", dbProduct.getProductName());  ← 设置商品名称字段
                
                // 存入Redis缓存
                redisTemplate.opsForHash().putAll(cacheKey, productMap);  ← 批量设置Hash字段
                redisTemplate.expire(cacheKey, PRODUCT_INFO_EXPIRE, TimeUnit.SECONDS);  ← 设置过期时间
                
                // 返回数据库查询商品信息
                return dbProduct;  ← 返回数据库查询结果
            }
            
            // 商品不存在返回null
            return null;  ← 商品不存在返回null
        } finally {
            // 释放分布式锁（避免死锁）
            redisTemplate.delete(lockKey);  ← 删除分布式锁Key
        }
    } else {
        // 获取锁失败：等待其他线程重建缓存后重新查询缓存
        try {
            // 等待100毫秒（避免频繁查询数据库）
            Thread.sleep(100);  ← 等待100毫秒
        } catch (InterruptedException e) {
            e.printStackTrace();  ← 异常处理
        }
        
        // 重新查询缓存（其他线程已重建缓存）
        return getProductByIdWithLock(productId);  ← 递归调用重新查询缓存
    }
    
    // 解释：
    // 分布式锁解决缓存击穿：
    // ├── 缓存失效时：多个并发请求竞争分布式锁
    // ├── 只有获取锁的请求：查询数据库重建缓存
    // ├── 未获取锁的请求：等待后重新查询缓存
    // ├── 避免多个请求同时查询数据库（数据库压力）
    // └── 解决问题：避免热点数据缓存击穿导致数据库崩溃
}
```

---

### 7.3 缓存雪崩问题详解

#### 缓存雪崩定义

**缓存雪崩**：大量缓存同时过期，大量请求瞬间穿透缓存访问数据库，导致数据库崩溃。

**小白类比**：**图书馆热门书架所有书同时下架**
```
缓存雪崩 ←→ 图书馆热门书架所有书同时下架

传统方案：
热门书架100本畅销书（缓存存在）
      ↓
晚上12点所有书借书期限到期（缓存同时过期）
      ↓
第二天早上1000个学生来借书（并发请求）
      ↓
热门书架所有书都下架了（缓存全部失效）
      ↓
1000个学生全部去书库查询书（缓存穿透）
      ↓
书库瞬间承受1000个查询请求（数据库崩溃）

问题：
├── 大量缓存同时过期（热门书架所有书同时下架）
├── 大量请求瞬间穿透缓存访问数据库（缓存雪崩）
├── 数据库瞬间承受大量查询压力（数据库崩溃）
└── 系统瘫痪（图书馆服务中断）

类比对应关系：
├── 热门书架所有书 ←→ 大量缓存数据
├── 借书期限到期 ←→ 缓存同时过期
├── 1000个学生借书 ←→ 大量并发请求
└── 书库崩溃 ←→ 数据库崩溃
```

#### 缓存雪崩解决方案

**方案1：缓存过期时间随机分散**
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/ProductService.java

import java.util.Random;  ← Random随机数类

/**
 * 查询商品信息（解决缓存雪崩：缓存过期时间随机分散）
 * @param productId 商品ID
 * @return 商品信息对象
 */
public PmsProduct getProductByIdWithRandomExpire(Long productId) {
    // 第一步：构建Redis缓存Key
    String cacheKey = PRODUCT_INFO_KEY + productId;  ← 缓存Key：product:info:2001
    
    // 第二步：查询Redis缓存商品信息
    Map<Object, Object> cacheProduct = redisTemplate.opsForHash().entries(cacheKey);  ← 查询Hash所有字段
    
    // 第三步：缓存命中判断
    if (cacheProduct != null && !cacheProduct.isEmpty()) {
        // 缓存命中：返回缓存数据
        PmsProduct product = new PmsProduct();  ← 创建商品对象
        product.setProductId(Long.parseLong(cacheProduct.get("productId").toString()));  ← 设置商品ID
        
        // 返回缓存商品信息
        return product;  ← 直接返回缓存数据
    }
    
    // 第四步：缓存未命中：查询MySQL数据库
    PmsProduct dbProduct = productMapper.selectById(productId);  ← 查询数据库
    
    // 第五步：数据库查询结果判断
    if (dbProduct != null) {
        // 数据库查询成功：将商品信息存入Redis缓存
        Map<String, Object> productMap = new HashMap<>();  ← 创建Map集合
        productMap.put("productId", dbProduct.getProductId());  ← 设置商品ID字段
        productMap.put("productName", dbProduct.getProductName());  ← 设置商品名称字段
        
        // 存入Redis缓存
        redisTemplate.opsForHash().putAll(cacheKey, productMap);  ← 批量设置Hash字段
        
        // 设置缓存过期时间（基础过期时间 + 随机时间，避免同时过期）
        Random random = new Random();  ← 创建随机数对象
        long randomExpire = PRODUCT_INFO_EXPIRE + random.nextInt(600);  ← 基础过期时间7200秒 + 随机时间0~600秒
        redisTemplate.expire(cacheKey, randomExpire, TimeUnit.SECONDS);  ← 设置随机过期时间
        
        // 返回数据库查询商品信息
        return dbProduct;  ← 返回数据库查询结果
    }
    
    // 第六步：商品不存在返回null
    return null;  ← 商品不存在返回null
    
    // 解释：
    // 缓存过期时间随机分散解决缓存雪崩：
    // ├── 基础过期时间：7200秒（2小时）
    // ├── 随机时间：0~600秒（0~10分钟）
    // ├── 实际过期时间：7200~7800秒（每个商品缓存过期时间不同）
    // ├── 避免所有商品缓存同时过期（缓存雪崩）
    // └── 解决问题：避免大量缓存同时失效导致数据库崩溃
}
```

**方案2：Redis高可用集群**
```
Redis高可用集群方案：
├── Redis主从复制（Master-Slave）
│   ├── Master主节点：读写数据
│   ├── Slave从节点：复制主节点数据（只读）
│   ├── 主节点故障：从节点自动升级为主节点
│   └── 解决问题：避免Redis单点故障导致缓存全部失效
├── Redis哨兵模式（Sentinel）
│   ├── Sentinel哨兵节点：监控Master主节点状态
│   ├── Master故障：Sentinel自动选举新Master
│   ├── 自动故障转移：从节点升级为主节点
│   └── 解决问题：Redis自动故障恢复
└── Redis Cluster集群
    ├── 多个Redis节点分片存储数据（数据分片）
    ├── 每个节点负责一部分数据（16384个槽位）
    ├── 单节点故障：其他节点继续提供服务
    └── 解决问题：Redis高可用+数据分片负载均衡

Redis集群部署架构：
┌──────────────────────────────────────┐
│   Redis Cluster集群（6节点）           │
├──────────────────────────────────────┤
│   Master1 ←→ Slave1                   │
│   Master2 ←→ Slave2                   │
│   Master3 ←→ Slave3                   │
└──────────────────────────────────────┘

注意：Redis集群部署复杂，本项目暂不采用集群方案
老爹项目采用单机Redis，生产环境建议使用Redis集群
```

---

## 第8章：小白避坑指南

### 8.1 Redis常见错误详解

#### 错误1：Redis连接超时

**错误现象**：
```
错误提示：
io.lettuce.core.RedisConnectionException: Unable to connect to 127.0.0.1:6379

错误原因：
├── Redis服务未启动（redis-server未运行）
├── Redis端口配置错误（application.yml port配置错误）
├── Redis密码配置错误（application.yml password配置错误）
└── Redis防火墙拦截（防火墙阻止Redis端口6379）
```

**解决方法**：
```bash
# 步骤1：检查Redis服务是否启动
net start | findstr Redis
# 输出：Redis（Redis服务已启动）
# 或输出：空（Redis服务未启动）

# 步骤2：启动Redis服务（未启动时执行）
net start Redis

# 步骤3：验证Redis连接
redis-cli ping
# 输出：PONG（Redis服务正常）

# 步骤4：检查application.yml配置
spring:
  redis:
    host: 127.0.0.1  ← 检查IP地址是否正确
    port: 6379  ← 检查端口号是否正确
    password:  ← 检查密码是否正确（无密码留空）
```

---

#### 错误2：Redis存储乱码

**错误现象**：
```bash
# Redis客户端查询数据出现乱码
127.0.0.1:6379> get user:1001
"\xAC\xED\x00\x05t\x00\x0B张三"  ← 乱码（二进制数据）

错误原因：
├── RedisTemplate默认序列化：JdkSerializationRedisSerializer
├── Java对象序列化：转换为二进制数据
└── Redis存储：二进制数据不可读
```

**解决方法**：
```java
// 解决方法：配置RedisTemplate序列化方式（RedisConfig配置类）
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/config/RedisConfig.java

@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // 设置String序列化器（键Key序列化）
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);  ← 键序列化为String
        template.setHashKeySerializer(stringSerializer);  ← Hash字段序列化为String
        
        // 设置Jackson JSON序列化器（值Value序列化）
        Jackson2JsonRedisSerializer<Object> jsonSerializer = 
            new Jackson2JsonRedisSerializer<>(Object.class);
        template.setValueSerializer(jsonSerializer);  ← 值序列化为JSON
        template.setHashValueSerializer(jsonSerializer);  ← Hash值序列化为JSON
        
        template.afterPropertiesSet();
        return template;
    }
}

// 配置后Redis存储可读字符串：
127.0.0.1:6379> get user:1001
"{\"userId\":1001,\"username\":\"张三\",\"email\":\"zhangsan@qq.com\"}"  ← 可读JSON
```

---

#### 错误3：缓存数据不一致

**错误现象**：
```
错误场景：
├── MySQL数据库更新用户信息（张三→李四）
├── Redis缓存未更新（缓存仍是张三）
├── 查询用户信息返回缓存数据（返回张三，错误！）
└── 数据库与缓存数据不一致（数据不一致问题）

错误原因：
├── 更新数据库未同步更新缓存
├── 更新数据库未删除旧缓存
└── 缓存过期时间过长（缓存未及时失效）
```

**解决方法**：
```java
// 解决方法1：更新数据库删除旧缓存（推荐）
public Boolean updateUser(SysUser user) {
    // 第一步：更新MySQL数据库
    int updateResult = userMapper.updateById(user);  ← 更新数据库
    
    // 第二步：数据库更新成功删除旧缓存
    if (updateResult > 0) {
        String cacheKey = USER_INFO_KEY + user.getUserId();  ← 构建缓存Key
        redisTemplate.delete(cacheKey);  ← 删除旧缓存（下次查询重新缓存最新数据）
        return true;  ← 更新成功
    }
    
    return false;  ← 更新失败
}

// 解决方法2：更新数据库同步更新缓存（可能出现不一致）
public Boolean updateUserWithCache(SysUser user) {
    // 第一步：更新MySQL数据库
    int updateResult = userMapper.updateById(user);  ← 更新数据库
    
    // 第二步：数据库更新成功同步更新缓存
    if (updateResult > 0) {
        String cacheKey = USER_INFO_KEY + user.getUserId();  ← 构建缓存Key
        
        Map<String, Object> userMap = new HashMap<>();  ← 创建Map集合
        userMap.put("userId", user.getUserId());  ← 设置用户ID字段
        userMap.put("username", user.getUsername());  ← 设置用户名字段
        
        redisTemplate.opsForHash().putAll(cacheKey, userMap);  ← 同步更新缓存
        redisTemplate.expire(cacheKey, USER_INFO_EXPIRE, TimeUnit.SECONDS);  ← 设置过期时间
        
        return true;  ← 更新成功
    }
    
    return false;  ← 更新失败
}

// 推荐方案：更新数据库删除旧缓存（缓存失效策略）
// ├── 更新数据库 → 删除旧缓存（避免数据不一致）
// ├── 下次查询 → 重新缓存最新数据（缓存重建）
// └── 避免：更新数据库+更新缓存（可能出现数据不一致）
```

---

### 8.2 Redis性能优化建议

#### 优化1：避免使用KEYS *命令

**KEYS *命令问题**：
```
KEYS *命令：查询所有键（生产环境禁止！）

问题：
├── KEYS *命令阻塞Redis服务（查询所有键慢）
├── Redis单线程：KEYS *阻塞期间无法处理其他请求
├── 大量键时：KEYS *查询耗时数秒（阻塞数秒）
└── 生产环境：禁止使用KEYS *命令！

替代方案：SCAN命令增量遍历键（不阻塞Redis）
├── SCAN命令：增量遍历键（每次返回部分键）
├── 不阻塞Redis：SCAN命令不阻塞Redis服务
├── 游标遍历：SCAN返回游标cursor，继续遍历
└── 推荐使用：SCAN命令替代KEYS命令
```

**SCAN命令示例**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/UserService.java

/**
 * 查询所有用户缓存Key（使用SCAN命令替代KEYS *）
 * @return 用户缓存Key集合
 */
public Set<String> getAllUserCacheKeys() {
    // 使用ScanOptions配置SCAN命令
    ScanOptions scanOptions = ScanOptions.scanOptions()
        .match("user:*")  ← 匹配模式：user:*（查询所有以"user:"开头的键）
        .count(100)  ← 每次返回100个键
        .build();  ← 构建ScanOptions对象
    
    // 使用redisTemplate.scan()增量遍历键
    Cursor<byte[]> cursor = redisTemplate.getConnectionFactory().getConnection().scan(scanOptions);
    // 解释：
    // scan(scanOptions)：增量遍历键（不阻塞Redis）
    // Cursor<byte[]>：游标对象（包含键集合+游标cursor）
    
    // 遍历游标获取所有键
    Set<String> keys = new HashSet<>();  ← 创建Set集合
    while (cursor.hasNext()) {
        keys.add(new String(cursor.next()));  ← 添加键到Set集合
    }
    
    // 返回所有键集合
    return keys;  ← 返回键集合
}
```

---

#### 优化2：使用Pipeline批量操作

**Pipeline批量操作优化**：
```
Pipeline批量操作：一次性发送多个Redis命令（减少网络往返）

传统方案：
├── SET user:1001 "张三" ←→ Redis（网络往返1次）
├── SET user:1002 "李四" ←→ Redis（网络往返1次）
├── SET user:1003 "王五" ←→ Redis（网络往返1次）
└── 总耗时：3次网络往返（慢）

Pipeline优化方案：
├── Pipeline批量发送3个SET命令 ←→ Redis（网络往返1次）
├── Redis批量执行3个SET命令
├── Redis批量返回3个结果 ←→ Java（网络往返1次）
└── 总耗时：1次网络往返（快，提升3倍性能）

Pipeline适用场景：
├── 批量插入数据（批量插入用户信息）
├── 批量查询数据（批量查询商品信息）
└── 大量Redis命令（减少网络往返）
```

**Pipeline批量操作示例**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/UserService.java

/**
 * 批量插入用户信息缓存（使用Pipeline优化）
 * @param userList 用户信息列表
 */
public void batchInsertUserCache(List<SysUser> userList) {
    // 使用redisTemplate.executePipelined()批量操作
    redisTemplate.executePipelined(new SessionCallback<Object>() {
        @Override
        public Object execute(RedisOperations operations) throws DataAccessException {
            // 遍历用户列表批量插入缓存
            for (SysUser user : userList) {
                String cacheKey = USER_INFO_KEY + user.getUserId();  ← 构建缓存Key
                
                Map<String, Object> userMap = new HashMap<>();  ← 创建Map集合
                userMap.put("userId", user.getUserId());  ← 设置用户ID字段
                userMap.put("username", user.getUsername());  ← 设置用户名字段
                
                // 执行HSET命令（批量发送）
                operations.opsForHash().putAll(cacheKey, userMap);  ← 执行HSET命令
                operations.expire(cacheKey, USER_INFO_EXPIRE, TimeUnit.SECONDS);  ← 执行EXPIRE命令
            }
            
            // 返回null（Pipeline批量操作返回null）
            return null;  ← Pipeline批量操作返回null
        }
    });
    
    // 解释：
    // executePipelined(SessionCallback)：批量执行Redis命令（减少网络往返）
    // SessionCallback：Redis操作回调接口（批量执行命令）
    // Pipeline优化：一次性发送所有命令（网络往返1次）
    // 性能提升：批量操作比单个操作快10倍
}
```

---

#### 优化3：合理设置过期时间

**过期时间设置建议**：
```
缓存过期时间设置原则：

原则1：热点数据设置较长过期时间
├── 用户信息缓存：3600秒（1小时）
├── 商品信息缓存：7200秒（2小时）
├── 商品分类缓存：86400秒（1天）
└── 热点数据过期时间长：减少缓存重建频率

原则2：临时数据设置较短过期时间
├── 用户Token缓存：3600秒（1小时）
├── 验证码缓存：300秒（5分钟）
├── Session缓存：1800秒（30分钟）
└── 临时数据过期时间短：自动清理临时数据

原则3：热点数据永不过期（避免缓存击穿）
├── 畅销商品信息缓存：永不过期
├── 热门新闻缓存：永不过期
└── 热点数据永不过期：避免缓存击穿导致数据库崩溃

原则4：过期时间随机分散（避免缓存雪崩）
├── 基础过期时间 + 随机时间
├── 例如：7200秒 + Random(0, 600秒)
├── 实际过期时间：7200~7800秒
└── 避免大量缓存同时过期（缓存雪崩）
```

---

### 8.3 Redis命令速查表

#### Redis String命令速查表

| 命令 | Redis语法 | RedisTemplate方法 | 说明 |
|------|----------|------------------|------|
| **SET** | SET key value | opsForValue().set(key, value) | 设置键值对 |
| **GET** | GET key | opsForValue().get(key) | 查询键值对 |
| **DEL** | DEL key | delete(key) | 删除键值对 |
| **SETEX** | SETEX key seconds value | opsForValue().set(key, value, seconds, TimeUnit.SECONDS) | 设置键值对+过期时间 |
| **SETNX** | SETNX key value | opsForValue().setIfAbsent(key, value) | 键不存在时设置 |
| **INCR** | INCR key | opsForValue().increment(key) | 数值自增1 |
| **DECR** | DECR key | opsForValue().decrement(key) | 数值自减1 |
| **INCRBY** | INCRBY key increment | opsForValue().increment(key, increment) | 数值增加指定值 |

#### Redis Hash命令速查表

| 命令 | Redis语法 | RedisTemplate方法 | 说明 |
|------|----------|------------------|------|
| **HSET** | HSET key field value | opsForHash().put(key, field, value) | 设置Hash字段值 |
| **HGET** | HGET key field | opsForHash().get(key, field) | 查询Hash字段值 |
| **HMSET** | HMSET key field1 val1 field2 val2 | opsForHash().putAll(key, map) | 批量设置Hash字段 |
| **HGETALL** | HGETALL key | opsForHash().entries(key) | 查询Hash所有字段 |
| **HDEL** | HDEL key field | opsForHash().delete(key, field) | 删除Hash字段 |
| **HEXISTS** | HEXISTS key field | opsForHash().hasKey(key, field) | 判断Hash字段是否存在 |
| **HINCRBY** | HINCRBY key field increment | opsForHash().increment(key, field, increment) | Hash数值字段自增 |

#### Redis List命令速查表

| 命令 | Redis语法 | RedisTemplate方法 | 说明 |
|------|----------|------------------|------|
| **LPUSH** | LPUSH key value | opsForList().leftPush(key, value) | 从头部插入元素 |
| **RPUSH** | RPUSH key value | opsForList().rightPush(key, value) | 从尾部插入元素 |
| **LPOP** | LPOP key | opsForList().leftPop(key) | 从头部删除元素 |
| **RPOP** | RPOP key | opsForList().rightPop(key) | 从尾部删除元素 |
| **LRANGE** | LRANGE key start stop | opsForList().range(key, start, stop) | 查询范围元素 |
| **LLEN** | LLEN key | opsForList().size(key) | 查询List长度 |

#### Redis Set命令速查表

| 命令 | Redis语法 | RedisTemplate方法 | 说明 |
|------|----------|------------------|------|
| **SADD** | SADD key member | opsForSet().add(key, member) | 添加集合元素 |
| **SREM** | SREM key member | opsForSet().remove(key, member) | 删除集合元素 |
| **SMEMBERS** | SMEMBERS key | opsForSet().members(key) | 查询集合所有元素 |
| **SISMEMBER** | SISMEMBER key member | opsForSet().isMember(key, member) | 判断元素是否存在 |
| **SCARD** | SCARD key | opsForSet().size(key) | 查询集合元素个数 |

#### Redis ZSet命令速查表

| 命令 | Redis语法 | RedisTemplate方法 | 说明 |
|------|----------|------------------|------|
| **ZADD** | ZADD key score member | opsForZSet().add(key, member, score) | 添加有序集合元素 |
| **ZREM** | ZREM key member | opsForZSet().remove(key, member) | 删除有序集合元素 |
| **ZSCORE** | ZSCORE key member | opsForZSet().score(key, member) | 查询元素分数 |
| **ZRANK** | ZRANK key member | opsForZSet().rank(key, member) | 查询元素排名（升序） |
| **ZREVRANK** | ZREVRANK key member | opsForZSet().reverseRank(key, member) | 查询元素排名（降序） |
| **ZRANGE** | ZRANGE key start stop | opsForZSet().range(key, start, stop) | 查询范围元素（升序） |
| **ZREVRANGE** | ZREVRANGE key start stop | opsForZSet().reverseRange(key, start, stop) | 查询范围元素（降序） |

---

## 第9章：知识扩展与最佳实践

### 9.1 Redis持久化机制详解

#### RDB持久化机制

**RDB持久化定义**：
```
RDB持久化（Redis Database）：定期将内存数据保存到磁盘的快照文件dump.rdb。

小白类比：**图书馆书架定期拍照备份**
RDB持久化 ←→ 图书馆书架定期拍照备份

├── 定期拍照 ←→ RDB快照保存（每隔一段时间保存数据）
├── 拍照照片 ←→ dump.rdb文件（快照文件）
├── 照片备份 ←→ 磁盘存储（数据持久化）
└── 书架恢复 ←→ Redis重启恢复数据（从照片恢复书架）

RDB持久化流程：
├── Redis内存数据（热点书架书籍）
├── 定期触发快照（每隔一段时间拍照）
├── 保存快照到磁盘（照片保存到磁盘）
├── dump.rdb文件（快照文件）
└── Redis重启恢复数据（从照片恢复书架）
```

**RDB持久化配置**：
```conf
# redis.windows.conf配置文件

# RDB快照触发条件
save 900 1     ← 900秒内有1个写操作则保存快照
save 300 10    ← 300秒内有10个写操作则保存快照
save 60 10000  ← 60秒内有10000个写操作则保存快照

# 解释：
# save 900 1：15分钟内有1个写操作则保存快照
# save 300 10：5分钟内有10个写操作则保存快照
# save 60 10000：1分钟内有10000个写操作则保存快照
# 满足任意一个条件：Redis自动触发RDB快照保存

# RDB快照文件名
dbfilename dump.rdb  ← 快照文件名（默认dump.rdb）

# RDB快照保存路径
dir ./  ← 快照文件保存路径（默认Redis安装目录）

# 注意：
# RDB持久化优点：文件小、恢复快、适合备份
# RDB持久化缺点：可能丢失数据（快照间隔期间数据丢失）
```

---

#### AOF持久化机制

**AOF持久化定义**：
```
AOF持久化（Append Only File）：记录所有写操作日志，Redis重启时重新执行日志恢复数据。

小白类比：**图书馆借书记录本完整记录**
AOF持久化 ←→ 图书馆借书记录本完整记录

├── 借书记录 ←→ AOF日志文件appendonly.aof（记录所有写操作）
├── 记录完整 ←→ 每次借书都记录（记录所有写操作）
├── 记录备份 ←→ 磁盘存储（日志持久化）
└── 书架恢复 ←→ Redis重启重新执行日志恢复数据（从记录恢复书架）

AOF持久化流程：
├── Redis写操作（借书、还书、修改书籍信息）
├── 记录写操作日志（每次写操作都记录到日志）
├── 保存日志到磁盘（日志保存到磁盘）
├── appendonly.aof文件（日志文件）
└── Redis重启重新执行日志恢复数据（从日志恢复书架）
```

**AOF持久化配置**：
```conf
# redis.windows.conf配置文件

# AOF持久化开关
appendonly yes  ← 开启AOF持久化（默认no关闭）

# AOF日志文件名
appendfilename "appendonly.aof"  ← AOF日志文件名（默认appendonly.aof）

# AOF日志同步策略
appendfsync everysec  ← 每秒同步日志（默认everysec）
# 解释：
# appendfsync always：每次写操作都同步日志（最安全，性能最低）
# appendfsync everysec：每秒同步日志（平衡安全性和性能，推荐）
# appendfsync no：由操作系统决定同步时机（性能最高，安全性最低）

# 注意：
# AOF持久化优点：数据完整、不易丢失、日志可读
# AOF持久化缺点：文件大、恢复慢、性能比RDB低
```

---

### 9.2 Redis应用场景最佳实践

#### 场景1：分布式Session会话

**分布式Session问题**：
```
传统Session方案：
├── 用户登录：Session存储在Tomcat服务器内存
├── 服务器A：Session存储用户张三登录状态
├── 服务器B：Session没有用户张三登录状态
├── Nginx负载均衡：用户请求转发到服务器B
└── 问题：服务器B没有用户张三Session（用户需要重新登录）

分布式Session方案：
├── 用户登录：Session存储在Redis缓存
├── 所有服务器共享Redis Session（服务器A/B共享Session）
├── Nginx负载均衡：用户请求转发到任意服务器
└── 解决：所有服务器都能访问用户Session（用户无需重新登录）
```

**分布式Session代码实现**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/controller/AuthController.java

/**
 * 用户登录接口（分布式Session存储）
 * @param loginRequest 登录请求参数
 * @return 登录结果
 */
@PostMapping("/login")
public Result login(@RequestBody LoginRequest loginRequest) {
    // 第一步：验证用户名密码
    SysUser user = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
    
    // 第二步：生成用户Token
    String token = JwtUtil.createToken(user.getUserId(), user.getUsername());
    
    // 第三步：存储用户Session到Redis（分布式Session）
    String sessionKey = "session:user:" + user.getUserId();  ← Session Key：session:user:1001
    Map<String, Object> sessionMap = new HashMap<>();  ← 创建Session Map
    sessionMap.put("userId", user.getUserId());  ← 设置用户ID
    sessionMap.put("username", user.getUsername());  ← 设置用户名
    sessionMap.put("token", token);  ← 设置Token
    sessionMap.put("loginTime", System.currentTimeMillis());  ← 设置登录时间
    
    // 存储Session到Redis（Hash类型）
    redisTemplate.opsForHash().putAll(sessionKey, sessionMap);  ← 存储Session
    redisTemplate.expire(sessionKey, 3600, TimeUnit.SECONDS);  ← Session过期时间1小时
    
    // 第四步：返回Token给前端
    return Result.success(token);  ← 返回Token
}

/**
 * 查询用户Session（分布式Session验证）
 * @param userId 用户ID
 * @return 用户Session信息
 */
@GetMapping("/session/{userId}")
public Result getUserSession(@PathVariable Long userId) {
    // 第一步：查询Redis Session
    String sessionKey = "session:user:" + userId;  ← Session Key
    Map<Object, Object> sessionMap = redisTemplate.opsForHash().entries(sessionKey);  ← 查询Session
    
    // 第二步：Session验证
    if (sessionMap == null || sessionMap.isEmpty()) {
        // Session不存在：用户未登录或Session过期
        return Result.error("用户未登录或Session过期");  ← 返回错误
    }
    
    // 第三步：返回Session信息
    return Result.success(sessionMap);  ← 返回Session信息
}
```

---

#### 场景2：分布式锁实现

**分布式锁作用**：
```
分布式锁：多个服务器竞争同一个资源时，使用Redis锁保证只有一个服务器获取资源。

小白类比：**图书馆畅销书抢购锁**
分布式锁 ←→ 图书馆畅销书抢购锁

├── 畅销书抢购 ←→ 秒杀抢购（多个用户抢购同一商品）
├── 抢购锁 ←→ 分布式锁（保证只有一个用户抢购成功）
├── 获取锁成功 ←→ 抢购成功（商品库存扣减）
├── 获取锁失败 ←→ 抢购失败（等待其他用户释放锁）
└── 防止超卖 ←→ 防止库存超卖（商品库存一致性）

分布式锁应用场景：
├── 秒杀抢购：防止商品超卖
├── 库存扣减：防止库存不一致
├── 订单创建：防止订单重复创建
└── 支付处理：防止支付重复处理
```

**分布式锁代码实现**：
```java
// 文件位置：sca-sale-demo/src/main/java/com/zhangsan/sca/service/OrderService.java

/**
 * 秒杀抢购订单创建（使用分布式锁防止超卖）
 * @param productId 商品ID
 * @param userId 用户ID
 * @return 订单创建结果
 */
public Boolean createSeckillOrder(Long productId, Long userId) {
    // 第一步：构建分布式锁Key
    String lockKey = "lock:seckill:" + productId;  ← 分布式锁Key：lock:seckill:2001
    
    // 第二步：尝试获取分布式锁（SETNX实现）
    Boolean lockAcquired = redisTemplate.opsForValue()
        .setIfAbsent(lockKey, userId.toString(), 10, TimeUnit.SECONDS);
    // 解释：
    // setIfAbsent(lockKey, userId, 10, TimeUnit.SECONDS)：SETNX命令
    // ├── lockKey：分布式锁Key
    // ├── userId：锁值（持有锁的用户ID）
    // ├── 10：锁过期时间10秒（防止死锁）
    // ├── TimeUnit.SECONDS：时间单位秒
    // └── 返回true：获取锁成功，返回false：获取锁失败
    
    // 第三步：分布式锁获取判断
    if (!lockAcquired) {
        // 获取锁失败：其他用户正在抢购，返回失败
        return false;  ← 返回false（抢购失败）
    }
    
    // 第四步：获取锁成功：查询商品库存
    try {
        // 查询商品库存（Redis缓存）
        String stockKey = "product:stock:" + productId;  ← 库存Key
        Integer stock = (Integer) redisTemplate.opsForHash().get(stockKey, "stock");  ← 查询库存
        
        // 第五步：库存判断
        if (stock == null || stock <= 0) {
            // 库存不足：抢购失败
            return false;  ← 返回false（库存不足）
        }
        
        // 第六步：库存充足：扣减库存
        redisTemplate.opsForHash().increment(stockKey, "stock", -1);  ← 库存-1
        
        // 第七步：创建订单
        OmsOrder order = new OmsOrder();  ← 创建订单对象
        order.setUserId(userId);  ← 设置用户ID
        order.setProductId(productId);  ← 设置商品ID
        order.setOrderStatus(1);  ← 设置订单状态（待支付）
        
        // 插入订单到数据库
        orderMapper.insert(order);  ← 插入订单
        
        // 第八步：返回抢购成功
        return true;  ← 返回true（抢购成功）
    } finally {
        // 第九步：释放分布式锁（避免死锁）
        redisTemplate.delete(lockKey);  ← 删除分布式锁Key
    }
    
    // 解释：
    // 分布式锁防止超卖：
    // ├── 获取锁：SETNX命令获取锁（保证只有一个用户抢购）
    // ├── 锁过期：10秒过期（防止死锁）
    // ├── 库存扣减：Redis库存缓存扣减（原子操作）
    // ├── 释放锁：finally块释放锁（避免死锁）
    // └── 解决问题：防止秒杀超卖（库存一致性）
}
```

---

## 📖 本章总结

### Redis缓存核心知识点回顾

**Redis基础概念**：
- ✅ 理解缓存定义与作用（图书馆热门书架类比）
- ✅ 理解Redis定义与特点（键值对存储、内存超快）
- ✅ 理解Redis vs MySQL对比（内存vs磁盘、快vs慢）
- ✅ 理解Redis应用场景（热点数据缓存、会话存储、排行榜、分布式锁）

**Redis数据类型**：
- ✅ 掌握String类型（字符串、数值、计数器）
- ✅ 掌握Hash类型（对象属性存储）
- ✅ 掌握List类型（列表、浏览历史）
- ✅ 掌握Set类型（标签、关注）
- ✅ 掌握ZSet类型（排行榜、评分排行）

**Redis键管理与过期策略**：
- ✅ 掌握Redis键管理命令（KEYS、EXISTS、DEL、TTL）
- ✅ 理解Redis键过期机制（惰性删除+定期删除）
- ✅ 掌握Redis键命名规范（业务:模块:ID）

**SpringBoot整合Redis**：
- ✅ 掌握Redis依赖引入（spring-boot-starter-data-redis）
- ✅ 掌握Redis配置（application.yml Redis连接配置）
- ✅ 掌握RedisTemplate配置（序列化方式配置）
- ✅ 掌握RedisTemplate操作（String/Hash/List/Set/ZSet操作）

**Redis缓存实战应用**：
- ✅ 掌握用户信息缓存方案（缓存查询流程）
- ✅ 掌握商品信息缓存方案（缓存查询流程）
- ✅ 理解缓存更新策略（更新数据库删除旧缓存）

**Redis缓存三大问题**：
- ✅ 理解缓存穿透问题（查询不存在数据）
- ✅ 掌握缓存穿透解决方案（缓存空对象）
- ✅ 理解缓存击穿问题（热点数据缓存过期）
- ✅ 掌握缓存击穿解决方案（热点数据永不过期、分布式锁）
- ✅ 理解缓存雪崩问题（大量缓存同时过期）
- ✅ 掌握缓存雪崩解决方案（过期时间随机分散）

**Redis持久化机制**：
- ✅ 理解RDB持久化机制（定期快照保存）
- ✅ 理解AOF持久化机制（日志记录）
- ✅ 理解RDB vs AOF对比（快照vs日志）

**Redis最佳实践**：
- ✅ 掌握分布式Session实现（Redis存储Session）
- ✅ 掌握分布式锁实现（SETNX防止超卖）
- ✅ 掌握Redis性能优化（避免KEYS *、使用Pipeline）

---

## 🎯 学习建议

### 立即验证Redis操作

**1. 启动Redis服务**：
```bash
# Windows服务启动
net start Redis

# 验证Redis连接
redis-cli ping
# 输出：PONG（Redis服务正常）
```

**2. 执行Redis命令验证数据类型**：
```bash
# String类型验证
127.0.0.1:6379> set user:1001 "张三"
OK
127.0.0.1:6379> get user:1001
"张三"

# Hash类型验证
127.0.0.1:6379> hmset user:1002 username "李四" age 25
OK
127.0.0.1:6379> hgetall user:1002
1) "username"
2) "李四"
3) "age"
4) "25"

# List类型验证
127.0.0.1:6379> lpush browse:user:1001 "product:2001"
(integer) 1
127.0.0.1:6379> lrange browse:user:1001 0 -1
1) "product:2001"

# Set类型验证
127.0.0.1:6379> sadd tags:user:1001 "手机"
(integer) 1
127.0.0.1:6379> smembers tags:user:1001
1) "手机"

# ZSet类型验证
127.0.0.1:6379> zadd rank:sales 1000 "product:2001"
(integer) 1
127.0.0.1:6379> zrevrange rank:sales 0 -1 withscores
1) "product:2001"
2) "1000"
```

**3. 验证SpringBoot整合Redis**：
```
打开sca-sale-demo项目 → 查看RedisConfig配置类 → 查看UserService缓存代码 → 启动项目验证Redis缓存效果

验证步骤：
├── 启动Redis服务（net start Redis）
├── 启动SpringBoot项目（IDEA启动）
├── 调用用户查询API（查询用户信息）
├── 查看Redis缓存数据（redis-cli查询缓存）
└── 验证缓存查询速度（第一次慢、第二次快）
```

---

### 准备学习第10册RBAC权限模型

下一册将学习：
- RBAC权限模型基础概念（用户-角色-权限关系）
- RBAC权限表结构设计（用户表、角色表、权限表、关联表）
- RBAC权限查询实现（用户角色查询、角色权限查询）
- RBAC权限拦截实现（Gateway权限过滤器、权限校验）
- RBAC权限管理实战（角色分配权限、用户分配角色）

**核心技能**：理解权限控制原理，实现用户权限校验拦截

---

**老爹，第8册Redis缓存基础已完美完成！**

**Redis缓存是提升性能核心技能，掌握缓存热点数据技能！**

**本册内容涵盖Redis全部核心知识点！**

**下一册将学习RBAC权限模型，理解权限控制原理！**

**是否继续编写第10册RBAC权限模型？** 😊