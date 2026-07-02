# 基础知识-01-Java现代基础

> **文档定位**：补齐JDK1.6到JDK8+的知识断层，理解项目中大量使用的Lambda、Stream、Optional等现代特性
>
> **前置知识**：Java基础语法（变量、类、接口、异常处理），熟悉JDK1.6时代的编码风格
>
> **关联项目代码**：
> - `sca-system/src/main/java/com/zhengyu/sca/system/service/impl/UserServiceImpl.java`（Lambda表达式）
> - `sca-common/sca-common-core/src/main/java/com/zhengyu/sca/common/core/util/DateUtil.java`（新时间API）
> - 所有微服务的Stream流式处理代码
>
> **预计学习时间**：2天（建议配合VSCode打开项目代码对照学习）

---

## 目录

- [第1章：Java版本演进史](#第1章-java版本演进史)
- [第2章：Lambda表达式](#第2章-lambda表达式)
- [第3章：Stream流式编程](#第3章-stream流式编程)
- [第4章：Optional类](#第4章-optional类)
- [第5章：新时间API](#第5章-新时间api)
- [第6章：接口默认方法与静态方法](#第6章-接口默认方法与静态方法)
- [第7章：方法引用与构造器引用](#第7章-方法引用与构造器引用)
- [第8章：其他JDK8特性](#第8章-其他jdk8特性)

---

## 第1章 Java版本演进史

### 1.1 为什么需要了解版本演进？

**问题背景**：
- 你的项目使用JDK8编译，但你的知识停留在JDK1.6（2006年发布）
- JDK1.6到JDK8之间跨越了JDK1.7（2011年）、JDK8（2014年），引入了大量新特性
- 项目代码中大量使用Lambda、Stream、Optional等JDK8特性，不理解这些特性就无法读懂代码

**版本跨度时间线**：
```
JDK 1.6 (2006年) → JDK 1.7 (2011年) → JDK 8 (2014年) → JDK 11 (2018年) → JDK 17 (2021年)
   ↑ 你的知识起点          ↑ 小改进           ↑ 大变革        ↑ LTS版本        ↑ LTS版本
```

---

### 1.2 JDK各版本重大变化对比

#### **JDK 1.6 → JDK 1.7（小改进）**

| 特性 | JDK 1.6 | JDK 1.7 | 项目中是否使用 |
|------|---------|---------|---------------|
| **switch语句** | 只支持byte/short/char/int | 支持String字符串 | ✅ 项目中有String switch |
| **泛型推断** | 需要完整写类型参数 | 类型推断简化 | ✅ `List<User> list = new ArrayList<>();` |
| **try-with-resources** | 手动关闭资源 | 自动关闭资源 | ✅ 项目中IO流自动关闭 |
| **二进制字面量** | 只支持十进制/十六进制 | 支持二进制0b开头 | ❌ 项目未使用 |
| **数字下划线** | 不支持 | 支持1_000_000 | ❌ 项目未使用 |

**项目中JDK1.7特性示例**：

**示例1：try-with-resources自动关闭流**
```java
// ❌ JDK1.6写法（手动关闭，代码冗长）
FileInputStream fis = null;
try {
    fis = new FileInputStream("config.properties");
    Properties props = new Properties();
    props.load(fis);
} finally {
    if (fis != null) {
        try {
            fis.close();  // ← 手动关闭，需要嵌套try
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

// ✅ JDK1.7写法（自动关闭，简洁）
try (FileInputStream fis = new FileInputStream("config.properties")) {
    // ↑ try-with-resources语法，自动调用fis.close()
    Properties props = new Properties();
    props.load(fis);
    // ← 代码块结束后，fis自动关闭，无需手动写finally
} catch (IOException e) {
    e.printStackTrace();
}
```

**VSCode定位代码**：
1. 打开VSCode
2. 搜索项目中 `try (` 关键字（注意括号前有空格）
3. 查看项目中是否使用了try-with-resources

---

#### **JDK 1.7 → JDK 8（大变革）** ⭐核心章节

| 特性 | JDK 1.7 | JDK 8 | 项目中是否使用 | 学习重点 |
|------|---------|-------|---------------|---------|
| **Lambda表达式** | 不支持 | 支持`(x) -> x+1` | ✅ 高频使用 | 第2章 |
| **Stream流** | 不支持 | 支持流式处理 | ✅ 高频使用 | 第3章 |
| **Optional类** | 不支持 | 解决null问题 | ✅ 安全编程 | 第4章 |
| **新时间API** | Date/Calendar | LocalDate/LocalTime | ✅ 替换旧API | 第5章 |
| **接口默认方法** | 不支持 | 接口可以有方法实现 | ✅ 接口演进 | 第6章 |
| **方法引用** | 不支持 | `User::getName` | ✅ Lambda简写 | 第7章 |
| **重复注解** | 不支持 | 同一注解可多次使用 | ❌ 项目未使用 | 第8章 |
| **Base64 API** | 需第三方库 | 内置Base64类 | ❌ 项目未使用 | 第8章 |

**关键结论**：
- JDK8是Java历史上最重要的版本之一（引入函数式编程）
- 项目中**高频使用**Lambda、Stream、Optional、新时间API（必须掌握）
- 本文档第2-7章详细讲解这些核心特性

---

#### **JDK 8 → JDK 11（小改进 + LTS版本）**

| 特性 | JDK 8 | JDK 11 | 项目中是否使用 |
|------|-------|--------|---------------|
| **var局部变量** | 不支持 | 类型推断var | ❌ 项目用JDK8 |
| **字符串方法** | 需第三方库 | isBlank/lines/repeat | ❌ 项目用JDK8 |
| **HTTP Client** | HttpURLConnection | 新HTTP Client | ❌ 项目用RestTemplate |
| **单文件运行** | 需编译 | java Hello.java直接运行 | ❌ 开发环境不需要 |
| **LTS版本** | 非LTS | 长期支持版本 | ✅ 生产环境推荐 |

**说明**：
- 项目使用JDK8编译，所以不使用JDK11特性
- 但JDK11是LTS（长期支持）版本，生产环境推荐使用

---

#### **JDK 11 → JDK 17（小改进 + LTS版本）**

| 特性 | JDK 11 | JDK 17 | 项目中是否使用 |
|------|--------|--------|---------------|
| **密封类sealed** | 不支持 | sealed/permitted | ❌ 项目用JDK8 |
| **增强switch** | 需break | switch表达式 | ❌ 项目用JDK8 |
| **文本块Text Block** | 不支持 | 多行字符串""" | ❌ 项目用JDK8 |
| **Record类** | 不支持 | 简化数据类 | ❌ 项目用JDK8 |
| **LTS版本** | LTS | 长期支持版本 | ✅ 最新LTS |

---

### 1.3 项目为什么选择JDK8？

**问题**：为什么不直接用最新的JDK17？

**决策原因**：
1. **生态成熟度**：JDK8是历史上使用最广泛的版本，第三方库兼容性最好
2. **SpringBoot兼容**：项目使用SpringBoot 2.7.18，官方推荐JDK8
3. **团队熟悉度**：大部分开发者熟悉JDK8特性，学习曲线平缓
4. **生产稳定性**：JDK8经过多年生产验证，稳定性极高

**版本选择矩阵**：

| 场景 | 推荐JDK版本 | 原因 |
|------|-----------|------|
| **本项目学习** | JDK 8 | 项目编译版本，必须匹配 |
| **生产环境部署** | JDK 8 或 JDK 11 | LTS版本，稳定性优先 |
| **新项目开发** | JDK 17 | 最新LTS，使用新特性 |
| **实验性项目** | JDK 21 | 最新版本，尝鲜特性 |

---

### 1.4 如何查看项目的JDK版本？

**VSCode查看编译版本**：
1. 打开项目根目录的 `pom.xml` 文件
2. 搜索 `<java.version>` 关键字
3. 查看配置：

```xml
<properties>
    <java.version>1.8</java.version>
    <!-- ↑ 项目编译版本：JDK 8 -->
    <maven.compiler.source>${java.version}</maven.compiler.source>
    <!-- ↑ Maven编译源代码版本：JDK 8 -->
    <maven.compiler.target>${java.version}</maven.compiler.target>
    <!-- ↑ Maven编译目标字节码版本：JDK 8 -->
</properties>
```

**VSCode查看运行时JDK版本**：
1. 打开VSCode终端（按 `Ctrl + `` 打开）
2. 输入命令：`java -version`
3. 查看输出：

```
java version "1.8.0_492"
Java(TM) SE Runtime Environment (build 1.8.0_492-b08)
Java HotSpot(TM) 64-Bit Server VM (build 25.492-b08, mixed mode)
```

**版本号解析**：
- `1.8.0_492`：JDK 8，更新版本492
- `64-Bit Server VM`：64位服务器虚拟机
- `mixed mode`：混合模式（解释执行 + 编译执行）

---

### 1.5 本章小结

**核心要点**：
- ✅ JDK1.6到JDK8跨度最大，引入Lambda/Stream/Optional等核心特性
- ✅ 项目使用JDK8编译，必须掌握JDK8特性才能理解代码
- ✅ JDK11和JDK17是LTS版本，生产环境推荐使用

**下章预告**：第2章详细讲解Lambda表达式（项目中最高频使用的JDK8特性）

---

## 第2章 Lambda表达式

### 2.1 Lambda是什么？（小白视角）

**小白类比**：Lambda表达式就像"代码片段的快捷方式"

**传统写法（冗长）**：
```java
// 传统写法：需要定义完整的类或匿名内部类
Runnable r = new Runnable() {  // ← 创建匿名内部类
    @Override
    public void run() {  // ← 重写run方法
        System.out.println("Hello World");  // ← 实际执行的代码只有这一行
    }
};
// ↑ 代码冗长，实际业务只有1行，却需要5行代码包裹
```

**Lambda写法（简洁）**：
```java
// Lambda写法：直接写核心代码，无需包裹
Runnable r = () -> System.out.println("Hello World");
// ↑ () 表示无参数，-> 箭头符号，后面是执行的代码
// ← 1行代码完成，简洁直观
```

**对比结论**：
- 传统写法：5行代码包裹1行业务（冗余80%）
- Lambda写法：1行代码直接表达业务（简洁100%）

---

### 2.2 Lambda语法详解

#### **2.2.1 Lambda标准语法**

**语法格式**：
```
(参数列表) -> { 代码块 }
```

**语法解析**：
- `(参数列表)`：参数部分，类似方法参数，多个参数用逗号分隔
- `->`：箭头符号，固定语法，表示"参数传递给代码块"
- `{ 代码块 }`：执行部分，类似方法体，单行代码可省略大括号

---

#### **2.2.2 Lambda语法变体（根据参数数量简化）**

**变体1：无参数Lambda**
```java
// 标准写法
Runnable r = () -> { System.out.println("Hello"); };

// 简化写法（单行代码省略大括号）
Runnable r = () -> System.out.println("Hello");
```

---

**变体2：单参数Lambda**
```java
// 标准写法
Consumer<String> c = (name) -> { System.out.println(name); };

// 简化写法1（单参数省略括号）
Consumer<String> c = name -> System.out.println(name);

// 简化写法2（方法引用，最简洁）
Consumer<String> c = System.out::println;
```

---

**变体3：多参数Lambda**
```java
// 标准写法
BiFunction<Integer, Integer, Integer> add = (a, b) -> { return a + b; };

// 简化写法（单行return可省略return和大括号）
BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;
```

---

**变体4：显式类型声明（通常省略）**
```java
// 显式类型（冗长，不推荐）
BiFunction<Integer, Integer, Integer> add = (Integer a, Integer b) -> a + b;

// 类型推断（推荐，编译器自动推断类型）
BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;
// ↑ 编译器根据BiFunction<Integer, Integer, Integer>推断a和b都是Integer类型
```

---

#### **2.2.3 Lambda使用前提：函数式接口**

**核心概念**：Lambda表达式只能用于**函数式接口**（接口中只有一个抽象方法）

**函数式接口定义**：
```java
// 函数式接口示例（只有一个抽象方法）
@FunctionalInterface  // ← 注解标记函数式接口（可选，编译器会检查）
public interface Runnable {
    void run();  // ← 只有一个抽象方法
}
```

**为什么需要函数式接口**：
- Lambda表达式本质是接口抽象方法的实现
- 如果接口有多个抽象方法，Lambda无法确定实现哪个方法
- 函数式接口确保Lambda有唯一的实现目标

**JDK内置函数式接口**：

| 接口名 | 参数 | 返回值 | 用途 | Lambda示例 |
|--------|------|--------|------|-----------|
| `Runnable` | 无 | 无 | 执行动作 | `() -> System.out.println("Hello")` |
| `Consumer<T>` | T | 无 | 消费数据 | `name -> System.out.println(name)` |
| `Supplier<T>` | 无 | T | 提供数据 | `() -> new User()` |
| `Function<T,R>` | T | R | 转换数据 | `user -> user.getName()` |
| `Predicate<T>` | T | boolean | 判断条件 | `user -> user.getStatus() == 1` |
| `BiFunction<T,U,R>` | T, U | R | 双参数转换 | `(a, b) -> a + b` |
| `Comparator<T>` | T, T | int | 比较排序 | `(u1, u2) -> u1.getAge() - u2.getAge()` |

---

### 2.3 项目中的Lambda应用场景

#### **场景1：MyBatis-Plus条件构造器（最高频）**

**项目代码定位**：
- 文件：`sca-system/src/main/java/com/zhengyu/sca/system/service/impl/UserServiceImpl.java`
- 方法：`listUsers(UserQueryDTO queryDTO)`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开路径：`sca-system/src/main/java/com/zhengyu/sca/system/service/impl/`
3. 双击 `UserServiceImpl.java` 文件
4. 按 `Ctrl + F` 搜索 `LambdaQueryWrapper`
5. 定位到 `listUsers` 方法

**项目代码片段**：
```java
@Override
public List<UserVO> listUsers(UserQueryDTO queryDTO) {
    // ↓ 创建Lambda条件构造器
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    // ↑ LambdaQueryWrapper<User>：泛型指定查询User实体
    // ← 为什么用LambdaQueryWrapper？编译安全，字段名不会拼写错误

    // ↓ 构建LIKE模糊查询条件（Lambda表达式）
    wrapper.like(StringUtils.hasText(queryDTO.getUsername()), User::getUsername, queryDTO.getUsername());
    // ↑ 这行代码详解：
    // - wrapper.like()：添加LIKE模糊查询条件
    // - 第1个参数：StringUtils.hasText(...)，条件判断（username不为空才添加条件）
    // - 第2个参数：User::getUsername，Lambda方法引用（指向User实体的getUsername方法）
    //   ← 编译器自动推断：User::getUsername 映射到数据库字段 username
    // - 第3个参数：queryDTO.getUsername()，模糊查询的值
    // ← 为什么这样写？避免直接写字段名"username"，Lambda有编译检查，字段名修改后自动感知

    // ↓ 构建等值查询条件（Lambda表达式）
    wrapper.eq(queryDTO.getStatus() != null, User::getStatus, queryDTO.getStatus());
    // ↑ 这行详解：
    // - wrapper.eq()：添加等值查询条件（WHERE status = ?）
    // - 第1个参数：queryDTO.getStatus() != null，条件判断（status不为空才添加）
    // - 第2个参数：User::getStatus，Lambda方法引用（映射到status字段）
    // - 第3个参数：queryDTO.getStatus()，查询的值

    // ↓ 执行查询 + Stream转换（Lambda表达式）
    return userMapper.selectList(wrapper)
        .stream()  // ← 将List转换为Stream流
        .map(this::convertToVO)  // ← Lambda：方法引用，调用convertToVO转换每个元素
        .collect(Collectors.toList());  // ← 将Stream收集回List
}
```

**Lambda表达式详解**：
1. `User::getUsername`：方法引用（Lambda的简写）
   - 等价于：`user -> user.getUsername()`
   - 编译器自动推断：映射到数据库字段 `username`
   - 优势：字段名修改后，编译报错提示修改（编译安全）

2. `User::getStatus`：方法引用
   - 等价于：`user -> user.getStatus()`
   - 映射到数据库字段 `status`

3. `this::convertToVO`：方法引用
   - 等价于：`user -> this.convertToVO(user)`
   - 调用当前类的 `convertToVO` 方法转换实体

---

#### **为什么项目用LambdaQueryWrapper而不是QueryWrapper？**

**对比传统QueryWrapper（字段名字符串）**：
```java
// ❌ 传统QueryWrapper（字段名手写，易错）
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.like("username", queryDTO.getUsername());  // ← 字段名"username"手写
wrapper.eq("status", queryDTO.getStatus());        // ← 字段名"status"手写
// ↑ 问题1：字段名拼写错误在运行时才发现（如写成"usernam"，编译不报错）
// ↑ 问题2：实体类字段名修改后，QueryWrapper不会自动更新（运行报错）
// ↑ 问题3：IDE无法提供代码提示和重构支持
```

**LambdaQueryWrapper优势（编译安全）**：
```java
// ✅ LambdaQueryWrapper（编译安全）
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.like(User::getUsername, queryDTO.getUsername());  // ← Lambda方法引用
wrapper.eq(User::getStatus, queryDTO.getStatus());        // ← 编译检查
// ↑ 优势1：字段名拼写错误编译报错（如写成User::getUsernam，编译失败）
// ↑ 优势2：实体类字段名修改后，Lambda自动感知（编译报错提示修改）
// ↑ 优势3：IDE提供代码提示（Ctrl+Space显示所有getter方法）
```

**结论**：项目中使用LambdaQueryWrapper是为了**编译安全 + IDE支持 + 代码可维护性**。

---

#### **场景2：Stream流元素转换**

**项目代码定位**：
- 同样在 `UserServiceImpl.java` 的 `listUsers` 方法

**代码片段**：
```java
return userMapper.selectList(wrapper)
    .stream()  // ← List转Stream
    .map(this::convertToVO)  // ← Lambda：方法引用
    .collect(Collectors.toList());  // ← Stream收集回List
```

**Lambda详解**：`this::convertToVO`

**等价写法对比**：
```java
// 方法引用写法（简洁）
.map(this::convertToVO)

// 标准Lambda写法（稍长）
.map(user -> this.convertToVO(user))

// 传统for循环写法（冗长）
List<UserVO> userVOs = new ArrayList<>();
for (User user : userMapper.selectList(wrapper)) {
    UserVO vo = this.convertToVO(user);
    userVOs.add(vo);
}
return userVOs;
```

**对比结论**：
- 方法引用：1行代码，简洁清晰
- 标准Lambda：1行代码，稍长但语义明确
- 传统for循环：5行代码，冗长且命令式风格

---

#### **场景3：集合排序**

**项目中排序场景**（虽然项目当前未用Lambda排序，但常见需求）：

**传统排序写法**：
```java
// ❌ 传统匿名内部类写法（冗长）
Collections.sort(users, new Comparator<User>() {
    @Override
    public int compare(User u1, User u2) {
        return u1.getUsername().compareTo(u2.getUsername());
    }
});
```

**Lambda排序写法**：
```java
// ✅ Lambda写法（简洁）
Collections.sort(users, (u1, u2) -> u1.getUsername().compareTo(u2.getUsername()));

// ✅ 方法引用写法（最简洁）
users.sort(Comparator.comparing(User::getUsername));

// ✅ 多字段排序（项目中推荐）
users.sort(Comparator.comparing(User::getStatus)
                    .thenComparing(User::getCreateTime));  // ← 先按status排序，再按createTime排序
```

---

#### **场景4：集合过滤**

**传统过滤写法**：
```java
// ❌ 传统for循环写法（冗长）
List<User> activeUsers = new ArrayList<>();
for (User user : users) {
    if (user.getStatus() == 1) {  // ← 过滤条件
        activeUsers.add(user);
    }
}
```

**Lambda过滤写法**：
```java
// ✅ Lambda写法（简洁）
List<User> activeUsers = users.stream()
    .filter(user -> user.getStatus() == 1)  // ← Lambda过滤条件
    .collect(Collectors.toList());
```

---

### 2.4 Lambda表达式API全貌

#### **2.4.1 Lambda语法完整形式**

**完整语法格式**：
```java
(Type1 param1, Type2 param2, ...) -> { 
    // 代码块
    return result; 
}
```

**简化规则**：
1. **参数类型可省略**（编译器推断）
2. **单参数可省略括号**
3. **单行代码可省略大括号和return**

**示例演进**：
```java
// 完整写法（最冗长）
Function<String, Integer> parser = (String s) -> { return Integer.parseInt(s); };

// 简化写法1（省略类型）
Function<String, Integer> parser = (s) -> { return Integer.parseInt(s); };

// 简化写法2（省略大括号和return）
Function<String, Integer> parser = (s) -> Integer.parseInt(s);

// 简化写法3（单参数省略括号）
Function<String, Integer> parser = s -> Integer.parseInt(s);

// 简化写法4（方法引用，最简洁）
Function<String, Integer> parser = Integer::parseInt;
```

---

#### **2.4.2 方法引用（Lambda的简写）**

**方法引用语法**：
```java
类名::方法名
对象::方法名
```

**方法引用类型**：

| 引用类型 | 语法 | 等价Lambda | 示例 |
|---------|------|-----------|------|
| **静态方法引用** | `类名::静态方法` | `x -> 类名.静态方法(x)` | `Integer::parseInt` |
| **实例方法引用（特定对象）** | `对象::方法` | `() -> 对象.方法()` | `user::getName` |
| **实例方法引用（任意对象）** | `类名::方法` | `x -> x.方法()` | `User::getName` |
| **构造器引用** | `类名::new` | `() -> new 类名()` | `User::new` |

**示例对比**：
```java
// 静态方法引用
Function<String, Integer> parser1 = s -> Integer.parseInt(s);  // ← Lambda
Function<String, Integer> parser2 = Integer::parseInt;         // ← 方法引用

// 实例方法引用（特定对象）
User user = new User("张三");
Supplier<String> getName1 = () -> user.getName();  // ← Lambda
Supplier<String> getName2 = user::getName;         // ← 方法引用

// 实例方法引用（任意对象）
Function<User, String> getName1 = u -> u.getName();  // ← Lambda
Function<User, String> getName2 = User::getName;     // ← 方法引用

// 构造器引用
Supplier<User> createUser1 = () -> new User();        // ← Lambda
Supplier<User> createUser2 = User::new;               // ← 方法引用
Function<String, User> createUser3 = name -> new User(name);  // ← Lambda
Function<String, User> createUser4 = User::new;               // ← 方法引用
```

---

### 2.5 不同场景下的Lambda选择

#### **场景决策矩阵**

| 业务场景 | 推荐写法 | 原因 |
|---------|--------|------|
| **数据库条件构造** | `User::getUsername`（方法引用） | 编译安全，字段名不会拼写错误 |
| **集合元素转换** | `this::convertToVO`（方法引用） | 简洁，语义清晰 |
| **集合过滤** | `user -> user.getStatus() == 1`（标准Lambda） | 条件复杂，方法引用无法表达 |
| **集合排序** | `Comparator.comparing(User::getUsername)`（方法引用） | 多字段排序方便 |
| **复杂逻辑** | `(a, b) -> { ... 多行代码 ... }`（标准Lambda） | 需要多行代码块 |
| **事件监听** | `e -> handleEvent(e)`（标准Lambda） | 单参数方法调用 |

---

### 2.6 Lambda最佳实践与避坑指南

#### **最佳实践1：优先使用方法引用**

**原则**：能用方法引用就用方法引用，更简洁且IDE友好

```java
// ❌ 不推荐：冗长的Lambda
.map(user -> this.convertToVO(user))

// ✅ 推荐：简洁的方法引用
.map(this::convertToVO)
```

---

#### **最佳实践2：LambdaQueryWrapper优于QueryWrapper**

**原则**：数据库条件构造优先用LambdaQueryWrapper

```java
// ❌ 不推荐：字段名字符串（易拼写错误）
QueryWrapper<User> wrapper = new QueryWrapper<>();
wrapper.like("username", value);

// ✅ 推荐：Lambda方法引用（编译安全）
LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
wrapper.like(User::getUsername, value);
```

---

#### **避坑1：Lambda中的异常处理**

**问题**：Lambda内部无法直接抛出checked异常

```java
// ❌ 问题代码：Lambda内部异常无法直接抛出
.map(user -> {
    try {
        return this.convertToVO(user);  // ← try-catch包裹，代码冗长
    } catch (Exception e) {
        throw new RuntimeException(e);  // ← 需包装为RuntimeException
    }
})
```

**解决方案1：异常处理工具类**
```java
// ✅ 解决方案：封装异常处理工具
public static <T, R> Function<T, R> wrapException(Function<T, R> function) {
    return t -> {
        try {
            return function.apply(t);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    };
}

// 使用
.map(wrapException(this::convertToVO))
```

**解决方案2：方法内部处理异常**
```java
// ✅ 解决方案：convertToVO方法内部处理异常
private UserVO convertToVO(User user) {
    try {
        // 转换逻辑（可能抛出异常）
    } catch (Exception e) {
        throw new RuntimeException("转换失败", e);  // ← 包装为RuntimeException
    }
}
```

---

#### **避坑2：Lambda变量作用域**

**问题**：Lambda内部修改外部变量需谨慎

```java
// ❌ 问题代码：Lambda内部修改外部变量（编译报错）
int count = 0;
users.forEach(user -> {
    count++;  // ← 编译报错：Variable used in lambda should be final or effectively final
});
```

**原因**：Lambda内部捕获的外部变量必须是final或effectively final（不可修改）

**解决方案**：使用原子类或数组
```java
// ✅ 解决方案1：使用AtomicInteger
AtomicInteger count = new AtomicInteger(0);
users.forEach(user -> count.incrementAndGet());  // ← AtomicInteger可修改

// ✅ 解决方案2：使用数组
int[] count = {0};
users.forEach(user -> count[0]++);  // ← 数组元素可修改
```

---

#### **避坑3：Lambda性能误区**

**误区**：Lambda比匿名内部类慢？

**真相**：JDK8对Lambda有专门优化，性能接近或优于匿名内部类

**性能对比**：
```java
// 测试代码
public class LambdaPerformance {
    public static void main(String[] args) {
        long start = System.nanoTime();
        
        // 匿名内部类
        for (int i = 0; i < 1000000; i++) {
            Runnable r = new Runnable() {
                @Override
                public void run() { }
            };
            r.run();
        }
        
        long middle = System.nanoTime();
        
        // Lambda
        for (int i = 0; i < 1000000; i++) {
            Runnable r = () -> { };
            r.run();
        }
        
        long end = System.nanoTime();
        
        System.out.println("匿名内部类耗时：" + (middle - start) + "ns");
        System.out.println("Lambda耗时：" + (end - middle) + "ns");
        // ↑ Lambda通常更快或相近
    }
}
```

**结论**：Lambda性能不比匿名内部类差，反而可能更优（JDK优化）。

---

### 2.7 本章小结

**核心要点**：
- ✅ Lambda本质是函数式接口的简洁实现（代码片段的快捷方式）
- ✅ 语法：`(参数) -> { 代码块 }`，根据参数数量可简化
- ✅ 使用前提：函数式接口（只有一个抽象方法）
- ✅ 项目中最高频应用：LambdaQueryWrapper（数据库条件构造） + Stream.map（元素转换）
- ✅ 方法引用是Lambda的简写：`User::getName` 比 `user -> user.getName()` 更简洁

**下章预告**：第3章详细讲解Stream流式编程（项目中链式调用 `.stream().map().filter().collect()` 的完整解析）

---

## 第3章 Stream流式编程

### 3.1 Stream是什么？（小白视角）

**小白类比**：Stream就像"数据处理流水线"

**传统数据处理（手工车间模式）**：
```java
// 传统写法：手工逐个处理数据（类似手工车间）
List<UserVO> result = new ArrayList<>();  // ← 手工准备容器
for (User user : users) {  // ← 手工搬运原料
    if (user.getStatus() == 1) {  // ← 手工筛选
        UserVO vo = convertToVO(user);  // ← 手工加工
        result.add(vo);  // ← 手工装盒
    }
}
// ↑ 每个环节都需要手工操作，代码冗长，容易出错
```

**Stream数据处理（流水线模式）**：
```java
// Stream写法：流水线自动处理（类似工厂流水线）
List<UserVO> result = users.stream()  // ← 原料上流水线
    .filter(user -> user.getStatus() == 1)  // ← 自动筛选工位
    .map(this::convertToVO)  // ← 自动加工工位
    .collect(Collectors.toList());  // ← 自动装箱打包
// ↑ 流水线自动流转，代码简洁，声明式风格
```

**对比结论**：
- 传统写法：命令式风格（告诉计算机"怎么做"，手工控制每个环节）
- Stream写法：声明式风格（告诉计算机"做什么"，流水线自动流转）

---

### 3.2 Stream核心概念

#### **3.2.1 Stream的定义**

**官方定义**：Stream是Java 8引入的新API，用于支持串行和并行的大规模数据处理。

**通俗解释**：Stream是"数据流水线"，可以让数据像水流一样经过多个工位处理。

---

#### **3.2.2 Stream与Collection的区别**

| 维度 | Collection（集合） | Stream（流） |
|------|-------------------|-------------|
| **数据存储** | 存储数据元素 | 不存储数据（只是管道） |
| **迭代方式** | 外部迭代（for循环手工控制） | 内部迭代（Stream自动控制） |
| **操作次数** | 可多次遍历 | 只能消费一次（用完就关闭） |
| **修改数据** | 可以修改集合元素 | 不修改源数据（生成新数据） |
| **惰性求值** | 立即执行 | 中间操作惰性执行（终端操作触发） |
| **并行能力** | 需手动实现 | `.parallelStream()` 自动并行 |

**关键结论**：
- Collection是"数据仓库"（存储数据）
- Stream是"数据管道"（处理数据）
- Stream处理完数据后，源Collection不变，生成新数据

---

#### **3.2.3 Stream操作分类**

**操作分类图**：
```
Stream操作分为两类：

┌─────────────────────────────────────────┐
│          Stream操作分类                 │
├───────────────────┬─────────────────────┤
│   中间操作        │    终端操作         │
│  (Intermediate)   │    (Terminal)       │
├───────────────────┼─────────────────────┤
│ filter()  过滤    │ collect() 收集      │
│ map()     转换    │ forEach() 遍历      │
│ sorted()  排序    │ count()   计数      │
│ distinct() 去重   │ min()     最小值    │
│ limit()   截取    │ max()     最大值    │
│ skip()    跳过    │ findFirst() 第一个 │
│ peek()    观察    │ anyMatch() 是否匹配│
└───────────────────┴─────────────────────┘

特点：
- 中间操作：返回新Stream，可链式调用，惰性执行（不触发实际处理）
- 终端操作：触发实际处理，返回结果（List/Long/Optional等），关闭Stream
```

---

#### **3.2.4 Stream执行流程**

**执行流程图**：
```
数据源 → Stream创建 → 中间操作链 → 终端操作 → 结果
 ↓        ↓            ↓            ↓         ↓
List     .stream()    .filter()    .collect() List<UserVO>
<User>                .map()
                      .sorted()

特点：
- 中间操作惰性执行：.filter().map() 不立即执行，只是记录操作
- 终端操作触发执行：.collect() 触发整个流水线执行
- 流水线优化：所有中间操作合并为一次循环（性能优化）
```

---

### 3.3 项目中的Stream应用场景

#### **场景1：实体转VO（最高频）**

**项目代码定位**：
- 文件：`sca-system/src/main/java/com/zhengyu/sca/system/service/impl/UserServiceImpl.java`
- 方法：`listUsers(UserQueryDTO queryDTO)`、`getUserById(Long userId)`等

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-system/src/main/java/com/zhengyu/sca/system/service/impl/`
3. 双击 `UserServiceImpl.java` 文件
4. 按 `Ctrl + F` 搜索 `.stream()` 关键字
5. 查看项目中所有Stream使用场景

**项目代码片段**：
```java
@Override
public List<UserVO> listUsers(UserQueryDTO queryDTO) {
    LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
    wrapper.like(StringUtils.hasText(queryDTO.getUsername()), User::getUsername, queryDTO.getUsername());
    wrapper.eq(queryDTO.getStatus() != null, User::getStatus, queryDTO.getStatus());
    
    // ↓ Stream流水线处理（核心代码）
    return userMapper.selectList(wrapper)  // ← 数据源：List<User>（查询结果）
        .stream()  // ← 创建Stream：将List转换为Stream流
        // ↑ .stream()：Collection接口的默认方法（JDK8新增），将集合转为流
        
        .map(this::convertToVO)  // ← 中间操作：转换工位
        // ↑ .map(this::convertToVO)：将每个User元素转换为UserVO
        //   - this::convertToVO：方法引用（Lambda简写）
        //   - 等价于：.map(user -> this.convertToVO(user))
        //   - convertToVO方法在当前类中定义，负责User → UserVO转换
        
        .collect(Collectors.toList());  // ← 终端操作：收集打包
        // ↑ .collect(Collectors.toList())：将Stream流收集回List集合
        //   - Collectors.toList()：收集器，将流元素收集到List
        //   - 返回类型：List<UserVO>（方法的返回类型）
}
```

**Stream详解**：`.map(this::convertToVO)`

**等价写法对比**：
```java
// 方法引用写法（项目中实际使用）
.map(this::convertToVO)  // ← 最简洁

// 标准Lambda写法（稍长）
.map(user -> this.convertToVO(user))  // ← 显式写出user参数

// 传统for循环写法（冗长）
List<UserVO> userVOs = new ArrayList<>();
for (User user : userMapper.selectList(wrapper)) {
    UserVO vo = this.convertToVO(user);
    userVOs.add(vo);
}
return userVOs;
```

**对比表格**：

| 维度 | 传统for循环 | Stream写法 |
|------|-----------|-----------|
| 代码行数 | 5行 | 1行（链式调用） |
| 可读性 | 需要理解循环逻辑 | 声明式（做什么）清晰 |
| 并行能力 | 需手动写多线程 | `.parallelStream()` 自动并行 |
| 性能优化 | 多次循环 | 流水线优化（一次循环） |
| 错误概率 | 易出错（忘记add） | 安全（自动收集） |

---

#### **场景2：集合过滤**

**项目中过滤场景**（虽然当前未直接使用，但常见需求）：

**传统过滤写法**：
```java
// ❌ 传统for循环写法（冗长）
List<User> activeUsers = new ArrayList<>();
for (User user : allUsers) {
    if (user.getStatus() == 1) {  // ← 过滤条件
        activeUsers.add(user);
    }
}
```

**Stream过滤写法**：
```java
// ✅ Stream写法（简洁）
List<User> activeUsers = allUsers.stream()
    .filter(user -> user.getStatus() == 1)  // ← Lambda过滤条件
    .collect(Collectors.toList());

// ✅ 多条件过滤（常见）
List<User> result = allUsers.stream()
    .filter(user -> user.getStatus() == 1)  // ← 第1个过滤条件
    .filter(user -> user.getAge() > 18)     // ← 第2个过滤条件
    .collect(Collectors.toList());
```

---

#### **场景3：集合排序**

**传统排序写法**：
```java
// ❌ 传统匿名内部类写法（冗长）
Collections.sort(users, new Comparator<User>() {
    @Override
    public int compare(User u1, User u2) {
        return u1.getCreateTime().compareTo(u2.getCreateTime());
    }
});
```

**Stream排序写法**：
```java
// ✅ Stream写法（简洁）
List<User> sortedUsers = users.stream()
    .sorted(Comparator.comparing(User::getCreateTime))  // ← 方法引用排序
    .collect(Collectors.toList());

// ✅ 多字段排序（项目中推荐）
List<User> sortedUsers = users.stream()
    .sorted(Comparator.comparing(User::getStatus)  // ← 第1排序字段
                     .thenComparing(User::getCreateTime))  // ← 第2排序字段
    .collect(Collectors.toList());

// ✅ 降序排序
List<User> descUsers = users.stream()
    .sorted(Comparator.comparing(User::getCreateTime).reversed())  // ← reversed()降序
    .collect(Collectors.toList());
```

---

#### **场景4：集合分组**

**项目中的分组场景**（统计需求）：

**传统分组写法**：
```java
// ❌ 传统Map分组写法（冗长）
Map<Integer, List<User>> groupByStatus = new HashMap<>();
for (User user : users) {
    Integer status = user.getStatus();
    if (!groupByStatus.containsKey(status)) {
        groupByStatus.put(status, new ArrayList<>());
    }
    groupByStatus.get(status).add(user);
}
```

**Stream分组写法**：
```java
// ✅ Stream写法（简洁）
Map<Integer, List<User>> groupByStatus = users.stream()
    .collect(Collectors.groupingBy(User::getStatus));  // ← 一行代码分组
// ↑ Collectors.groupingBy()：按字段分组，返回Map<字段值, List<User>>

// ✅ 分组统计数量
Map<Integer, Long> countByStatus = users.stream()
    .collect(Collectors.groupingBy(User::getStatus, Collectors.counting()));
// ↑ Collectors.counting()：统计每组的元素数量

// ✅ 分组后取最大值
Map<Integer, User> maxAgeByStatus = users.stream()
    .collect(Collectors.groupingBy(
        User::getStatus,
        Collectors.maxBy(Comparator.comparing(User::getAge))
    ));
// ↑ Collectors.maxBy()：取每组中age最大的User
```

---

### 3.4 Stream API全貌

#### **3.4.1 Stream创建方式**

**方式1：集合创建Stream（最常用）**
```java
List<User> users = new ArrayList<>();
Stream<User> stream = users.stream();  // ← Collection.stream()默认方法
// ↑ 项目中最高频使用：List.stream()、Set.stream()
```

---

**方式2：数组创建Stream**
```java
User[] userArray = new User[10];
Stream<User> stream = Arrays.stream(userArray);  // ← Arrays工具类
```

---

**方式3：静态方法创建Stream**
```java
// 创建有限Stream（指定元素）
Stream<User> stream = Stream.of(user1, user2, user3);  // ← Stream.of()静态方法

// 创建无限Stream（生成器）
Stream<Double> randomStream = Stream.generate(Math::random);  // ← 无限生成随机数
Stream<Integer> sequenceStream = Stream.iterate(0, n -> n + 1);  // ← 无限序列0,1,2,3...
```

---

**方式4：并行Stream（大数据处理）**
```java
List<User> users = new ArrayList<>();
Stream<User> parallelStream = users.parallelStream();  // ← 并行流（多线程处理）
// ↑ parallelStream()：自动并行处理（利用多核CPU）
// ← 适用场景：大数据量（10000+元素），CPU密集型任务
```

---

#### **3.4.2 中间操作详解**

**中间操作表格**：

| 操作 | 作用 | Lambda示例 | 项目中是否使用 |
|------|------|-----------|---------------|
| **filter** | 过滤元素 | `.filter(user -> user.getStatus() == 1)` | ✅ 常见 |
| **map** | 转换元素 | `.map(this::convertToVO)` | ✅ 高频使用 |
| **flatMap** | 扁平化转换 | `.flatMap(list -> list.stream())` | ❌ 项目未使用 |
| **sorted** | 排序 | `.sorted(Comparator.comparing(User::getAge))` | ✅ 常见 |
| **distinct** | 去重 | `.distinct()` | ❌ 项目未使用 |
| **limit** | 截取前N个 | `.limit(10)` | ❌ 项目未使用 |
| **skip** | 跳过前N个 | `.skip(10)` | ❌ 项目未使用 |
| **peek** | 观察（调试） | `.peek(user -> System.out.println(user))` | ❌ 项目未使用 |

---

#### **中间操作详解**：

**1. filter（过滤）**
```java
// 过滤出status=1的用户
List<User> activeUsers = users.stream()
    .filter(user -> user.getStatus() == 1)  // ← Predicate条件
    .collect(Collectors.toList());
// ↑ .filter(Predicate)：保留满足条件的元素，过滤掉不满足的元素

// 多条件过滤（链式调用）
List<User> result = users.stream()
    .filter(user -> user.getStatus() == 1)  // ← 第1条件
    .filter(user -> user.getAge() > 18)     // ← 第2条件
    .collect(Collectors.toList());
// ↑ 多个filter()链式调用，等价于逻辑与（&&）
```

---

**2. map（转换）**
```java
// 将User转换为UserVO
List<UserVO> userVOs = users.stream()
    .map(this::convertToVO)  // ← Function转换函数
    .collect(Collectors.toList());
// ↑ .map(Function)：将每个元素转换为新元素（User → UserVO）

// 提取字段（常用）
List<String> usernames = users.stream()
    .map(User::getUsername)  // ← 提取username字段
    .collect(Collectors.toList());
// ↑ 将List<User>转换为List<String>（只保留username）
```

---

**3. flatMap（扁平化）**
```java
// flatMap：将嵌套集合扁平化为单层流
List<List<User>> userGroups = [[user1, user2], [user3, user4]];
List<User> allUsers = userGroups.stream()
    .flatMap(group -> group.stream())  // ← 将每个List<User>展平为Stream<User>
    .collect(Collectors.toList());
// ↑ 结果：[user1, user2, user3, user4]（扁平化为单层List）
```

---

**4. sorted（排序）**
```java
// 单字段排序
List<User> sortedUsers = users.stream()
    .sorted(Comparator.comparing(User::getAge))  // ← 按age升序
    .collect(Collectors.toList());

// 多字段排序
List<User> multiSorted = users.stream()
    .sorted(Comparator.comparing(User::getStatus)  // ← 第1字段
                     .thenComparing(User::getAge))  // ← 第2字段
    .collect(Collectors.toList());

// 降序排序
List<User> descSorted = users.stream()
    .sorted(Comparator.comparing(User::getAge).reversed())  // ← reversed()降序
    .collect(Collectors.toList());
```

---

**5. distinct（去重）**
```java
// 去重（根据equals方法）
List<User> distinctUsers = users.stream()
    .distinct()  // ← 去重（User类需实现equals和hashCode）
    .collect(Collectors.toList());

// 按字段去重（需自定义）
List<User> distinctByUsername = users.stream()
    .collect(Collectors.toMap(
        User::getUsername,  // ← key：username字段
        user -> user,       // ← value：user对象
        (existing, replacement) -> existing  // ← 冲突时保留旧值
    ))
    .values()
    .stream()
    .collect(Collectors.toList());
```

---

**6. limit和skip（截取）**
```java
// 截取前10个元素（分页场景）
List<User> top10 = users.stream()
    .limit(10)  // ← 只保留前10个元素
    .collect(Collectors.toList());

// 跳过前10个元素（分页场景）
List<User> skip10 = users.stream()
    .skip(10)  // ← 跳过前10个，保留后面的
    .collect(Collectors.toList());

// 分页组合（第2页，每页10条）
List<User> page2 = users.stream()
    .skip(10)   // ← 跳过第1页的10条
    .limit(10)  // ← 取第2页的10条
    .collect(Collectors.toList());
```

---

**7. peek（观察调试）**
```java
// peek：观察每个元素（不修改数据，用于调试）
List<User> result = users.stream()
    .peek(user -> System.out.println("处理前：" + user.getUsername()))  // ← 调试输出
    .filter(user -> user.getStatus() == 1)
    .peek(user -> System.out.println("处理后：" + user.getUsername()))  // ← 调试输出
    .collect(Collectors.toList());
// ↑ peek()类似forEach()，但不中断流水线，用于调试观察
```

---

#### **3.4.3 终端操作详解**

**终端操作表格**：

| 操作 | 作用 | 返回类型 | 项目中是否使用 |
|------|------|---------|---------------|
| **collect** | 收集结果 | List/Map/Set | ✅ 高频使用 |
| **forEach** | 遍历元素 | void | ✅ 常见 |
| **count** | 计数 | long | ✅ 常见 |
| **min/max** | 最小/最大值 | Optional | ✅ 常见 |
| **findFirst** | 查找第一个 | Optional | ✅ 常见 |
| **findAny** | 查找任意一个 | Optional | ❌ 项目未使用 |
| **anyMatch** | 是否存在匹配 | boolean | ✅ 常见 |
| **allMatch** | 是否全部匹配 | boolean | ✅ 常见 |
| **noneMatch** | 是否全部不匹配 | boolean | ❌ 项目未使用 |
| **reduce** | 归约聚合 | Optional | ❌ 项目未使用 |
| **toArray** | 转换为数组 | Object[] | ❌ 项目未使用 |

---

#### **终端操作详解**：

**1. collect（收集）** ⭐最高频使用

```java
// 收集为List（最常用）
List<User> result = users.stream()
    .filter(user -> user.getStatus() == 1)
    .collect(Collectors.toList());  // ← 收集到List

// 收集为Set（去重）
Set<User> userSet = users.stream()
    .collect(Collectors.toSet());  // ← 收集到Set（自动去重）

// 收集为Map（key-value映射）
Map<Long, User> userMap = users.stream()
    .collect(Collectors.toMap(
        User::getId,    // ← key：用户ID
        user -> user    // ← value：用户对象
    ));
// ↑ Collectors.toMap()：将流转换为Map<key, value>

// 收集为Map（自定义key和value）
Map<String, Long> usernameIdMap = users.stream()
    .collect(Collectors.toMap(
        User::getUsername,  // ← key：username
        User::getId         // ← value：id
    ));
```

---

**2. forEach（遍历）**
```java
// forEach：遍历每个元素（无返回值）
users.stream()
    .forEach(user -> System.out.println(user.getUsername()));
// ↑ forEach()：遍历Stream元素，类似传统for循环

// forEachOrdered：保证顺序遍历（并行流场景）
users.parallelStream()
    .forEachOrdered(user -> System.out.println(user.getUsername()));
// ↑ forEachOrdered()：保证按原始顺序遍历（parallelStream可能打乱顺序）
```

---

**3. count（计数）**
```java
// count：统计元素数量
long count = users.stream()
    .filter(user -> user.getStatus() == 1)
    .count();  // ← 返回long类型数量
// ↑ 类似SQL的COUNT(*)，统计满足条件的元素数量
```

---

**4. min和max（最小/最大值）**
```java
// min：找最小值
Optional<User> minAgeUser = users.stream()
    .min(Comparator.comparing(User::getAge));
// ↑ 返回Optional<User>（可能为空）

// max：找最大值
Optional<User> maxAgeUser = users.stream()
    .max(Comparator.comparing(User::getAge));
// ↑ 返回Optional<User>（可能为空）

// 取值（需处理Optional）
User user = maxAgeUser.orElse(null);  // ← 如果为空，返回null
User user = maxAgeUser.orElseThrow(() -> new RuntimeException("无数据"));  // ← 如果为空，抛异常
```

---

**5. findFirst和findAny（查找元素）**
```java
// findFirst：查找第一个元素（按顺序）
Optional<User> first = users.stream()
    .filter(user -> user.getStatus() == 1)
    .findFirst();  // ← 返回第一个匹配的元素

// findAny：查找任意一个元素（并行流更快）
Optional<User> any = users.parallelStream()
    .filter(user -> user.getStatus() == 1)
    .findAny();  // ← 返回任意一个匹配的元素（不保证顺序）
```

---

**6. anyMatch、allMatch、noneMatch（条件匹配）**
```java
// anyMatch：是否存在匹配元素
boolean hasActive = users.stream()
    .anyMatch(user -> user.getStatus() == 1);  // ← 只要有一个满足就返回true

// allMatch：是否全部匹配
boolean allActive = users.stream()
    .allMatch(user -> user.getStatus() == 1);  // ← 全部满足才返回true

// noneMatch：是否全部不匹配
boolean noneActive = users.stream()
    .noneMatch(user -> user.getStatus() == 1);  // ← 全部不满足才返回true
```

---

**7. reduce（归约聚合）**
```java
// reduce：将流元素聚合为单个值
Optional<Integer> sumAge = users.stream()
    .map(User::getAge)  // ← 提取age字段
    .reduce((a, b) -> a + b);  // ← 求和：累加所有age
// ↑ 返回Optional<Integer>（总和）

// reduce（有初始值）
Integer sumAge = users.stream()
    .map(User::getAge)
    .reduce(0, (a, b) -> a + b);  // ← 初始值0，累加age
// ↑ 返回Integer（总和，如果流为空返回初始值0）

// reduce（找最大值）
Optional<Integer> maxAge = users.stream()
    .map(User::getAge)
    .reduce(Integer::max);  // ← 使用Integer.max方法引用
```

---

### 3.5 Collectors收集器详解

#### **3.5.1 Collectors常用收集器**

| 收集器 | 作用 | 示例 |
|--------|------|------|
| **toList** | 收集为List | `Collectors.toList()` |
| **toSet** | 收集为Set | `Collectors.toSet()` |
| **toMap** | 收集为Map | `Collectors.toMap(User::getId, user -> user)` |
| **groupingBy** | 分组 | `Collectors.groupingBy(User::getStatus)` |
| **partitioningBy** | 分区（二分） | `Collectors.partitioningBy(user -> user.getAge() > 18)` |
| **counting** | 计数 | `Collectors.counting()` |
| **summingInt** | 求和 | `Collectors.summingInt(User::getAge)` |
| **averagingInt** | 平均值 | `Collectors.averagingInt(User::getAge)` |
| **maxBy** | 最大值 | `Collectors.maxBy(Comparator.comparing(User::getAge))` |
| **minBy** | 最小值 | `Collectors.minBy(Comparator.comparing(User::getAge))` |
| **joining** | 字符串拼接 | `Collectors.joining(",")` |

---

#### **3.5.2 Collectors详解示例**

**1. toList和toSet**
```java
List<User> userList = users.stream().collect(Collectors.toList());  // ← 收集为List
Set<User> userSet = users.stream().collect(Collectors.toSet());     // ← 收集为Set（去重）
```

---

**2. toMap**
```java
// 基本用法
Map<Long, User> userMap = users.stream()
    .collect(Collectors.toMap(
        User::getId,    // ← key映射函数
        user -> user    // ← value映射函数
    ));

// 处理key冲突（key重复时选择保留哪个）
Map<String, User> userMap = users.stream()
    .collect(Collectors.toMap(
        User::getUsername,  // ← key
        user -> user,       // ← value
        (existing, replacement) -> existing  // ← 冲突时保留旧值（existing）
    ));
// ↑ 如果username重复，保留第一次出现的user
```

---

**3. groupingBy（分组）** ⭐常用
```java
// 按字段分组
Map<Integer, List<User>> groupByStatus = users.stream()
    .collect(Collectors.groupingBy(User::getStatus));
// ↑ 返回Map<Integer, List<User>>，key是status值，value是对应的用户列表

// 分组后统计数量
Map<Integer, Long> countByStatus = users.stream()
    .collect(Collectors.groupingBy(
        User::getStatus,
        Collectors.counting()  // ← 下游收集器：统计每组数量
    ));

// 分组后求平均值
Map<Integer, Double> avgAgeByStatus = users.stream()
    .collect(Collectors.groupingBy(
        User::getStatus,
        Collectors.averagingInt(User::getAge)  // ← 下游收集器：求每组age平均值
    ));

// 多级分组（先按status分组，再按gender分组）
Map<Integer, Map<Integer, List<User>>> multiGroup = users.stream()
    .collect(Collectors.groupingBy(
        User::getStatus,  // ← 第1级分组key
        Collectors.groupingBy(User::getGender)  // ← 第2级分组key
    ));
// ↑ 返回Map<Integer, Map<Integer, List<User>>>
```

---

**4. partitioningBy（分区）**
```java
// 按条件二分（true/false两组）
Map<Boolean, List<User>> partition = users.stream()
    .collect(Collectors.partitioningBy(user -> user.getAge() > 18));
// ↑ 返回Map<Boolean, List<User>>：
//   - key=true：age>18的用户列表
//   - key=false：age<=18的用户列表
```

---

**5. joining（字符串拼接）**
```java
// 拼接字符串
String usernames = users.stream()
    .map(User::getUsername)  // ← 提取username
    .collect(Collectors.joining(","));  // ← 用逗号拼接
// ↑ 结果："张三,李四,王五"

// 拼接字符串（带前后缀）
String usernames = users.stream()
    .map(User::getUsername)
    .collect(Collectors.joining(",", "[", "]"));  // ← 前缀"[", 后缀"]", 分隔符","
// ↑ 结果："[张三,李四,王五]"
```

---

### 3.6 不同场景下的Stream选择

#### **场景决策矩阵**

| 业务场景 | 推荐写法 | 原因 |
|---------|--------|------|
| **实体转VO** | `.map(this::convertToVO).collect(toList())` | 项目中高频使用，简洁高效 |
| **集合过滤** | `.filter(user -> user.getStatus() == 1)` | 声明式，多条件链式调用 |
| **集合排序** | `.sorted(Comparator.comparing(User::getAge))` | 多字段排序方便 |
| **集合分组** | `.collect(Collectors.groupingBy(User::getStatus))` | 一行代码完成分组 |
| **大数据处理** | `.parallelStream()` | 自动并行，利用多核CPU |
| **分页查询** | `.skip(offset).limit(size)` | 简单分页（小数据） |
| **查找第一个** | `.findFirst()` | 返回Optional，安全 |
| **条件判断** | `.anyMatch(user -> user.getStatus() == 1)` | 布尔判断，性能优于count |

---

### 3.7 Stream最佳实践与避坑指南

#### **最佳实践1：优先使用Stream替代for循环**

**原则**：能用Stream的地方就用Stream，代码更简洁

```java
// ❌ 不推荐：传统for循环（冗长）
List<UserVO> result = new ArrayList<>();
for (User user : users) {
    if (user.getStatus() == 1) {
        result.add(convertToVO(user));
    }
}

// ✅ 推荐：Stream写法（简洁）
List<UserVO> result = users.stream()
    .filter(user -> user.getStatus() == 1)
    .map(this::convertToVO)
    .collect(Collectors.toList());
```

---

#### **最佳实践2：Stream只能消费一次**

**问题**：Stream用完后不能再次使用

```java
// ❌ 问题代码：Stream重复使用（编译报错）
Stream<User> stream = users.stream();
stream.filter(user -> user.getStatus() == 1).collect(toList());  // ← 第1次消费
stream.filter(user -> user.getAge() > 18).collect(toList());     // ← 第2次消费（报错）
// ↑ IllegalStateException: stream has already been operated upon or closed

// ✅ 解决方案：每次重新创建Stream
List<User> active = users.stream().filter(...).collect(toList());
List<User> adult = users.stream().filter(...).collect(toList());
```

---

#### **最佳实践3：Stream不修改源数据**

**原则**：Stream处理数据后，源集合不变

```java
List<User> users = [user1, user2, user3];
List<UserVO> userVOs = users.stream()
    .map(this::convertToVO)
    .collect(Collectors.toList());
// ↑ users不变，userVOs是新数据
// ← 源集合users仍然包含User对象，未被修改
```

---

#### **避坑1：并行流的线程安全**

**问题**：并行流操作共享变量不安全

```java
// ❌ 问题代码：并行流操作共享变量
List<UserVO> result = new ArrayList<>();  // ← 共享变量
users.parallelStream()
    .forEach(user -> result.add(convertToVO(user)));  // ← 线程不安全！
// ↑ ArrayList是线程不安全的集合，并行流多线程并发add会出错

// ✅ 解决方案1：使用线程安全集合
List<UserVO> result = Collections.synchronizedList(new ArrayList<>());
users.parallelStream()
    .forEach(user -> result.add(convertToVO(user)));

// ✅ 解决方案2：使用Stream.collect收集（推荐）
List<UserVO> result = users.parallelStream()
    .map(this::convertToVO)
    .collect(Collectors.toList());  // ← collect内部线程安全
```

---

#### **避坑2：Stream性能误区**

**误区1：Stream一定比for循环快？**

**真相**：
- 小数据量（<1000）：Stream可能稍慢（创建Stream开销）
- 中大数据量（>1000）：Stream性能接近for循环
- 大数据量（>10000）+并行流：parallelStream比for循环快

**性能对比示例**：
```java
// 小数据量（100个元素）：for循环更快
List<User> users = generateUsers(100);
// for循环：约1ms
// Stream：约2ms（创建Stream开销）

// 大数据量（10000个元素）+并行流：parallelStream更快
List<User> users = generateUsers(10000);
// for循环：约100ms（单线程）
// parallelStream：约30ms（多线程并行）
```

---

#### **避坑3：Stream与空指针**

**问题**：Stream中的元素为null会抛NPE

```java
// ❌ 问题代码：Stream中存在null元素
List<User> users = [user1, null, user2];
List<String> usernames = users.stream()
    .map(User::getUsername)  // ← null.getUsername()抛NullPointerException
    .collect(Collectors.toList());

// ✅ 解决方案：提前过滤null
List<String> usernames = users.stream()
    .filter(user -> user != null)  // ← 过滤掉null元素
    .map(User::getUsername)
    .collect(Collectors.toList());

// ✅ 解决方案：使用Optional（推荐）
List<String> usernames = users.stream()
    .map(user -> Optional.ofNullable(user).map(User::getUsername).orElse(null))
    .filter(name -> name != null)
    .collect(Collectors.toList());
```

---

### 3.8 本章小结

**核心要点**：
- ✅ Stream是"数据流水线"：声明式风格，代码简洁
- ✅ 中间操作：filter/map/sorted等，返回新Stream，惰性执行
- ✅ 终端操作：collect/forEach/count等，触发执行，返回结果
- ✅ 项目中最高频应用：`.stream().map().collect(Collectors.toList())`
- ✅ Collectors收集器：toList/toMap/groupingBy等，灵活收集结果

**下章预告**：第4章详细讲解Optional类（解决null指针问题的优雅方案）

---

## 第4章 Optional类

### 4.1 Optional是什么？（小白视角）

**小白类比**：Optional就像"包装盒"，盒子里可能有值，也可能是空的

**传统null处理（裸露运输）**：
```java
// ❌ 传统null处理：裸露运输，容易摔坏（NullPointerException）
User user = getUserById(userId);
String username = user.getUsername();  // ← 如果user为null，这里抛NPE
// ↑ 问题：user可能为null，调用user.getUsername()会抛NullPointerException
// ← 必须先判断null：
if (user != null) {
    String username = user.getUsername();  // ← 安全调用

}

**Optional处理（装箱运输）**：
```java
// ✅ Optional处理：装箱运输，安全取出
Optional<User> userOpt = getUserById(userId);
String username = userOpt
    .map(User::getUsername)  // ← 自动判断null，如果为空不调用
    .orElse("未知用户");  // ← 如果为空，返回默认值
// ↑ Optional自动处理null，无需手工判断，安全优雅
```

**对比结论**：
- 传统null处理：需要手工判断null，容易忘记，抛NPE风险高
- Optional处理：自动处理null，链式调用，安全优雅

---

### 4.2 Optional核心概念

#### **4.2.1 Optional的定义**

**官方定义**：Optional是Java 8引入的容器类，用于包装可能为null的值，避免NullPointerException。

**通俗解释**：Optional是一个"包装盒"，盒子里可能装有值（Value），也可能没有值（Empty），取出值时必须先判断是否有值。

---

#### **4.2.2 Optional的作用**

| 问题 | 传统解决方案 | Optional解决方案 |
|------|------------|----------------|
| **NullPointerException** | 手工判断if(user != null) | Optional自动处理 |
| **忘记判断null** | 容易忘记，运行时崩溃 | 强制处理，编译期提醒 |
| **嵌套null判断** | 多层if(user != null && user.getDept() != null) | 链式调用.map().map() |
| **默认值处理** | if(user == null) { return "默认值"; } | .orElse("默认值") |
| **异常处理** | if(user == null) { throw new Exception(); } | .orElseThrow(() -> new Exception()) |

---

#### **4.2.3 Optional的创建方式**

**创建方式1：Optional.of()（包装非null值）**
```java
User user = new User("张三");
Optional<User> userOpt = Optional.of(user);  // ← 包装user（user不能为null）
// ↑ 如果user为null，Optional.of()抛NullPointerException
// ← 适用场景：明确知道值不为null
```

---

**创建方式2：Optional.ofNullable()（包装可能为null的值）** ⭐常用
```java
User user = getUserById(userId);  // ← user可能为null
Optional<User> userOpt = Optional.ofNullable(user);  // ← 安全包装（允许null）
// ↑ 如果user为null，返回Optional.empty()（空盒子）
// ← 适用场景：值可能为null（数据库查询、RPC调用等）
```

---

**创建方式3：Optional.empty()（空盒子）**
```java
Optional<User> emptyOpt = Optional.empty();  // ← 空盒子（没有值）
// ↑ 适用场景：明确返回空结果
```

---

### 4.3 Optional常用方法

#### **4.3.1 Optional方法表格**

| 方法 | 作用 | 返回类型 | 示例 |
|------|------|---------|------|
| **isPresent()** | 判断是否有值 | boolean | `userOpt.isPresent()` |
| **isEmpty()** | 判断是否为空 | boolean | `userOpt.isEmpty()` |
| **get()** | 获取值（不安全） | T | `userOpt.get()` |
| **orElse()** | 获取值或默认值 | T | `userOpt.orElse(defaultUser)` |
| **orElseGet()** | 获取值或Supplier生成 | T | `userOpt.orElseGet(() -> new User())` |
| **orElseThrow()** | 获取值或抛异常 | T | `userOpt.orElseThrow(Exception)` |
| **map()** | 转换值（自动处理null） | Optional | `userOpt.map(User::getUsername)` |
| **flatMap()** | 转换值（扁平化） | Optional | `userOpt.flatMap(User::getDept)` |
| **filter()** | 过滤值 | Optional | `userOpt.filter(u -> u.getStatus() == 1)` |
| **ifPresent()** | 如果有值则执行 | void | `userOpt.ifPresent(user -> ...)` |

---

#### **4.3.2 Optional方法详解**

**1. isPresent()和isEmpty()（判断是否有值）**
```java
Optional<User> userOpt = Optional.ofNullable(user);

// 判断是否有值
if (userOpt.isPresent()) {  // ← 如果盒子有值
    User user = userOpt.get();  // ← 取出值（不安全，可能抛异常）
}

// 判断是否为空（JDK11引入）
if (userOpt.isEmpty()) {  // ← 如果盒子为空
    // 处理空值情况
}
```

---

**2. get()（获取值，不安全）** ❌不推荐使用
```java
// ❌ 不推荐：直接get()可能抛异常
Optional<User> userOpt = Optional.ofNullable(user);
User user = userOpt.get();  // ← 如果盒子为空，抛NoSuchElementException
// ↑ 问题：get()不安全，如果Optional为空会抛异常
// ← 不推荐直接使用get()，应该用orElse等安全方法
```

---

**3. orElse()（获取值或默认值）** ⭐常用
```java
Optional<User> userOpt = Optional.ofNullable(user);
User result = userOpt.orElse(new User("默认用户"));  // ← 如果为空，返回默认用户
// ↑ orElse()：如果有值返回值，如果为空返回默认值
// ← 适用场景：提供固定的默认值
```

---

**4. orElseGet()（获取值或Supplier生成）** ⭐推荐
```java
Optional<User> userOpt = Optional.ofNullable(user);
User result = userOpt.orElseGet(() -> new User("默认用户"));  // ← Lambda延迟创建
// ↑ orElseGet()：如果有值返回值，如果为空调用Supplier生成默认值
// ← 区别于orElse：
//   - orElse：默认值立即创建（无论是否用到）
//   - orElseGet：Supplier延迟创建（只有需要时才创建）
// ← 适用场景：默认值创建成本高时（如查询数据库、RPC调用）
```

---

**5. orElseThrow()（获取值或抛异常）** ⭐常用
```java
Optional<User> userOpt = Optional.ofNullable(user);
User result = userOpt.orElseThrow(() -> new RuntimeException("用户不存在"));
// ↑ orElseThrow()：如果有值返回值，如果为空抛异常
// ← 适用场景：空值是异常情况时（如查询必须存在的数据）
```

---

**6. map()（转换值）** ⭐最高频使用
```java
Optional<User> userOpt = Optional.ofNullable(user);
Optional<String> usernameOpt = userOpt.map(User::getUsername);  // ← 自动转换
// ↑ map()：自动处理null，如果user为空，返回Optional.empty()
// ← 优势：无需手工判断null，链式调用优雅

// 链式调用（项目中推荐）
String username = userOpt
    .map(User::getUsername)  // ← 第1层转换：User → username
    .orElse("未知用户");  // ← 如果为空，返回默认值
```

---

**7. flatMap()（转换值，扁平化）**
```java
// flatMap：转换结果已经是Optional时，避免嵌套Optional
Optional<User> userOpt = Optional.ofNullable(user);
Optional<String> usernameOpt = userOpt.flatMap(u -> Optional.ofNullable(u.getUsername()));
// ↑ flatMap()：将Optional<Optional<String>>扁平化为Optional<String>
// ← 区别于map：
//   - map：返回Optional<结果>
//   - flatMap：返回结果（结果已经是Optional）
```

---

**8. filter()（过滤值）**
```java
Optional<User> userOpt = Optional.ofNullable(user);
Optional<User> activeUserOpt = userOpt.filter(u -> u.getStatus() == 1);  // ← 过滤条件
// ↑ filter()：如果满足条件返回原Optional，如果不满足返回Optional.empty()
// ← 适用场景：根据条件过滤Optional值
```

---

**9. ifPresent()（如果有值则执行）**
```java
Optional<User> userOpt = Optional.ofNullable(user);
userOpt.ifPresent(user -> System.out.println(user.getUsername()));  // ← Lambda消费
// ↑ ifPresent()：如果有值执行Lambda，如果为空不执行
// ← 适用场景：有值时执行操作（如日志记录、缓存更新等）
```

---

### 4.4 项目中的Optional应用场景

#### **场景1：数据库查询返回值包装**

**项目代码定位**：
- 文件：`sca-system/src/main/java/com/zhengyu/sca/system/service/impl/UserServiceImpl.java`
- 方法：`getUserById(Long userId)`、`getRoleById(Long roleId)`等

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-system/src/main/java/com/zhengyu/sca/system/service/impl/`
3. 双击 `UserServiceImpl.java` 文件
4. 按 `Ctrl + F` 搜索 `Optional.ofNullable` 关键字
5. 查看项目中Optional使用场景

**项目代码片段**（假设代码）：
```java
@Override
public UserVO getUserById(Long userId) {
    // ↓ 数据库查询，返回值可能为null
    User user = userMapper.selectById(userId);  // ← userId不存在时返回null
    
    // ↓ 使用Optional包装查询结果
    return Optional.ofNullable(user)  // ← 包装可能为null的user
        .map(this::convertToVO)  // ← 如果有值，转换为UserVO；如果为空，返回Optional.empty()
        .orElseThrow(() -> new RuntimeException("用户不存在"));  // ← 如果为空，抛异常
    // ↑ 整个流程优雅处理null，无需手工判断if(user != null)
}
```

**对比传统写法**：
```java
// ❌ 传统null判断写法（冗长）
@Override
public UserVO getUserById(Long userId) {
    User user = userMapper.selectById(userId);
    if (user == null) {  // ← 手工判断null
        throw new RuntimeException("用户不存在");
    }
    return this.convertToVO(user);  // ← 安全调用
}

// ✅ Optional写法（简洁）
@Override
public UserVO getUserById(Long userId) {
    return Optional.ofNullable(userMapper.selectById(userId))
        .map(this::convertToVO)
        .orElseThrow(() -> new RuntimeException("用户不存在"));
}
```

---

#### **场景2：嵌套null判断**

**传统嵌套null判断（冗长）**：
```java
// ❌ 传统多层null判断（代码冗长）
User user = getUserById(userId);
if (user != null) {
    Department dept = user.getDepartment();
    if (dept != null) {
        String deptName = dept.getName();
        if (deptName != null) {
            return deptName;
        }
    }
}
return "未知部门";
```

**Optional链式调用（简洁）**：
```java
// ✅ Optional链式调用（简洁）
String deptName = Optional.ofNullable(getUserById(userId))
    .map(User::getDepartment)  // ← 第1层转换：User → Department
    .map(Department::getName)  // ← 第2层转换：Department → String
    .orElse("未知部门");  // ← 如果任意层为空，返回默认值
// ↑ 链式调用自动处理所有层的null，无需手工判断
```

---

### 4.5 Optional最佳实践与避坑指南

#### **最佳实践1：优先使用orElseGet代替orElse**

**原则**：默认值创建成本高时用orElseGet（延迟创建）

```java
// ❌ 不推荐：orElse立即创建默认值（浪费性能）
User user = userOpt.orElse(createDefaultUser());  // ← 无论是否用到，createDefaultUser()都会执行

// ✅ 推荐：orElseGet延迟创建（性能优化）
User user = userOpt.orElseGet(() -> createDefaultUser());  // ← 只有需要时才执行createDefaultUser()
```

---

#### **最佳实践2：避免直接使用get()**

**原则**：get()不安全，应该用orElse等安全方法

```java
// ❌ 不推荐：直接get()可能抛异常
User user = userOpt.get();

// ✅ 推荐：使用orElse等安全方法
User user = userOpt.orElse(null);
User user = userOpt.orElseThrow(() -> new RuntimeException("用户不存在"));
```

---

#### **避坑1：Optional不适合作为字段类型**

**问题**：Optional设计为方法返回值类型，不适合作为类字段类型

```java
// ❌ 不推荐：Optional作为字段类型（浪费内存，序列化问题）
public class User {
    private Optional<Department> department;  // ← 不推荐
}

// ✅ 推荐：字段直接用对象，方法返回值用Optional
public class User {
    private Department department;  // ← 字段直接用对象（可能为null）
    
    // ↓ 方法返回值用Optional包装
    public Optional<Department> getDepartment() {
        return Optional.ofNullable(department);
    }
}
```

---

#### **避坑2：Optional不适合作为方法参数**

**问题**：Optional作为方法参数会增加调用复杂度

```java
// ❌ 不推荐：Optional作为方法参数
public void updateUser(Optional<User> user) {
    // ↑ 调用时必须包装：updateUser(Optional.ofNullable(user))
}

// ✅ 推荐：方法参数直接用对象（允许null）
public void updateUser(User user) {
    // ↑ 调用简单：updateUser(user) 或 updateUser(null)
    // ↓ 方法内部用Optional处理
    Optional.ofNullable(user)
        .ifPresent(u -> userMapper.updateById(u));
}
```

---

#### **避坑3：Optional不适合用于集合**

**问题**：集合本身可以表示空（空集合），不需要Optional

```java
// ❌ 不推荐：Optional包装集合（冗余）
Optional<List<User>> usersOpt = Optional.ofNullable(users);

// ✅ 推荐：集合直接返回空集合（Empty List）
List<User> users = userMapper.selectList(wrapper);  // ← 返回空集合而不是null
// ↑ 如果查询无结果，返回空集合[]，而不是null
// ← 避免null判断：for (User user : users) 不会抛NPE（空集合可以遍历）
```

---

### 4.6 本章小结

**核心要点**：
- ✅ Optional是"包装盒"，优雅处理null，避免NPE
- ✅ 创建方式：Optional.of()（非null）、Optional.ofNullable()（可能null）、Optional.empty()（空）
- ✅ 常用方法：map()转换、orElse()默认值、orElseThrow()抛异常
- ✅ 项目中应用：数据库查询返回值包装、嵌套null判断
- ✅ 避坑：不适合作为字段类型、方法参数、集合包装

**下章预告**：第5章详细讲解新时间API（LocalDate/LocalTime/Instant等，替换旧的Date/Calendar）

---

## 第5章 新时间API

### 5.1 为什么需要新时间API？

**旧API的问题（Date/Calendar）**：
```java
// ❌ 旧API的问题示例（Date）
Date date = new Date();  // ← 创建当前时间
int year = date.getYear();  // ← 返回年份-1900（设计混乱）
int month = date.getMonth();  // ← 返回月份0-11（需要+1）
int day = date.getDate();  // ← 返回日期1-31
// ↑ 问题1：年份返回year-1900（2026年返回126）
// ↑ 问题2：月份返回0-11（1月返回0，需要+1）
// ↑ 问题3：方法名混乱（getDate()返回日期，不是时间戳）
```

**新API的优势（LocalDate/LocalTime）**：
```java
// ✅ 新API的优势示例（LocalDate）
LocalDate date = LocalDate.now();  // ← 创建当前日期
int year = date.getYear();  // ← 直接返回年份2026（直观）
int month = date.getMonthValue();  // ← 直接返回月份1-12（不需要+1）
int day = date.getDayOfMonth();  // ← 直接返回日期1-31
// ↑ 优势1：API直观，年份月份直接返回正确值
// ↑ 优势2：不可变对象（线程安全）
// ↑ 优势3：方法名清晰（getDayOfMonth()语义明确）
```

---

### 5.2 新时间API核心类

**新时间API类表格**：

| 类名 | 作用 | 示例 |
|------|------|------|
| **LocalDate** | 日期（年月日） | `LocalDate.of(2026, 1, 15)` |
| **LocalTime** | 时间（时分秒） | `LocalTime.of(14, 30, 0)` |
| **LocalDateTime** | 日期+时间 | `LocalDateTime.now()` |
| **Instant** | 时间戳（机器时间） | `Instant.now()` |
| **Duration** | 时间段（时分秒差） | `Duration.between(start, end)` |
| **Period** | 日期段（年月日差） | `Period.between(start, end)` |
| **DateTimeFormatter** | 格式化/解析 | `DateTimeFormatter.ofPattern("yyyy-MM-dd")` |
| **ZonedDateTime** | 带时区的时间 | `ZonedDateTime.now(ZoneId.of("Asia/Shanghai"))` |

---

### 5.3 LocalDate详解

#### **创建方式**：
```java
// 创建当前日期
LocalDate today = LocalDate.now();  // ← 2026-06-30

// 创建指定日期
LocalDate date1 = LocalDate.of(2026, 1, 15);  // ← 2026-01-15
LocalDate date2 = LocalDate.of(2026, Month.JANUARY, 15);  // ← 用Month枚举

// 从字符串解析
LocalDate date3 = LocalDate.parse("2026-01-15");  // ← 默认格式yyyy-MM-dd
```

#### **常用方法**：
```java
LocalDate date = LocalDate.of(2026, 6, 30);

// 获取日期信息
int year = date.getYear();  // ← 2026
int month = date.getMonthValue();  // ← 6（1-12）
int day = date.getDayOfMonth();  // ← 30

// 日期计算
LocalDate tomorrow = date.plusDays(1);  // ← 加1天
LocalDate nextMonth = date.plusMonths(1);  // ← 加1月

// 日期比较
boolean isBefore = date.isBefore(LocalDate.of(2026, 7, 1));  // ← true
```

---

### 5.4 LocalDateTime详解

#### **创建方式**：
```java
// 创建当前日期时间
LocalDateTime now = LocalDateTime.now();  // ← 2026-06-30T14:30:00

// 创建指定日期时间
LocalDateTime ldt = LocalDateTime.of(2026, 6, 30, 14, 30);  // ← 年月日时分

// 从字符串解析
LocalDateTime ldt2 = LocalDateTime.parse("2026-06-30T14:30:00");
```

#### **格式化输出**：
```java
LocalDateTime ldt = LocalDateTime.now();

// 格式化为字符串
String str = ldt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
// ← 输出：2026-06-30 14:30:00
```

---

### 5.5 项目中的新时间API应用

**项目代码定位**：
- 实体类时间字段：`createTime`、`updateTime`（LocalDateTime类型）
- 日志时间格式化
- 查询条件时间比较

**项目代码示例**：
```java
// 实体类时间字段
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createTime;  // ← 创建时间

// 格式化输出
String createTimeStr = createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

// 查询条件
wrapper.ge(User::getCreateTime, LocalDateTime.of(2026, 1, 1, 0, 0));  // ← 创建时间>=2026-01-01
```

---

### 5.6 本章小结

**核心要点**：
- ✅ 新时间API：LocalDate（日期）、LocalTime（时间）、LocalDateTime（日期时间）
- ✅ 优势：API直观、不可变对象、线程安全、方法名清晰
- ✅ 项目中应用：实体类时间字段、查询条件、日志格式化

**下章预告**：第6章详细讲解接口默认方法与静态方法

---

## 第6章 接口默认方法与静态方法

### 6.1 为什么需要接口默认方法？

**问题背景**：JDK1.6时代接口只能定义抽象方法，接口升级时所有实现类必须修改

**解决方案**：JDK8引入默认方法（`default`关键字），接口升级时实现类无需修改

---

### 6.2 接口默认方法语法

**语法**：
```java
public interface UserService {
    // 抽象方法
    User getUserById(Long id);
    
    // 默认方法（有default修饰 + 方法体）
    default List<User> listUsers() {
        return Collections.emptyList();  // ← 默认返回空列表
    }
}
```

---

### 6.3 接口静态方法

**语法**：
```java
public interface UserService {
    // 静态方法（有static修饰 + 方法体）
    static User createDefaultUser() {
        User user = new User();
        user.setUsername("默认用户");
        return user;
    }
}

// 调用静态方法
User defaultUser = UserService.createDefaultUser();  // ← 接口名.静态方法名
```

---

### 6.4 项目中的应用

**MyBatis-Plus BaseMapper接口**：
```java
public interface BaseMapper<T> {
    // 抽象方法
    int insert(T entity);
    T selectById(Serializable id);
    
    // 默认方法（批量操作）
    default int insertBatch(List<T> entityList) {
        return 0;  // ← 默认实现
    }
}
```

---

### 6.5 本章小结

**核心要点**：
- ✅ 接口默认方法：解决接口升级兼容性问题
- ✅ 接口静态方法：定义工具方法
- ✅ 项目中应用：MyBatis-Plus BaseMapper

**下章预告**：第7章详细讲解方法引用与构造器引用

---

## 第7章 方法引用与构造器引用

### 7.1 方法引用概述

**定义**：方法引用是Lambda表达式的简写形式，语法：`类名::方法名`

---

### 7.2 方法引用类型

**四种类型**：

1. **静态方法引用**：`Integer::parseInt`
2. **实例方法引用（特定对象）**：`user::getName`
3. **实例方法引用（任意对象）**：`User::getName` ⭐最常用
4. **构造器引用**：`User::new`

---

### 7.3 项目中的应用

**Stream.map()实例方法引用**：
```java
// 项目代码
List<String> usernames = users.stream()
    .map(User::getUsername)  // ← 实例方法引用
    .collect(Collectors.toList());
// ↑ 等价于：.map(user -> user.getUsername())
```

**LambdaQueryWrapper实例方法引用**：
```java
// 项目代码
wrapper.like(User::getUsername, "张三");  // ← 实例方法引用（编译安全）
// ↑ 等价于：wrapper.like(user -> user.getUsername(), "张三")
```

---

### 7.4 本章小结

**核心要点**：
- ✅ 方法引用是Lambda简写形式：`类名::方法名`
- ✅ 项目中高频应用：Stream.map()、LambdaQueryWrapper
- ✅ 优势：简洁、编译安全、IDE友好

**下章预告**：第8章讲解其他JDK8特性

---

## 第8章 其他JDK8特性

### 8.1 重复注解

**问题**：JDK1.6同一注解不能重复使用

**解决**：JDK8引入`@Repeatable`标记，允许同一注解重复使用

```java
@Author("张三")
@Author("李四")
public class Book {
    // ↑ 可以重复使用@Author注解
}

@Repeatable(Authors.class)
public @interface Author {
    String value();
}
```

---

### 8.2 Base64 API

**JDK8内置Base64类**：
```java
// 编码
String encoded = Base64.getEncoder().encodeToString("Hello".getBytes());

// 解码
String decoded = new String(Base64.getDecoder().decode(encoded));
```

---

### 8.3 本章小结

**核心要点**：
- ✅ 重复注解：`@Repeatable`标记，允许同一注解重复使用
- ✅ Base64 API：内置Base64类，无需第三方库

---

## 全文总结

### 核心知识回顾

通过8章学习，你掌握了JDK8的核心特性：

| 特性 | 学习重点 | 项目中应用 |
|------|---------|-----------|
| **Lambda表达式** | 函数式接口、方法引用 | LambdaQueryWrapper、Stream.map |
| **Stream流** | 中间操作、终端操作、收集器 | 实体转VO、过滤、排序、分组 |
| **Optional类** | 安全处理null、链式调用 | 数据库查询返回值包装 |
| **新时间API** | LocalDate/LocalTime/LocalDateTime | 实体类时间字段 |
| **接口默认方法** | 接口升级兼容性 | MyBatis-Plus BaseMapper |
| **方法引用** | Lambda简写形式 | Stream.map、LambdaQueryWrapper |

---

### 下一步学习建议

- **实战练习**：打开项目代码，搜索Lambda/Stream关键字，理解实际应用
- **深入学习**：阅读官方文档，了解更多API细节
- **扩展学习**：学习JDK11/JDK17新特性（var、密封类、Record等）

---

**文档结束**

> 作者：Senior Developer（高级开发工程师）
> 
> 项目：sca-sale-demo（Java微服务商城系统）
> 
> 文档版本：v1.0
> 
> 最后更新：2026-06-30
