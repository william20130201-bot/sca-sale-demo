# 基础知识-09-JWT认证安全

> **学习目标**：理解JWT认证方案原理，掌握项目中sca-auth认证服务和sca-gateway JWT过滤器的完整代码逻辑
>
> **前置知识**：第2册SpringBoot核心（@RestController、@PostMapping）、第6册Nacos（服务发现）、第8册Redis（Token存储）
>
> **关联项目代码**：
> - 认证服务：`sca-auth/src/main/java/com/zhengyu/sca/auth/controller/AuthController.java`
> - JWT工具类：`sca-common/sca-common-security/src/main/java/com/zhengyu/sca/security/util/JwtUtil.java`
> - Gateway过滤器：`sca-gateway/src/main/java/com/zhengyu/sca/gateway/filter/JwtAuthFilter.java`
> - Redis配置：`sca-common/sca-common-redis/src/main/java/com/zhengyu/sca/redis/config/RedisConfig.java`
>
> **预计学习时间**：1天（第7天学习内容，第一阶段核心知识）

---

## 第1章 认证方案演进

### 1.1 认证方案对比（小白视角）

**小白类比**：身份证验证的不同方式

---

#### **方案1：Session认证（传统身份证）**

**类比场景**：你去银行办理业务，银行柜员让你出示身份证，柜员手工记录你的身份信息（姓名、身份证号），并在你离开前一直保留这张记录纸。

**Session认证流程**：
```mermaid
sequenceDiagram
    participant 用户浏览器
    participant Web服务器
    participant Session存储
    
    用户浏览器->>Web服务器: 1. 发送登录请求（用户名+密码）
    Web服务器->>Web服务器: 2. 验证用户名密码
    Web服务器->>Session存储: 3. 创建Session（存储用户信息）
    Session存储-->>Web服务器: 4. 返回SessionId
    Web服务器-->>用户浏览器: 5. 返回SessionId（Cookie）
    用户浏览器->>Web服务器: 6. 后续请求携带SessionId（Cookie）
    Web服务器->>Session存储: 7. 根据SessionId查询Session
    Session存储-->>Web服务器: 8. 返回用户信息
    Web服务器-->>用户浏览器: 9. 返回业务数据
```

**Session认证代码示例**（JDK1.6时代）：
```java
// ❌ Session认证：服务器存储用户信息（传统方式）
@PostMapping("/login")
public String login(@RequestParam String username, @RequestParam String password, HttpServletRequest request) {
    // ↓ 验证用户名密码（查询数据库）
    User user = userService.findByUsername(username);  // ← 查询用户
    if (user == null || !user.getPassword().equals(password)) {  // ← 验证密码
        return "用户名或密码错误";  // ← 返回错误信息
    }
    
    // ↓ 创建Session（服务器存储用户信息）
    HttpSession session = request.getSession();  // ← 获取Session对象（由Tomcat创建）
    session.setAttribute("userId", user.getId());  // ← 存储用户ID到Session
    session.setAttribute("username", user.getUsername());  // 存储用户名到Session
    // ↑ Session存储在服务器内存中（或Redis集群中）
    // ↑ 每个用户占用服务器存储空间
    
    return "登录成功";  // ← 返回成功信息
}

@GetMapping("/user/info")
public String getInfo(HttpServletRequest request) {
    // ↓ 从Session获取用户信息（服务器存储）
    HttpSession session = request.getSession(false);  // ← 获取Session（不创建新Session）
    if (session == null) {  // ← Session不存在，说明未登录
        return "未登录";  // ← 返回未登录提示
    }
    
    Long userId = (Long) session.getAttribute("userId");  // ← 从Session获取用户ID
    String username = (String) session.getAttribute("username");  // ← 从Session获取用户名
    // ↑ 每次请求都需要查询Session存储（内存或Redis）
    
    return "用户ID：" + userId + "，用户名：" + username;  // ← 返回用户信息
}
```

**Session认证问题**：
- **问题1：服务器存储压力**：每个用户占用服务器内存或Redis存储空间，用户量大时存储压力大
- **问题2：跨域问题**：Session依赖Cookie，Cookie无法跨域（不同域名无法共享Session）
- **问题3：分布式问题**：微服务架构下，多个服务需要共享Session（需要Redis集群同步Session）
- **问题4：性能问题**：每次请求都需要查询Session存储（Redis查询性能开销）

---

#### **方案2：JWT认证（电子身份证）**

**类比场景**：你去银行办理业务，你自己携带电子身份证（手机APP生成的加密二维码），银行柜员扫码验证身份证真伪（验证加密签名），无需银行保留你的身份证信息。

**JWT认证流程**：
```mermaid
sequenceDiagram
    participant 用户浏览器
    participant Auth服务
    participant Gateway网关
    participant 业务服务
    
    用户浏览器->>Auth服务: 1. 发送登录请求（用户名+密码）
    Auth服务->>Auth服务: 2. 验证用户名密码（查询数据库）
    Auth服务->>Auth服务: 3. 生成JWT Token（加密签名）
    Auth服务-->>用户浏览器: 4. 返回JWT Token（无状态）
    用户浏览器->>Gateway网关: 5. 后续请求携带JWT Token（Header）
    Gateway网关->>Gateway网关: 6. 验证JWT签名（无需查询存储）
    Gateway网关->>业务服务: 7. 转发请求（携带用户信息）
    业务服务-->>Gateway网关: 8. 返回业务数据
    Gateway网关-->>用户浏览器: 9. 返回业务数据
```

**JWT认证代码示例**（项目代码）：
```java
// ✅ JWT认证：用户携带Token（无状态认证）
@PostMapping("/login")
public R<LoginVO> login(@RequestBody LoginDTO loginDTO) {
    // ↓ 验证用户名密码（查询数据库）
    User user = userService.findByUsername(loginDTO.getUsername());  // ← 查询用户
    if (user == null) {  // ← 用户不存在
        return R.failed("用户不存在");  // ← 返回错误信息
    }
    
    // ↓ 验证密码（BCrypt加密校验）
    boolean passwordMatch = BCrypt.checkpw(loginDTO.getPassword(), user.getPassword());  // ← BCrypt校验密码
    // ↑ BCrypt.checkpw(明文密码, 加密密码)：返回true表示密码匹配
    if (!passwordMatch) {  // ← 密码不匹配
        return R.failed("密码错误");  // ← 返回错误信息
    }
    
    // ↓ 生成JWT Token（无需服务器存储）
    String token = JwtUtil.createToken(user.getId(), user.getUsername());  // ← 生成JWT Token
    // ↑ JwtUtil.createToken(userId, username)：生成包含用户信息的加密Token
    // ↑ Token包含：Header（算法类型）+ Payload（用户信息）+ Signature（加密签名）
    // ↑ Token无需存储在服务器，用户自己携带
    
    return R.ok(new LoginVO(token));  // ← 返回Token（前端保存）
}

@GetMapping("/user/info")
public R<UserVO> getInfo(@RequestHeader("Authorization") String token) {
    // ↓ 从JWT Token解析用户信息（无需查询服务器存储）
    Claims claims = JwtUtil.parseToken(token);  // ← 解析Token获取用户信息
    // ↑ JwtUtil.parseToken(token)：验证签名 + 解析Payload
    // ↑ 验证签名：检查Token是否被篡改（加密签名验证）
    // ↑ 解析Payload：提取用户信息（userId、username）
    
    Long userId = claims.get("userId", Long.class);  // ← 从Payload获取userId
    String username = claims.get("username", String.class);  // ← 从Payload获取username
    // ↑ 无需查询Session存储，直接从Token解析
    
    return R.ok(new UserVO(userId, username));  // ← 返回用户信息
}
```

**JWT认证优势**：
- **优势1：无状态**：Token携带用户信息，服务器无需存储Session（减轻存储压力）
- **优势2：跨域支持**：Token通过Header传递，不受Cookie跨域限制（支持跨域认证）
- **优势3：分布式友好**：微服务架构下，每个服务独立验证Token签名（无需共享Session）
- **优势4：性能高**：Token验证无需查询存储（本地验证签名，性能高）

---

### 1.2 认证方案对比表格

| 维度 | Session认证 | JWT认证 |
|------|------------|---------|
| **存储位置** | 服务器存储（内存/Redis） | Token携带（无服务器存储） |
| **状态性** | 有状态（服务器存储用户信息） | 无状态（Token携带用户信息） |
| **跨域支持** | 不支持（Cookie跨域限制） | 支持（Header传递Token） |
| **分布式** | 需要Session同步（Redis集群） | 无需同步（独立验证签名） |
| **性能** | 需要查询Session存储（Redis查询） | 无需查询（本地验证签名） |
| **安全性** | SessionId易被劫持（Cookie暴露） | Token加密签名（防篡改） |
| **扩展性** | 存储压力随用户量增加（瓶颈） | 无存储压力（易扩展） |
| **适用场景** | 单体应用、用户量小 | 微服务架构、用户量大、跨域 |

---

### 1.3 项目选择JWT的原因

**项目场景**：你的项目是微服务架构（5个微服务），需要支持跨域认证（前端Vue独立部署），用户量可能增长（商城系统），选择JWT认证方案。

**选择理由**：
1. ✅ **微服务架构**：5个微服务独立验证Token签名，无需共享Session
2. ✅ **跨域认证**：前端Vue部署在独立域名，Token通过Header传递支持跨域
3. ✅ **无存储压力**：商城系统用户量可能增长，JWT无服务器存储压力
4. ✅ **性能高**：Gateway网关本地验证Token签名，无需查询Redis存储

---

### 1.4 本章小结

**核心要点**：
- ✅ Session认证：服务器存储用户信息，有状态，跨域受限，分布式需同步
- ✅ JWT认证：Token携带用户信息，无状态，跨域支持，分布式友好
- ✅ 项目选择JWT：微服务架构 + 跨域认证 + 无存储压力 + 性能高

**下章预告**：第2章详细讲解JWT原理与结构（Header、Payload、Signature详解）

---

## 第2章 JWT原理与结构

### 2.1 JWT是什么？（小白视角）

**小白类比**：电子身份证（加密二维码）

**JWT定义**：JWT（JSON Web Token）是一种开放标准（RFC 7519），用于在各方之间安全传输信息的紧凑、自包含的方式。

**通俗解释**：JWT像一个"电子身份证"，包含你的身份信息（用户ID、用户名），并附有加密签名（防止篡改），你自己携带这个身份证，服务方扫码验证真伪即可。

---

### 2.2 JWT结构组成

**JWT格式**：`Header.Payload.Signature`（三部分用点号分隔）

**JWT示例**：
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEyMywidXNlcm5hbWUiOiJ6aGFuZ3NhbiIsImV4cCI6MTcwMDAwMDAwMH0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

**JWT结构解析**：
```
Header（头部）：eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9
Payload（载荷）：eyJ1c2VySWQiOjEyMywidXNlcm5hbWUiOiJ6aGFuZ3NhbiIsImV4cCI6MTcwMDAwMDAwMH0
Signature（签名）：SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

---

### 2.3 Header详解（头部）

#### **Header定义**：声明Token类型和加密算法

**Header JSON结构**：
```json
{
  "alg": "HS256",  // ← 加密算法：HS256（HMAC SHA-256）
  "typ": "JWT"     // ← Token类型：JWT
}
```

**Header字段解释**：
- **alg**：加密算法，常用算法：
  - `HS256`：HMAC SHA-256（对称加密，项目中使用）
  - `RS256`：RSA SHA-256（非对称加密，公钥验证）
  - `ES256`：ECDSA SHA-256（椭圆曲线加密）
- **typ**：Token类型，固定为`JWT`

**Header Base64编码**：
```java
// ↓ Header原始JSON
String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

// ↓ Header Base64编码
String headerEncoded = Base64.getUrlEncoder().withoutPadding().encodeToString(headerJson.getBytes());
// ↑ Base64.getUrlEncoder()：使用URL安全的Base64编码（避免特殊字符）
// ↑ withoutPadding()：去除填充字符"="（使Token更紧凑）
// ↑ 输出：eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9

// ↓ Header Base64解码（验证）
byte[] headerBytes = Base64.getUrlDecoder().decode(headerEncoded);
String headerDecoded = new String(headerBytes);
// ↑ 输出：{"alg":"HS256","typ":"JWT"}
```

**注意**：Header Base64编码可解码，不加密，任何人都能看到算法类型（这是公开信息）。

---

### 2.4 Payload详解（载荷）

#### **Payload定义**：存储用户信息和其他元数据

**Payload JSON结构**：
```json
{
  "userId": 123,           // ← 用户ID（项目自定义字段）
  "username": "zhangsan",  // ← 用户名（项目自定义字段）
  "exp": 1700000000        // ← 过期时间（标准字段，Unix时间戳）
}
```

**Payload字段分类**：

| 字段类型 | 字段名 | 含义 | 是否必须 |
|---------|--------|------|---------|
| **标准字段（Registered Claims）** | `iss` | 签发者（Issuer） | 可选 |
| | `sub` | 主题（Subject） | 可选 |
| | `aud` | 接收者（Audience） | 可选 |
| | `exp` | 过期时间（Expiration） | ⭐必须 |
| | `nbf` | 生效时间（Not Before） | 可选 |
| | `iat` | 签发时间（Issued At） | 可选 |
| | `jti` | JWT ID | 可选 |
| **自定义字段（Private Claims）** | `userId` | 用户ID（项目自定义） | ⭐必须 |
| | `username` | 用户名（项目自定义） | ⭐必须 |

**Payload Base64编码**：
```java
// ↓ Payload原始JSON
String payloadJson = "{\"userId\":123,\"username\":\"zhangsan\",\"exp\":1700000000}";

// ↓ Payload Base64编码
String payloadEncoded = Base64.getUrlEncoder().withoutPadding().encodeToString(payloadJson.getBytes());
// ↑ 输出：eyJ1c2VySWQiOjEyMywidXNlcm5hbWUiOiJ6aGFuZ3NhbiIsImV4cCI6MTcwMDAwMDAwMH0

// ↓ Payload Base64解码（验证）
byte[] payloadBytes = Base64.getUrlDecoder().decode(payloadEncoded);
String payloadDecoded = new String(payloadBytes);
// ↑ 输出：{"userId":123,"username":"zhangsan","exp":1700000000}
```

**注意**：Payload Base64编码可解码，不加密，任何人都能看到用户信息（但无法篡改，因为有签名验证）。

---

### 2.5 Signature详解（签名） ⭐核心

#### **Signature定义**：加密签名，防止Token被篡改

**Signature生成流程**：
```
Signature = HMACSHA256(Base64UrlEncode(header) + "." + Base64UrlEncode(payload), secret)
```

**Signature生成步骤**：
1. 拼接Header和Payload的Base64编码：`headerEncoded.payloadEncoded`
2. 使用密钥（secret）进行HMAC SHA-256加密：`HMACSHA256(data, secret)`
3. 对加密结果进行Base64编码：`Base64UrlEncode(signature)`

**Signature代码示例**：
```java
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

// ↓ 密钥（secret）：项目中配置在application.yml
String secret = "sca-sale-demo-secret-key";  // ← 项目密钥（必须保密）

// ↓ Header和Payload的Base64编码
String headerEncoded = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
String payloadEncoded = "eyJ1c2VySWQiOjEyMywidXNlcm5hbWUiOiJ6aGFuZ3NhbiIsImV4cCI6MTcwMDAwMDAwMH0";

// ↓ 拼接Header和Payload
String data = headerEncoded + "." + payloadEncoded;  // ← 用点号拼接

// ↓ HMAC SHA-256加密
Mac mac = Mac.getInstance("HmacSHA256");  // ← 创建HMAC SHA-256实例
SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");  // ← 密钥
mac.init(secretKeySpec);  // ← 初始化密钥
byte[] signatureBytes = mac.doFinal(data.getBytes());  // ← 加密data

// ↓ Signature Base64编码
String signatureEncoded = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);
// ↑ 输出：SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c

// ↓ 最终JWT Token
String token = headerEncoded + "." + payloadEncoded + "." + signatureEncoded;
// ↑ 输出：eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEyMywidXNlcm5hbWUiOiJ6aGFuZ3NhbiIsImV4cCI6MTcwMDAwMDAwMH0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

**Signature作用**：
- **防止篡改**：如果Header或Payload被篡改，Signature验证失败（签名不匹配）
- **验证真伪**：服务方使用相同密钥重新计算签名，对比Token中的签名（验证真伪）
- **安全性**：只有知道密钥（secret）的人才能生成有效Token（密钥必须保密）

**Signature验证流程**：
```java
// ↓ Token示例（可能被篡改）
String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEyMywidXNlcm5hbWUiOiJ6aGFuZ3NhbiIsImV4cCI6MTcwMDAwMDAwMH0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";

// ↓ 分离Header、Payload、Signature
String[] parts = token.split("\\.");  // ← 用点号分隔Token
String headerEncoded = parts[0];  // ← Header部分
String payloadEncoded = parts[1];  // ← Payload部分
String signatureEncoded = parts[2];  // ← Signature部分

// ↓ 重新计算签名（验证）
String data = headerEncoded + "." + payloadEncoded;  // ← 拼接Header和Payload
Mac mac = Mac.getInstance("HmacSHA256");  // ← 创建HMAC SHA-256实例
SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");  // ← 密钥
mac.init(secretKeySpec);  // ← 初始化密钥
byte[] signatureBytes = mac.doFinal(data.getBytes());  // ← 加密data
String signatureCalculated = Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);  // ← 计算的签名

// ↓ 对比签名（验证真伪）
if (signatureCalculated.equals(signatureEncoded)) {  // ← 签名匹配
    System.out.println("Token验证成功，未被篡改");  // ← Token有效
} else {  // ← 签名不匹配
    System.out.println("Token验证失败，已被篡改");  // ← Token无效
}
// ↑ 如果Payload被篡改（如userId改为456），重新计算的签名与Token中的签名不匹配，验证失败
```

---

### 2.6 JWT安全注意事项

#### **安全问题1：Payload不加密**

**问题**：Payload Base64编码可解码，任何人都能看到用户信息（userId、username）。

**影响**：Payload包含敏感信息（如手机号、邮箱）时，会泄露隐私。

**解决方案**：
- ❌ 不要在Payload中存储敏感信息（手机号、邮箱、身份证号等）
- ✅ Payload只存储必要信息（userId、username、exp）
- ✅ 如需存储敏感信息，使用JWE（JSON Web Encryption）加密Payload

---

#### **安全问题2：密钥泄露**

**问题**：密钥（secret）泄露后，任何人都能生成有效Token。

**影响**：密钥泄露导致Token签名验证失效，攻击者可以伪造Token。

**解决方案**：
- ✅ 密钥存储在配置文件中（application.yml），不要硬编码在代码中
- ✅ 密钥长度至少256位（32字节），避免弱密钥
- ✅ 生产环境密钥定期更换（如每3个月更换一次）
- ✅ 密钥存储在环境变量或配置中心（Nacos），不要提交到Git仓库

---

#### **安全问题3：Token过期时间**

**问题**：Token过期时间（exp）过长，Token被盗用后有效期长。

**影响**：Token被盗用后，攻击者可以长期使用Token访问接口。

**解决方案**：
- ✅ Token过期时间设置合理（项目设置为24小时：86400秒）
- ✅ Token过期后，前端重新登录获取新Token
- ✅ 如需延长有效期，使用Refresh Token机制（短期Token + 长期Refresh Token）

---

### 2.7 本章小结

**核心要点**：
- ✅ JWT结构：Header（算法类型）+ Payload（用户信息）+ Signature（加密签名）
- ✅ Header：声明Token类型和加密算法（Base64编码，不加密）
- ✅ Payload：存储用户信息（userId、username、exp）（Base64编码，不加密）
- ✅ Signature：加密签名，防止篡改（HMAC SHA-256加密，密钥secret）
- ✅ JWT安全：Payload不加密（不存储敏感信息）、密钥保密（不泄露）、过期时间合理（24小时）

**下章预告**：第3章详细讲解JWT生成与校验（JJWT库、项目代码实战）

---

## 第3章 JWT生成与校验 ⭐核心

### 3.1 JJWT库简介

**JJWT定义**：JJWT是一个Java JWT库，用于生成和解析JWT Token。

**JJWT GitHub**：https://github.com/jwtk/jjwt

**JJWT Maven依赖**：
```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>  <!-- ← JJWT库groupId -->
    <artifactId>jjwt-api</artifactId>   <!-- ← JJWT API接口 -->
    <version>0.11.5</version>           <!-- ← 版本号：0.11.5 -->
</dependency>

<dependency>
    <groupId>io.jsonwebtoken</groupId>  <!-- ← JJWT实现groupId -->
    <artifactId>jjwt-impl</artifactId>  <!-- ← JJWT实现（加密算法） -->
    <version>0.11.5</version>           <!-- ← 版本号：0.11.5 -->
    <scope>runtime</scope>              <!-- ← runtime范围（运行时依赖） -->
</dependency>

<dependency>
    <groupId>io.jsonwebtoken</groupId>  <!-- ← JJWT Jackson groupId -->
    <artifactId>jjwt-jackson</artifactId> <!-- ← JJWT Jackson（JSON序列化） -->
    <version>0.11.5</version>           <!-- ← 版号：0.11.5 -->
    <scope>runtime</scope>              <!-- ← runtime范围（运行时依赖） -->
</dependency>
```

---

### 3.2 JWT工具类（项目代码）

**项目代码定位**：
- 文件：`sca-common/sca-common-security/src/main/java/com/zhengyu/sca/security/util/JwtUtil.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-common/sca-common-security/src/main/java/com/zhengyu/sca/security/util/`
3. 双击 `JwtUtil.java` 文件打开
4. 阅读JWT生成和解析代码

---

#### **JwtUtil.java完整代码（逐行注解）**：

```java
package com.zhengyu.sca.security.util;  // ← 包路径：security模块工具类

import io.jsonwebtoken.Claims;  // ← JJWT Claims接口（Payload解析结果）
import io.jsonwebtoken.Jwts;  // ← JJWT核心类（生成和解析Token）
import io.jsonwebtoken.SignatureAlgorithm;  // ← JJWT签名算法枚举
import io.jsonwebtoken.security.Keys;  // ← JJWT密钥工具类（生成密钥）
import org.springframework.beans.factory.annotation.Value;  // ← Spring @Value注解（读取配置）
import org.springframework.stereotype.Component;  // ← Spring @Component注解（组件注入）

import javax.crypto.SecretKey;  // ← Java SecretKey接口（密钥）
import java.util.Date;  // ← Java Date类（时间）
import java.util.HashMap;  // ← Java HashMap类（存储Payload）
import java.util.Map;  // ← Java Map接口（Payload集合）

/**
 * JWT工具类
 * 
 * 作用：生成JWT Token、解析JWT Token、验证Token有效性
 * 
 * 项目中使用：
 * - AuthController.login()：生成Token（登录成功后）
 * - JwtAuthFilter.filter()：解析Token（Gateway过滤器）
 */
@Component  // ← Spring组件注解，将JwtUtil注入Spring容器
public class JwtUtil {

    // ↓ 密钥配置：从application.yml读取密钥字符串
    @Value("${jwt.secret}")  // ← Spring @Value注解，读取jwt.secret配置
    private String secret;  // ← 密钥字符串（如"sca-sale-demo-secret-key")
    
    // ↓ 过期时间配置：从application.yml读取过期时间（秒）
    @Value("${jwt.expiration}")  // ← Spring @Value注解，读取jwt.expiration配置
    private Long expiration;  // ← 过期时间（秒），如86400秒=24小时

    /**
     * 生成密钥对象
     * 
     * 作用：将密钥字符串转换为SecretKey对象（JJWT要求）
     * 
     * @return SecretKey密钥对象
     */
    private SecretKey generateKey() {
        // ↓ 将密钥字符串转换为byte数组
        byte[] keyBytes = secret.getBytes();  // ← 密钥字符串转byte数组
        
        // ↓ 使用Keys.hmacShaKeyFor()生成SecretKey对象
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);  // ← HMAC SHA密钥生成
        // ↑ Keys.hmacShaKeyFor()：根据byte数组生成HMAC SHA密钥
        // ↑ 密钥长度必须>=256位（32字节），否则抛异常
        
        return key;  // ← 返回SecretKey对象
    }

    /**
     * 生成JWT Token
     * 
     * 作用：根据用户ID和用户名生成JWT Token（登录成功后调用）
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @return JWT Token字符串
     */
    public String createToken(Long userId, String username) {
        // ↓ 生成密钥对象
        SecretKey key = generateKey();  // ← 调用generateKey()生成密钥
        
        // ↓ 计算过期时间（当前时间 + expiration秒）
        Date now = new Date();  // ← 当前时间
        Date expiryDate = new Date(now.getTime() + expiration * 1000);  // ← 过期时间
        // ↑ now.getTime()：当前时间戳（毫秒）
        // ↑ expiration * 1000：过期秒数转毫秒（如86400秒 * 1000 = 86400000毫秒）
        // ↑ 过期时间 = 当前时间 + expiration毫秒
        
        // ↓ 构建Payload（存储用户信息）
        Map<String, Object> claims = new HashMap<>();  // ← 创建HashMap存储Payload
        claims.put("userId", userId);  // ← 存储userId（项目自定义字段）
        claims.put("username", username);  // ← 存储username（项目自定义字段）
        // ↑ Payload包含：userId、username、exp（标准字段）
        
        // ↓ 生成JWT Token（JJWT核心API）
        String token = Jwts.builder()  // ← JJWT构建器（Builder模式）
            .setClaims(claims)  // ← 设置Payload（用户信息）
            .setIssuedAt(now)  // ← 设置签发时间（iat标准字段）
            .setExpiration(expiryDate)  // ← 设置过期时间（exp标准字段）
            .signWith(key, SignatureAlgorithm.HS256)  // ← 设置签名算法和密钥
            // ↑ signWith(key, algorithm)：使用密钥key和算法HS256签名
            .compact();  // ← 生成Token字符串（compact()完成构建）
        // ↑ Token格式：Header.Payload.Signature
        
        return token;  // ← 返回Token字符串
    }

    /**
     * 解析JWT Token
     * 
     * 作用：解析Token获取用户信息（Gateway过滤器调用）
     * 
     * @param token JWT Token字符串
     * @return Claims对象（包含userId、username等）
     */
    public Claims parseToken(String token) {
        // ↓ 生成密钥对象
        SecretKey key = generateKey();  // ← 调用generateKey()生成密钥
        
        // ↓ 解析JWT Token（JJWT核心API）
        Claims claims = Jwts.parserBuilder()  // ← JJWT解析器构建器（ParserBuilder模式）
            .setSigningKey(key)  // ← 设置签名密钥（用于验证签名）
            .build()  // ← 构建解析器
            .parseClaimsJws(token)  // ← 解析Token（验证签名 + 解析Payload）
            .getBody();  // ← 获取Payload（Claims对象）
        // ↑ parseClaimsJws(token)：解析Token，验证签名
        // ↑ 如果签名验证失败，抛SignatureException异常（Token被篡改）
        // ↑ 如果Token过期，抛ExpiredJwtException异常（Token已过期）
        // ↑ getBody()：获取Payload（Claims对象）
        
        return claims;  // ← 返回Claims对象（包含userId、username、exp）
    }

    /**
     * 从Token获取用户ID
     * 
     * 作用：从Claims对象提取userId（Gateway过滤器调用）
     * 
     * @param token JWT Token字符串
     * @return 用户ID
     */
    public Long getUserId(String token) {
        // ↓ 解析Token获取Claims
        Claims claims = parseToken(token);  // ← 调用parseToken()解析Token
        
        // ↓ 从Claims获取userId
        Long userId = claims.get("userId", Long.class);  // ← 从Payload获取userId
        // ↑ claims.get(key, type)：从Payload获取字段值，指定类型（Long.class）
        
        return userId;  // ← 返回userId
    }

    /**
     * 从Token获取用户名
     * 
     * 作用：从Claims对象提取username（Gateway过滤器调用）
     * 
     * @param token JWT Token字符串
     * @return 用户名
     */
    public String getUsername(String token) {
        // ↓ 解析Token获取Claims
        Claims claims = parseToken(token);  // ← 调用parseToken()解析Token
        
        // ↓ 从Claims获取username
        String username = claims.get("username", String.class);  // ← 从Payload获取username
        // ↑ claims.get(key, type)：从Payload获取字段值，指定类型（String.class）
        
        return username;  // ← 返回username
    }

    /**
     * 验证Token是否过期
     * 
     * 作用：检查Token过期时间（Gateway过滤器调用）
     * 
     * @param token JWT Token字符串
     * @return true表示Token已过期，false表示Token未过期
     */
    public boolean isTokenExpired(String token) {
        // ↓ 解析Token获取Claims
        Claims claims = parseToken(token);  // ← 调用parseToken()解析Token
        
        // ↓ 从Claims获取过期时间
        Date expiration = claims.getExpiration();  // ← 从Payload获取exp过期时间
        // ↑ claims.getExpiration()：获取exp标准字段（Date类型）
        
        // ↓ 对比当前时间和过期时间
        Date now = new Date();  // ← 当前时间
        boolean expired = expiration.before(now);  // ← 过期时间 < 当前时间（已过期）
        // ↑ expiration.before(now)：如果过期时间在当前时间之前，返回true（已过期）
        
        return expired;  // ← 返回true表示已过期，false表示未过期
    }

    /**
     * 验证Token有效性
     * 
     * 作用：综合验证Token（签名验证 + 过期验证）
     * 
     * @param token JWT Token字符串
     * @return true表示Token有效，false表示Token无效
     */
    public boolean validateToken(String token) {
        try {
            // ↓ 解析Token（自动验证签名）
            parseToken(token);  // ← 调用parseToken()解析Token
            // ↑ parseToken()：验证签名 + 解析Payload
            // ↑ 如果签名验证失败，抛SignatureException异常
            // ↑ 如果Token过期，抛ExpiredJwtException异常
            
            // ↓ 检查Token是否过期
            boolean expired = isTokenExpired(token);  // ← 调用isTokenExpired()检查过期
            if (expired) {  // ← Token已过期
                return false;  // ← Token无效
            }
            
            return true;  // ← Token有效（签名验证成功 + 未过期）
        } catch (Exception e) {  // ← 捕获所有异常（签名验证失败、Token过期等）
            return false;  // ← Token无效（异常情况）
        }
    }
}
```

---

### 3.3 JWT配置（application.yml）

**项目配置文件**：`sca-auth/src/main/resources/application.yml`

**JWT配置示例**：
```yaml
jwt:
  secret: sca-sale-demo-secret-key-2026  # ← 密钥字符串（必须>=32字节）
  expiration: 86400  # ← 过期时间（秒），86400秒=24小时
```

**配置字段解释**：
- **jwt.secret**：密钥字符串，长度必须>=32字节（256位），否则JJWT抛异常
  - 示例密钥：`sca-sale-demo-secret-key-2026`（32字节）
  - 密钥作用：用于签名和验证Token
  - 安全要求：密钥必须保密，不要硬编码在代码中
- **jwt.expiration**：过期时间（秒），项目设置为24小时（86400秒）
  - 过期时间作用：Token有效期，过期后前端需重新登录
  - 合理设置：24小时适中，不宜过长（安全性）或过短（用户体验）

---

### 3.4 JWT生成实战（AuthController）

**项目代码定位**：
- 文件：`sca-auth/src/main/java/com/zhengyu/sca/auth/controller/AuthController.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-auth/src/main/java/com/zhengyu/sca/auth/controller/`
3. 双击 `AuthController.java` 文件打开
4. 按 `Ctrl + F` 搜索 `createToken` 关键字
5. 查看JWT生成代码

---

**AuthController.login()完整代码（逐行注解）**：

```java
package com.zhengyu.sca.auth.controller;  // ← 包路径：auth模块控制器

import com.zhengyu.sca.auth.dto.LoginDTO;  // ← 登录请求DTO（用户名+密码）
import com.zhengyu.sca.auth.vo.LoginVO;  // ← 登录响应VO（Token）
import com.zhengyu.sca.security.util.JwtUtil;  // ← JWT工具类
import com.zhengyu.sca.system.entity.User;  // ← 用户实体类
import com.zhengyu.sca.system.service.UserService;  // ← 用户服务接口
import com.zhengyu.sca.common.core.util.R;  // ← 统一响应类
import org.springframework.beans.factory.annotation.Autowired;  // ← Spring @Autowired注解（自动注入）
import org.springframework.web.bind.annotation.PostMapping;  // ← Spring @PostMapping注解（POST请求）
import org.springframework.web.bind.annotation.RequestBody;  // ← Spring @RequestBody注解（请求体）
import org.springframework.web.bind.annotation.RequestMapping;  // ← Spring @RequestMapping注解（路由）
import org.springframework.web.bind.annotation.RestController;  // ← Spring @RestController注解（REST控制器）
import org.springframework.security.crypto.bcrypt.BCrypt;  // ← BCrypt加密类

/**
 * 认证控制器
 * 
 * 作用：处理登录请求，生成JWT Token
 * 
 * 路由：/auth/login（POST请求）
 */
@RequiredArgsConstructor  // ← Lombok注解（自动生成构造器注入）
@RestController  // ← Spring REST控制器注解，返回JSON数据
@RequestMapping("/auth")  // ← 路由前缀：/auth
public class AuthController {

    // ↓ 自动注入JWT工具类（构造器注入最佳实践）
    private final JwtUtil jwtUtil;  // ← JWT工具类（生成Token）

    // ↓ 自动注入用户服务（构造器注入最佳实践）
    private final UserService userService;  // ← 用户服务接口（查询用户）

    /**
     * 登录接口
     * 
     * 作用：验证用户名密码，生成JWT Token
     * 
     * @param loginDTO 登录请求DTO（用户名+密码）
     * @return 登录响应VO（Token）
     */
    @PostMapping("/login")  // ← POST请求路由：/auth/login
    public R<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        // ↑ @RequestBody LoginDTO：Spring自动解析JSON请求体为LoginDTO对象
        // ↑ LoginDTO包含：username（用户名）、password（密码）
        
        // ↓ 步骤1：验证用户名（查询数据库）
        User user = userService.findByUsername(loginDTO.getUsername());  // ← 查询用户
        // ↑ userService.findByUsername(username)：查询用户，返回null表示用户不存在
        
        if (user == null) {  // ← 用户不存在
            return R.failed("用户不存在");  // ← 返回错误响应：用户不存在
            // ↑ R.failed(message)：统一响应类，返回错误消息
        }
        
        // ↓ 步骤2：验证密码（BCrypt加密校验）
        boolean passwordMatch = BCrypt.checkpw(loginDTO.getPassword(), user.getPassword());  // ← BCrypt校验密码
        // ↑ BCrypt.checkpw(明文密码, 加密密码)：校验密码是否匹配
        // ↑ loginDTO.getPassword()：用户输入的明文密码
        // ↑ user.getPassword()：数据库存储的加密密码（BCrypt加密）
        // ↑ 返回true表示密码匹配，false表示密码不匹配
        
        if (!passwordMatch) {  // ← 密码不匹配
            return R.failed("密码错误");  // ← 返回错误响应：密码错误
        }
        
        // ↓ 步骤3：生成JWT Token（调用JwtUtil.createToken()）
        String token = jwtUtil.createToken(user.getId(), user.getUsername());  // ← 生成Token
        // ↑ jwtUtil.createToken(userId, username)：生成JWT Token
        // ↑ userId：用户ID（Long类型）
        // ↑ username：用户名（String类型）
        // ↑ Token包含：userId、username、exp（过期时间）
        
        // ↓ 步骤4：返回Token（封装为LoginVO）
        LoginVO loginVO = new LoginVO(token);  // ← 创建LoginVO对象（包含Token）
        // ↑ LoginVO(token)：登录响应VO，包含Token字段
        
        return R.ok(loginVO);  // ← 返回成功响应：Token
        // ↑ R.ok(data)：统一响应类，返回成功响应（包含Token）
    }
}
```

---

### 3.5 JWT解析实战（Gateway过滤器）

**项目代码定位**：
- 文件：`sca-gateway/src/main/java/com/zhengyu/sa/gateway/filter/JwtAuthFilter.java`

**JWT解析代码将在第4章详细讲解**（Gateway过滤器完整实现）。

---

### 3.6 本章小结

**核心要点**：
- ✅ JJWT库：Java JWT库，用于生成和解析Token
- ✅ JwtUtil工具类：createToken()生成Token、parseToken()解析Token、validateToken()验证Token
- ✅ JWT配置：jwt.secret密钥（>=32字节）、jwt.expiration过期时间（24小时）
- ✅ AuthController.login()：验证用户名密码 + 生成JWT Token
- ✅ JWT生成流程：构建Payload（userId、username）+ 设置过期时间 + 签名（HS256）

**下章预告**：第4章详细讲解Gateway JWT过滤器（Token校验流程、黑名单机制）

---

## 第4章 安全过滤器 ⭐核心

### 4.1 Gateway JWT过滤器概述

**小白类比**：银行前台安保（验证身份证）

**Gateway过滤器作用**：
- **统一认证入口**：所有请求通过Gateway，统一验证Token（无需每个服务单独验证）
- **Token校验**：验证Token签名、过期时间，拦截无效Token
- **黑名单机制**：Token注销后加入Redis黑名单，拒绝黑名单Token访问

---

### 4.2 Gateway过滤器流程

```mermaid
sequenceDiagram
    participant 用户浏览器
    participant Gateway网关
    participant JwtAuthFilter过滤器
    participant Redis黑名单
    participant JwtUtil工具类
    participant 业务服务
    
    用户浏览器->>Gateway网关: 1. 发送请求（携带Token）
    Gateway网关->>JwtAuthFilter过滤器: 2. 进入过滤器
    JwtAuthFilter过滤器->>JwtAuthFilter过滤器: 3. 检查是否白名单路径（/auth/login）
    JwtAuthFilter过滤器->>JwtAuthFilter过滤器: 4. 从Header提取Token
    JwtAuthFilter过滤器->>Redis黑名单: 5. 检查Token是否在黑名单
    Redis黑名单-->>JwtAuthFilter过滤器: 6. 返回黑名单状态
    JwtAuthFilter过滤器->>JwtUtil工具类: 7. 验证Token（签名+过期）
    JwtUtil工具类-->>JwtAuthFilter过滤器: 8. 返回验证结果（Claims）
    JwtAuthFilter过滤器->>JwtAuthFilter过滤器: 9. 解析用户信息（userId、username）
    JwtAuthFilter过滤器->>Gateway网关: 10. 添加用户信息到Header
    Gateway网关->>业务服务: 11. 转发请求（携带用户信息）
    业务服务-->>Gateway网关: 12. 返回业务数据
    Gateway网关-->>用户浏览器: 13. 返回业务数据
```

---

### 4.3 Gateway过滤器代码（项目代码）

**项目代码定位**：
- 文件：`sca-gateway/src/main/java/com/zhengyu/sca/gateway/filter/JwtAuthFilter.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-gateway/src/main/java/com/zhengyu/sca/gateway/filter/`
3. 双击 `JwtAuthFilter.java` 文件打开
4. 阅读JWT过滤器完整代码

---

#### **JwtAuthFilter.java完整代码（逐行注解）**：

```java
package com.zhengyu.sca.gateway.filter;  // ← 包路径：gateway模块过滤器

import com.zhengyu.sca.security.util.JwtUtil;  // ← JWT工具类
import org.springframework.beans.factory.annotation.Autowired;  // ← Spring @Autowired注解
import org.springframework.cloud.gateway.filter.GatewayFilterChain;  // ← Gateway过滤器链
import org.springframework.cloud.gateway.filter.GlobalFilter;  // ← Gateway全局过滤器接口
import org.springframework.core.Ordered;  // ← Spring Ordered接口（过滤器顺序）
import org.springframework.core.io.buffer.DataBuffer;  // ← Spring DataBuffer（响应数据缓冲区）
import org.springframework.data.redis.core.StringRedisTemplate;  // ← Redis模板类
import org.springframework.http.HttpHeaders;  // ← Spring HttpHeaders（HTTP头部）
import org.springframework.http.HttpStatus;  // ← Spring HttpStatus（HTTP状态码）
import org.springframework.http.MediaType;  // ← Spring MediaType（响应类型）
import org.springframework.http.server.reactive.ServerHttpRequest;  // ← ServerHttpRequest（请求对象）
import org.springframework.http.server.reactive.ServerHttpResponse;  // ← ServerHttpResponse（响应对象）
import org.springframework.stereotype.Component;  // ← Spring @Component注解
import org.springframework.web.server.ServerWebExchange;  // ← ServerWebExchange（请求交换对象）
import reactor.core.publisher.Mono;  // ← Reactor Mono（响应式编程）

import java.nio.charset.StandardCharsets;  // ← Java StandardCharsets（字符编码）
import java.util.Arrays;  // ← Java Arrays类（数组工具）
import java.util.List;  // ← Java List接口（白名单列表）

/**
 * Gateway JWT认证过滤器
 * 
 * 作用：统一验证JWT Token，拦截无效Token，添加用户信息到Header
 * 
 * 实现接口：GlobalFilter（全局过滤器）、Ordered（过滤器顺序）
 */
@RequiredArgsConstructor  // ← Lombok注解（自动生成构造器注入）
@Component  // ← Spring组件注解，将JwtAuthFilter注入Spring容器
public class JwtAuthFilter implements GlobalFilter, Ordered {  // ← 实现GlobalFilter和Ordered接口

    // ↓ 自动注入JWT工具类（构造器注入最佳实践）
    private final JwtUtil jwtUtil;  // ← JWT工具类（验证Token）

    // ↓ 自动注入Redis模板类（构造器注入最佳实践）
    private final StringRedisTemplate redisTemplate;  // ← Redis模板类（查询黑名单）

    // ↓ 白名单路径：无需Token验证的路径
    private static final List<String> WHITE_LIST = Arrays.asList(  // ← 白名单列表（Arrays.asList创建）
        "/auth/login",  // ← 登录接口（无需Token）
        "/auth/register"  // ← 注册接口（无需Token）
        // ↑ 白名单路径：登录、注册等接口，无需Token验证
    );

    /**
     * 过滤器核心方法：验证Token + 添加用户信息
     * 
     * @param exchange ServerWebExchange（请求交换对象，包含请求和响应）
     * @param chain GatewayFilterChain（过滤器链，继续执行下一个过滤器）
     * @return Mono<Void>（响应式返回，完成过滤后继续执行）
     */
    @Override  // ← 实现GlobalFilter接口方法
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // ↓ 步骤1：获取请求对象和响应对象
        ServerHttpRequest request = exchange.getRequest();  // ← 获取请求对象
        ServerHttpResponse response = exchange.getResponse();  // ← 获取响应对象
        
        // ↓ 步骤2：检查请求路径是否在白名单
        String path = request.getURI().getPath();  // ← 获取请求路径（如/auth/login）
        // ↑ request.getURI().getPath()：从URI获取路径部分
        
        // ↓ 判断路径是否在白名单（无需Token验证）
        if (WHITE_LIST.contains(path)) {  // ← 白名单路径（无需Token）
            return chain.filter(exchange);  // ← 继续执行下一个过滤器（跳过Token验证）
            // ↑ chain.filter(exchange)：继续执行过滤器链，跳过Token验证
        }
        
        // ↓ 步骤3：从Header提取Token
        HttpHeaders headers = request.getHeaders();  // ← 获取HTTP头部
        String token = headers.getFirst("Authorization");  // ← 从Header获取Authorization字段
        // ↑ headers.getFirst("Authorization")：获取第一个Authorization头部
        // ↑ Authorization格式：Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
        
        // ↓ 判断Token是否存在
        if (token == null || token.isEmpty()) {  // ← Token不存在或为空
            return buildErrorResponse(response, "未登录，请先登录");  // ← 返回错误响应：未登录
            // ↑ buildErrorResponse()：构建错误响应（私有方法）
        }
        
        // ↓ 步骤4：去除Token前缀"Bearer "
        if (token.startsWith("Bearer ")) {  // ← Token包含"Bearer "前缀
            token = token.substring(7);  // ← 去除前缀，提取纯Token（从第7个字符开始截取）
            // ↑ token.substring(7)：截取从索引7开始的字符串（去除"Bearer "）
            // ↑ "Bearer eyJhbGci..." → "eyJhbGci..."
        }
        
        // ↓ 步骤5：检查Token是否在黑名单（Redis）
        String blacklistKey = "jwt:blacklist:" + token;  // ← Redis黑名单键（格式：jwt:blacklist:Token）
        Boolean isBlacklisted = redisTemplate.hasKey(blacklistKey);  // ← 查询Redis是否存在黑名单键
        // ↑ redisTemplate.hasKey(key)：查询Redis是否存在key，返回Boolean
        
        if (isBlacklisted) {  // ← Token在黑名单（已注销）
            return buildErrorResponse(response, "Token已注销，请重新登录");  // ← 返回错误响应：Token已注销
        }
        
        // ↓ 步骤6：验证Token有效性（签名 + 过期）
        boolean valid = jwtUtil.validateToken(token);  // ← 验证Token
        // ↑ jwtUtil.validateToken(token)：验证签名 + 检查过期时间
        
        if (!valid) {  // ← Token无效（签名验证失败或已过期）
            return buildErrorResponse(response, "Token无效或已过期");  // ← 返回错误响应：Token无效
        }
        
        // ↓ 步骤7：解析Token获取用户信息
        Long userId = jwtUtil.getUserId(token);  // ← 从Token获取userId
        String username = jwtUtil.getUsername(token);  // ← 从Token获取username
        // ↑ jwtUtil.getUserId(token)：从Payload提取userId
        // ↑ jwtUtil.getUsername(token)：从Payload提取username
        
        // ↓ 步骤8：添加用户信息到Header（转发给业务服务）
        ServerHttpRequest newRequest = request.mutate()  // ← 修改请求对象（mutate()创建副本）
            .header("X-User-Id", String.valueOf(userId))  // ← 添加userId到Header
            .header("X-Username", username)  // ← 添加username到Header
            .build();  // ← 构建新的请求对象
        // ↑ request.mutate()：创建请求副本（修改Header）
        // ↑ .header(key, value)：添加Header字段
        // ↑ X-User-Id、X-Username：自定义Header，传递用户信息给业务服务
        
        // ↓ 步骤9：继续执行下一个过滤器（携带用户信息）
        ServerWebExchange newExchange = exchange.mutate()  // ← 修改exchange对象
            .request(newRequest)  // ← 设置新的请求对象（包含用户信息Header）
            .build();  // ← 构建新的exchange对象
        
        return chain.filter(newExchange);  // ← 继续执行过滤器链（携带用户信息）
        // ↑ chain.filter(newExchange)：继续执行下一个过滤器，传递新的exchange
    }

    /**
     * 构建错误响应（私有方法）
     * 
     * 作用：返回JSON错误响应（未登录、Token无效等）
     * 
     * @param response ServerHttpResponse（响应对象）
     * @param message 错误消息
     * @return Mono<Void>（响应式返回）
     */
    private Mono<Void> buildErrorResponse(ServerHttpResponse response, String message) {
        // ↓ 设置响应状态码（401 Unauthorized）
        response.setStatusCode(HttpStatus.UNAUTHORIZED);  // ← HTTP状态码：401未授权
        // ↑ HttpStatus.UNAUTHORIZED：HTTP 401状态码（未授权）
        
        // ↓ 设置响应类型（JSON）
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);  // ← 响应类型：application/json
        // ↑ MediaType.APPLICATION_JSON：JSON响应类型
        
        // ↓ 构建JSON响应体
        String responseBody = "{\"code\":401,\"message\":\"" + message + "\"}";  // ← JSON响应体
        // ↑ JSON格式：{"code":401, "message":"未登录，请先登录"}
        
        // ↓ 创建DataBuffer（响应数据缓冲区）
        DataBuffer buffer = response.bufferFactory().wrap(responseBody.getBytes(StandardCharsets.UTF_8));
        // ↑ response.bufferFactory()：获取缓冲区工厂
        // ↑ .wrap(bytes)：将byte数组包装为DataBuffer
        // ↑ responseBody.getBytes(StandardCharsets.UTF_8)：JSON字符串转byte数组（UTF-8编码）
        
        // ↓ 写入响应体并返回
        return response.writeWith(Mono.just(buffer));  // ← 写入响应体
        // ↑ Mono.just(buffer)：创建Mono对象（响应式编程）
        // ↑ response.writeWith(Mono)：写入响应体
    }

    /**
     * 过滤器顺序：设置过滤器执行顺序
     * 
     * 作用：JWT过滤器在其他过滤器之前执行（优先级高）
     * 
     * @return 顺序值（越小优先级越高）
     */
    @Override  // ← 实现Ordered接口方法
    public int getOrder() {
        return -100;  // ← 过滤器顺序：-100（优先级高）
        // ↑ Ordered.getOrder()：返回过滤器顺序值
        // ↑ 值越小优先级越高（-100优先级高于0）
        // ↑ JWT过滤器优先级高，在其他过滤器之前执行
    }
}
```

---

### 4.4 Token黑名单机制（Redis）

**黑名单作用**：用户注销登录后，Token加入黑名单，拒绝黑名单Token访问（防止Token被盗用）。

**黑名单实现**：
- **注销接口**：用户调用注销接口，Token加入Redis黑名单（键：`jwt:blacklist:Token`）
- **过滤器验证**：Gateway过滤器查询Redis黑名单，拒绝黑名单Token访问

**注销接口代码**：
```java
@PostMapping("/logout")
public R<Void> logout(@RequestHeader("Authorization") String token) {
    // ↓ 去除Token前缀"Bearer "
    if (token.startsWith("Bearer ")) {  // ← Token包含"Bearer "前缀
        token = token.substring(7);  // ← 去除前缀，提取纯Token
    }
    
    // ↓ 将Token加入Redis黑名单
    String blacklistKey = "jwt:blacklist:" + token;  // ← Redis黑名单键
    redisTemplate.opsForValue().set(blacklistKey, "1", 24, TimeUnit.HOURS);  // ← 设置黑名单（24小时过期）
    // ↑ redisTemplate.opsForValue().set(key, value, timeout, unit)：设置Redis键值
    // ↑ blacklistKey：黑名单键（jwt:blacklist:Token）
    // ↑ "1"：黑名单值（标记为黑名单）
    // ↑ 24, TimeUnit.HOURS：过期时间24小时（与Token过期时间一致）
    
    return R.ok();  // ← 返回成功响应
}
```

---

### 4.5 本章小结

**核心要点**：
- ✅ Gateway JWT过滤器：统一验证Token，拦截无效Token，添加用户信息到Header
- ✅ 过滤器流程：检查白名单 → 提取Token → 检查黑名单 → 验证Token → 解析用户信息 → 添加Header
- ✅ 白名单路径：/auth/login、/auth/register（无需Token验证）
- ✅ 黑名单机制：Token注销后加入Redis黑名单（键：`jwt:blacklist:Token`）
- ✅ 过滤器顺序：getOrder()返回-100（优先级高，在其他过滤器之前执行）

**下章预告**：第5章详细讲解BCrypt加密（密码加密、密码校验、盐值机制）

---

## 第5章 BCrypt加密

### 5.1 BCrypt是什么？（小白视角）

**小白类比**：银行密码加密（不可逆加密）

**BCrypt定义**：BCrypt是一种密码加密算法，基于Blowfish加密算法，专为密码存储设计。

**BCrypt特点**：
- **单向加密**：加密后不可逆（无法解密，只能校验）
- **加盐加密**：每次加密生成随机盐值（相同密码加密结果不同）
- **防破解**：加密速度慢（故意设计，防止暴力破解）

---

### 5.2 BCrypt加密原理

#### **BCrypt加密流程**：
```
BCrypt.hashpw(password, salt) → hashedPassword
```

**BCrypt加密步骤**：
1. 生成随机盐值（salt）：BCrypt.gensalt()
2. 使用盐值加密密码：BCrypt.hashpw(password, salt)
3. 输出加密密码（hashedPassword）：包含盐值和加密结果

---

#### **BCrypt校验流程**：
```
BCrypt.checkpw(password, hashedPassword) → true/false
```

**BCrypt校验步骤**：
1. 从加密密码提取盐值（hashedPassword前29个字符）
2. 使用盐值重新加密输入密码（password）
3. 对比加密结果是否匹配（true表示密码匹配）

---

### 5.3 BCrypt加密代码（项目代码）

**项目代码定位**：
- 文件：`sca-auth/src/main/java/com/zhengyu/sca/auth/controller/AuthController.java`

**BCrypt加密代码（注册接口）**：
```java
@PostMapping("/register")
public R<Void> register(@RequestBody RegisterDTO registerDTO) {
    // ↓ 步骤1：检查用户名是否存在
    User existUser = userService.findByUsername(registerDTO.getUsername());  // ← 查询用户
    if (existUser != null) {  // ← 用户名已存在
        return R.failed("用户名已存在");  // ← 返回错误响应
    }
    
    // ↓ 步骤2：生成随机盐值
    String salt = BCrypt.gensalt();  // ← 生成随机盐值（默认cost=10）
    // ↑ BCrypt.gensalt()：生成随机盐值（格式：$2a$10$N9qo8uLOickgx2ZMRZoMy...）
    // ↑ $2a$：BCrypt版本标识
    // ↑ $10$：cost参数（加密强度，10表示2^10次迭代）
    // ↑ N9qo8uLOickgx2ZMRZoMy...：随机盐值（22个字符）
    
    // ↓ 步骤3：使用盐值加密密码
    String hashedPassword = BCrypt.hashpw(registerDTO.getPassword(), salt);  // ← 加密密码
    // ↑ BCrypt.hashpw(password, salt)：使用salt加密password
    // ↑ 输出：$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq7H4j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j
    // ↑ 加密密码包含：版本标识 + cost参数 + 盐值 + 加密结果
    
    // ↓ 步骤4：创建用户对象（存储加密密码）
    User user = new User();  // ← 创建用户对象
    user.setUsername(registerDTO.getUsername());  // ← 设置用户名
    user.setPassword(hashedPassword);  // ← 设置加密密码（数据库存储加密密码，不存储明文密码）
    user.setStatus(1);  // ← 设置用户状态（1表示正常）
    
    // ↓ 步骤5：保存用户到数据库
    userService.save(user);  // ← 保存用户
    
    return R.ok();  // ← 返回成功响应
}
```

---

### 5.4 BCrypt校验代码（项目代码）

**BCrypt校验代码（登录接口）**：
```java
@PostMapping("/login")
public R<LoginVO> login(@RequestBody LoginDTO loginDTO) {
    // ↓ 步骤1：查询用户
    User user = userService.findByUsername(loginDTO.getUsername());  // ← 查询用户
    if (user == null) {  // ← 用户不存在
        return R.failed("用户不存在");  // ← 返回错误响应
    }
    
    // ↓ 步骤2：校验密码（BCrypt.checkpw）
    boolean passwordMatch = BCrypt.checkpw(loginDTO.getPassword(), user.getPassword());  // ← 校验密码
    // ↑ BCrypt.checkpw(明文密码, 加密密码)：校验密码是否匹配
    // ↑ loginDTO.getPassword()：用户输入的明文密码（如"123456")
    // ↑ user.getPassword()：数据库存储的加密密码（如"$2a$10$N9qo8uLOickgx2ZMRZoMy...")
    // ↑ 返回true表示密码匹配，false表示密码不匹配
    
    if (!passwordMatch) {  // ← 密码不匹配
        return R.failed("密码错误");  // ← 返回错误响应
    }
    
    // ↓ 步骤3：生成JWT Token
    String token = jwtUtil.createToken(user.getId(), user.getUsername());  // ← 生成Token
    
    return R.ok(new LoginVO(token));  // ← 返回Token
}
```

---

### 5.5 BCrypt盐值机制

**盐值作用**：防止相同密码加密结果相同（彩虹表攻击）。

**彩虹表攻击**：
- **问题**：如果相同密码加密结果相同（如"123456" → "$2a$10$ABC..."），攻击者可以预先计算常见密码的加密结果（彩虹表），对比加密密码破解。
- **解决**：BCrypt每次加密生成随机盐值，相同密码加密结果不同（防止彩虹表攻击）。

**盐值示例**：
```java
String password = "123456";  // ← 相同密码

// ↓ 第一次加密（随机盐值）
String salt1 = BCrypt.gensalt();  // ← 生成随机盐值1（如$2a$10$N9qo8uLOickgx2ZMRZoMy...）
String hashedPassword1 = BCrypt.hashpw(password, salt1);  // ← 加密结果1
// ↑ 输出：$2a$10$N9qo8uLOickgx2ZMRZoMy.Mrq7H4j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j

// ↓ 第二次加密（随机盐值）
String salt2 = BCrypt.gensalt();  // ← 生成随机盐值2（如$2a$10$I4qo8uLOickgx2ZMRZoMy...）
String hashedPassword2 = BCrypt.hashpw(password, salt2);  // ← 加密结果2
// ↑ 输出：$2a$10$I4qo8uLOickgx2ZMRZoMy.Mrq7H4j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j5j

// ↑ 两次加密结果不同（盐值不同），防止彩虹表攻击
```

---

### 5.6 BCrypt安全性

#### **安全特性1：单向加密**

**特点**：BCrypt加密不可逆（无法解密）。

**优势**：即使数据库泄露，攻击者也无法解密密码（只能暴力破解）。

---

#### **安全特性2：加盐加密**

**特点**：每次加密生成随机盐值（相同密码加密结果不同）。

**优势**：防止彩虹表攻击（预先计算常见密码加密结果的破解方式）。

---

#### **安全特性3：慢速加密**

**特点**：BCrypt加密速度慢（cost参数控制加密迭代次数）。

**优势**：防止暴力破解（攻击者尝试大量密码，加密速度慢增加破解成本）。

**cost参数**：
- **cost=10**：默认值，2^10=1024次迭代（加密时间约100ms）
- **cost=12**：2^12=4096次迭代（加密时间约400ms，更安全）
- **cost=14**：2^14=16384次迭代（加密时间约1.6秒，最安全）

---

### 5.7 本章小结

**核心要点**：
- ✅ BCrypt定义：密码加密算法，单向加密、加盐加密、慢速加密
- ✅ BCrypt加密：gensalt()生成盐值、hashpw(password, salt)加密密码
- ✅ BCrypt校验：checkpw(password, hashedPassword)校验密码
- ✅ 盐值机制：每次加密随机盐值，相同密码加密结果不同（防止彩虹表攻击）
- ✅ 安全特性：单向加密（不可逆）、加盐加密（防彩虹表）、慢速加密（防暴力破解）

---

## 全文总结

### 核心知识回顾

通过5章学习，你掌握了JWT认证完整流程：

| 章节 | 学习重点 | 项目中应用 |
|------|---------|-----------|
| **第1章 认证方案演进** | Session vs JWT对比 | 项目选择JWT（微服务架构） |
| **第2章 JWT原理与结构** | Header/Payload/Signature详解 | 理解Token三部分含义 |
| **第3章 JWT生成与校验** | JwtUtil工具类、AuthController | sca-auth生成Token |
| **第4章 安全过滤器** | Gateway JWT过滤器、黑名单机制 | sca-gateway验证Token |
| **第5章 BCrypt加密** | gensalt/hashpw/checkpw | AuthController加密密码 |

---

### 项目代码主线

**认证流程完整链路**：
```
1. 用户登录 → AuthController.login()
2. 验证密码 → BCrypt.checkpw()
3. 生成Token → JwtUtil.createToken()
4. 返回Token → LoginVO(token)
5. 前端携带Token → Authorization Header
6. Gateway过滤器 → JwtAuthFilter.filter()
7. 验证Token → JwtUtil.validateToken()
8. 解析用户信息 → JwtUtil.getUserId/getUsername()
9. 添加用户信息到Header → X-User-Id、X-Username
10. 业务服务获取用户信息 → @RequestHeader("X-User-Id")
```

---

### 下一步学习建议

- **实战练习**：打开项目代码，搜索JWT关键字，理解认证流程
- **调试技巧**：使用Chrome DevTools查看Authorization Header
- **扩展学习**：学习OAuth2授权模式、Spring Security框架

---

**文档结束**

> 作者：Senior Developer（高级开发工程师）
> 
> 项目：sca-sale-demo（Java微服务商城系统）
> 
> 文档版本：v1.0
> 
> 最后更新：2026-06-30