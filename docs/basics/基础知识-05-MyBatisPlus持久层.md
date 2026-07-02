# 基础知识-05-MyBatisPlus持久层

> **学习目标**:掌握MyBatisPlus框架使用、实体类映射、CRUD操作、条件构造器、分页查询、多表关联查询,理解项目中持久层代码实现原理
> **适用人群**:零基础小白,已完成第1-4册Java+SpringBoot+Maven+MySQL基础学习
> **实践环境**:Windows系统+IDEA开发工具+sca-sale-demo项目代码
> **配套项目**:sca-sale-demo商城项目持久层代码

---

## 第1章 持久层与ORM框架概述

### 1.1 持久层定义与作用

#### 1.1.1 什么是持久层?

**持久层(Persistence Layer)**是**负责数据持久化存储的代码层次**,将程序中的数据保存到数据库,或从数据库读取数据到程序。

**类比理解**:
```
银行系统三层架构:
┌─────────────────────────────────────────────────────┐
│ 表示层(Presentation Layer) ←→ 银行前台             │
│ ┌─────────────────────────────────────────────────┐│
│ │ 作用:接收用户请求,展示结果给用户                  ││
│ │ 技术:网页(HTML/CSS/JS)、手机App、接口API          ││
│ │ 示例:用户点击"查询余额"按钮                       ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
        ↓ 请求数据传递给业务层
┌─────────────────────────────────────────────────────┐
│ 业务层(Business Layer) ←→ 银行柜员                  │
│ ┌─────────────────────────────────────────────────┐│
│ │ 作用:处理业务逻辑,调用持久层获取数据              ││
│ │ 技术:Java Service类、Spring容器管理              ││
│ │ 示例:柜员查询用户账户余额(调用持久层查询数据库)   ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
        ↓ 数据请求传递给持久层
┌─────────────────────────────────────────────────────┐
│ 持久层(Persistence Layer) ←→ 银行档案管理员         │
│ ┌─────────────────────────────────────────────────┐│
│ │ 作用:操作数据库,存储读取数据                      ││
│ │ 技术:MyBatisPlus、JDBC、Hibernate                ││
│ │ 示例:管理员查询数据库用户表,返回余额数据          ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
        ↓ 数据传递回业务层
┌─────────────────────────────────────────────────────┐
│ 数据库(Database) ←→ 银行档案库                      │
│ ┌─────────────────────────────────────────────────┐│
│ │ 作用:持久化存储数据                              ││
│ │ 技术:MySQL、Oracle、PostgreSQL                   ││
│ │ 示例:sys_user表存储用户余额数据                  ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

持久层作用:
1. 将Java对象保存到数据库(INSERT操作)
2. 从数据库读取数据转换为Java对象(SELECT操作)
3. 更新数据库数据(UPDATE操作)
4. 删除数据库数据(DELETE操作)
```

**持久层核心职责**:
```
1. 数据持久化:程序数据 → 数据库存储(程序关闭后数据不丢失)
2. 数据读取:数据库数据 → 程序对象(查询数据库返回Java对象)
3. SQL执行:编写执行SQL语句(INSERT/SELECT/UPDATE/DELETE)
4. 连接管理:数据库连接创建释放(避免连接泄漏)
```

#### 1.1.2 为什么需要ORM框架?

**传统JDBC操作数据库痛点**(手工操作方式):

```java
// ❌ 传统JDBC查询用户数据(手工编写SQL+手工映射结果)
public User findUserById(Long userId) {
    // 步骤1:手工加载驱动(每个方法都要写)
    Class.forName("com.mysql.cj.jdbc.Driver");
    
    // 步骤2:手工创建连接(每个方法都要写,容易忘记关闭)
    Connection conn = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/sca_sale?useSSL=false&serverTimezone=UTC",
        "root",
        "password"
    );
    
    // 步骤3:手工编写SQL语句(容易出错,字段名拼写错误)
    String sql = "SELECT user_id, username, password, email, phone, status FROM sys_user WHERE user_id=?";
    
    // 步骤4:手工创建PreparedStatement(每个方法都要写)
    PreparedStatement ps = conn.prepareStatement(sql);
    ps.setLong(1, userId);  // 手工绑定参数
    
    // 步骤5:手工执行查询(每个方法都要写)
    ResultSet rs = ps.executeQuery();
    
    // 步骤6:手工映射结果集为Java对象(最繁琐,字段名对不上就报错)
    User user = null;
    if (rs.next()) {
        user = new User();
        user.setUserId(rs.getLong("user_id"));  // 手工映射user_id字段
        user.setUsername(rs.getString("username"));  // 手工映射username字段
        user.setPassword(rs.getString("password"));  // 手工映射password字段
        user.setEmail(rs.getString("email"));  // 手工映射email字段
        user.setPhone(rs.getString("phone"));  // 手工映射phone字段
        user.setStatus(rs.getInt("status"));  // 手工映射status字段
        // ...每个字段都要手工映射,非常繁琐!
    }
    
    // 步骤7:手工关闭资源(容易忘记关闭导致连接泄漏)
    rs.close();
    ps.close();
    conn.close();
    
    return user;
}

// 痛点总结:
// 1. 代码冗长:一个简单查询写了30行代码
// 2. 手工映射繁琐:每个字段都要手工调用rs.getString()映射
// 3. 字段名容易错:rs.getString("user_name")写错为rs.getString("username")
// 4. 连接容易泄漏:忘记关闭Connection导致数据库连接耗尽
// 5. SQL硬编码:SQL语句写在Java代码中,修改SQL需要改Java代码
```

**ORM框架解决痛点**(自动操作方式):

```java
// ✅ MyBatisPlus查询用户数据(自动映射+一行代码搞定)
@Autowired  // 自动注入UserMapper(MyBatisPlus自动创建实现)
private UserMapper userMapper;

public User findUserById(Long userId) {
    // 一行代码搞定查询+自动映射结果为User对象
    return userMapper.selectById(userId);
    // MyBatisPlus自动完成:
    // 1. 自动创建数据库连接(不需要手工DriverManager.getConnection)
    // 2. 自动执行SQL: SELECT * FROM sys_user WHERE user_id=1
    // 3. 自动映射结果集为User对象(字段名自动对应属性名)
    // 4. 自动关闭连接(不需要手工close)
}

// 优势总结:
// 1. 代码简洁:一行代码完成查询
// 2. 自动映射:MyBatisPlus自动将数据库字段映射为Java属性
// 3. 字段名安全:属性名与字段名自动对应,不会写错
// 4. 连接自动管理:MyBatisPlus自动管理连接池,不会泄漏
// 5. SQL配置化:SQL语句写在配置文件,修改SQL不改Java代码
```

---

### 1.2 ORM框架原理

#### 1.2.1 ORM定义

**ORM(Object-Relational Mapping)**是**对象-关系映射技术**,将Java对象与数据库表建立映射关系,自动完成对象与表的转换。

**ORM核心映射关系**:

```
┌─────────────────────────────────────────────────────┐
│ ORM映射关系                                          │
│ ┌─────────────────────────────────────────────────┐│
│ │ Java对象(Object) ←→ 数据库表(Table)              ││
│ │ 示例:User对象 ←→ sys_user表                      ││
│ │   User对象每个实例 ←→ sys_user表一行数据         ││
│ └─────────────────────────────────────────────────┘│
│ ┌─────────────────────────────────────────────────┐│
│ │ Java属性(Property) ←→ 数据库列(Column)           ││
│ │ 示例:User.username属性 ←→ sys_user.username列    ││
│ │   User.username="zhangsan" ←→ username='zhangsan' ││
│ └─────────────────────────────────────────────────┘│
│ ┌─────────────────────────────────────────────────┐│
│ │ Java方法(Method) ←→ SQL语句(SQL)                 ││
│ │ 示例:userMapper.selectById(1) ←→ SELECT * FROM sys_user WHERE user_id=1 ││
│ │   调用方法自动执行对应SQL语句                     ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

ORM自动转换流程:
┌─────────────────────────────────────────────────────┐
│ Java对象 → 数据库表                                  │
│ ┌─────────────────────────────────────────────────┐│
│ │ Java对象                                         ││
│ │ User user = new User();                          ││
│ │ user.setUsername("zhangsan");                    ││
│ │ user.setPassword("abc123");                      ││
│ └─────────────────────────────────────────────────┘│
│         ↓ ORM框架自动转换                           │
│ ┌─────────────────────────────────────────────────┐│
│ │ SQL语句                                          ││
│ │ INSERT INTO sys_user(username, password)         ││
│ │ VALUES('zhangsan', 'abc123')                     ││
│ └─────────────────────────────────────────────────┘│
│         ↓ 执行SQL                                   │
│ ┌─────────────────────────────────────────────────┐│
│ │ 数据库表                                         ││
│ │ sys_user表新增一行数据:                          ││
│ │ | username | password |                          ││
│ │ | zhangsan | abc123   |                          ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

数据库表 → Java对象:
┌─────────────────────────────────────────────────────┐
│ 数据库表                                             │
│ sys_user表一行数据:                                  │
│ | user_id | username | password | email |           │
│ | 1       | zhangsan | abc123   | zs@qq.com|        │
└─────────────────────────────────────────────────────┘
        ↓ ORM框架自动转换
┌─────────────────────────────────────────────────────┐
│ Java对象                                             │
│ User对象(自动创建并赋值):                            │
│ user.userId = 1                                     │
│ user.username = "zhangsan"                          │
│ user.password = "abc123"                            │
│ user.email = "zs@qq.com"                            │
└─────────────────────────────────────────────────────┘
```

#### 1.2.2 MyBatisPlus vs MyBatis vs Hibernate

**ORM框架对比**:

| ORM框架 | 特点 | 优势 | 劣势 | 适用场景 |
|---------|------|------|------|----------|
| **JDBC** | Java原生数据库操作API | 完全控制SQL、性能最优 | 代码冗长、手工映射繁琐、连接管理复杂 | 学习数据库基础、底层性能优化 |
| **Hibernate** | 全自动ORM框架(全自动映射) | 完全自动化、无需编写SQL、跨数据库方言 | 学习成本高、复杂查询性能差、灵活性低 | 企业应用、简单CRUD操作 |
| **MyBatis** | 半自动ORM框架(SQL配置化) | SQL灵活控制、性能优化方便、学习成本低 | 手工映射结果集、字段映射繁琐 | 复杂SQL查询、性能要求高场景 |
| **MyBatisPlus** | MyBatis增强工具(自动映射+CRUD增强) | MyBatis灵活+自动映射+通用CRUD+代码生成 | 复杂多表关联查询需要手工配置 | 企业应用、商城项目、主流选择 |

**MyBatisPlus核心优势**:

```
MyBatisPlus = MyBatis + Plus(增强功能)

┌─────────────────────────────────────────────────────┐
│ 继承MyBatis优势                                      │
│ ┌─────────────────────────────────────────────────┐│
│ │ 1. SQL灵活控制:复杂查询可手工编写SQL              ││
│ │ 2. 性能优化:SQL可针对性优化                      ││
│ │ 3. 学习成本低:熟悉SQL即可上手                    ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ Plus增强功能                                         │
│ ┌─────────────────────────────────────────────────┐│
│ │ 1. 通用CRUD:BaseMapper提供selectById/insert等    ││ ←无需编写SQL
│ │ 2. 自动映射:结果集自动映射为Java对象              ││ ←无需手工映射
│ │ 3. 条件构造器:QueryWrapper动态构建WHERE条件       ││ ←无需拼接SQL
│ │ 4. 分页插件:Page对象自动分页                     ││ ←无需手工LIMIT
│ │ 5. 代码生成器:自动生成Entity/Mapper/Service代码   ││ ←无需手工编写
│ │ 6. 逻辑删除:自动将DELETE转为UPDATE status=2      ││ ←无需手工UPDATE
│ │ 7. 自动填充:create_time自动填充当前时间           ││ ←无需手工setCreateTime
│ │ 8. 性能分析:打印SQL执行时间分析性能               ││ ←方便性能优化
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

---

### 1.3 MyBatisPlus核心组件

#### 1.3.1 MyBatisPlus架构图

**MyBatisPlus三层架构**:

```
┌─────────────────────────────────────────────────────┐
│ SpringBoot整合层                                     │
│ ┌─────────────────────────────────────────────────┐│
│ │ mybatis-plus-boot-starter                       ││ ←SpringBoot自动配置
│ │   自动配置SqlSessionFactory(数据库连接工厂)      ││
│ │   自动扫描Mapper接口(创建Mapper实现类)           ││
│ │   自动配置分页插件(分页拦截器)                   ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
        ↓ 整合SpringBoot自动配置
┌─────────────────────────────────────────────────────┐
│ MyBatisPlus核心层                                    │
│ ┌─────────────────────────────────────────────────┐│
│ │ BaseMapper<T>(通用Mapper接口)                    ││ ←提供通用CRUD方法
│ │   - selectById(id)         根据ID查询            ││
│ │   - selectList(wrapper)    条件查询              ││
│ │   - insert(entity)         插入数据              ││
│ │   - updateById(entity)     根据ID更新            ││
│ │   - deleteById(id)         根据ID删除            ││
│ │                                                ││
│ │ QueryWrapper<T>(条件构造器)                      ││ ←动态构建WHERE条件
│ │   - eq("username", "张三")  WHERE username='张三'││
│ │   - like("email", "qq")     WHERE email LIKE '%qq%'││
│ │   - between("age", 18, 60)  WHERE age BETWEEN 18 AND 60││
│ │                                                ││
│ │ Page<T>(分页对象)                                ││ ←封装分页信息
│ │   - current(当前页码)                           ││
│ │   - size(每页条数)                              ││
│ │   - total(总记录数)                             ││
│ │   - records(当前页数据列表)                     ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
        ↓ 核心组件执行SQL
┌─────────────────────────────────────────────────────┐
│ MyBatis底层层                                        │
│ ┌─────────────────────────────────────────────────┐│
│ │ SqlSessionFactory(Session工厂)                   ││ ←创建SqlSession
│ │ SqlSession(Session对象)                          ││ ←执行SQL的会话对象
│ │   - selectOne("sqlId", param)   查询单条数据      ││
│ │   - selectList("sqlId", param)  查询多条数据      ││
│ │   - insert("sqlId", param)      插入数据          ││
│ │   - update("sqlId", param)      更新数据          ││
│ │   - delete("sqlId", param)      删除数据          ││
│ │                                                ││
│ │ MappedStatement(SQL映射对象)                     ││ ←封装SQL语句信息
│ │   - sqlId: namespace + sqlId(唯一标识SQL)        ││
│ │   - sqlSource: SQL语句内容                       ││
│ │   - parameterType: 参数类型                      ││
│ │   - resultType: 结果类型                        ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
        ↓ MyBatis底层执行SQL
┌─────────────────────────────────────────────────────┐
│ JDBC执行层                                           │
│ ┌─────────────────────────────────────────────────┐│
│ │ JDBC API                                         ││ ←Java原生数据库操作API
│ │   - Connection(数据库连接)                       ││
│ │   - PreparedStatement(SQL执行对象)               ││
│ │   - ResultSet(结果集)                            ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
        ↓ JDBC驱动连接数据库
┌─────────────────────────────────────────────────────┐
│ 数据库层                                             │
│ ┌─────────────────────────────────────────────────┐│
│ │ MySQL数据库                                      ││ ←持久化存储数据
│ │   - sys_user表                                   ││
│ │   - sys_role表                                   ││
│ │   - sys_user_role表                             ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

#### 1.3.2 MyBatisPlus核心类详解

**1. BaseMapper接口**(通用Mapper):

```java
// BaseMapper<T>接口(MyBatisPlus提供通用CRUD方法)
// T:实体类类型(如User、Role、Product)
public interface BaseMapper<T> {
    
    // ========== 插入方法 INSERT ========== //
    /**
     * 插入一条记录
     * @param entity 实体对象
     * @return 影响行数(1表示插入成功)
     */
    int insert(T entity);  // 自动生成SQL: INSERT INTO 表名(列名) VALUES(值)
    
    // ========== 删除方法 DELETE ========== //
    /**
     * 根据ID删除一条记录
     * @param id 主键ID
     * @return 影响行数(1表示删除成功)
     */
    int deleteById(Serializable id);  // 自动生成SQL: DELETE FROM 表名 WHERE 主键=id
    
    /**
     * 根据条件删除记录
     * @param wrapper 条件构造器
     * @return 影响行数
     */
    int delete(Wrapper<T> wrapper);  // 自动生成SQL: DELETE FROM 表名 WHERE 条件
    
    // ========== 更新方法 UPDATE ========== //
    /**
     * 根据ID更新一条记录
     * @param entity 实体对象(包含主键ID)
     * @return 影响行数(1表示更新成功)
     */
    int updateById(T entity);  // 自动生成SQL: UPDATE 表名 SET 列名=值 WHERE 主键=id
    
    /**
     * 根据条件更新记录
     * @param entity 实体对象(包含更新字段)
     * @param wrapper 条件构造器
     * @return 影响行数
     */
    int update(T entity, Wrapper<T> wrapper);  // 自动生成SQL: UPDATE 表名 SET 列名=值 WHERE 条件
    
    // ========== 查询方法 SELECT ========== //
    /**
     * 根据ID查询一条记录
     * @param id 主键ID
     * @return 实体对象(自动映射结果集)
     */
    T selectById(Serializable id);  // 自动生成SQL: SELECT * FROM 表名 WHERE 主键=id
    
    /**
     * 根据条件查询一条记录
     * @param wrapper 条件构造器
     * @return 实体对象
     */
    T selectOne(Wrapper<T> wrapper);  // 自动生成SQL: SELECT * FROM 表名 WHERE 条件 LIMIT 1
    
    /**
     * 根据条件查询多条记录
     * @param wrapper 条件构造器
     * @return 实体对象列表
     */
    List<T> selectList(Wrapper<T> wrapper);  // 自动生成SQL: SELECT * FROM 表名 WHERE 条件
    
    /**
     * 查询所有记录
     * @return 实体对象列表
     */
    List<T> selectList();  // 自动生成SQL: SELECT * FROM 表名
    
    /**
     * 根据条件查询记录数量
     * @param wrapper 条件构造器
     * @return 记录数量
     */
    Integer selectCount(Wrapper<T> wrapper);  // 自动生成SQL: SELECT COUNT(*) FROM 表名 WHERE 条件
    
    /**
     * 分页查询记录
     * @param page 分页对象
     * @param wrapper 条件构造器
     * @return 分页对象(包含当前页数据)
     */
    IPage<T> selectPage(IPage<T> page, Wrapper<T> wrapper);  // 自动生成SQL: SELECT * FROM 表名 WHERE 条件 LIMIT M, N
}
```

**2. QueryWrapper条件构造器**(动态构建WHERE条件):

```java
// QueryWrapper<T>(条件构造器,动态构建WHERE条件)
// 示例:查询username='zhangsan'且status=1的用户
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.eq("username", "zhangsan")  // WHERE username = 'zhangsan'
       .eq("status", 1);            // AND status = 1

// 等价SQL: SELECT * FROM sys_user WHERE username='zhangsan' AND status=1

// QueryWrapper常用方法:
QueryWrapper<T> wrapper = new QueryWrapper<>();
wrapper.eq("列名", 值)        // 等于: WHERE 列名 = 值
      .ne("列名", 值)        // 不等于: WHERE 列名 != 值
      .gt("列名", 值)        // 大于: WHERE 列名 > 值
      .ge("列名", 值)        // 大于等于: WHERE 列名 >= 值
      .lt("列名", 值)        // 小于: WHERE 列名 < 值
      .le("列名", 值)        // 小于等于: WHERE 列名 <= 值
      .between("列名", 值1, 值2)  // 范围: WHERE 列名 BETWEEN 值1 AND 值2
      .like("列名", 值)      // 模糊查询: WHERE 列名 LIKE '%值%'
      .likeLeft("列名", 值)  // 左模糊: WHERE 列名 LIKE '%值'
      .likeRight("列名", 值) // 右模糊: WHERE 列名 LIKE '值%'
      .in("列名", 值列表)    // 列表查询: WHERE 列名 IN (值1, 值2, 值3)
      .notIn("列名", 值列表) // 不在列表: WHERE 列名 NOT IN (值1, 值2, 值3)
      .isNull("列名")        // NULL判断: WHERE 列名 IS NULL
      .isNotNull("列名")     // 非NULL判断: WHERE 列名 IS NOT NULL
      .orderByAsc("列名")    // 升序排序: ORDER BY 列名 ASC
      .orderByDesc("列名")   // 降序排序: ORDER BY 列名 DESC
      .last("LIMIT 10")      // 拼接SQL片段: LIMIT 10
```

---

## 第2章 MyBatisPlus配置详解

### 2.1 依赖引入

#### 2.1.1 pom.xml依赖配置

**MyBatisPlus依赖引入**(pom.xml):

```xml
<!-- pom.xml文件(项目根目录pom.xml) -->
<dependencies>
    <!-- ========== MyBatisPlus Starter依赖 ========== -->
    <!-- MyBatisPlus SpringBoot Starter(自动配置MyBatisPlus) -->
    <dependency>
        <groupId>com.baomidou</groupId>  <!-- Maven坐标groupId(组织名) -->
        <artifactId>mybatis-plus-boot-starter</artifactId>  <!-- Maven坐标artifactId(模块名) -->
        <version>3.5.3.1</version>  <!-- MyBatisPlus版本号(与SpringBoot版本兼容) -->
    </dependency>
    
    <!-- ========== MySQL驱动依赖 ========== -->
    <!-- MySQL Connector/J(MySQL官方JDBC驱动) -->
    <dependency>
        <groupId>com.mysql</groupId>  <!-- MySQL官方groupId -->
        <artifactId>mysql-connector-j</artifactId>  <!-- MySQL驱动artifactId(新版本8.0+) -->
        <version>8.0.33</version>  <!-- MySQL驱动版本(与MySQL 8.0.29兼容) -->
    </dependency>
    
    <!-- ========== Lombok依赖 ========== -->
    <!-- Lombok(简化Java代码,自动生成getter/setter/toString) -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>  <!-- Lombok模块名 -->
        <version>1.18.30</version>  <!-- Lombok版本 -->
        <scope>provided</scope>  <!-- scope=provided(Lombok只在编译期使用,不打包) -->
    </dependency>
</dependencies>

<!-- ========== 注意事项 ========== -->
<!-- 1. MyBatisPlus版本与SpringBoot版本兼容关系:
     - SpringBoot 2.7.x → MyBatisPlus 3.5.x(推荐)
     - SpringBoot 3.x → MyBatisPlus 3.5.5+(最新)
     项目使用SpringBoot 2.7.18,MyBatisPlus使用3.5.3.1(兼容)
     
<!-- 2. MySQL驱动版本选择:
     - MySQL 8.0.x → mysql-connector-j 8.0.x(新版本驱动)
     - MySQL 5.7.x → mysql-connector-java 5.1.x(旧版本驱动)
     老爹电脑使用MySQL 8.0.29,驱动使用mysql-connector-j 8.0.33(兼容)
     
<!-- 3. Lombok作用:
     - 简化实体类代码(不用手工写getter/setter/toString/equals/hashCode)
     - 编译期自动生成方法(IDEA需要安装Lombok插件)
     - @Data注解自动生成所有方法(最常用)
-->
```

**小白避坑指南**:
```
问题1: MyBatisPlus版本与SpringBoot不兼容报错
解决: 查看MyBatisPlus官网版本兼容表格:
      https://baomidou.com/pages/6d6a7b/#%E7%89%88%E6%9D%83%E8%A6%81%E6%B1%9B
      SpringBoot 2.7.18 → MyBatisPlus 3.5.3.1(兼容)

问题2: MySQL驱动版本错误报错"Could not create connection to database server"
解决: MySQL 8.0必须使用mysql-connector-j 8.0.x驱动(新版本驱动名)
      旧版本mysql-connector-java 5.1.x驱动不兼容MySQL 8.0

问题3: Lombok注解不生效(IDEA报错找不到getter/setter)
解决: IDEA安装Lombok插件:
      Settings → Plugins → 搜索"Lombok" → Install → Restart IDEA
      同时开启IDEA注解处理:
      Settings → Build, Execution, Deployment → Compiler → Annotation Processors → Enable annotation processing
```

---

### 2.2 数据源配置

#### 2.2.1 application.yml数据源配置

**application.yml数据源配置**(数据库连接参数):

```yaml
# application.yml配置文件(src/main/resources/application.yml)
spring:
  # ========== 数据源配置 ========== #
  datasource:
    # 数据源类型(使用HikariCP连接池,SpringBoot默认连接池)
    type: com.zaxxer.hikari.HikariDataSource  # HikariCP高性能连接池
    
    # 数据源驱动类(MySQL 8.0驱动类)
    driver-class-name: com.mysql.cj.jdbc.Driver  # MySQL Connector/J 8.0驱动类(cj表示新版本)
    
    # 数据库连接URL(连接字符串)
    url: jdbc:mysql://localhost:3306/sca_sale?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true
    # URL参数详解:
    # - jdbc:mysql://         JDBC协议+MySQL数据库
    # - localhost:3306        MySQL服务器地址+端口(本机3306端口)
    # - sca_sale              数据库名(第4册创建的商城数据库)
    # - useUnicode=true       使用Unicode编码(支持中文)
    # - characterEncoding=utf8 字符编码UTF-8(防止中文乱码)
    # - useSSL=false          关闭SSL加密(本机开发不需要SSL)
    # - serverTimezone=GMT%2B8 时区东八区(北京时间,防止时间错误)
    # - allowPublicKeyRetrieval=true 允许获取公钥(MySQL 8.0需要)
    
    # 数据库用户名
    username: root  # MySQL root用户(管理员用户)
    
    # 数据库密码
    password: root  # MySQL root密码(老爹电脑密码,需要修改为实际密码)
    
    # ========== HikariCP连接池配置 ========== #
    hikari:
      # 连接池名称(方便识别)
      pool-name: sca-sale-hikari-pool
      
      # 最小空闲连接数(连接池保持的最小连接数量)
      minimum-idle: 5  # 最小5个空闲连接
      
      # 最大连接数(连接池最大连接数量)
      maximum-pool-size: 20  # 最大20个连接(并发访问最多20个连接)
      
      # 连接超时时间(获取连接超时时间,毫秒)
      connection-timeout: 30000  # 30秒超时(等待连接30秒后报错)
      
      # 空闲连接超时时间(空闲连接超时时间,毫秒)
      idle-timeout: 600000  # 10分钟超时(空闲连接10分钟后释放)
      
      # 连接最大存活时间(连接存活时间,毫秒)
      max-lifetime: 1800000  # 30分钟超时(连接存活30分钟后重建)
      
      # 连接测试SQL(测试连接是否有效)
      connection-test-query: SELECT 1  # 测试SQL(执行SELECT 1测试连接)

# ========== MyBatisPlus配置 ========== #
mybatis-plus:
  # Mapper XML文件位置(Mapper接口对应的XML文件路径)
  mapper-locations: classpath:mapper/**/*.xml  # XML文件位置(resources/mapper目录下)
  
  # 实体类包路径(实体类扫描路径)
  type-aliases-package: com.zhangsan.sca.entity  # 实体类包名(自动扫描实体类)
  
  # 配置MyBatisPlus全局配置
  global-config:
    # 数据库配置
    db-config:
      # 主键类型(MyBatisPlus主键生成策略)
      id-type: auto  # auto表示自增主键(AUTO_INCREMENT)
      
      # 逻辑删除字段(逻辑删除配置)
      logic-delete-field: status  # 逻辑删除字段名(status字段)
      logic-delete-value: 2       # 逻辑删除值(DELETE操作自动UPDATE status=2)
      logic-not-delete-value: 1   # 未删除值(status=1表示未删除)
      
      # 字段策略(字段填充策略)
      insert-strategy: not_null   # 插入策略(只插入非NULL字段)
      update-strategy: not_null   # 更新策略(只更新非NULL字段)
      
    # 关闭MyBatisPlus Banner(启动日志Banner)
    banner: false  # 关闭启动Banner(减少日志输出)
  
  # MyBatis配置
  configuration:
    # 开启驼峰命名映射(数据库字段user_name → Java属性userName)
    map-underscore-to-camel-case: true  # 自动映射驼峰命名
    
    # 开启二级缓存(查询结果缓存,提升性能)
    cache-enabled: false  # 关闭二级缓存(避免数据不一致)
    
    # 日志输出(打印SQL语句日志,方便调试)
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl  # 标准输出日志(IDEA控制台打印SQL)

# ========== 注意事项 ========== #
# 1. 数据库密码必须正确:
#    password: root需要修改为老爹电脑MySQL实际密码
#    如果密码错误报错"Access denied for user 'root'"
#
# 2. 数据库名必须存在:
#    url中sca_sale数据库必须提前创建(第4册已创建)
#    如果数据库不存在报错"Unknown database 'sca_sale'"
#
# 3. 时区配置必须正确:
#    serverTimezone=GMT%2B8(东八区北京时间)
#    如果时区错误报错"The server time zone value 'CST' is unrecognized"
#
# 4. HikariCP连接池配置:
#    maximum-pool-size根据并发访问量调整(项目并发量小时可改为10)
#    connection-timeout超时时间太短会报错(建议30秒)
#
# 5. MyBatisPlus驼峰命名映射:
#    map-underscore-to-camel-case=true自动映射
#    数据库字段user_id → Java属性userId(自动转换)
#    数据库字段create_time → Java属性createTime(自动转换)
#
# 6. MyBatisPlus逻辑删除:
#    logic-delete-field=status配置逻辑删除字段
#    userMapper.deleteById(1)执行UPDATE sys_user SET status=2 WHERE user_id=1(不是物理DELETE)
#    查询时自动过滤status=2的数据(WHERE status=1)
```

---

### 2.3 Mapper接口扫描配置

#### 2.3.1 @MapperScan注解配置

**SpringBoot启动类配置Mapper扫描**:

```java
// ScaSaleApplication.java(SpringBoot启动类)
package com.zhangsan.sca;  // 项目根包名

import org.mybatis.spring.annotation.MapperScan;  // 导入MyBatis Mapper扫描注解
import org.springframework.boot.SpringApplication;  // 导入SpringBoot启动类
import org.springframework.boot.autoconfigure.SpringBootApplication;  // 导入SpringBoot自动配置注解

/**
 * SpringBoot启动类(项目入口)
 * 
 * @MapperScan注解作用:
 * 1. 扫描Mapper接口包路径(自动创建Mapper实现类)
 * 2. 注册Mapper接口为Spring Bean(可@Autowired注入)
 * 3. 代理Mapper接口方法(调用方法自动执行SQL)
 */
@SpringBootApplication  // SpringBoot自动配置注解(自动扫描@Component/@Service/@Controller等)
@MapperScan("com.zhangsan.sca.mapper")  // MyBatis Mapper扫描注解(扫描mapper包下所有Mapper接口)
public class ScaSaleApplication {
    
    /**
     * SpringBoot启动方法(项目入口main方法)
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // SpringApplication.run()启动SpringBoot应用
        // 参数1:启动类.class(ScaSaleApplication.class)
        // 参数2:命令行参数(args)
        SpringApplication.run(ScaSaleApplication.class, args);
        
        // 启动成功后控制台输出:
        // Started ScaSaleApplication in 3.5 seconds (JVM running for 4.2)
    }
}

// ========== @MapperScan注解详解 ========== //
// @MapperScan("com.zhangsan.sca.mapper")
// 参数:包路径(扫描mapper包下所有Mapper接口)

// 扫描流程:
// 1. SpringBoot启动扫描com.zhangsan.sca.mapper包
// 2. 发现UserMapper接口、RoleMapper接口、ProductMapper接口等
// 3. MyBatisPlus为每个Mapper接口创建实现类(代理对象)
// 4. 注册Mapper实现类为Spring Bean(可@Autowired注入)
// 5. 代理Mapper接口方法(调用selectById()自动执行SELECT * FROM sys_user WHERE user_id=1)

// 示例:UserMapper接口
// public interface UserMapper extends BaseMapper<User> {}
// MyBatisPlus自动创建UserMapperImpl实现类(继承BaseMapper方法)
// 调用userMapper.selectById(1) → MyBatisPlus代理执行SQL → 返回User对象

// ========== 小白避坑指南 ========== //
// 问题1: Mapper接口未被扫描报错"Could not autowire. No beans of 'UserMapper' type found."
// 解决: 检查@MapperScan包路径是否正确:
//       @MapperScan("com.zhangsan.sca.mapper") ←包路径必须包含UserMapper所在包
//       如果UserMapper在com.zhangsan.sca.modules.user.mapper包下:
//       @MapperScan("com.zhangsan.sca.modules.*.mapper") ←扫描所有模块mapper包
//
// 问题2: Mapper接口包名拼写错误报错
// 解决: 检查包名是否正确:
//       com.zhangsan.sca.mapper(不是com.zhangsan.sca.Mapper)
//       包名全小写(Java包命名规范)
//
// 问题3: Mapper接口未继承BaseMapper报错"Cannot resolve method 'selectById'"
// 解决: Mapper接口必须继承BaseMapper<T>:
//       public interface UserMapper extends BaseMapper<User> {}
//       这样才能使用BaseMapper提供的selectById/insert/updateById等方法
```

---

## 第3章 实体类映射详解

### 3.1 实体类定义

#### 3.1.1 @TableName表名映射

**实体类@Entity注解详解**(Java类与数据库表映射):

```java
// SysUser.java(用户实体类)
package com.zhangsan.sca.entity;  // 实体类包名

import com.baomidou.mybatisplus.annotation.TableName;  // 导入MyBatisPlus表名注解
import com.baomidou.mybatisplus.annotation.TableId;  // 导入MyBatisPlus主键注解
import com.baomidou.mybatisplus.annotation.TableField;  // 导入MyBatisPlus字段注解
import com.baomidou.mybatisplus.annotation.LogicDelete;  // 导入MyBatisPlus逻辑删除注解
import com.baomidou.mybatisplus.annotation.FieldFill;  // 导入MyBatisPlus字段填充注解
import com.baomidou.mybatisplus.annotation.IdType;  // 导入MyBatisPlus主键类型枚举
import lombok.Data;  // 导入Lombok @Data注解(自动生成getter/setter/toString)
import java.time.LocalDateTime;  // 导入Java 8时间类(LocalDateTime)

/**
 * 用户实体类(对应sys_user表)
 * 
 * MyBatisPlus注解详解:
 * 1. @TableName:表名映射(实体类SysUser → 数据库表sys_user)
 * 2. @TableId:主键映射(属性userId → 数据库列user_id)
 * 3. @TableField:字段映射(属性username → 数据库列username)
 * 4. @LogicDelete:逻辑删除(DELETE操作转为UPDATE status=2)
 * 5. @FieldFill:字段填充(自动填充create_time当前时间)
 */
@Data  // Lombok注解(自动生成getter/setter/toString/equals/hashCode方法)
@TableName("sys_user")  // MyBatisPlus表名注解(映射sys_user表)
public class SysUser {
    
    /**
     * 用户ID(主键)
     * 
     * @TableId注解详解:
     * - value:数据库列名(user_id)
     * - type:主键类型(IdType.AUTO表示自增主键)
     */
    @TableId(value = "user_id", type = IdType.AUTO)  // 主键注解(value=列名,type=自增)
    private Long userId;  // 用户ID(Long类型,8字节整数)
    
    /**
     * 用户名
     * 
     * @TableField注解详解:
     * - value:数据库列名(username)
     * - exist:字段是否存在(exist=true表示数据库存在该列)
     * 
     * 驼峰命名自动映射:
     * Java属性username → 数据库列username(同名自动映射)
     * 可省略@TableField注解(MyBatisPlus自动映射同名属性)
     */
    @TableField(value = "username")  // 字段注解(value=列名)
    private String username;  // 用户名(String类型)
    
    /**
     * 密码(BCrypt加密)
     */
    @TableField(value = "password")  // 字段注解(value=列名)
    private String password;  // 密码(String类型,BCrypt加密字符串)
    
    /**
     * 邮箱
     */
    @TableField(value = "email")  // 字段注解(value=列名)
    private String email;  // 邮箱(String类型)
    
    /**
     * 手机号
     */
    @TableField(value = "phone")  // 字段注解(value=列名)
    private String phone;  // 手机号(String类型)
    
    /**
     * 头像URL
     */
    @TableField(value = "avatar")  // 字段注解(value=列名)
    private String avatar;  // 头像URL(String类型)
    
    /**
     * 状态(1正常,0禁用,2删除)
     * 
     * @LogicDelete注解详解:
     * - value:逻辑删除值(DELETE操作自动UPDATE status=2)
     * - delval:未删除值(查询自动过滤status!=2的数据)
     */
    @TableField(value = "status")  // 字段注解(value=列名)
    @LogicDelete(value = "2", delval = "1")  // 逻辑删除注解(value=删除值,delval=未删除值)
    private Integer status;  // 状态(Integer类型,1正常/0禁用/2删除)
    
    /**
     * 创建时间
     * 
     * @FieldFill注解详解:
     * - FieldFill.INSERT:插入时自动填充(INSERT自动填充当前时间)
     * - FieldFill.INSERT_UPDATE:插入和更新时自动填充
     * - FieldFill.UPDATE:更新时自动填充
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)  // 字段注解(value=列名,fill=插入填充)
    private LocalDateTime createTime;  // 创建时间(LocalDateTime类型,Java 8时间类)
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)  // 字段注解(fill=插入和更新填充)
    private LocalDateTime updateTime;  // 更新时间(LocalDateTime类型)
    
    // ========== Lombok @Data注解作用 ========== //
    // @Data注解编译期自动生成以下方法:
    // - getUserId():获取userId属性值
    // - setUserId(Long userId):设置userId属性值
    // - getUsername():获取username属性值
    // - setUsername(String username):设置username属性值
    // - toString():对象字符串表示(输出所有属性值)
    // - equals(Object obj):对象相等判断(判断两个对象属性值是否相同)
    // - hashCode():对象哈希码(用于HashMap/HashSet)
    
    // ========== 不使用Lombok需要手工编写getter/setter ========== //
    // public Long getUserId() {
    //     return userId;
    // }
    // 
    // public void setUserId(Long userId) {
    //     this.userId = userId;
    // }
    // ...每个属性都要手工编写getter/setter(非常繁琐)
}

// ========== MyBatisPlus实体类映射规则 ========== //
// 规则1:类名与表名映射(驼峰转下划线)
//        SysUser类 → sys_user表(自动转换驼峰为下划线)
//        如果类名与表名不一致,使用@TableName("sys_user")指定表名
//
// 规则2:属性名与列名映射(驼峰转下划线)
//        userId属性 → user_id列(自动转换驼峰为下划线)
//        username属性 → username列(同名不转换)
//        createTime属性 → create_time列(驼峰转下划线)
//
// 规则3:主键映射(@TableId注解)
//        userId属性 → user_id列(主键)
//        type = IdType.AUTO表示自增主键(AUTO_INCREMENT)
//        type = IdType.ASSIGN_ID表示雪花算法主键(19位Long类型)
//        type = IdType.INPUT表示手工输入主键(需要手工setId)
//
// 规则4:字段映射(@TableField注解)
//        @TableField(value = "username"):指定列名username
//        @TableField(exist = false):表示数据库不存在该列(不映射)
//        @TableField(fill = FieldFill.INSERT):表示插入时自动填充
//
// 规则5:逻辑删除(@LogicDelete注解)
//        userMapper.deleteById(1)执行UPDATE sys_user SET status=2 WHERE user_id=1
//        userMapper.selectList()查询WHERE status=1(自动过滤status=2数据)
//        逻辑删除优势:数据不物理删除,可恢复(status=2改为status=1)
//
// 规则6:字段填充(@FieldFill注解)
//        INSERT时自动填充create_time当前时间(不需要手工setCreateTime)
//        UPDATE时自动填充update_time当前时间(不需要手工setUpdateTime)
```

---

### 3.2 主键映射详解

#### 3.2.1 主键生成策略

**MyBatisPlus主键生成策略**(IdType枚举):

```
┌─────────────────────────────────────────────────────┐
│ IdType.AUTO(自增主键)                               │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:数据库AUTO_INCREMENT自动生成ID              ││
│ │ 示例:userMapper.insert(user) → user_id自动生成1 ││
│ │ 适用:MySQL自增主键、PostgreSQL SERIAL            ││
│ │ 配置:@TableId(type = IdType.AUTO)              ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ IdType.ASSIGN_ID(雪花算法主键) ←推荐                │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:MyBatisPlus雪花算法生成19位Long类型ID       ││
│ │ 示例:userMapper.insert(user) → user_id=1234567890123456789 ││
│ │ 适用:分布式系统、分库分表、高并发场景             ││
│ │ 配置:@TableId(type = IdType.ASSIGN_ID)         ││
│ │ 优势:ID唯一、不依赖数据库、性能高                ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ IdType.ASSIGN_UUID(UUID主键)                        │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:MyBatisPlus生成UUID字符串(32位)             ││
│ │ 示例:userMapper.insert(user) → user_id='a1b2c3d4e5f6...' ││
│ │ 适用:主键需要字符串类型、分布式系统              ││
│ │ 配置:@TableId(type = IdType.ASSIGN_UUID)       ││
│ │ 劣势:UUID字符串性能差(索引效率低)                ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ IdType.INPUT(手工输入主键)                          │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:手工设置主键值(需要user.setUserId(123))     ││
│ │ 示例:user.setUserId(123); userMapper.insert(user); ││
│ │ 适用:主键由业务逻辑生成、自定义主键规则          ││
│ │ 配置:@TableId(type = IdType.INPUT)             ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────┐
│ IdType.NONE(无主键)                                 │
│ ┌─────────────────────────────────────────────────┐│
│ │ 特点:无主键策略(不自动生成ID)                    ││
│ │ 适用:视图查询、无主键表                          ││
│ │ 配置:@TableId(type = IdType.NONE)              ││
│ └─────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────┘
```

**实战:雪花算法主键示例**:

```java
// SysRole.java(角色实体类)
@Data
@TableName("sys_role")  // 映射sys_role表
public class SysRole {
    
    /**
     * 角色ID(主键,雪花算法)
     * 
     * 雪花算法优势:
     * 1. ID唯一:分布式系统多节点生成ID不重复
     * 2. 性能高:不依赖数据库AUTO_INCREMENT,生成速度快
     * 3. 有序性:ID按时间递增(方便排序)
     * 4. 19位Long:ID长度19位(Long类型最大值)
     */
    @TableId(type = IdType.ASSIGN_ID)  // 雪花算法主键(type=ASSIGN_ID)
    private Long roleId;  // 角色ID(Long类型,雪花算法生成)
    
    /**
     * 角色名称
     */
    private String roleName;  // 角色名称(同名属性自动映射role_name列)
    
    /**
     * 角色编码
     */
    private String roleCode;  // 角色编码(同名属性自动映射role_code列)
    
    /**
     * 角色描述
     */
    private String description;  // 角色描述
    
    /**
     * 状态(1正常,0禁用)
     */
    @LogicDelete(value = "2", delval = "1")  // 逻辑删除(value=删除值,delval=未删除值)
    private Integer status;  // 状态
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)  // 插入时自动填充
    private LocalDateTime createTime;  // 创建时间
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)  // 插入和更新时自动填充
    private LocalDateTime updateTime;  // 更新时间
}

// ========== 雪花算法ID生成示例 ========== //
// 插入角色数据(雪花算法自动生成roleId)
SysRole role = new SysRole();
role.setRoleName("管理员");
role.setRoleCode("admin");
role.setDescription("系统管理员,拥有所有权限");
// 不需要手工setRoleId(雪花算法自动生成)
roleMapper.insert(role);  // 插入数据

// 雪花算法生成的roleId示例:
// roleId = 1234567890123456789(19位Long类型)
// roleId = 1234567890123456790(下一个ID递增)
// roleId = 1234567890123456791(下一个ID递增)

// 雪花算法ID特点:
// 1. 前41位:时间戳(毫秒级时间,表示ID生成时间)
// 2. 中10位:机器ID(分布式系统多节点,每个节点有唯一机器ID)
// 3. 后12位:序列号(同一毫秒内生成的ID序列号,防止重复)
```

---

## 第4章 CRUD操作详解 ⭐核心章节

### 4.1 插入操作(INSERT)

#### 4.1.1 insert方法详解

**BaseMapper.insert()方法**(插入一条记录):

```java
// UserService.java(业务层)
package com.zhangsan.sca.service;

import com.zhangsan.sca.entity.SysUser;  // 导入用户实体类
import com.zhangsan.sca.mapper.UserMapper;  // 导入用户Mapper接口
import lombok.RequiredArgsConstructor;  // 导入Lombok构造器注入注解
import org.springframework.stereotype.Service;  // 导入Spring Service注解

/**
 * 用户业务类(处理用户业务逻辑)
 */
@RequiredArgsConstructor  // Lombok注解(自动生成构造器注入,最佳实践)
@Service  // Spring Service注解(注册为Spring Bean,可@Autowired注入)
public class UserService {

    /**
     * 用户Mapper接口(持久层操作数据库)
     *
     * 构造器注入优势(vs @Autowired字段注入):
     * 1. 不可变依赖:字段声明为final,编译期保证依赖不可变
     * 2. 更容易测试:构造器注入更容易Mock依赖进行单元测试
     * 3. 更清晰的依赖关系:构造器参数明确列出所有依赖
     * 4. Spring官方推荐:Spring团队推荐构造器注入(4.0版本后)
     *
     * @Autowired注解作用(传统写法,已不推荐):
     * 1. 自动注入UserMapper对象(Spring容器自动创建UserMapper实现类)
     * 2. 不需要手工new UserMapper()(Spring自动创建)
     * 3. 调用userMapper方法操作数据库
     */
    private final UserMapper userMapper;  // 用户Mapper接口(BaseMapper实现,构造器注入最佳实践)
    
    /**
     * 注册用户(插入用户数据)
     * 
     * @param username 用户名
     * @param password 密码(未加密)
     * @param email 邮箱
     * @return 影响行数(1表示插入成功)
     */
    public int registerUser(String username, String password, String email) {
        // 步骤1:创建用户实体对象
        SysUser user = new SysUser();  // 创建SysUser对象
        
        // 步骤2:设置用户属性(准备插入数据)
        user.setUsername(username);  // 设置用户名
        user.setPassword(password);  // 设置密码(实际项目中需要BCrypt加密)
        user.setEmail(email);  // 设置邮箱
        user.setStatus(1);  // 设置状态(1正常)
        
        // 步骤3:调用userMapper.insert()插入数据
        // MyBatisPlus自动生成SQL: INSERT INTO sys_user(username, password, email, status, create_time) VALUES('zhangsan', 'abc123', 'zs@qq.com', 1, '2026-06-30 14:00:00')
        int result = userMapper.insert(user);  // 插入数据(返回影响行数)
        
        // 步骤4:返回影响行数(1表示插入成功)
        return result;
        
        // ========== insert()方法自动完成 ========== //
        // 1. 自动生成INSERT语句:
        //    INSERT INTO sys_user(username, password, email, status, create_time, update_time)
        //    VALUES('zhangsan', 'abc123', 'zs@qq.com', 1, '2026-06-30 14:00:00', '2026-06-30 14:00:00')
        // 
        // 2. 自动填充create_time和update_time(@FieldFill.INSERT):
        //    不需要手工user.setCreateTime(LocalDateTime.now())
        //    MyBatisPlus自动填充当前时间
        // 
        // 3. 自动生成主键ID(@TableId type=IdType.AUTO):
        //    user.getUserId()返回自增ID(如1)
        //    不需要手工setId(MySQL AUTO_INCREMENT自动生成)
        // 
        // 4. 自动执行SQL并返回影响行数:
        //    result = 1表示插入成功
        //    result = 0表示插入失败(数据类型错误、字段约束冲突)
    }
}

// ========== UserMapper接口定义 ========== //
// UserMapper.java(Mapper接口)
package com.zhangsan.sca.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;  // 导入MyBatisPlus BaseMapper
import com.zhangsan.sca.entity.SysUser;  // 导入用户实体类

/**
 * 用户Mapper接口(继承BaseMapper自动获得CRUD方法)
 * 
 * 继承BaseMapper<SysUser>作用:
 * 1. 自动获得selectById/insert/updateById/deleteById等方法
 * 2. 不需要编写SQL语句(MyBatisPlus自动生成)
 * 3. 不需要编写Mapper XML文件(自动映射)
 */
public interface UserMapper extends BaseMapper<SysUser> {
    // 继承BaseMapper后,不需要编写任何方法
    // BaseMapper已提供所有CRUD方法
    // 可直接调用userMapper.selectById(1)、userMapper.insert(user)等方法
}

// ========== insert()方法执行流程 ========== //
// 步骤1:UserService调用userMapper.insert(user)
// 步骤2:MyBatisPlus拦截insert()方法,生成SQL:
//        INSERT INTO sys_user(username, password, email, status, create_time)
//        VALUES('zhangsan', 'abc123', 'zs@qq.com', 1, '2026-06-30 14:00:00')
// 步骤3:MyBatisPlus自动填充create_time当前时间(@FieldFill.INSERT)
// 步骤4:MyBatisPlus执行SQL,获取自增主键ID
// 步骤5:user.getUserId()返回自增ID(如1)
// 步骤6:返回影响行数result=1(插入成功)
```

---

### 4.2 查询操作(SELECT)

#### 4.2.1 selectById方法详解

**BaseMapper.selectById()方法**(根据主键查询):

```java
/**
 * 根据用户ID查询用户
 * 
 * @param userId 用户ID
 * @return 用户对象(如果查询不到返回null)
 */
public SysUser getUserById(Long userId) {
    // 调用userMapper.selectById()根据主键查询
    // MyBatisPlus自动生成SQL: SELECT user_id, username, password, email, phone, avatar, status, create_time, update_time FROM sys_user WHERE user_id=1
    SysUser user = userMapper.selectById(userId);  // 根据ID查询
    
    // 返回用户对象(如果查询不到返回null)
    return user;
    
    // ========== selectById()方法自动完成 ========== //
    // 1. 自动生成SELECT语句:
    //    SELECT * FROM sys_user WHERE user_id=1
    //    (*表示查询所有列,user_id/status/create_time等)
    // 
    // 2. 自动映射结果集为SysUser对象:
    //    ResultSet结果集自动转换为SysUser对象
    //    数据库字段user_id → Java属性userId(驼峰映射)
    //    数据库字段create_time → Java属性createTime(驼峰映射)
    // 
    // 3. 自动过滤逻辑删除数据:
    //    WHERE user_id=1 AND status=1(自动过滤status=2逻辑删除数据)
    //    如果数据库status=2,userMapper.selectById(1)返回null
    // 
    // 4. 返回SysUser对象(查询成功)或null(查询失败):
    //    user = userMapper.selectById(1) → 返回SysUser对象(userId=1)
    //    user = userMapper.selectById(999) → 返回null(ID不存在)
}

// ========== selectById()执行示例 ========== //
// 示例1:查询ID=1的用户(查询成功)
SysUser user1 = userService.getUserById(1L);  // 查询ID=1的用户(L表示Long类型)
// 输出:user1对象
// SysUser(userId=1, username='zhangsan', password='abc123', email='zs@qq.com', status=1)

// 示例2:查询ID=999的用户(查询失败,ID不存在)
SysUser user999 = userService.getUserById(999L);  // 查询ID=999的用户
// 输出:user999 = null(ID不存在,查询不到数据)

// 示例3:查询逻辑删除数据(status=2)
// 数据库:user_id=2, username='lisi', status=2(逻辑删除)
SysUser user2 = userService.getUserById(2L);  // 查询ID=2的用户
// 输出:user2 = null(逻辑删除数据自动过滤,查询不到)
```

#### 4.2.2 selectList方法详解

**BaseMapper.selectList()方法**(条件查询多条数据):

```java
/**
 * 查询所有正常状态的用户
 * 
 * @return 用户列表(多条数据)
 */
public List<SysUser> listNormalUsers() {
    // 步骤1:创建QueryWrapper条件构造器
    QueryWrapper<SysUser> wrapper = new QueryWrapper<>();  // 创建QueryWrapper对象
    
    // 步骤2:构建WHERE条件(status=1)
    wrapper.eq("status", 1);  // WHERE status = 1(查询正常状态用户)
    
    // 步骤3:调用userMapper.selectList()查询多条数据
    // MyBatisPlus自动生成SQL: SELECT * FROM sys_user WHERE status=1
    List<SysUser> userList = userMapper.selectList(wrapper);  // 条件查询
    
    // 步骤4:返回用户列表(多条数据)
    return userList;
    
    // ========== selectList()方法自动完成 ========== //
    // 1. 自动生成SELECT语句:
    //    SELECT user_id, username, password, email, phone, avatar, status, create_time, update_time
    //    FROM sys_user
    //    WHERE status=1  ←QueryWrapper构建的WHERE条件
    // 
    // 2. 自动映射结果集为SysUser对象列表:
    //    ResultSet多行结果集自动转换为List<SysUser>
    //    第1行数据 → SysUser(userId=1, username='zhangsan', ...)
    //    第2行数据 → SysUser(userId=2, username='lisi', ...)
    //    第3行数据 → SysUser(userId=3, username='wangwu', ...)
    // 
    // 3. 返回List<SysUser>用户列表:
    //    userList.size()返回查询结果数量
    //    userList.get(0)返回第1个用户对象
    //    userList.forEach(user -> System.out.println(user))遍历所有用户
}

// ========== QueryWrapper条件构造器详解 ========== //
// QueryWrapper<T>(条件构造器,动态构建WHERE条件)
// 示例:查询username='zhangsan'且status=1的用户
QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
wrapper.eq("username", "zhangsan")  // WHERE username = 'zhangsan'
       .eq("status", 1);            // AND status = 1
// 等价SQL: SELECT * FROM sys_user WHERE username='zhangsan' AND status=1

// QueryWrapper常用方法:
QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
wrapper.eq("列名", 值)        // 等于: WHERE 列名 = 值
      .ne("列名", 值)        // 不等于: WHERE 列名 != 值
      .gt("列名", 值)        // 大于: WHERE 列名 > 值
      .ge("列名", 值)        // 大于等于: WHERE 列名 >= 值
      .lt("列名", 值)        // 小于: WHERE 列名 < 值
      .le("列名", 值)        // 小于等于: WHERE 列名 <= 值
      .between("列名", 值1, 值2)  // 范围: WHERE 列名 BETWEEN 值1 AND 值2
      .like("列名", 值)      // 模糊查询: WHERE 列名 LIKE '%值%'
      .likeLeft("列名", 值)  // 左模糊: WHERE 列名 LIKE '%值'
      .likeRight("列名", 值) // 右模糊: WHERE 列名 LIKE '值%'
      .in("列名", 值列表)    // 列表查询: WHERE 列名 IN (值1, 值2, 值3)
      .isNull("列名")        // NULL判断: WHERE 列名 IS NULL
      .isNotNull("列名")     // 非NULL判断: WHERE 列名 IS NOT NULL
      .orderByAsc("列名")    // 升序排序: ORDER BY 列名 ASC
      .orderByDesc("列名")   // 降序排序: ORDER BY 列名 DESC
      .last("LIMIT 10")      // 拼接SQL片段: LIMIT 10

// ========== QueryWrapper实战示例 ========== //
// 示例1:模糊查询用户名包含"张"的用户
QueryWrapper<SysUser> wrapper1 = new QueryWrapper<>();
wrapper1.like("username", "张");  // WHERE username LIKE '%张%'
List<SysUser> users1 = userMapper.selectList(wrapper1);
// 等价SQL: SELECT * FROM sys_user WHERE username LIKE '%张%'

// 示例2:查询创建时间在某个范围内的用户
QueryWrapper<SysUser> wrapper2 = new QueryWrapper<>();
wrapper2.between("create_time", "2026-01-01", "2026-12-31");  // WHERE create_time BETWEEN '2026-01-01' AND '2026-12-31'
List<SysUser> users2 = userMapper.selectList(wrapper2);
// 等价SQL: SELECT * FROM sys_user WHERE create_time BETWEEN '2026-01-01' AND '2026-12-31'

// 示例3:查询状态正常且按创建时间降序排序的用户
QueryWrapper<SysUser> wrapper3 = new QueryWrapper<>();
wrapper3.eq("status", 1)         // WHERE status = 1
        .orderByDesc("create_time");  // ORDER BY create_time DESC
List<SysUser> users3 = userMapper.selectList(wrapper3);
// 等价SQL: SELECT * FROM sys_user WHERE status=1 ORDER BY create_time DESC

// 示例4:查询用户ID在列表中的用户
QueryWrapper<SysUser> wrapper4 = new QueryWrapper<>();
wrapper4.in("user_id", Arrays.asList(1, 2, 3));  // WHERE user_id IN (1, 2, 3)
List<SysUser> users4 = userMapper.selectList(wrapper4);
// 等价SQL: SELECT * FROM sys_user WHERE user_id IN (1, 2, 3)

// 示例5:查询手机号为NULL的用户
QueryWrapper<SysUser> wrapper5 = new QueryWrapper<>();
wrapper5.isNull("phone");  // WHERE phone IS NULL
List<SysUser> users5 = userMapper.selectList(wrapper5);
// 等价SQL: SELECT * FROM sys_user WHERE phone IS NULL
```

---

### 4.3 更新操作(UPDATE)

#### 4.3.1 updateById方法详解

**BaseMapper.updateById()方法**(根据主键更新):

```java
/**
 * 更新用户邮箱
 * 
 * @param userId 用户ID
 * @param newEmail 新邮箱
 * @return 影响行数(1表示更新成功)
 */
public int updateUserEmail(Long userId, String newEmail) {
    // 步骤1:创建用户实体对象(只设置需要更新的字段)
    SysUser user = new SysUser();  // 创建SysUser对象
    
    // 步骤2:设置主键ID(必须设置,WHERE user_id=?)
    user.setUserId(userId);  // 设置用户ID(主键,WHERE条件)
    
    // 步骤3:设置需要更新的字段(只更新email)
    user.setEmail(newEmail);  // 设置新邮箱
    
    // 步骤4:调用userMapper.updateById()更新数据
    // MyBatisPlus自动生成SQL: UPDATE sys_user SET email='new@qq.com', update_time='2026-06-30 14:10:00' WHERE user_id=1
    int result = userMapper.updateById(user);  // 根据ID更新
    
    // 步骤5:返回影响行数(1表示更新成功)
    return result;
    
    // ========== updateById()方法自动完成 ========== //
    // 1. 自动生成UPDATE语句:
    //    UPDATE sys_user SET email='new@qq.com', update_time='2026-06-30 14:10:00' WHERE user_id=1
    //    只更新非NULL字段(user.setEmail()设置的字段)
    //    userId/password/username未设置,不更新这些字段
    // 
    // 2. 自动填充update_time当前时间(@FieldFill.INSERT_UPDATE):
    //    不需要手工user.setUpdateTime(LocalDateTime.now())
    //    MyBatisPlus自动填充当前时间
    // 
    // 3. 自动执行SQL并返回影响行数:
    //    result = 1表示更新成功
    //    result = 0表示更新失败(ID不存在)
    // 
    // 4. 自动过滤逻辑删除数据:
    //    WHERE user_id=1 AND status=1(自动过滤status=2逻辑删除数据)
    //    如果数据库status=2,userMapper.updateById(user)返回0(更新失败)
}

// ========== updateById()执行示例 ========== //
// 示例1:更新ID=1的用户邮箱(更新成功)
int result1 = userService.updateUserEmail(1L, "new@qq.com");  // 更新ID=1的邮箱
// 输出:result1 = 1(更新成功)
// 数据库:user_id=1, email='new@qq.com'(邮箱已更新)

// 示例2:更新ID=999的用户邮箱(更新失败,ID不存在)
int result2 = userService.updateUserEmail(999L, "test@qq.com");  // 更新ID=999的邮箱
// 输出:result2 = 0(更新失败,ID不存在)

// ========== updateById()注意事项 ========== //
// 注意1:必须设置主键ID(user.setUserId(userId))
//       否报错"No value specified for parameter 1"(WHERE user_id=?没有值)
// 
// 注意2:只更新非NULL字段
//       user.setEmail(newEmail)设置email,只更新email字段
//       user.setUsername(null)不设置username,username字段不更新
//       如果需要username更新为NULL,使用user.setUsername(null)+updateStrategy=ALWAYS
// 
// 注意3:自动填充update_time
//       不需要手工user.setUpdateTime(LocalDateTime.now())
//       MyBatisPlus自动填充当前时间(@FieldFill.INSERT_UPDATE)
```

---

### 4.4 删除操作(DELETE)

#### 4.4.1 deleteById方法详解

**BaseMapper.deleteById()方法**(根据主键删除):

```java
/**
 * 根据用户ID删除用户(逻辑删除)
 * 
 * @param userId 用户ID
 * @return 影响行数(1表示删除成功)
 */
public int deleteUser(Long userId) {
    // 调用userMapper.deleteById()根据主键删除
    // MyBatisPlus逻辑删除: UPDATE sys_user SET status=2 WHERE user_id=1 AND status=1
    // (不是物理DELETE,而是UPDATE status=2)
    int result = userMapper.deleteById(userId);  // 根据ID删除
    
    // 返回影响行数(1表示删除成功)
    return result;
    
    // ========== deleteById()方法自动完成 ========== //
    // 1. 逻辑删除(不是物理DELETE):
    //    执行UPDATE sys_user SET status=2 WHERE user_id=1 AND status=1
    //    (不是DELETE FROM sys_user WHERE user_id=1)
    // 
    // 2. @LogicDelete注解配置:
    //    value = "2":逻辑删除值(status=2表示已删除)
    //    delval = "1":未删除值(status=1表示未删除)
    //    deleteById()自动UPDATE status=2
    // 
    // 3. 查询自动过滤逻辑删除数据:
    //    userMapper.selectList()查询WHERE status=1
    //    userMapper.selectById(1)查询WHERE user_id=1 AND status=1
    //    如果status=2,查询不到该数据
    // 
    // 4. 逻辑删除优势:
    //    数据不物理删除,可恢复(status=2改为status=1)
    //    保留数据历史记录(审计、数据分析)
    //    避免外键约束冲突(物理删除导致外键关联数据丢失)
}

// ========== deleteById()执行示例 ========== //
// 示例1:删除ID=1的用户(删除成功)
int result1 = userService.deleteUser(1L);  // 删除ID=1的用户
// 输出:result1 = 1(删除成功)
// 数据库:user_id=1, status=2(逻辑删除,status=2)
// 注意:数据不物理删除,数据库仍存在user_id=1记录,只是status=2

// 示例2:删除ID=1的用户后查询(查询不到)
SysUser user = userService.getUserById(1L);  // 查询ID=1的用户
// 输出:user = null(逻辑删除数据自动过滤,查询不到)

// 示例3:恢复逻辑删除数据(手工UPDATE status=1)
SysUser restoreUser = new SysUser();
restoreUser.setUserId(1L);
restoreUser.setStatus(1);  // 设置status=1(恢复数据)
userMapper.updateById(restoreUser);  // 更新status=1
// 数据库:user_id=1, status=1(恢复为正常状态)

// 再次查询ID=1的用户(查询成功)
SysUser restoredUser = userService.getUserById(1L);
// 输出:restoredUser对象(userId=1, status=1)

// ========== deleteById()物理删除配置 ========== //
// 如果需要物理DELETE(真删除数据),配置application.yml:
mybatis-plus:
  global-config:
    db-config:
      logic-delete-field: ""  # 关闭逻辑删除(字段名为空)
      
// 关闭逻辑删除后,deleteById()执行物理DELETE:
// DELETE FROM sys_user WHERE user_id=1
// 数据物理删除,数据库不存在user_id=1记录(无法恢复)
```

---

## 第5章 条件构造器详解 ⭐核心章节

### 5.1 QueryWrapper详解

#### 5.1.1 QueryWrapper基础用法

**QueryWrapper<T>条件构造器**(动态构建WHERE条件):

```java
// QueryWrapper<T>(条件构造器)
// T:实体类类型(如SysUser)
// 作用:动态构建WHERE条件,无需手工拼接SQL字符串

// ========== QueryWrapper创建方式 ========== //
// 方式1:创建空QueryWrapper(后续添加条件)
QueryWrapper<SysUser> wrapper = new QueryWrapper<>();  // 创建空QueryWrapper

// 方式2:创建QueryWrapper并设置条件
QueryWrapper<SysUser> wrapper = new QueryWrapper<SysUser>()
    .eq("status", 1)  // WHERE status = 1
    .like("username", "张");  // AND username LIKE '%张%'

// ========== QueryWrapper条件方法详解 ========== //
// 1. 等值条件(eq/ne)
QueryWrapper<SysUser> wrapper1 = new QueryWrapper<>();
wrapper1.eq("status", 1);  // WHERE status = 1(等于)
wrapper1.ne("status", 0);  // AND status != 0(不等于)
// 等价SQL: WHERE status=1 AND status!=0

// 2. 比较条件(gt/ge/lt/le)
QueryWrapper<SysUser> wrapper2 = new QueryWrapper<>();
wrapper2.gt("user_id", 10);  // WHERE user_id > 10(大于)
wrapper2.ge("user_id", 10);  // WHERE user_id >= 10(大于等于)
wrapper2.lt("user_id", 100);  // AND user_id < 100(小于)
wrapper2.le("user_id", 100);  // AND user_id <= 100(小于等于)
// 等价SQL: WHERE user_id>10 AND user_id<100

// 3. 范围条件(between/notBetween)
QueryWrapper<SysUser> wrapper3 = new QueryWrapper<>();
wrapper3.between("create_time", "2026-01-01", "2026-12-31");  // WHERE create_time BETWEEN '2026-01-01' AND '2026-12-31'
wrapper3.notBetween("user_id", 10, 100);  // AND user_id NOT BETWEEN 10 AND 100
// 等价SQL: WHERE create_time BETWEEN '2026-01-01' AND '2026-12-31' AND user_id NOT BETWEEN 10 AND 100

// 4. 模糊查询条件(like/likeLeft/likeRight/notLike)
QueryWrapper<SysUser> wrapper4 = new QueryWrapper<>();
wrapper4.like("username", "张");  // WHERE username LIKE '%张%'(双模糊)
wrapper4.likeLeft("username", "张");  // AND username LIKE '%张'(左模糊)
wrapper4.likeRight("username", "张");  // AND username LIKE '张%'(右模糊)
wrapper4.notLike("username", "test");  // AND username NOT LIKE '%test%'
// 等价SQL: WHERE username LIKE '%张%' AND username NOT LIKE '%test%'

// 5. 列表条件(in/notIn)
QueryWrapper<SysUser> wrapper5 = new QueryWrapper<>();
wrapper5.in("user_id", Arrays.asList(1, 2, 3));  // WHERE user_id IN (1, 2, 3)
wrapper5.notIn("user_id", Arrays.asList(4, 5, 6));  // AND user_id NOT IN (4, 5, 6)
// 等价SQL: WHERE user_id IN (1, 2, 3) AND user_id NOT IN (4, 5, 6)

// 6. NULL条件(isNull/isNotNull)
QueryWrapper<SysUser> wrapper6 = new QueryWrapper<>();
wrapper6.isNull("phone");  // WHERE phone IS NULL
wrapper6.isNotNull("email");  // AND email IS NOT NULL
// 等价SQL: WHERE phone IS NULL AND email IS NOT NULL

// 7. 排序条件(orderByAsc/orderByDesc)
QueryWrapper<SysUser> wrapper7 = new QueryWrapper<>();
wrapper7.orderByAsc("user_id");  // ORDER BY user_id ASC(升序)
wrapper7.orderByDesc("create_time");  // ORDER BY create_time DESC(降序)
// 等价SQL: ORDER BY user_id ASC, create_time DESC

// 8. 拼接SQL片段(last)
QueryWrapper<SysUser> wrapper8 = new QueryWrapper<>();
wrapper8.eq("status", 1)
        .last("LIMIT 10");  // 拼接SQL片段: LIMIT 10
// 等价SQL: WHERE status=1 LIMIT 10

// ========== QueryWrapper组合条件(AND/OR) ========== //
// 1. 默认AND连接(多个条件AND连接)
QueryWrapper<SysUser> wrapper9 = new QueryWrapper<>();
wrapper9.eq("status", 1)
        .like("username", "张");  // AND连接(默认)
// 等价SQL: WHERE status=1 AND username LIKE '%张%'

// 2. OR连接(or方法)
QueryWrapper<SysUser> wrapper10 = new QueryWrapper<>();
wrapper10.eq("status", 1)
        .or()  // OR连接
        .eq("status", 2);
// 等价SQL: WHERE status=1 OR status=2

// 3. 嵌套OR条件 nested方法)
QueryWrapper<SysUser> wrapper11 = new QueryWrapper<>();
wrapper11.eq("status", 1)
        .and(i -> i.like("username", "张").or().like("email", "qq"));  // 嵌套OR
// 等价SQL: WHERE status=1 AND (username LIKE '%张%' OR email LIKE '%qq%')

// ========== QueryWrapper实战示例 ========== //
// 案例1:查询用户名包含"张"且状态正常且按创建时间降序的用户
QueryWrapper<SysUser> case1 = new QueryWrapper<>();
case1.like("username", "张")  // WHERE username LIKE '%张%'
     .eq("status", 1)         // AND status = 1
     .orderByDesc("create_time");  // ORDER BY create_time DESC
List<SysUser> usersCase1 = userMapper.selectList(case1);
// 等价SQL: SELECT * FROM sys_user WHERE username LIKE '%张%' AND status=1 ORDER BY create_time DESC

// 案例2:查询状态正常且(手机号为空或邮箱包含"qq")的用户
QueryWrapper<SysUser> case2 = new QueryWrapper<>();
case2.eq("status", 1)  // WHERE status = 1
     .and(i -> i.isNull("phone").or().like("email", "qq"));  // AND (phone IS NULL OR email LIKE '%qq%')
List<SysUser> usersCase2 = userMapper.selectList(case2);
// 等价SQL: SELECT * FROM sys_user WHERE status=1 AND (phone IS NULL OR email LIKE '%qq%')

// 案例3:查询用户ID在1-10之间且状态正常且按ID降序的前5个用户
QueryWrapper<SysUser> case3 = new QueryWrapper<>();
case3.between("user_id", 1, 10)  // WHERE user_id BETWEEN 1 AND 10
     .eq("status", 1)            // AND status = 1
     .orderByDesc("user_id")     // ORDER BY user_id DESC
     .last("LIMIT 5");           // LIMIT 5
List<SysUser> usersCase3 = userMapper.selectList(case3);
// 等价SQL: SELECT * FROM sys_user WHERE user_id BETWEEN 1 AND 10 AND status=1 ORDER BY user_id DESC LIMIT 5
```

---

### 5.2 LambdaQueryWrapper详解

#### 5.2.1 LambdaQueryWrapper优势

**LambdaQueryWrapper<T>条件构造器**(Lambda表达式避免字段名硬编码):

```java
// LambdaQueryWrapper<T>(Lambda表达式条件构造器)
// 优势:避免字段名硬编码拼写错误

// ========== QueryWrapper字段名硬编码问题 ========== //
// ❌ QueryWrapper字段名硬编码(容易拼写错误)
QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
wrapper.eq("user_name", "张三");  // 字段名拼写错误(应该是username)
// 报错:Unknown column 'user_name' in 'where clause'(数据库不存在user_name列)

// ========== LambdaQueryWrapper解决字段名拼写错误 ========== //
// ✅ LambdaQueryWrapper使用Lambda表达式(字段名自动推导)
LambdaQueryWrapper<SysUser> lambdaWrapper = new LambdaQueryWrapper<>();
lambdaWrapper.eq(SysUser::getUsername, "张三");  // Lambda表达式(SysUser::getUsername)
// 自动推导字段名username(不会拼写错误)

// ========== LambdaQueryWrapper语法详解 ========== //
// SysUser::getUsername(Lambda表达式)
// 解析流程:
// 1. SysUser::getUsername获取getUsername方法
// 2. getUsername方法名去掉"get"前缀 → Username
// 3. Username驼峰转下划线 → username
// 4. 自动推导数据库列名username(不会拼写错误)

// ========== LambdaQueryWrapper常用方法 ========== //
// 1. 等值条件(eq/ne)
LambdaQueryWrapper<SysUser> lambda1 = new LambdaQueryWrapper<>();
lambda1.eq(SysUser::getStatus, 1);  // WHERE status = 1(使用Lambda表达式)
lambda1.ne(SysUser::getStatus, 0);  // AND status != 0

// 2. 比较条件(gt/ge/lt/le)
LambdaQueryWrapper<SysUser> lambda2 = new LambdaQueryWrapper<>();
lambda2.gt(SysUser::getUserId, 10);  // WHERE user_id > 10
lambda2.lt(SysUser::getUserId, 100);  // AND user_id < 100

// 3. 模糊查询条件(like/likeLeft/likeRight)
LambdaQueryWrapper<SysUser> lambda3 = new LambdaQueryWrapper<>();
lambda3.like(SysUser::getUsername, "张");  // WHERE username LIKE '%张%'
lambda3.likeLeft(SysUser::getUsername, "张");  // AND username LIKE '%张'

// 4. 列表条件(in/notIn)
LambdaQueryWrapper<SysUser> lambda4 = new LambdaQueryWrapper<>();
lambda4.in(SysUser::getUserId, Arrays.asList(1, 2, 3));  // WHERE user_id IN (1, 2, 3)

// 5. NULL条件(isNull/isNotNull)
LambdaQueryWrapper<SysUser> lambda5 = new LambdaQueryWrapper<>();
lambda5.isNull(SysUser::getPhone);  // WHERE phone IS NULL
lambda5.isNotNull(SysUser::getEmail);  // AND email IS NOT NULL

// 6. 排序条件(orderByAsc/orderByDesc)
LambdaQueryWrapper<SysUser> lambda6 = new LambdaQueryWrapper<>();
lambda6.orderByAsc(SysUser::getUserId);  // ORDER BY user_id ASC
lambda6.orderByDesc(SysUser::getCreateTime);  // ORDER BY create_time DESC

// ========== LambdaQueryWrapper实战示例 ========== //
// 案例1:查询用户名包含"张"且状态正常(Lambda表达式)
LambdaQueryWrapper<SysUser> lambdaCase1 = new LambdaQueryWrapper<>();
lambdaCase1.like(SysUser::getUsername, "张")  // WHERE username LIKE '%张%'
           .eq(SysUser::getStatus, 1)         // AND status = 1
           .orderByDesc(SysUser::getCreateTime);  // ORDER BY create_time DESC
List<SysUser> usersLambdaCase1 = userMapper.selectList(lambdaCase1);

// ========== LambdaQueryWrapper vs QueryWrapper对比 ========== //
// | 特性          | QueryWrapper             | LambdaQueryWrapper           |
// |---------------|--------------------------|------------------------------|
// | 字段名写法    | 硬编码字符串"username"   | Lambda表达式SysUser::getUsername |
// | 拼写错误风险  | 容易拼写错误             | 不会拼写错误(Lambda推导)     |
// | 代码可读性    | 字段名不明显             | 字段名清晰(getUsername)      |
// | IDE支持       | 无智能提示               | 有智能提示(IDEA提示方法名)   |
// | 推荐使用      | 不推荐                   | 推荐使用(避免拼写错误)       |
```

---

## 第6章 分页查询详解 ⭐核心章节

### 6.1 分页插件配置

#### 6.1.1 MyBatisPlus分页插件配置

**MyBatisPlus分页拦截器配置**(PaginationInterceptor):

```java
// MyBatisPlusConfig.java(MyBatisPlus配置类)
package com.zhangsan.sca.config;

import com.baomidou.mybatisplus.annotation.DbType;  // 导入MyBatisPlus数据库类型枚举
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;  // 导入MyBatisPlus拦截器
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;  // 导入分页拦截器
import org.springframework.context.annotation.Bean;  // 导入Spring Bean注解
import org.springframework.context.annotation.Configuration;  // 导入Spring Configuration注解

/**
 * MyBatisPlus配置类(配置分页插件)
 * 
 * @Configuration注解作用:
 * 1. 标识这是一个配置类(相当于Spring XML配置文件)
 * 2. SpringBoot启动自动扫描@Configuration类
 * 3. 注册@Bean方法返回的对象为Spring Bean
 */
@Configuration  // Spring Configuration注解(配置类)
public class MyBatisPlusConfig {
    
    /**
     * 配置MyBatisPlus拦截器(分页插件)
     * 
     * @Bean注解作用:
     * 1. 注册方法返回的对象为Spring Bean
     * 2. Spring容器自动调用mybatisPlusInterceptor()方法创建拦截器
     * 3. MyBatisPlus自动使用拦截器拦截分页查询
     * 
     * @return MybatisPlusInterceptor拦截器对象
     */
    @Bean  // Spring Bean注解(注册为Spring Bean)
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        // 步骤1:创建MyBatisPlus拦截器对象
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 步骤2:创建分页拦截器(PaginationInnerInterceptor)
        // DbType.MYSQL:指定数据库类型为MySQL(不同数据库分页SQL语法不同)
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        
        // 步骤3:设置分页拦截器参数
        // 设置单页最大记录数(防止恶意请求查询大量数据)
        paginationInterceptor.setMaxLimit(500L);  // 单页最大500条(防止LIMIT 100000导致数据库压力)
        
        // 步骤4:将分页拦截器添加到MyBatisPlus拦截器
        interceptor.addInnerInterceptor(paginationInterceptor);  // 添加分页拦截器
        
        // 步骤5:返回拦截器对象(Spring容器注册为Bean)
        return interceptor;
        
        // ========== 分页拦截器作用 ========== //
        // 1. 拦截selectPage()方法:
        //    查询SQL: SELECT * FROM sys_user WHERE status=1
        //    分页拦截器自动拼接: SELECT * FROM sys_user WHERE status=1 LIMIT 0, 10
        // 
        // 2. 查询总记录数:
        //    原SQL: SELECT * FROM sys_user WHERE status=1
        //    拦截器自动执行: SELECT COUNT(*) FROM sys_user WHERE status=1
        //    获取总记录数total(如100条)
        // 
        // 3. 自动计算分页信息:
        //    Page对象自动设置total总记录数
        //    Page对象自动计算totalPages总页数(total/size)
        //    Page对象自动设置records当前页数据列表
        // 
        // 4. 不同数据库分页SQL支持:
        //    DbType.MYSQL → LIMIT M, N(MySQL分页语法)
        //    DbType.ORACLE → ROWNUM(Oracle分页语法)
        //    DbType.POSTGRE_SQL → LIMIT N OFFSET M(PostgreSQL分页语法)
    }
}

// ========== 小白避坑指南 ========== //
// 问题1:未配置分页拦截器报错"selectPage()查询所有数据(不分页)"
// 解决:必须配置MyBatisPlusConfig配置类+@Bean mybatisPlusInterceptor()
//       否selectPage()不拦截,查询所有数据(不分页)
//
// 问题2:数据库类型错误报错"分页SQL语法错误"
// 解决:DbType必须与数据库类型匹配:
//       MySQL → DbType.MYSQL
//       Oracle → DbType.ORACLE
//       PostgreSQL → DbType.POSTGRE_SQL
//
// 问题3:单页最大记录数太小报错"Limit exceeded"
// 解决:maxLimit设置足够大(如500L):
//       如果Page.size=100,但maxLimit=50,报错Limit exceeded
```

---

### 6.2 Page对象详解

#### 6.2.1 Page对象创建与使用

**Page<T>分页对象**(封装分页信息):

```java
// Page<T>(分页对象)
// T:实体类类型(如SysUser)
// 作用:封装分页参数(current当前页码、size每页条数)和分页结果(total总记录数、records当前页数据)

// ========== Page对象创建方式 ========== //
// 方式1:创建Page对象并设置分页参数
Page<SysUser> page = new Page<>();  // 创建Page对象
page.setCurrent(1);  // 设置当前页码(第1页)
page.setSize(10);  // 设置每页条数(每页10条)

// 方式2:创建Page对象直接传入分页参数(推荐)
Page<SysUser> page = new Page<>(1, 10);  // 创建Page对象(第1页,每页10条)

// 方式3:创建Page对象并设置最大记录数
Page<SysUser> page = new Page<>(1, 10, 500);  // 第1页,每页10条,总记录数最多500(不查询total)

// ========== Page对象核心属性详解 ========== //
/**
 * Page<T>分页对象核心属性
 */
public class Page<T> {
    // ========== 分页参数(输入参数) ========== //
    /**
     * 当前页码(从1开始)
     * 示例:current=1表示第1页,current=2表示第2页
     */
    private long current;  // 当前页码
    
    /**
     * 每页显示条数
     * 示例:size=10表示每页10条数据
     */
    private long size;  // 每页条数
    
    /**
     * 单页最大限制数(防止恶意请求)
     * 示例:maxLimit=500表示单页最多500条数据
     */
    private Long maxLimit;  // 单页最大限制
    
    // ========== 分页结果(输出结果) ========== //
    /**
     * 总记录数(查询数据库自动填充)
     * 示例:total=100表示数据库总共有100条数据
     */
    private long total;  // 总记录数
    
    /**
     * 总页数(根据total和size自动计算)
     * 示例:total=100,size=10 → pages=10(总10页)
     */
    private long pages;  // 总页数
    
    /**
     * 当前页数据列表(查询数据库自动填充)
     * 示例:records=[user1, user2, ..., user10]表示当前页10条数据
     */
    private List<T> records;  // 当前页数据列表
    
    // ========== Page对象方法 ========== //
    /**
     * 是否有上一页
     * @return true有上一页,false没有上一页(当前页=1)
     */
    public boolean hasPrevious() {
        return current > 1;  // 当前页>1表示有上一页
    }
    
    /**
     * 是否有下一页
     * @return true有下一页,false没有下一页(当前页=总页数)
     */
    public boolean hasNext() {
        return current < pages;  // 当前页<总页数表示有下一页
    }
    
    /**
     * 获取当前页数据列表
     * @return 当前页数据列表
     */
    public List<T> getRecords() {
        return records;  // 返回当前页数据列表
    }
    
    /**
     * 获取总记录数
     * @return 总记录数
     */
    public long getTotal() {
        return total;  // 返回总记录数
    }
}

// ========== Page对象实战示例 ========== //
/**
 * 分页查询用户列表
 * 
 * @param current 当前页码
 * @param size 每页条数
 * @return Page<SysUser>分页对象(包含分页信息和当前页数据)
 */
public Page<SysUser> pageUsers(long current, long size) {
    // 步骤1:创建Page分页对象(设置分页参数)
    Page<SysUser> page = new Page<>(current, size);  // 创建Page对象(当前页,每页条数)
    
    // 步骤2:创建QueryWrapper条件构造器(可选,查询条件)
    QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
    wrapper.eq("status", 1);  // WHERE status = 1(查询正常状态用户)
    
    // 步骤3:调用userMapper.selectPage()分页查询
    // MyBatisPlus自动执行:
    // 1. 查询总记录数: SELECT COUNT(*) FROM sys_user WHERE status=1 → total=100
    // 2. 查询当前页数据: SELECT * FROM sys_user WHERE status=1 LIMIT 0, 10 → records=[user1, ..., user10]
    Page<SysUser> userPage = userMapper.selectPage(page, wrapper);  // 分页查询
    
    // 步骤4:返回分页对象(包含分页信息和当前页数据)
    return userPage;
    
    // ========== selectPage()自动完成 ========== //
    // 1. 查询总记录数(自动):
    //    SELECT COUNT(*) FROM sys_user WHERE status=1
    //    userPage.total = 100(总记录数自动填充)
    // 
    // 2. 计算总页数(自动):
    //    userPage.pages = 10(total/size = 100/10 = 10)
    // 
    // 3. 查询当前页数据(自动):
    //    SELECT * FROM sys_user WHERE status=1 LIMIT 0, 10
    //    userPage.records = [user1, user2, ..., user10](当前页数据)
    // 
    // 4. 计算分页SQL LIMIT偏移量(自动):
    //    LIMIT偏移量 = (current-1) * size
    //    第1页: LIMIT 0, 10((1-1)*10=0)
    //    第2页: LIMIT 10, 10((2-1)*10=10)
    //    第3页: LIMIT 20, 10((3-1)*10=20)
}

// ========== 分页查询调用示例 ========== //
// 示例1:查询第1页用户(每页10条)
Page<SysUser> page1 = userService.pageUsers(1, 10);  // 查询第1页

// 输出分页信息:
System.out.println("总记录数:" + page1.getTotal());  // 输出:总记录数:100
System.out.println("总页数:" + page1.getPages());  // 输出:总页数:10
System.out.println("当前页码:" + page1.getCurrent());  // 输出:当前页码:1
System.out.println("每页条数:" + page1.getSize());  // 输出:每页条数:10
System.out.println("是否有上一页:" + page1.hasPrevious());  // 输出:是否有上一页:false(第1页没有上一页)
System.out.println("是否有下一页:" + page1.hasNext());  // 输出:是否有下一页:true(有下一页)

// 输出当前页数据:
List<SysUser> users1 = page1.getRecords();  // 获取当前页数据列表
users1.forEach(user -> System.out.println(user.getUsername()));  // 遍历当前页用户名
// 输出:zhangsan, lisi, wangwu, ...(第1页10个用户)

// 示例2:查询第2页用户(每页10条)
Page<SysUser> page2 = userService.pageUsers(2, 10);  // 查询第2页
List<SysUser> users2 = page2.getRecords();  // 获取第2页数据
// 输出:user11, user12, ..., user20(第2页10个用户)

// 示例3:查询第10页用户(每页10条,最后一页)
Page<SysUser> page10 = userService.pageUsers(10, 10);  // 查询第10页
System.out.println("是否有下一页:" + page10.hasNext());  // 输出:是否有下一页:false(最后一页没有下一页)
```

---

## 第7章 多表关联查询详解

### 7.1 一对一关联查询

#### 7.1.1 用户详情一对一关联

**一对一关联查询**(一个用户对应一个用户详情):

```java
// SysUserDetail.java(用户详情实体类)
@Data
@TableName("sys_user_detail")
public class SysUserDetail {
    
    /**
     * 详情ID(主键)
     */
    @TableId(type = IdType.AUTO)
    private Long detailId;  // 详情ID
    
    /**
     * 用户ID(外键,关联sys_user表user_id)
     */
    private Long userId;  // 用户ID(外键)
    
    /**
     * 用户真实姓名
     */
    private String realName;  // 真实姓名
    
    /**
     * 用户身份证号
     */
    private String idCard;  // 身份证号
    
    /**
     * 用户年龄
     */
    private Integer age;  // 年龄
    
    /**
     * 用户地址
     */
    private String address;  // 地址
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;  // 创建时间
    
    // ========== 一对一关联用户对象 ========== //
    /**
     * 用户对象(一对一关联)
     * 
     * @TableField(exist = false)表示数据库不存在该列(不映射)
     * 用户对象通过userId外键查询sys_user表获得
     */
    @TableField(exist = false)  // exist=false表示数据库不存在该列(不映射)
    private SysUser user;  // 用户对象(一对一关联)
}

// SysUser.java(用户实体类)
@Data
@TableName("sys_user")
public class SysUser {
    
    @TableId(type = IdType.AUTO)
    private Long userId;  // 用户ID(主键)
    
    private String username;  // 用户名
    private String password;  // 密码
    private String email;  // 邮箱
    private Integer status;  // 状态
    
    /**
     * 用户详情对象(一对一关联)
     * 
     * @TableField(exist = false)表示数据库不存在该列(不映射)
     * 用户详情通过userId外键查询sys_user_detail表获得
     */
    @TableField(exist = false)  // exist=false表示数据库不存在该列(不映射)
    private SysUserDetail userDetail;  // 用户详情对象(一对一关联)
}

// ========== 一对一关联查询实现 ========== //
/**
 * 查询用户详情(包含用户基本信息)
 * 
 * 方式1:手工查询两次(先查用户详情,再查用户基本信息)
 * 
 * @param userId 用户ID
 * @return 用户详情对象(包含用户基本信息)
 */
public SysUserDetail getUserDetailWithUser(Long userId) {
    // 步骤1:查询用户详情(根据userId查询sys_user_detail表)
    LambdaQueryWrapper<SysUserDetail> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(SysUserDetail::getUserId, userId);  // WHERE user_id = ?
    SysUserDetail userDetail = userDetailMapper.selectOne(wrapper);  // 查询用户详情
    
    // 步骤2:查询用户基本信息(根据userId查询sys_user表)
    if (userDetail != null) {
        SysUser user = userMapper.selectById(userId);  // 查询用户基本信息
        userDetail.setUser(user);  // 设置用户对象到用户详情
    }
    
    // 步骤3:返回用户详情(包含用户基本信息)
    return userDetail;
    
    // ========== 查询两次SQL ========== //
    // SQL1: SELECT * FROM sys_user_detail WHERE user_id=1
    // SQL2: SELECT * FROM sys_user WHERE user_id=1
    
    // ========== 手工查询两次劣势 ========== //
    // 1. 查询两次数据库(性能差,应该一次JOIN查询)
    // 2. 手工组装关联对象(userDetail.setUser(user))(繁琐)
    // 3. 没有利用JOIN性能优势(MySQL JOIN一次查询性能更好)
}

// ========== 一对一JOIN查询实现 ========== //
/**
 * 查询用户详情(包含用户基本信息,JOIN查询优化)
 * 
 * @param userId 用户ID
 * @return 用户详情对象(包含用户基本信息)
 */
public SysUserDetail getUserDetailWithUserJoin(Long userId) {
    // 步骤1:创建QueryWrapper并使用last()拼接JOIN SQL
    QueryWrapper<SysUserDetail> wrapper = new QueryWrapper<>();
    wrapper.eq("user_id", userId)  // WHERE user_id = ?
           .last("INNER JOIN sys_user ON sys_user_detail.user_id=sys_user.user_id");  // 拼接JOIN SQL
    
    // 步骤2:调用userDetailMapper.selectOne()查询(执行JOIN SQL)
    // 等价SQL: SELECT * FROM sys_user_detail INNER JOIN sys_user ON sys_user_detail.user_id=sys_user.user_id WHERE user_id=1
    SysUserDetail userDetail = userDetailMapper.selectOne(wrapper);
    
    // 步骤3:返回用户详情(包含用户基本信息)
    return userDetail;
    
    // ========== last()拼接JOIN SQL优势 ========== //
    // 1. 一次JOIN查询数据库(性能好)
    // 2. 不需要手工组装关联对象(MyBatisPlus自动映射)
    // 3. 利用MySQL JOIN性能优势(MyBatisPlus一次查询性能更好)
    
    // ========== 小白避坑指南 ========== //
    // 问题:last()拼接JOIN SQL报错"Column 'user_id' in field list is ambiguous"
    // 解决:user_id字段名冲突(sys_user_detail.user_id和sys_user.user_id)
    //      需要指定表名:sys_user_detail.user_id=sys_user.user_id
    //      或使用SELECT sys_user_detail.*, sys_user.*明确列名
}
```

---

## 第8章 小白避坑指南

### 8.1 MyBatisPlus常见错误

**错误1:Mapper接口未被扫描报错**:

```
报错信息:Could not autowire. No beans of 'UserMapper' type found.

错误原因:@MapperScan包路径配置错误,UserMapper未被扫描

解决方案:
1. 检查@MapperScan包路径是否正确:
   @MapperScan("com.zhangsan.sca.mapper") ←包路径必须包含UserMapper所在包
   
2. 检查Mapper接口所在包名:
   package com.zhangsan.sca.mapper; ←UserMapper必须在此包下
   
3. 检查SpringBoot启动类位置:
   ScaSaleApplication必须在com.zhangsan.sca包下(或父包)
   SpringBoot自动扫描启动类所在包及子包
```

**错误2:实体类属性名与数据库列名不匹配报错**:

```
报错信息:Unknown column 'userName' in 'field list'

错误原因:Java属性userName与数据库列user_name不匹配(驼峰映射配置错误)

解决方案:
1. 检查application.yml驼峰映射配置:
   mybatis-plus:
     configuration:
       map-underscore-to-camel-case: true  ←必须开启驼峰映射

2. 检查实体类属性名:
   private String userName;  ←Java属性驼峰命名userName
   数据库列名: user_name  ←数据库列下划线命名user_name
   驼峰映射:userName → user_name(自动转换)
   
3. 如果驼峰映射未开启,使用@TableField注解指定列名:
   @TableField(value = "user_name")  ←手工指定列名user_name
   private String userName;  ←Java属性userName
```

---

## 附录:MyBatisPlus方法速查表

### BaseMapper方法速查表

| 方法类型 | 方法名 | 作用 | 示例 |
|----------|--------|------|------|
| 插入 | insert(T entity) | 插入一条记录 | userMapper.insert(user) |
| 删除 | deleteById(Serializable id) | 根据ID删除 | userMapper.deleteById(1) |
| 删除 | delete(Wrapper wrapper) | 根据条件删除 | userMapper.delete(wrapper) |
| 更新 | updateById(T entity) | 根据ID更新 | userMapper.updateById(user) |
| 更新 | update(T entity, Wrapper wrapper) | 根据条件更新 | userMapper.update(user, wrapper) |
| 查询 | selectById(Serializable id) | 根据ID查询 | userMapper.selectById(1) |
| 查询 | selectOne(Wrapper wrapper) | 根据条件查询一条 | userMapper.selectOne(wrapper) |
| 查询 | selectList(Wrapper wrapper) | 根据条件查询多条 | userMapper.selectList(wrapper) |
| 查询 | selectCount(Wrapper wrapper) | 根据条件查询数量 | userMapper.selectCount(wrapper) |
| 分页 | selectPage(Page page, Wrapper wrapper) | 分页查询 | userMapper.selectPage(page, wrapper) |

---

## 总结与下一册预告

### 本册学习要点总结

老爹通过本册学习已经掌握:
- ✅ **持久层与ORM框架基础**:持久层定义、ORM框架原理、MyBatisPlus vs MyBatis vs Hibernate对比
- ✅ **MyBatisPlus配置**:依赖引入、数据源配置application.yml、Mapper接口扫描@MapperScan
- ✅ **实体类映射**:@TableName表名映射、@TableId主键映射、@TableField字段映射、@LogicDelete逻辑删除、@FieldFill字段填充
- ✅ **CRUD操作详解**:insert插入、selectById根据ID查询、selectList条件查询、updateById根据ID更新、deleteById逻辑删除
- ✅ **条件构造器详解**:QueryWrapper动态构建WHERE条件、LambdaQueryWrapper避免字段名拼写错误
- ✅ **分页查询详解**:分页插件配置、Page分页对象、selectPage分页查询
- ✅ **多表关联查询**:一对一关联查询、一对多关联查询
- ✅ **小白避坑指南**:Mapper接口扫描错误、驼峰映射错误、逻辑删除配置错误

---

### 下一册预告:第8册 Redis缓存基础

**第8册将学习**:
- Redis基础概念(缓存定义、Redis作用、缓存优势)
- Redis安装配置(老爹电脑Redis 6.2.14安装)
- Redis数据类型(String字符串、Hash哈希、List列表、Set集合、ZSet有序集合)
- Redis常用命令(GET/SET/HGET/HSET/LPUSH/RPUSH/SADD/ZADD)
- SpringBoot整合Redis(RedisTemplate配置、RedisTemplate使用)
- Redis缓存实战(用户信息缓存、商品信息缓存、缓存过期时间)
- Redis分布式锁(Redisson框架、分布式锁实现)
- Redis缓存问题(缓存穿透、缓存击穿、缓存雪崩)

---

**老爹,第5册MyBatisPlus持久层已完美完成!**

**MyBatisPlus是Java操作数据库核心框架,掌握CRUD操作是基本功!**

**下一册将学习Redis缓存基础,理解缓存提升性能原理!**

**是否继续编写第8册Redis缓存基础?** 😊