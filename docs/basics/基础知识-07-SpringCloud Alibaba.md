# 基础知识-07-SpringCloud Alibaba

> **学习目标**：理解微服务架构核心原理，掌握SpringCloud Alibaba组件用法，理解项目中Gateway网关和Feign远程调用代码
> 
> **前置知识**：第1册Java现代基础、第2册SpringBoot核心、第6册Nacos注册配置
> 
> **预计学习时间**：2天（第5-6天，第一阶段核心知识）
> 
> **对应项目代码**：sca-gateway（网关服务）、sca-api（Feign接口）、所有微服务间的远程调用

---

## 第1章 微服务架构概述

### 1.1 什么是微服务架构？（小白视角）

**小白类比**：从"全能巨人"到"专业团队"

**单体架构（全能巨人）**：
```
想象一个公司只有1个员工"张三"，张三负责：
- 财务（记账、报税）
- 销售（接单、签合同）
- 生产（制造产品）
- 后勤（打扫卫生、采购）

问题：
1. 张三生病 → 整个公司停运（单点故障）
2. 销售订单暴增 → 张三忙不过来（性能瓶颈）
3. 财务流程修改 → 影响销售和生产（耦合度高）
4. 张三工资10万 → 成本高（资源浪费）
```

**微服务架构（专业团队）**：
```
想象一个公司有4个专业团队：
- 财务团队（专人记账、报税）
- 销售团队（专人接单、签合同）
- 生产团队（专人制造产品）
- 后勤团队（专人打扫卫生、采购）

优势：
1. 销售团队生病 → 其他团队继续工作（故障隔离）
2. 销售订单暴增 → 只需增加销售团队人手（弹性扩展）
3. 财务流程修改 → 不影响销售和生产（独立部署）
4. 每个团队工资2万 → 成本低（按需分配）
```

**对比结论**：
- 单体架构：1个巨人包揽所有，风险集中，扩展困难
- 微服务架构：多个专业团队分工协作，风险分散，弹性扩展

---

### 1.2 架构演进历程

#### **演进时间轴**

```mermaid
timeline
    title 应用架构演进历程（2000-2020）
    
    section 单体架构时代（2000-2010）
        2000 : JSP/Servlet时代<br/>（一个Web应用包揽所有）
        2005 : Spring/Struts时代<br/>（MVC分层，但仍是单体）
    
    section SOA架构时代（2010-2015）
        2010 : Dubbo/WebService<br/>（服务拆分，但重量级）
        2013 : ESB企业服务总线<br/>（中心化调度，复杂）
    
    section 微服务架构时代（2015-2020）
        2015 : SpringCloud Netflix<br/>（微服务标准方案）
        2018 : SpringCloud Alibaba<br/>（国内主流方案）
```

---

#### **三个阶段对比表**

| 维度 | 单体架构 | SOA架构 | 微服务架构 |
|------|---------|---------|------------|
| **应用结构** | 1个应用包揽所有 | 多个大服务（粗粒度） | 多个小服务（细粒度） |
| **部署方式** | 整体部署（停机重启） | 服务独立部署 | 服务独立部署 + 容器化 |
| **扩展方式** | 整体扩展（复制整个应用） | 服务扩展（复制大服务） | 服务扩展（复制小服务） |
| **通信方式** | 方法调用（进程内） | ESB总线（重量级） | HTTP/REST（轻量级） |
| **数据存储** | 共享数据库 | 共享数据库 | 独立数据库（每个服务） |
| **故障影响** | 全局故障（1个故障全停） | 局部故障（ESB故障全停） | 隔离故障（只影响故障服务） |
| **团队规模** | 小团队（5-10人） | 中团队（20-50人） | 大团队（50-100人） |
| **适用场景** | 小型项目、初创企业 | 中型企业、遗留系统 | 大型项目、互联网公司 |

---

### 1.3 微服务核心概念

#### **概念1：服务拆分**

**定义**：将单体应用拆分成多个独立的小服务，每个服务专注一个业务领域

**原则**：
- **单一职责**：每个服务只做一件事（如商品服务只负责商品管理）
- **独立团队**：每个服务由独立团队维护（2-5人）
- **独立数据**：每个服务有独立数据库（避免数据耦合）

**项目实例**：
```
sca-sale-demo项目拆分成5个微服务：

1. sca-gateway（网关服务）→ 路由转发、统一鉴权
2. sca-auth（认证服务）→ 登录认证、JWT生成
3. sca-system（系统服务）→ 用户/角色/菜单/部门管理
4. sca-product（商品服务）→ 商品CRUD、上下架
5. sca-inventory（库存服务）→ 入库/出库、库存校验

每个服务：
- 独立端口（8000、8001、8002、8003、8004）
- 独立数据库（sca_system、sca_product、sca_inventory）
- 独立团队维护（虽然你是1人，但概念上独立）
```

---

#### **概念2：服务通信**

**定义**：微服务之间通过网络进行通信（HTTP/REST或RPC）

**通信方式对比**：

| 方式 | 协议 | 性能 | 示例 | 适用场景 |
|------|------|------|------|---------|
| **REST API** | HTTP/JSON | 低 | `http://product-service/products` | 外部调用、跨平台 |
| **RPC** | TCP/二进制 | 高 | Dubbo协议 | 内部调用、高性能 |
| **Feign** | HTTP/声明式 | 中 | `@FeignClient` | SpringCloud推荐 |
| **GraphQL** | HTTP/JSON | 中 | 查询语言 | 复杂查询场景 |

**项目实例**（Feign远程调用）：
```java
// ↓ 项目中的Feign远程调用（sca-product服务调用sca-inventory服务）
@FeignClient(name = "sca-inventory", fallbackFactory = InventoryFeignClientFallback.class)
// ↑ @FeignClient：声明式Feign客户端注解
// - name = "sca-inventory"：指定要调用的服务名（从Nacos发现服务地址）
// - fallbackFactory = ...：降级工厂（服务调用失败时执行降级逻辑）
public interface InventoryFeignClient {
    
    @GetMapping("/inventory/check")
    // ↑ @GetMapping：定义HTTP GET请求路径（调用inventory服务的/inventory/check接口）
    Result<Boolean> checkInventory(@RequestParam("productId") Long productId, @RequestParam("quantity") Integer quantity);
    // ↑ @RequestParam：传递查询参数productId和quantity
    // ↑ Result<Boolean>：返回库存校验结果（true有库存，false无库存）
}

// ↓ Feign调用示例（ProductServiceImpl中调用）
Boolean hasInventory = inventoryFeignClient.checkInventory(productId, 100);
// ↑ inventoryFeignClient.checkInventory()：Feign自动发起HTTP请求到sca-inventory服务
// ↑ 底层流程：
//   1. Feign从Nacos查询sca-inventory服务地址（如192.168.1.100:8004）
//   2. Feign发起HTTP GET请求：http://192.168.1.100:8004/inventory/check?productId=123&quantity=100
//   3. sca-inventory服务接收请求，执行库存校验逻辑
//   4. 返回结果true或false
```

---

#### **概念3：服务注册发现**

**定义**：服务启动时自动注册到注册中心，其他服务从注册中心发现服务地址

**作用**：
- **动态服务地址**：服务IP/端口变化时自动更新（无需手工修改配置）
- **健康检查**：注册中心自动检测服务健康状态（故障服务自动剔除）
- **负载均衡**：多个服务实例时自动分配请求（避免单实例过载）

**项目实例**（Nacos注册发现）：
```
服务注册流程：

1. sca-product服务启动
   ↓ 应用启动时，@EnableDiscoveryClient注解触发注册逻辑
   ↓ bootstrap.yml配置：spring.cloud.nacos.discovery.server-addr=127.0.0.1:8848
   ↓ 自动向Nacos发送注册请求：POST http://127.0.0.1:8848/nacos/v1/ns/instance
   ↓ 注册信息：服务名sca-product、IP192.168.1.100、端口8003、权重1.0
   
2. Nacos存储服务信息
   ↓ Nacos维护服务列表：sca-product → [{IP: 192.168.1.100, Port: 8003}]
   ↓ Nacos定期健康检查（每5秒发送心跳）
   
3. sca-inventory服务发现sca-product
   ↓ Feign发起调用时，从Nacos查询sca-product服务地址
   ↓ Nacos返回：sca-product可用实例列表[{IP: 192.168.1.100, Port: 8003}]
   ↓ Feign选择一个实例发起HTTP请求：http://192.168.1.100:8003/products/123
   
4. 服务地址动态更新
   ↓ 如果sca-product服务重启，IP变为192.168.1.101
   ↓ sca-product自动向Nacos重新注册新IP
   ↓ Nacos更新服务列表：sca-product → [{IP: 192.168.1.101, Port: 8003}]
   ↓ 下次Feign调用时，自动使用新IP，无需手工修改配置
```

---

#### **概念4：服务网关**

**定义**：统一入口，所有外部请求先经过网关，网关负责路由转发、鉴权、限流等

**作用**：
- **统一路由**：外部请求统一入口（如http://gateway:8000/products → 内部http://product-service:8003/products）
- **统一鉴权**：网关统一校验JWT Token（避免每个服务重复鉴权逻辑）
- **统一限流**：网关限制请求频率（避免服务过载）
- **统一日志**：网关记录所有请求日志（便于问题排查）

**项目实例**（Gateway网关）：
```
外部请求流程：

1. 用户浏览器发起请求
   ↓ GET http://gateway:8000/api/products/123
   ↓ 用户不知道内部服务地址（只知道网关地址）
   
2. Gateway网关接收请求
   ↓ Gateway解析请求路径：/api/products/123
   ↓ Gateway匹配路由规则（bootstrap.yml配置）
   ↓ 路由规则：
      - id: product-service
      - uri: lb://sca-product  ← lb表示负载均衡，从Nacos发现sca-product服务
      - predicates: Path=/api/products/**  ← 匹配/api/products/**路径的请求
      - filters: StripPrefix=1  ← 去掉/api前缀
   
3. Gateway转发请求到内部服务
   ↓ Gateway从Nacos发现sca-product服务地址（如192.168.1.100:8003）
   ↓ Gateway转发请求：GET http://192.168.1.100:8003/products/123
   ↓ 注意：去掉了/api前缀（原路径/api/products/123 → /products/123）
   
4. sca-product服务处理请求
   ↓ ProductController接收请求：@GetMapping("/products/{id}")
   ↓ 返回商品信息JSON
   
5. Gateway返回响应给用户
   ↓ Gateway接收sca-product响应
   ↓ Gateway返回响应给用户浏览器
```

---

#### **概念5：分布式事务**

**定义**：跨多个服务的业务操作需要保证数据一致性（要么全部成功，要么全部失败）

**问题场景**：
```
下单场景（涉及3个服务）：
1. 商品服务：扣减库存
2. 订单服务：创建订单
3. 支付服务：扣减余额

问题：
- 如果商品服务扣库存成功 → 订单服务创建订单失败 → 数据不一致（库存扣了但订单没创建）
- 传统事务（数据库事务）只能保证单个服务的数据一致性
- 分布式环境下，多个服务的数据库独立，无法用传统事务保证一致性

解决方案：
- Seata分布式事务框架（AT模式/TCC模式）
- 项目中暂未使用Seata，但这是微服务架构必须理解的概念
```

---

### 1.4 微服务优势与挑战

#### **优势**

| 优势 | 说明 | 项目实例 |
|------|------|---------|
| **故障隔离** | 单个服务故障不影响其他服务 | sca-inventory服务崩溃 → sca-product服务继续运行 |
| **弹性扩展** | 按需扩展单个服务（避免整体扩展） | 商品订单暴增 → 只扩展sca-product服务（增加实例数） |
| **独立部署** | 修改单个服务不影响其他服务 | 修改商品服务代码 → 只重启sca-product（其他服务不停） |
| **团队协作** | 多团队并行开发（避免代码冲突） | 商品团队和库存团队各自维护代码（Git仓库独立） |
| **技术多样** | 不同服务可用不同技术栈 | sca-product用SpringBoot → 其他服务可用Go/Python |

---

#### **挑战**

| 挑战 | 说明 | 解决方案 |
|------|------|---------|
| **服务通信复杂** | 远程调用比进程内调用复杂（网络延迟、超时、失败） | Feign声明式调用 + 降级熔断 |
| **数据一致性难** | 分布式事务比本地事务复杂（跨库事务协调） | Seata分布式事务框架 |
| **运维复杂度高** | 监控、日志、问题排查跨多个服务 | 分布式链路追踪（Sleuth+Zipkin） |
| **测试复杂度高** | 集成测试需要多个服务协同 | Mock服务 + 契约测试 |
| **部署复杂度高** | 多个服务独立部署（环境管理复杂） | Docker容器化 + Kubernetes编排 |

---

### 1.5 本章小结

**核心要点**：
- ✅ 微服务架构：多个小服务分工协作，每个服务专注单一职责
- ✅ 架构演进：单体架构 → SOA架构 → 微服务架构（逐步解耦）
- ✅ 核心概念：服务拆分、服务通信、服务注册发现、服务网关、分布式事务
- ✅ 优势：故障隔离、弹性扩展、独立部署、团队协作
- ✅ 挑战：通信复杂、数据一致性、运维复杂、测试复杂、部署复杂

**下章预告**：第2章详细讲解服务发现集成（Nacos Discovery、负载均衡策略、服务调用流程）

---

## 第2章 服务发现集成

### 2.1 服务发现是什么？（小白视角）

**小白类比**：从"手工通信录"到"智能通讯录"

**手工通信录（硬编码服务地址）**：
```java
// ❌ 硬编码服务地址（传统方式）
String productServiceUrl = "http://192.168.1.100:8003";  // ← 手工配置商品服务地址
String inventoryServiceUrl = "http://192.168.1.101:8004";  // ← 手工配置库存服务地址

// 问题1：服务地址变化时需修改代码
// 如果商品服务IP变为192.168.1.102，必须修改代码重新部署

// 问题2：多个实例时无法负载均衡
// 如果商品服务有3个实例（8003、8004、8005），无法自动分配请求

// 问题3：服务故障时无法自动剔除
// 如果192.168.1.100:8003故障，请求仍然发送到故障地址，导致调用失败
```

**智能通讯录（服务发现）**：
```java
// ✅ 服务发现方式（自动获取服务地址）
@Autowired
private DiscoveryClient discoveryClient;  // ← SpringCloud提供的服务发现客户端

// 动态获取商品服务地址
List<ServiceInstance> instances = discoveryClient.getInstances("sca-product");
// ↑ discoveryClient.getInstances("sca-product")：从Nacos查询sca-product服务实例列表
// ↑ 返回实例列表：[{IP:192.168.1.100, Port:8003}, {IP:192.168.1.101, Port:8003}, ...]

ServiceInstance instance = instances.get(0);  // ← 选择一个实例（简单负载均衡）
String productServiceUrl = "http://" + instance.getHost() + ":" + instance.getPort();
// ↑ 动态拼接服务地址：http://192.168.1.100:8003

// 优势1：服务地址变化时自动更新
// 如果商品服务IP变化，Nacos自动更新，下次查询自动获取新地址

// 优势2：多个实例时自动负载均衡
// discoveryClient返回多个实例，可以选择不同实例发起请求

// 优势3：服务故障时自动剔除
// Nacos健康检查发现故障实例，自动剔除，不会返回故障地址
```

**对比结论**：
- 硬编码：手工配置服务地址，维护困难，无法弹性扩展
- 服务发现：自动获取服务地址，动态更新，自动负载均衡，自动健康检查

---

### 2.2 Nacos Discovery集成

#### **2.2.1 Maven依赖**

**项目代码定位**：
- 文件：所有微服务的 `pom.xml`（如sca-product/pom.xml）

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-product/`
3. 双击 `pom.xml` 文件
4. 按 `Ctrl + F` 搜索 `nacos-discovery` 关键字
5. 查看Nacos Discovery依赖配置

**项目代码片段**：
```xml
<!-- ↓ Nacos Discovery服务发现依赖 -->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <!-- ↑ groupId：com.alibaba.cloud（阿里云SpringCloud Alibaba组件） -->
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    <!-- ↑ artifactId：spring-cloud-starter-alibaba-nacos-discovery（Nacos服务发现Starter） -->
    <!-- ↑ Starter作用：自动配置Nacos服务注册发现功能，无需手工编写注册代码 -->
    <version>2021.0.5.0</version>
    <!-- ↑ version：2021.0.5.0（与SpringCloud Alibaba版本一致） -->
    <!-- ↑ 版本兼容：SpringBoot 2.7.18 + SpringCloud 2021.0.8 + SpringCloud Alibaba 2021.0.5.0 -->
</dependency>

<!-- ↓ SpringCloud Alibaba版本管理（父pom.xml） -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-alibaba-dependencies</artifactId>
            <version>2021.0.5.0</version>
            <!-- ↑ 版本管理：统一管理SpringCloud Alibaba所有组件版本 -->
            <!-- ↑ 避免版本冲突：所有微服务使用相同版本 -->
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

#### **2.2.2 配置文件**

**项目代码定位**：
- 文件：所有微服务的 `bootstrap.yml`（如sca-product/src/main/resources/bootstrap.yml）

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-product/src/main/resources/`
3. 双击 `bootstrap.yml` 文件
4. 查看Nacos Discovery配置

**项目代码片段**：
```yaml
# ↓ Nacos服务发现配置（bootstrap.yml）
spring:
  application:
    name: sca-product  # ← 服务名称（注册到Nacos的服务名，Feign调用时使用此名称）
    # ↑ spring.application.name：服务标识，必须唯一
    # ↑ Feign调用时通过此名称发现服务地址：@FeignClient(name = "sca-product")
  
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848  # ← Nacos服务器地址（注册中心地址）
        # ↑ server-addr：Nacos注册中心地址（本机Nacos：127.0.0.1:8848）
        # ↑ 服务启动时向此地址发送注册请求
        
        namespace: public  # ← 命名空间（服务隔离，默认public命名空间）
        # ↑ namespace：多环境隔离（dev命名空间用于开发，prod命名空间用于生产）
        # ↑ 不同命名空间的服务无法互相发现（隔离环境）
        
        group: DEFAULT_GROUP  # ← 分组（服务分组，默认DEFAULT_GROUP）
        # ↑ group：同一命名空间内，不同分组的服务可以隔离（如订单组、库存组）
        
        weight: 1.0  # ← 权重（负载均衡权重，默认1.0）
        # ↑ weight：权重越高，负载均衡时选择概率越大
        # ↑ 如weight=2.0的服务被选择的概率是weight=1.0的2倍
        
        metadata:
          version: 1.0  # ← 元数据（自定义服务信息）
          # ↑ metadata：自定义服务信息，可用于灰度发布、版本管理等
          # ↑ 如version=1.0和version=2.0可以区分不同版本的服务

# ↓ 服务端口配置（application.yml）
server:
  port: 8003  # ← 服务端口（商品服务端口8003）
  # ↑ server.port：服务监听端口，外部请求通过此端口访问服务
  # ↑ 注册到Nacos时，Nacos记录此端口信息
```

---

#### **2.2.3 启动类注解**

**项目代码定位**：
- 文件：所有微服务的启动类（如sca-product/src/main/java/com/zhengyu/sca/product/ProductApplication.java）

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-product/src/main/java/com/zhengyu/sca/product/`
3. 双击 `ProductApplication.java` 文件
4. 查看@EnableDiscoveryClient注解

**项目代码片段**：
```java
package com.zhengyu.sca.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.alibaba.cloud.annotation.EnableDiscoveryClient;
// ↑ import：导入EnableDiscoveryClient注解（Nacos服务发现注解）

@SpringBootApplication
// ↑ @SpringBootApplication：SpringBoot启动类注解（自动配置、组件扫描）
@EnableDiscoveryClient
// ↑ @EnableDiscoveryClient：启用服务发现功能（服务启动时自动注册到Nacos）
// ↑ 注解作用：
//   1. 服务启动时，自动向Nacos发送注册请求（POST /nacos/v1/ns/instance）
//   2. 注册信息包含：服务名sca-product、IP地址、端口8003、权重1.0、元数据
//   3. 定期发送心跳（每5秒），保持注册状态
//   4. 服务关闭时，自动向Nacos发送注销请求（DELETE /nacos/v1/ns/instance）
public class ProductApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ProductApplication.class, args);
        // ↑ SpringApplication.run()：启动SpringBoot应用
        // ↑ 启动流程：
        //   1. 创建ApplicationContext容器
        //   2. 自动配置（扫描@SpringBootApplication、@EnableDiscoveryClient等注解）
        //   3. 启动内嵌Tomcat（监听8003端口）
        //   4. 触发Nacos服务注册逻辑（@EnableDiscoveryClient触发）
        //   5. 向Nacos发送注册请求，注册成功后服务可用
    }
}
```

---

### 2.3 服务调用流程详解

#### **完整调用流程（Mermaid图）**

```mermaid
sequenceDiagram
    autonumber
    
    participant User as 用户浏览器
    participant Gateway as Gateway网关<br/>端口8000
    participant Nacos as Nacos注册中心<br/>端口8848
    participant Product as 商品服务<br/>端口8003
    participant Inventory as 库存服务<br/>端口8004
    
    Note over User, Gateway: 第1步：用户请求商品详情
    User->>Gateway: GET /api/products/123
    
    Note over Gateway, Nacos: 第2步：Gateway查询服务地址
    Gateway->>Nacos: 查询sca-product服务实例列表<br/>GET /nacos/v1/ns/instance/list?serviceName=sca-product
    Nacos-->>Gateway: 返回实例列表<br/>[{IP:192.168.1.100, Port:8003}]
    
    Note over Gateway, Product: 第3步：Gateway转发请求到商品服务
    Gateway->>Product: GET /products/123<br/>http://192.168.1.100:8003/products/123
    
    Note over Product, Nacos: 第4步：商品服务查询库存服务地址
    Product->>Nacos: 查询sca-inventory服务实例列表<br/>GET /nacos/v1/ns/instance/list?serviceName=sca-inventory
    Nacos-->>Product: 返回实例列表<br/>[{IP:192.168.1.101, Port:8004}]
    
    Note over Product, Inventory: 第5步：商品服务调用库存服务（Feign）
    Product->>Inventory: GET /inventory/check?productId=123&quantity=100<br/>http://192.168.1.101:8004/inventory/check
    
    Note over Inventory, Product: 第6步：库存服务返回库存校验结果
    Inventory-->>Product: 返回true（有库存）
    
    Note over Product, Gateway: 第7步：商品服务返回商品详情
    Product-->>Gateway: 返回商品JSON<br/>{id:123, name:"iPhone", price:5000, hasStock:true}
    
    Note over Gateway, User: 第8步：Gateway返回响应给用户
    Gateway-->>User: 返回商品JSON<br/>{id:123, name:"iPhone", price:5000, hasStock:true}
```

---

#### **流程步骤详解**

**步骤1：用户请求商品详情**
```
用户浏览器发起请求：
- URL：http://gateway:8000/api/products/123
- 方法：GET
- 说明：用户只知道Gateway网关地址（不知道内部服务地址）
```

---

**步骤2：Gateway查询服务地址**
```java
// Gateway内部逻辑（GatewayController）
@Autowired
private DiscoveryClient discoveryClient;  // ← 服务发现客户端

// 查询sca-product服务实例列表
List<ServiceInstance> instances = discoveryClient.getInstances("sca-product");
// ↑ discoveryClient.getInstances("sca-product")：调用Nacos API查询服务实例
// ↑ 底层HTTP请求：GET http://127.0.0.1:8848/nacos/v1/ns/instance/list?serviceName=sca-product
// ↑ Nacos返回JSON：
// {
//   "hosts": [
//     {"ip": "192.168.1.100", "port": 8003, "weight": 1.0, "healthy": true}
//   ]
// }
// ↑ discoveryClient解析JSON，返回ServiceInstance对象列表

// 选择一个实例（负载均衡）
ServiceInstance instance = instances.get(0);  // ← 简单选择第一个实例
// ↑ 实际负载均衡：Ribbon负载均衡器自动选择实例（根据权重、轮询等策略）
```

---

**步骤3：Gateway转发请求到商品服务**
```
Gateway转发逻辑：
- 原请求：GET /api/products/123
- 路由规则：Path=/api/products/** → uri=lb://sca-product
- 转发请求：GET http://192.168.1.100:8003/products/123
- 注意：去掉了/api前缀（StripPrefix=1过滤器）

Gateway过滤器链：
1. JWT Token校验过滤器（校验用户身份）
2. StripPrefix过滤器（去掉/api前缀）
3. 负载均衡过滤器（从Nacos选择实例）
4. 转发过滤器（发起HTTP请求到内部服务）
```

---

**步骤4：商品服务查询库存服务地址**
```java
// ProductServiceImpl内部逻辑（Feign调用）
@Autowired
private InventoryFeignClient inventoryFeignClient;  // ← Feign客户端注入

// Feign调用库存服务
Boolean hasInventory = inventoryFeignClient.checkInventory(productId, 100);
// ↑ inventoryFeignClient.checkInventory()：Feign发起HTTP调用
// ↑ Feign底层流程：
//   1. 解析Feign客户端注解：@FeignClient(name = "sca-inventory")
//   2. 从Nacos查询sca-inventory服务实例：GET http://127.0.0.1:8848/nacos/v1/ns/instance/list?serviceName=sca-inventory
//   3. Nacos返回实例：[{IP:192.168.1.101, Port:8004}]
//   4. Ribbon负载均衡选择实例：192.168.1.101:8004
//   5. Feign发起HTTP请求：GET http://192.168.1.101:8004/inventory/check?productId=123&quantity=100
```

---

**步骤5：商品服务调用库存服务**
```java
// InventoryController接收请求
@GetMapping("/inventory/check")
// ↑ @GetMapping：映射HTTP GET请求路径/inventory/check
public Result<Boolean> checkInventory(@RequestParam("productId") Long productId, @RequestParam("quantity") Integer quantity) {
    // ↑ @RequestParam：接收查询参数productId和quantity
    
    // 库存校验逻辑
    Boolean hasStock = inventoryService.checkStock(productId, quantity);
    // ↑ inventoryService.checkStock()：调用库存Service校验库存
    // ↑ 查询数据库：SELECT quantity FROM inventory WHERE product_id = 123
    // ↑ 判断库存：quantity >= 100返回true，否则返回false
    
    return Result.success(hasStock);
    // ↑ 返回结果：{code:200, data:true, message:"成功"}
}
```

---

**步骤6-8：返回响应**
```
库存服务返回 → 商品服务返回 → Gateway返回 → 用户浏览器接收

响应数据流转：
1. Inventory返回：{code:200, data:true, message:"有库存"}
2. Product接收并组装商品详情：{id:123, name:"iPhone", price:5000, hasStock:true}
3. Product返回：{id:123, name:"iPhone", price:5000, hasStock:true}
4. Gateway返回：{id:123, name:"iPhone", price:5000, hasStock:true}
5. 用户浏览器接收JSON，渲染商品详情页面
```

---

### 2.4 负载均衡策略

#### **Ribbon负载均衡器**

**定义**：SpringCloud Ribbon是客户端负载均衡器，集成在Feign中，自动选择服务实例

**负载均衡策略表格**：

| 策略名称 | 类名 | 算法说明 | 适用场景 |
|---------|------|---------|---------|
| **轮询** | RoundRobinRule | 按顺序循环选择实例（1→2→3→1→2→3） | 默认策略，适用于实例性能相近 |
| **随机** | RandomRule | 随机选择实例 | 适用于实例性能相近 |
| **权重** | WeightedResponseTimeRule | 根据响应时间动态分配权重（响应快权重高） | 适用于实例性能差异大 |
| **最少并发** | BestAvailableRule | 选择并发请求最少的实例 | 适用于高并发场景 |
| **重试** | RetryRule | 先轮询，失败时重试其他实例 | 适用于服务不稳定场景 |
| **一致性哈希** | HashBasedRule | 根据请求参数哈希值选择实例（同一参数总是选择同一实例） | 适用于有状态服务 |

---

#### **项目中的负载均衡（默认轮询）**

**项目配置**：
```yaml
# ↓ 负载均衡配置（application.yml）
spring:
  cloud:
    loadbalancer:
      ribbon:
        enabled: true  # ← 启用Ribbon负载均衡器（默认启用）
        # ↑ Ribbon自动集成在Feign中，Feign调用时自动使用Ribbon负载均衡

# ↓ Ribbon策略配置（可选，不配置则默认轮询）
sca-product:  # ← 服务名（针对sca-product服务的负载均衡策略）
  ribbon:
    NFLoadBalancerRuleClassName: com.netflix.loadbalancer.RoundRobinRule
    # ↑ NFLoadBalancerRuleClassName：指定负载均衡策略类名
    # ↑ RoundRobinRule：轮询策略（默认策略，可不配置）
    # ↑ 其他策略示例：
    #   - RandomRule：随机策略
    #   - WeightedResponseTimeRule：权重策略
```

---

**负载均衡示例**：
```
假设sca-product服务有3个实例：
- 实例1：192.168.1.100:8003（权重1.0）
- 实例2：192.168.1.101:8003（权重1.0）
- 实例3：192.168.1.102:8003（权重1.0）

轮询策略选择顺序：
1. 第1次请求 → 选择实例1（192.168.1.100:8003）
2. 第2次请求 → 选择实例2（192.168.1.101:8003）
3. 第3次请求 → 选择实例3（192.168.1.102:8003）
4. 第4次请求 → 选择实例1（192.168.1.100:8003）
5. 循环往复...

随机策略选择顺序：
1. 第1次请求 → 随机选择实例2（192.168.1.101:8003）
2. 第2次请求 → 随机选择实例1（192.168.1.100:8003）
3. 第3次请求 → 随机选择实例3（192.168.1.102:8003）
4. 每次随机选择，无规律

权重策略选择顺序：
- 实例1权重1.0 → 选择概率33.3%
- 实例2权重2.0 → 选择概率66.7%
- 实例3权重1.0 → 选择概率33.3%
- 权重越高，被选择概率越大
```

---

### 2.5 本章小结

**核心要点**：
- ✅ 服务发现：自动获取服务地址，动态更新，自动负载均衡，自动健康检查
- ✅ Nacos Discovery集成：Maven依赖 + bootstrap.yml配置 + @EnableDiscoveryClient注解
- ✅ 服务调用流程：Gateway → Nacos查询 → 转发 → Feign → Nacos查询 → 转发 → 返回
- ✅ 负载均衡策略：轮询（默认）、随机、权重、最少并发、重试、一致性哈希

**下章预告**：第3章详细讲解Feign远程调用（@FeignClient、接口定义、降级工厂）

---

## 第3章 Feign远程调用 ⭐核心章节

### 3.1 Feign是什么？（小白视角）

**小白类比**：从"手工打电话"到"自动拨号"

**手工打电话（传统HTTP调用）**：
```java
// ❌ 传统HTTP调用方式（手工发起HTTP请求）
String url = "http://192.168.1.101:8004/inventory/check?productId=123&quantity=100";
// ↑ 手工拼接URL地址（服务地址 + 请求路径 + 参数）

// 使用HttpClient发起请求
HttpClient client = HttpClient.newHttpClient();
HttpRequest request = HttpRequest.newBuilder()
    .uri(URI.create(url))  // ← 指定请求URL
    .GET()  // ← 指定GET方法
    .build();

HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
// ↑ client.send()：发起HTTP请求，等待响应
// ↑ 问题：需要手工处理网络超时、异常、重试等逻辑

String body = response.body();
// ↑ response.body()：获取响应体（JSON字符串）
Boolean hasStock = JSON.parseObject(body, Result.class).getData();
// ↑ JSON.parseObject()：手工解析JSON字符串为Java对象

// 问题：
// 1. URL手工拼接（容易拼写错误）
// 2. 需要手工处理网络异常（超时、连接失败、重试）
// 3. 需要手工解析JSON响应（代码冗长）
// 4. 调用逻辑分散在多处（维护困难）
```

**自动拨号（Feign声明式调用）**：
```java
// ✅ Feign声明式调用方式（像调用本地方法一样调用远程服务）
@Autowired
private InventoryFeignClient inventoryFeignClient;  // ← Feign客户端注入

Boolean hasStock = inventoryFeignClient.checkInventory(123L, 100);
// ↑ inventoryFeignClient.checkInventory()：像调用本地方法一样调用远程服务
// ↑ Feign自动完成：
//   1. 从Nacos查询服务地址（无需手工拼接URL）
//   2. 发起HTTP请求（无需手工处理HttpClient）
//   3. 解析JSON响应（无需手工解析JSON）
//   4. 处理网络异常（自动重试、超时处理）
//   5. 负载均衡（自动选择实例）

// 优势：
// 1. 代码简洁（像调用本地方法）
// 2. 自动处理网络细节（无需关心HTTP底层）
// 3. 自动负载均衡（无需手工选择实例）
// 4. 自动服务发现（无需手工配置地址）
// 5. 接口化调用（易于维护和测试）
```

**对比结论**：
- 传统HTTP调用：手工拼接URL、手工发起请求、手工解析响应、代码冗长
- Feign声明式调用：接口定义、自动发起请求、自动解析响应、代码简洁

---

### 3.2 Feign核心概念

#### **概念1：声明式客户端**

**定义**：通过Java接口定义远程服务调用，Feign自动生成实现类

**核心注解**：`@FeignClient`

**语法**：
```java
@FeignClient(name = "服务名", url = "服务地址（可选）", fallbackFactory = "降级工厂类")
public interface Feign客户端接口名 {
    
    @GetMapping("/请求路径")
    返回类型 方法名(@RequestParam("参数名") 参数类型 参数);
}
```

---

#### **概念2：服务名发现**

**原理**：Feign通过服务名从Nacos发现服务地址，无需手工配置IP:Port

**流程**：
```
Feign调用流程：

1. Feign解析接口注解：@FeignClient(name = "sca-inventory")
   ↓ Feign提取服务名：sca-inventory
   
2. Feign调用Nacos服务发现：discoveryClient.getInstances("sca-inventory")
   ↓ Nacos返回实例列表：[{IP:192.168.1.101, Port:8004}]
   
3. Ribbon负载均衡选择实例：192.168.1.101:8004
   ↓ Ribbon轮询策略选择一个实例
   
4. Feign拼接URL：http://192.168.1.101:8004/inventory/check?productId=123&quantity=100
   ↓ Feign自动拼接完整URL
   
5. Feign发起HTTP请求：GET http://192.168.1.101:8004/inventory/check
   ↓ Feign内部使用HttpClient发起请求
   
6. Feign解析JSON响应：{code:200, data:true} → Boolean true
   ↓ Feign自动解析JSON为Java对象
   
7. 返回结果：Boolean hasStock = true
   ↓ 调用者获得结果，像调用本地方法一样
```

---

#### **概念3：降级容错**

**定义**：服务调用失败时（超时、异常），执行降级逻辑（返回默认值或抛异常）

**作用**：
- **避免级联故障**：一个服务故障不会导致调用者崩溃（降级返回默认值）
- **用户体验友好**：服务故障时返回友好提示（而不是报错页面）

**项目实例**：
```java
// ↓ Feign客户端接口（带降级工厂）
@FeignClient(name = "sca-inventory", fallbackFactory = InventoryFeignClientFallback.class)
// ↑ fallbackFactory：指定降级工厂类InventoryFeignClientFallback
// ↑ 作用：sca-inventory服务调用失败时，执行降级逻辑
public interface InventoryFeignClient {
    
    @GetMapping("/inventory/check")
    Result<Boolean> checkInventory(@RequestParam("productId") Long productId, @RequestParam("quantity") Integer quantity);
}

// ↓ 降级工厂类（实现FallbackFactory接口）
@Component  // ← 注册为SpringBean，Feign可以注入
public class InventoryFeignClientFallback implements FallbackFactory<InventoryFeignClient> {
    
    @Override
    public InventoryFeignClient create(Throwable cause) {
        // ↑ create()：Feign调用失败时触发，cause是失败原因（如超时异常）
        
        return new InventoryFeignClient() {
            // ↑ 返回降级实现：匿名类实现FeignClient接口
            
            @Override
            public Result<Boolean> checkInventory(Long productId, Integer quantity) {
                // ↓ 降级逻辑：调用失败时返回默认值
                log.error("库存服务调用失败，执行降级逻辑：productId={}, quantity={}, cause={}", productId, quantity, cause.getMessage());
                // ↑ log.error()：记录降级日志，便于问题排查
                
                return Result.success(false);  // ← 返回false（假设无库存）
                // ↑ 降级策略：返回false，商品详情显示"无库存"
                // ↑ 其他降级策略：
                //   - 抛异常：throw new RuntimeException("库存服务不可用");
                //   - 返回缓存数据：return cacheService.getInventoryCache(productId);
                //   - 返回null：return null;
            }
        };
    }
}

// ↓ 调用场景（ProductServiceImpl）
Boolean hasStock = inventoryFeignClient.checkInventory(productId, 100);
// ↑ 正常情况：返回true（有库存）
// ↑ 异常情况（库存服务崩溃）：返回false（降级逻辑返回false）
// ↑ 商品详情页面显示：hasStock=false → 显示"无库存"
```

---

### 3.3 Feign接口定义详解

#### **项目代码定位**

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-api/src/main/java/com/zhengyu/sca/api/feign/`
3. 双击 `InventoryFeignClient.java` 文件（库存服务Feign接口）
4. 查看完整Feign接口定义

---

#### **完整Feign接口代码（逐行注解）**

```java
package com.zhengyu.sca.api.feign;

import com.zhengyu.sca.api.dto.Result;
// ↑ import：导入Result类（统一响应格式）
import com.zhengyu.sca.api.fallback.InventoryFeignClientFallback;
// ↑ import：导入降级工厂类（服务调用失败时执行降级逻辑）

import org.springframework.cloud.openfeign.FeignClient;
// ↑ import：导入FeignClient注解（Feign核心注解）
import org.springframework.web.bind.annotation.GetMapping;
// ↑ import：导入GetMapping注解（定义HTTP GET请求）
import org.springframework.web.bind.annotation.RequestParam;
// ↑ import：导入RequestParam注解（定义请求参数）

/**
 * 库存服务Feign客户端
 * 
 * 作用：商品服务调用库存服务（Feign声明式HTTP调用）
 * 
 * Feign调用流程：
 * 1. Feign解析@FeignClient注解，提取服务名"sca-inventory"
 * 2. Feign从Nacos发现sca-inventory服务地址（如192.168.1.101:8004）
 * 3. Feign拼接URL：http://192.168.1.101:8004/inventory/check?productId=123&quantity=100
 * 4. Feign发起HTTP GET请求，等待响应
 * 5. Feign解析JSON响应：{code:200, data:true} → Result<Boolean>
 * 6. 如果调用失败（超时、异常），执行降级逻辑
 */
@FeignClient(
    name = "sca-inventory",  // ← 服务名（从Nacos发现此服务的地址）
    // ↑ name：服务名，必须与bootstrap.yml中的spring.application.name一致
    // ↑ Feign从Nacos查询服务实例：GET /nacos/v1/ns/instance/list?serviceName=sca-inventory
    
    fallbackFactory = InventoryFeignClientFallback.class  // ← 降级工厂类
    // ↑ fallbackFactory：服务调用失败时执行降级逻辑
    // ↑ 降级触发场景：
    //   - 服务超时（Feign默认超时1秒）
    //   - 服务崩溃（返回500错误）
    //   - 网络异常（连接失败）
    //   - 服务不存在（Nacos未找到服务实例）
)
public interface InventoryFeignClient {
    
    /**
     * 库存校验接口
     * 
     * @param productId 商品ID（如123）
     * @param quantity 数量（如100）
     * @return Result<Boolean> 库存校验结果（true有库存，false无库存）
     */
    @GetMapping("/inventory/check")
    // ↑ @GetMapping：定义HTTP GET请求路径
    // ↑ 完整URL：http://服务地址/inventory/check
    // ↑ Feign拼接URL：http://192.168.1.101:8004/inventory/check
    
    Result<Boolean> checkInventory(
        @RequestParam("productId") Long productId,  // ← productId参数
        // ↑ @RequestParam：定义查询参数productId
        // ↑ Feign拼接参数：?productId=123
        
        @RequestParam("quantity") Integer quantity  // ← quantity参数
        // ↑ @RequestParam：定义查询参数quantity
        // ↑ Feign拼接参数：&quantity=100
    );
    // ↑ 方法返回类型：Result<Boolean>（统一响应格式）
    // ↑ Feign自动解析JSON：{code:200, data:true} → Result对象
}
```

---

### 3.4 Feign注解详解

#### **@FeignClient注解参数表**

| 参数 | 类型 | 说明 | 示例 |
|------|------|------|------|
| **name** | String | 服务名（从Nacos发现服务地址） | `name = "sca-inventory"` |
| **url** | String | 服务地址（硬编码，不走服务发现） | `url = "http://192.168.1.101:8004"` |
| **fallback** | Class | 降级类（单降级逻辑） | `fallback = InventoryFallback.class` |
| **fallbackFactory** | Class | 降级工厂类（可获取异常信息） | `fallbackFactory = InventoryFeignClientFallback.class` |
| **configuration** | Class | Feign配置类（自定义超时、拦截器等） | `configuration = FeignConfig.class` |
| **path** | String | 统一路径前缀（所有方法路径加前缀） | `path = "/api"` |

---

#### **@GetMapping/@PostMapping注解**

**作用**：定义HTTP请求方法和路径

**项目实例**：
```java
// GET请求（查询）
@GetMapping("/inventory/check")
// ↑ @GetMapping：HTTP GET方法（查询数据）
// ↑ 路径：/inventory/check（拼接在服务地址后）
// ↑ 完整URL：http://192.168.1.101:8004/inventory/check

// POST请求（创建）
@PostMapping("/inventory/inbound")
// ↑ @PostMapping：HTTP POST方法（创建数据）
// ↑ 路径：/inventory/inbound
// ↑ 完整URL：http://192.168.1.101:8004/inventory/inbound

// PUT请求（更新）
@PutMapping("/inventory/update")
// ↑ @PutMapping：HTTP PUT方法（更新数据）

// DELETE请求（删除）
@DeleteMapping("/inventory/delete/{id}")
// ↑ @DeleteMapping：HTTP DELETE方法（删除数据）
```

---

#### **@RequestParam/@PathVariable/@RequestBody注解**

**作用**：定义请求参数传递方式

**对比表**：

| 注解 | 参数位置 | 适用场景 | 示例 |
|------|---------|---------|------|
| **@RequestParam** | URL查询参数 | GET请求参数（如?productId=123） | `@RequestParam("productId") Long id` |
| **@PathVariable** | URL路径参数 | RESTful路径参数（如/inventory/{id}） | `@PathVariable("id") Long id` |
| **@RequestBody** | HTTP请求体 | POST/PUT请求体（JSON数据） | `@RequestBody InventoryDTO dto` |

---

**项目实例**：
```java
// @RequestParam查询参数
@GetMapping("/inventory/check")
Result<Boolean> checkInventory(
    @RequestParam("productId") Long productId,  // ← 查询参数：?productId=123
    @RequestParam("quantity") Integer quantity  // ← 查询参数：&quantity=100
);
// ↑ 完整URL：http://192.168.1.101:8004/inventory/check?productId=123&quantity=100

// @PathVariable路径参数
@GetMapping("/inventory/detail/{id}")
// ↑ 路径参数占位符：{id}
Result<InventoryVO> getDetail(@PathVariable("id") Long inventoryId);
// ↑ @PathVariable：从URL路径提取参数id
// ↑ 完整URL：http://192.168.1.101:8004/inventory/detail/123

// @RequestBody请求体参数
@PostMapping("/inventory/inbound")
Result<Void> inbound(@RequestBody InventoryInboundDTO dto);
// ↑ @RequestBody：从HTTP请求体提取JSON数据
// ↑ 请求体JSON：{"productId":123, "quantity":100, "operator":"张三"}
// ↑ Feign自动将DTO对象序列化为JSON发送
```

---

### 3.5 Feign降级工厂详解

#### **降级工厂完整代码**

**项目代码定位**：
- 文件：`sca-api/src/main/java/com/zhengyu/sca/api/fallback/InventoryFeignClientFallback.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-api/src/main/java/com/zhengyu/sca/api/fallback/`
3. 双击 `InventoryFeignClientFallback.java` 文件

---

**完整降级工厂代码（逐行注解）**：
```java
package com.zhengyu.sca.api.fallback;

import com.zhengyu.sca.api.dto.Result;
import com.zhengyu.sca.api.feign.InventoryFeignClient;

import lombok.extern.slf4j.Slf4j;
// ↑ import：导入Slf4j日志注解（@Slf4j自动生成log对象）

import org.springframework.cloud.openfeign.FallbackFactory;
// ↑ import：导入FallbackFactory接口（Feign降级工厂接口）
import org.springframework.stereotype.Component;
// ↑ import：导入Component注解（注册为Spring Bean）

/**
 * 库存服务Feign降级工厂
 * 
 * 作用：库存服务调用失败时执行降级逻辑，避免级联故障
 */
@Slf4j  // ← @Slf4j：Lombok注解，自动生成log对象（无需手工创建Logger）
// ↑ log对象自动生成：private static final Logger log = LoggerFactory.getLogger(InventoryFeignClientFallback.class);
// ↑ 使用方式：log.error("日志信息")、log.info("日志信息")
@Component  // ← @Component：注册为Spring Bean，Feign可以注入此降级工厂
// ↑ Spring容器扫描@Component注解，自动创建Bean实例
// ↑ FeignClient注解引用此Bean：fallbackFactory = InventoryFeignClientFallback.class
public class InventoryFeignClientFallback implements FallbackFactory<InventoryFeignClient> {
    // ↑ implements FallbackFactory<InventoryFeignClient>：实现FallbackFactory接口
    // ↑ 泛型InventoryFeignClient：指定要降级的Feign客户端类型
    
    @Override
    public InventoryFeignClient create(Throwable cause) {
        // ↑ create()：Feign调用失败时触发，cause是失败原因（如超时异常）
        // ↑ Throwable cause：异常对象（包含异常信息、异常类型）
        
        return new InventoryFeignClient() {
            // ↑ 返回降级实现：匿名类实现FeignClient接口
            // ↑ 匿名类：直接在方法内定义接口实现，无需单独创建类
            
            @Override
            public Result<Boolean> checkInventory(Long productId, Integer quantity) {
                // ↓ 降级逻辑：服务调用失败时执行
                
                // 记录降级日志（便于问题排查）
                log.error("库存服务调用失败，执行降级逻辑：productId={}, quantity={}, cause={}", 
                    productId, quantity, cause.getMessage());
                // ↑ log.error()：记录错误日志
                // ↑ 参数1：日志信息模板（{}是占位符）
                // ↑ 参数2-4：占位符填充值（productId、quantity、cause.getMessage()）
                // ↑ cause.getMessage()：异常信息（如"Read timed out"）
                
                // 返回降级结果
                return Result.success(false);  // ← 返回false（假设无库存）
                // ↑ 降级策略：返回false，商品详情显示"无库存"
                // ↑ 降级策略选择：
                //   - 返回默认值：return Result.success(false);
                //   - 抛异常：throw new RuntimeException("库存服务不可用");
                //   - 返回缓存：return Result.success(cacheService.getInventory(productId));
                //   - 返回null：return null;
            }
        };
    }
}
```

---

#### **降级触发场景**

| 场景 | 异常类型 | cause.getMessage()示例 | 降级行为 |
|------|---------|----------------------|---------|
| **服务超时** | ReadTimeoutException | "Read timed out reading 1000ms" | 返回false（假设无库存） |
| **服务崩溃** | FeignException.InternalServerError | "status 500 reading InventoryFeignClient#checkInventory()" | 返回false |
| **网络异常** | ConnectException | "Connection refused: connect" | 返回false |
| **服务不存在** | IllegalStateException | "No instances available for sca-inventory" | 返回false |

---

### 3.6 Feign配置详解

#### **Feign超时配置**

**项目代码定位**：
- 文件：所有微服务的 `bootstrap.yml` 或 `application.yml`

**VSCode查看配置**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-product/src/main/resources/`
3. 双击 `bootstrap.yml` 或 `application.yml` 文件
4. 搜索 `feign` 关键字

---

**Feign配置示例**：
```yaml
# ↓ Feign超时配置（application.yml）
feign:
  client:
    config:
      default:  # ← default：全局配置（所有Feign客户端生效）
        connectTimeout: 5000  # ← 连接超时（单位毫秒）
        # ↑ connectTimeout：建立HTTP连接的超时时间（5秒）
        # ↑ 超时场景：网络不通、服务地址错误、服务未启动
        
        readTimeout: 5000  # ← 读取超时（单位毫秒）
        # ↑ readTimeout：等待HTTP响应的超时时间（5秒）
        # ↑ 超时场景：服务处理慢、数据库查询慢、业务逻辑耗时
        
      sca-inventory:  # ← sca-inventory：针对特定服务的配置（优先级高于default）
        connectTimeout: 3000  # ← 连接超时3秒（库存服务响应快）
        readTimeout: 3000  # ← 读取超时3秒（库存服务响应快）
        # ↑ 优先级：特定服务配置 > 全局default配置

# ↓ Feign启用断路器（Hystrix/Sentinel）
feign:
  sentinel:
    enabled: true  # ← 启用Sentinel断路器（服务熔断降级）
    # ↑ Sentinel：阿里开源的流量控制和熔断降级框架
    # ↑ 作用：服务故障时自动熔断，执行降级逻辑
```

---

#### **Feign日志配置**

```yaml
# ↓ Feign日志配置（application.yml）
logging:
  level:
    com.zhengyu.sca.api.feign: DEBUG  # ← Feign接口包日志级别DEBUG
    # ↑ DEBUG级别：Feign打印详细日志（请求URL、请求参数、响应结果）
    # ↑ 便于问题排查：查看Feign完整调用过程

# ↓ Feign日志级别配置（代码配置类）
@Configuration
public class FeignConfig {
    
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;  // ← FULL：最详细日志级别
        // ↑ Logger.Level枚举：
        //   - NONE：无日志（默认，性能最高）
        //   - BASIC：仅记录请求方法、URL、响应状态码、执行时间
        //   - HEADERS：记录BASIC + 请求头、响应头
        //   - FULL：记录HEADERS + 请求体、响应体（最详细，调试用）
    }
}
```

---

### 3.7 Feign项目实战

#### **场景：商品服务调用库存服务**

**业务需求**：
- 商品详情页面显示库存状态（有库存/无库存）
- 商品服务调用库存服务校验库存数量

---

**完整调用流程代码**：

```java
// ↓ ProductServiceImpl（商品服务实现类）
@RequiredArgsConstructor  // ← Lombok注解（自动生成构造器注入）
@Service
// ↑ @Service：注册为Service Bean，Controller可以注入
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;  // ← MyBatis-Plus Mapper注入（构造器注入最佳实践）
    // ↑ productMapper：数据库操作对象（查询商品信息）

    private final InventoryFeignClient inventoryFeignClient;  // ← Feign客户端注入（构造器注入最佳实践）
    // ↑ inventoryFeignClient：库存服务Feign客户端，调用库存校验接口
    
    @Override
    public ProductVO getProductDetail(Long productId) {
        // ↑ getProductDetail()：查询商品详情（含库存状态）
        
        // 第1步：查询商品基本信息（数据库查询）
        Product product = productMapper.selectById(productId);
        // ↑ productMapper.selectById()：MyBatis-Plus查询商品（SELECT * FROM product WHERE id = 123）
        // ↑ product：商品实体对象（id=123, name="iPhone", price=5000）
        
        if (product == null) {
            throw new RuntimeException("商品不存在");  // ← 商品不存在抛异常
        }
        
        // 第2步：调用库存服务校验库存（Feign远程调用）
        Boolean hasInventory = inventoryFeignClient.checkInventory(productId, 100)
            .getData();  // ← 获取Result中的data字段（true/false）
        // ↑ inventoryFeignClient.checkInventory()：Feign调用库存服务
        // ↑ Feign底层流程：
        //   1. 从Nacos查询sca-inventory服务地址（如192.168.1.101:8004）
        //   2. 发起HTTP GET请求：http://192.168.1.101:8004/inventory/check?productId=123&quantity=100
        //   3. 库存服务查询数据库：SELECT quantity FROM inventory WHERE product_id = 123
        //   4. 库存服务返回：{code:200, data:true}（有库存）
        //   5. Feign解析JSON为Result对象
        //   6. .getData()提取Result中的data字段：true
        // ↑ 如果调用失败（超时、异常），执行降级逻辑：返回false
        
        // 第3步：组装商品详情VO（包含库存状态）
        ProductVO vo = new ProductVO();
        // ↑ ProductVO：商品详情展示对象（包含商品信息 + 库存状态）
        
        vo.setId(product.getId());  // ← 设置商品ID
        vo.setName(product.getName());  // ← 设置商品名称
        vo.setPrice(product.getPrice());  // ← 设置商品价格
        vo.setHasInventory(hasInventory);  // ← 设置库存状态（true有库存，false无库存）
        // ↑ hasInventory：库存状态字段，前端根据此字段显示"有库存"或"无库存"
        
        return vo;  // ← 返回商品详情VO
    }
}
```

---

### 3.8 本章小结

**核心要点**：
- ✅ Feign声明式调用：接口定义远程服务调用，像调用本地方法一样简单
- ✅ @FeignClient注解：服务名发现、降级工厂、配置类
- ✅ Feign接口定义：@GetMapping/@PostMapping + @RequestParam/@PathVariable/@RequestBody
- ✅ 降级工厂：FallbackFactory接口实现，服务调用失败时执行降级逻辑
- ✅ Feign配置：超时配置、日志配置、Sentinel断路器启用
- ✅ 项目实战：商品服务调用库存服务校验库存

**下章预告**：第4章详细讲解Gateway网关（路由配置、Predicate断言、Filter过滤器）

---

## 第4章 Gateway网关 ⭐核心章节

### 4.1 Gateway是什么？（小白视角）

**小白类比**：公司的"前台接待"

**没有前台接待（无网关）**：
```
客户直接找员工：
- 客户A找财务员工（直接进财务办公室）
- 客户B找销售员工（直接进销售办公室）
- 客户C找生产员工（直接进生产办公室）

问题：
1. 客户不知道员工办公室地址（客户需要记住所有办公室位置）
2. 没有身份验证（客户可以直接进入，安全隐患）
3. 没有流量控制（客户大量涌入，办公室拥挤）
4. 没有日志记录（客户来访记录分散，难以管理）
```

**有前台接待（有网关）**：
```
客户统一找前台：
- 客户A到前台（前台验证身份 → 指引到财务办公室）
- 客户B到前台（前台验证身份 → 指引到销售办公室）
- 客户C到前台（前台验证身份 → 指引到生产办公室）

优势：
1. 统一入口（客户只需要记住前台地址，不需要记住所有办公室位置）
2. 统一身份验证（前台验证客户身份，避免非法客户进入）
3. 统一流量控制（前台限制客户流量，避免办公室拥挤）
4. 统一日志记录（前台记录所有客户来访，便于管理）
```

**对比结论**：
- 无网关：外部请求直接访问微服务，分散入口，安全隐患，流量失控
- 有网关：外部请求统一入口，统一路由转发、鉴权、限流、日志记录

---

### 4.2 Gateway核心概念

#### **概念1：路由（Route）**

**定义**：Gateway的核心概念，定义请求如何转发到目标服务

**路由组成要素**：
1. **id**：路由唯一标识（如product-service）
2. **uri**：目标服务地址（如lb://sca-product）
3. **predicates**：断言（请求匹配条件，如Path=/api/products/**）
4. **filters**：过滤器（请求处理逻辑，如StripPrefix=1去掉前缀）

---

#### **概念2：断言（Predicate）**

**定义**：判断请求是否匹配路由条件（Java 8 Predicate函数）

**常用断言表格**：

| 断言类型 | 说明 | 示例 |
|---------|------|------|
| **Path** | 路径匹配 | `Path=/api/products/**` |
| **Method** | 方法匹配 | `Method=GET` |
| **Header** | 请求头匹配 | `Header=X-Request-Id, \d+` |
| **Query** | 查询参数匹配 | `Query=token` |
| **After** | 时间匹配（之后） | `After=2026-01-01T00:00:00+08:00[Asia/Shanghai]` |
| **Before** | 时间匹配（之前） | `Before=2026-12-31T23:59:59+08:00[Asia/Shanghai]` |
| **RemoteAddr** | IP地址匹配 | `RemoteAddr=192.168.1.1/24` |

---

#### **概念3：过滤器（Filter）**

**定义**：修改请求或响应的逻辑（如去掉路径前缀、添加请求头、限流）

**常用过滤器表格**：

| 过滤器类型 | 作用 | 示例 |
|----------|------|------|
| **StripPrefix** | 去掉路径前缀 | `StripPrefix=1`（去掉/api） |
| **AddRequestHeader** | 添加请求头 | `AddRequestHeader=X-Request-Foo, Bar` |
| **AddRequestParameter** | 添加请求参数 | `AddRequestParameter=foo, bar` |
| **AddResponseHeader** | 添加响应头 | `AddResponseHeader=X-Response-Foo, Bar` |
| **RequestRateLimiter** | 请求限流 | `RequestRateLimiter`（Redis限流） |
| **JwtAuth** | JWT鉴权 | 项目自定义JWT过滤器 |

---

### 4.3 Gateway路由配置详解

#### **项目代码定位**

**VSCode查看配置**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-gateway/src/main/resources/`
3. 双击 `bootstrap.yml` 文件
4. 搜索 `routes` 关键字
5. 查看Gateway路由配置

---

#### **完整路由配置（逐行注解）**

```yaml
# ↓ Gateway路由配置（bootstrap.yml）
spring:
  cloud:
    gateway:
      routes:  # ← routes：路由配置列表（多个路由规则）
      
        # ↓ 路由1：商品服务路由
        - id: product-service  # ← id：路由唯一标识（product-service）
          # ↑ id：路由标识，必须唯一（用于日志记录、问题排查）
          
          uri: lb://sca-product  # ← uri：目标服务地址（lb表示负载均衡）
          # ↑ lb://sca-product：负载均衡URI，从Nacos发现sca-product服务实例
          # ↑ lb含义：LoadBalancer，Gateway从Nacos查询sca-product服务实例列表
          # ↑ Gateway选择实例：http://192.168.1.100:8003（假设）
          # ↑ 其他uri格式：
          #   - http://192.168.1.100:8003：硬编码地址（无负载均衡）
          #   - lb://sca-product：负载均衡地址（推荐）
          
          predicates:  # ← predicates：断言（请求匹配条件）
            - Path=/api/products/**  # ← Path断言：匹配/api/products/**路径的请求
            # ↑ Path=/api/products/**：匹配规则
            # ↑ 示例匹配：
            #   - /api/products/123（匹配）
            #   - /api/products/list（匹配）
            #   - /api/orders/123（不匹配）
            # ↑ **：通配符，匹配任意子路径
          
          filters:  # ← filters：过滤器（请求处理逻辑）
            - StripPrefix=1  # ← StripPrefix过滤器：去掉路径前缀
            # ↑ StripPrefix=1：去掉第1层路径前缀（/api）
            # ↑ 示例：
            #   - 原请求：/api/products/123
            #   - 去掉前缀：/products/123（去掉/api）
            #   - 转发请求：http://192.168.1.100:8003/products/123
            # ↑ StripPrefix=2：去掉第2层路径前缀（/api/v1）
            #   - 原请求：/api/v1/products/123
            #   - 去掉前缀：/products/123（去掉/api/v1）
        
        # ↓ 路由2：库存服务路由
        - id: inventory-service
          uri: lb://sca-inventory
          predicates:
            - Path=/api/inventory/**
          filters:
            - StripPrefix=1
        
        # ↓ 路由3：系统服务路由
        - id: system-service
          uri: lb://sca-system
          predicates:
            - Path=/api/system/**
          filters:
            - StripPrefix=1
```

---

### 4.4 Gateway过滤器详解

#### **项目自定义JWT过滤器**

**项目代码定位**：
- 文件：`sca-gateway/src/main/java/com/zhengyu/sca/gateway/filter/JwtAuthFilter.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-gateway/src/main/java/com/zhengyu/sca/gateway/filter/`
3. 双击 `JwtAuthFilter.java` 文件
4. 查看JWT过滤器实现

---

**JWT过滤器代码（核心逻辑）**：
```java
@Component  // ← @Component：注册为Spring Bean，Gateway自动加载过滤器
public class JwtAuthFilter implements GlobalFilter, Ordered {
    // ↑ implements GlobalFilter：实现GlobalFilter接口（全局过滤器）
    // ↑ implements Ordered：实现Ordered接口（定义过滤器执行顺序）
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // ↑ filter()：过滤器核心方法，每个请求都经过此方法
        // ↑ ServerWebExchange exchange：HTTP请求交换对象（包含请求、响应）
        // ↑ GatewayFilterChain chain：过滤器链（调用chain.filter继续执行下一个过滤器）
        
        // 第1步：获取请求路径
        String path = exchange.getRequest().getPath().value();
        // ↑ exchange.getRequest().getPath().value()：获取请求路径（如/api/products/123）
        
        // 第2步：判断是否是登录接口（登录接口不需要JWT校验）
        if (path.contains("/auth/login")) {
            return chain.filter(exchange);  // ← 直接放行（跳过JWT校验）
            // ↑ chain.filter(exchange)：继续执行下一个过滤器
            // ↑ 登录接口不需要JWT Token（用户还没登录，没有Token）
        }
        
        // 第3步：获取请求头中的JWT Token
        String token = exchange.getRequest().getHeaders().getFirst("Authorization");
        // ↑ exchange.getRequest().getHeaders()：获取请求头对象
        // ↑ .getFirst("Authorization")：获取Authorization请求头（JWT Token存储在此请求头）
        // ↑ Authorization请求头格式：Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
        
        // 第4步：判断Token是否存在
        if (token == null || token.isEmpty()) {
            // ↓ Token不存在，返回401未授权响应
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            // ↑ HttpStatus.UNAUTHORIZED：401状态码（未授权）
            // ↑ setStatusCode()：设置响应状态码
            
            return exchange.getResponse().setComplete();  // ← 结束请求（返回401）
            // ↑ setComplete()：结束请求，不继续执行后续过滤器
            // ↑ 用户收到401响应，前端跳转登录页面
        }
        
        // 第5步：校验JWT Token有效性
        try {
            JwtUtil.parseToken(token);  // ← 解析JWT Token（校验签名、过期时间）
            // ↑ JwtUtil.parseToken()：JWT工具类解析Token
            // ↑ 校验内容：
            //   1. Token签名是否正确（防篡改）
            //   2. Token是否过期（过期时间校验）
            //   3. Token格式是否正确（Base64编码）
            
        } catch (Exception e) {
            // ↓ Token校验失败，返回401未授权响应
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        
        // 第6步：Token校验成功，继续执行下一个过滤器
        return chain.filter(exchange);  // ← 放行请求（继续路由转发）
        // ↑ chain.filter(exchange)：调用下一个过滤器（StripPrefix、负载均衡等）
        // ↑ 最终转发到内部服务：http://192.168.1.100:8003/products/123
    }
    
    @Override
    public int getOrder() {
        return 0;  // ← 过滤器执行顺序（数值越小，优先级越高）
        // ↑ order=0：最高优先级（JWT过滤器最先执行）
        // ↑ 执行顺序：JwtAuthFilter(order=0) → StripPrefix(order=1) → LoadBalancer(order=2)
    }
}
```

---

#### **过滤器执行流程图**

```mermaid
sequenceDiagram
    autonumber
    
    participant User as 用户浏览器
    participant Gateway as Gateway网关
    participant JwtFilter as JwtAuthFilter<br/>order=0
    participant StripFilter as StripPrefix<br/>order=1
    participant Product as 商品服务
    
    Note over User, Gateway: 用户请求商品详情（带JWT Token）
    User->>Gateway: GET /api/products/123<br/>Header: Authorization=Bearer eyJhbGci...
    
    Note over Gateway, JwtFilter: JWT过滤器校验Token
    Gateway->>JwtFilter: 执行filter()
    JwtFilter->>JwtFilter: 判断是否登录接口？<br/>path=/api/products/123 → 不是登录接口
    JwtFilter->>JwtFilter: 获取JWT Token<br/>Header: Authorization=Bearer eyJhbGci...
    JwtFilter->>JwtFilter: Token存在，校验Token<br/>JwtUtil.parseToken(token)
    JwtFilter->>JwtFilter: Token校验成功，放行<br/>chain.filter(exchange)
    
    Note over JwtFilter, StripFilter: StripPrefix过滤器去掉前缀
    JwtFilter->>StripFilter: 执行filter()
    StripFilter->>StripFilter: StripPrefix=1<br/>去掉/api前缀
    StripFilter->>StripFilter: 新路径：/products/123<br/>chain.filter(exchange)
    
    Note over StripFilter, Product: 转发请求到商品服务
    StripFilter->>Gateway: 负载均衡选择实例<br/>lb://sca-product → 192.168.1.100:8003
    Gateway->>Product: GET /products/123<br/>http://192.168.1.100:8003/products/123
    
    Note over Product, Gateway: 商品服务返回响应
    Product-->>Gateway: 返回商品JSON<br/>{id:123, name:"iPhone"}
    
    Note over Gateway, User: Gateway返回响应给用户
    Gateway-->>User: 返回商品JSON<br/>{id:123, name:"iPhone"}
```

---

### 4.5 Gateway跨域配置

**项目代码定位**：
- 文件：`sca-gateway/src/main/java/com/zhengyu/sca/gateway/config/CorsConfig.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-gateway/src/main/java/com/zhengyu/sca/gateway/config/`
3. 双击 `CorsConfig.java` 文件

---

**跨域配置代码**：
```java
@Configuration  // ← @Configuration：配置类注解，Spring启动时加载此配置
public class CorsConfig {
    
    @Bean  // ← @Bean：注册CorsWebFilter Bean（Gateway跨域过滤器）
    public CorsWebFilter corsWebFilter() {
        // ↑ corsWebFilter()：创建跨域过滤器Bean
        
        CorsConfiguration config = new CorsConfiguration();
        // ↑ CorsConfiguration：跨域配置对象
        
        // 允许的请求来源（前端地址）
        config.addAllowedOrigin("http://localhost:8080");  // ← 前端开发地址
        // ↑ addAllowedOrigin()：允许的前端地址（前端发起跨域请求的地址）
        // ↑ 前端地址：http://localhost:8080（Vue前端开发服务器）
        
        config.addAllowedOrigin("http://127.0.0.1:8080");  // ← 前端备用地址
        
        // 允许的请求方法
        config.addAllowedMethod("*");  // ← 允许所有HTTP方法（GET/POST/PUT/DELETE等）
        // ↑ addAllowedMethod("*")：允许所有HTTP方法
        // ↑ *：通配符，表示所有方法
        
        // 允许的请求头
        config.addAllowedHeader("*");  // ← 允许所有请求头
        // ↑ addAllowedHeader("*")：允许所有请求头
        // ↑ 前端可以携带任意请求头（Authorization、Content-Type等）
        
        // 允许携带Cookie
        config.setAllowCredentials(true);  // ← 允许前端携带Cookie
        // ↑ setAllowCredentials(true)：允许携带Cookie（前端可以发送Cookie到后端）
        
        // 跨域配置应用到所有路径
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // ↑ UrlBasedCorsConfigurationSource：跨域配置应用范围
        source.registerCorsConfiguration("/**", config);  // ← 应用到所有路径
        // ↑ registerCorsConfiguration("/**", config)：跨域配置应用到所有路径
        // ↑ /**：所有路径都启用跨域配置
        
        return new CorsWebFilter(source);  // ← 返回跨域过滤器
        // ↑ CorsWebFilter：Gateway跨域过滤器，自动处理跨域请求
    }
}
```

---

### 4.6 本章小结

**核心要点**：
- ✅ Gateway网关：统一入口，统一路由转发、鉴权、限流、日志记录
- ✅ 路由配置：id、uri（lb://服务名）、predicates（Path断言）、filters（StripPrefix）
- ✅ 断言Predicate：Path路径匹配、Method方法匹配、Header请求头匹配
- ✅ 过滤器Filter：StripPrefix去掉前缀、JwtAuth JWT校验、CorsWebFilter跨域配置
- ✅ JWT过滤器：校验JWT Token、返回401未授权、放行登录接口
- ✅ 跨域配置：允许前端跨域请求（前端Vue开发地址）

**下章预告**：第5章详细讲解负载均衡（Ribbon负载均衡策略、自定义负载规则）

---

## 第5章 负载均衡

### 5.1 Ribbon负载均衡器

**定义**：SpringCloud Ribbon是客户端负载均衡器，集成在Feign和Gateway中

**作用**：
- **自动选择实例**：从多个服务实例中选择一个实例发起请求
- **负载均衡策略**：轮询、随机、权重等策略分配请求
- **健康检查**：剔除故障实例（与Nacos健康检查配合）

---

### 5.2 Ribbon负载均衡策略详解

#### **策略表格（完整版）**

| 策略名称 | 类名 | 算法说明 | 适用场景 | 项目配置 |
|---------|------|---------|---------|---------|
| **轮询** | RoundRobinRule | 按顺序循环选择实例（1→2→3→1） | 默认策略，性能相近 | 默认使用 |
| **随机** | RandomRule | 随机选择实例 | 性能相近 | 可配置 |
| **权重** | WeightedResponseTimeRule | 根据响应时间动态分配权重 | 性能差异大 | 可配置 |
| **最少并发** | BestAvailableRule | 选择并发请求最少的实例 | 高并发 | 可配置 |
| **重试** | RetryRule | 先轮询，失败时重试其他实例 | 服务不稳定 | 可配置 |
| **一致性哈希** | HashBasedRule | 根据请求参数哈希选择实例 | 有状态服务 | 可配置 |

---

### 5.3 Ribbon配置

**配置示例**：
```yaml
# ↓ Ribbon负载均衡策略配置（application.yml）
sca-product:  # ← 服务名（针对sca-product服务的配置）
  ribbon:
    NFLoadBalancerRuleClassName: com.netflix.loadbalancer.RoundRobinRule
    # ↑ NFLoadBalancerRuleClassName：指定负载均衡策略类名
    # ↑ RoundRobinRule：轮询策略（默认，可不配置）
    
    # 其他策略示例：
    # - RandomRule：随机策略
    # - WeightedResponseTimeRule：权重策略
    # - BestAvailableRule：最少并发策略

# ↓ Ribbon全局配置（所有服务生效）
ribbon:
  eager-load:
    enabled: true  # ← 启用饥饿加载（应用启动时立即加载服务实例）
    # ↑ eager-load.enabled：启动时加载服务实例（避免首次调用延迟）
    
    clients: sca-product, sca-inventory  # ← 预加载的服务列表
    # ↑ eager-load.clients：指定预加载的服务名（逗号分隔）
```

---

### 5.4 本章小结

**核心要点**：
- ✅ Ribbon：客户端负载均衡器，集成在Feign和Gateway中
- ✅ 负载均衡策略：轮询（默认）、随机、权重、最少并发、重试、一致性哈希
- ✅ Ribbon配置：策略配置、饥饿加载配置

**下章预告**：第6章详细讲解服务熔断降级（Sentinel概述、熔断策略、降级逻辑）

---

## 第6章 服务熔断降级

### 6.1 Sentinel概述

**定义**：阿里巴巴开源的流量控制和熔断降级框架

**作用**：
- **流量控制**：限制QPS（每秒请求数），避免服务过载
- **熔断降级**：服务故障时自动熔断，执行降级逻辑
- **系统保护**：保护系统稳定性，避免雪崩效应

---

### 6.2 熔断降级策略

#### **熔断触发条件**

| 熔断策略 | 触发条件 | 说明 |
|---------|---------|------|
| **慢调用比例** | 慢调用比例>阈值 | 响应时间超过阈值的比例达到阈值触发熔断 |
| **异常比例** | 异常比例>阈值 | 异常请求比例达到阈值触发熔断 |
| **异常数** | 异常数>阈值 | 异常请求数达到阈值触发熔断 |

---

### 6.3 Sentinel配置

**配置示例**：
```yaml
# ↓ Sentinel配置（application.yml）
spring:
  cloud:
    sentinel:
      transport:
        dashboard: localhost:8080  # ← Sentinel控制台地址
        # ↑ dashboard：Sentinel Web控制台地址（查看流量监控、熔断状态）
      
      eager: true  # ← 启用饥饿加载（应用启动时立即初始化Sentinel）
      
      enabled: true  # ← 启用Sentinel（默认启用）

# ↓ Feign启用Sentinel
feign:
  sentinel:
    enabled: true  # ← Feign集成Sentinel（Feign调用熔断）
```

---

### 6.4 本章小结

**核心要点**：
- ✅ Sentinel：阿里开源流量控制和熔断降级框架
- ✅ 熔断策略：慢调用比例、异常比例、异常数
- ✅ Sentinel配置：控制台地址、饥饿加载、Feign集成

**下章预告**：第7章详细讲解分布式事务（Seata概述、AT模式、TCC模式）

---

## 第7章 分布式事务

### 7.1 分布式事务概述

**定义**：跨多个服务的业务操作需要保证数据一致性（要么全部成功，要么全部失败）

**问题场景**：
```
下单场景（涉及3个服务）：
1. 商品服务：扣减库存
2. 订单服务：创建订单
3. 支付服务：扣减余额

问题：
- 商品服务扣库存成功 → 订单服务创建订单失败 → 数据不一致（库存扣了但订单没创建）
- 传统事务（数据库事务）只能保证单个服务的数据一致性
```

---

### 7.2 Seata框架

**定义**：阿里巴巴开源的分布式事务框架

**核心概念**：
- **TC（Transaction Coordinator）**：事务协调者（Seata Server）
- **TM（Transaction Manager）**：事务管理者（发起全局事务的服务）
- **RM（Resource Manager）**：资源管理者（参与全局事务的服务）

---

### 7.3 Seata AT模式

**原理**：自动补偿模式，Seata自动记录undo_log，失败时自动回滚

**项目应用**（暂未使用，但需理解）：
```java
@GlobalTransactional  // ← Seata全局事务注解（开启分布式事务）
public void createOrder(OrderDTO orderDTO) {
    // ↓ 业务逻辑：扣库存、创建订单、扣余额
    
    inventoryService.reduceStock(orderDTO.getProductId(), orderDTO.getQuantity());  // ← 扣库存
    orderService.createOrder(orderDTO);  // ← 创建订单
    paymentService.reduceBalance(orderDTO.getUserId(), orderDTO.getAmount());  // ← 扣余额
    
    // ↑ Seata自动协调：
    //   1. TM发起全局事务（@GlobalTransactional）
    //   2. RM注册分支事务（扣库存、创建订单、扣余额）
    //   3. TC协调全局事务（记录undo_log）
    //   4. 如果任意分支失败，TC通知所有RM回滚（自动补偿）
}
```

---

### 7.5 项目实战：分布式事务隐患案例 ⭐重要实战经验

**案例背景**：库存入库方法的分布式事务隐患

**问题代码**（ScaInventoryServiceImpl.stockIn原始版本）：
```java
@Transactional(rollbackFor = Exception.class)  // ← 本地事务注解
public void stockIn(StockDTO dto) {
    // 步骤1：远程调用商品服务校验商品（在事务内）
    R<ProductDTO> result = remoteProductService.getById(dto.getProductId());
    
    // 步骤2：本地数据库新增/更新库存记录
    inventoryMapper.insert(inventory);
    
    // 步骤3：本地数据库插入库存日志
    inventoryLogMapper.insert(logEntry);
}
```

**存在的隐患分析**：

| 隐患类型 | 隐患场景 | 隐患影响 |
|---------|---------|---------|
| **隐患1：远程调用成功，本地事务失败回滚** | 步骤1成功 → 步骤2失败 → 本地事务回滚 | 如果商品服务有写操作，则数据不一致 |
| **隐患2：下游服务崩溃导致的不一致** | 步骤1成功 → 库存服务崩溃 → 本地事务未提交 | 调用方以为入库成功，但实际失败 |
| **隐患3：网络超时导致的不一致** | 远程调用超时 → 重试机制触发 → 商品服务多次执行 | 商品服务可能出现重复操作 |

**隐患本质**：
- ❌ 本地@Transactional事务只能管理本地数据库事务
- ❌ 远程调用（Feign调用）不在本地事务管理范围内
- ❌ 远程调用失败 → 本地事务回滚 → 但远程服务可能已执行部分操作

---

**正确解决方案**：将远程调用移出@Transactional事务范围

**优化后的代码**（ScaInventoryServiceImpl.stockIn优化版本）：
```java
/**
 * 入库方法（远程调用在事务外）
 * 
 * ⚠️ 分布式事务一致性最佳实践：
 * 1. 远程调用移出@Transactional事务范围
 * 2. 远程调用失败直接抛异常，不进入本地事务
 * 3. 本地事务只操作本地数据库
 */
@Override
public void stockIn(StockDTO dto) {
    // 步骤1：远程调用商品服务（事务外）
    // ↓ 为什么移出事务？避免远程调用失败导致本地事务回滚，但远程服务无感知
    R<ProductDTO> result = remoteProductService.getById(dto.getProductId());
    if (result == null || result.getData() == null) {
        throw new BusinessException("商品不存在");  // ← 远程调用失败直接抛异常
    }
    String productName = result.getData().getName();

    // 步骤2-3：本地事务操作（事务内）
    doStockIn(dto, productName);  // ← 调用私有方法执行本地数据库操作
}

/**
 * 入库本地事务（私有方法）
 * 
 * ⚠️ @Transactional只管理本地事务（库存表+日志表），不涉及远程调用
 */
@Transactional(rollbackFor = Exception.class)
private void doStockIn(StockDTO dto, String productName) {
    // 本地数据库操作（insert/update库存、insert日志）
}
```

---

**解决方案对比表**：

| 方案 | 核心思路 | 适用场景 | 性能开销 | 架构复杂度 |
|------|---------|---------|---------|-----------|
| **方案1：拆分远程调用到事务外** | 远程调用移出@Transactional范围 | ✅ 只读查询的远程调用 | ✅ 无额外开销 | ✅ 简单易用 |
| **方案2：引入Seata分布式事务框架** | 使用Seata AT模式保证跨服务一致性 | ✅ 跨服务写操作 | ⚠️ 性能开销大 | ⚠️ 架构复杂度高 |
| **方案3：最终一致性补偿机制** | 消息队列+本地消息表+补偿重试 | ✅ 高并发复杂业务流程 | ⚠️ 实时一致性弱 | ⚠️ 实现复杂 |

---

**小白避坑指南**：

| 常见错误 | 错误原因 | 正确做法 |
|---------|---------|---------|
| ❌ 远程调用在@Transactional事务内 | 本地事务无法管理远程调用 | ✅ 将远程调用移出@Transactional范围 |
| ❌ 以为@Transactional能管理所有事务 | @Transactional只能管理本地数据库事务 | ✅ 理解分布式事务需要专门框架（Seata） |
| ❌ 没有考虑远程调用失败场景 | 远程调用失败时本地事务回滚，但远程服务可能已执行 | ✅ 远程调用失败直接抛异常，不进入本地事务 |

---

**实战经验总结**：

- ✅ **当前项目采用方案1**：拆分远程调用到事务外（简单易用，适合学习项目）
- ✅ **远程调用只读查询**：stockIn方法中remoteProductService.getById()是只读查询，无分布式写操作
- ✅ **未来扩展考虑**：如果需要跨服务写操作，则需引入Seata或消息队列最终一致性方案

---

### 7.4 本章小结

**核心要点**：
- ✅ 分布式事务：跨多个服务保证数据一致性
- ✅ Seata框架：阿里开源分布式事务框架
- ✅ AT模式：自动补偿模式，Seata自动记录undo_log

**下章预告**：第8章详细讲解SpringCloud Alibaba生态全景（组件矩阵、版本兼容）

---

## 第8章 SpringCloud Alibaba生态全景

### 8.1 组件矩阵

**SpringCloud Alibaba组件表格**：

| 组件 | 作用 | 官网 | 项目中是否使用 |
|------|------|------|--------------|
| **Nacos** | 注册中心 + 配置中心 | https://nacos.io | ✅ 使用（服务注册发现、配置管理） |
| **Sentinel** | 流量控制 + 熔断降级 | https://sentinel.guard.io | ❌ 未使用（可扩展） |
| **Seata** | 分布式事务 | https://seata.io | ❌ 未使用（可扩展） |
| **RocketMQ** | 消息队列 | https://rocketmq.apache.org | ❌ 未使用（可扩展） |
| **Dubbo** | RPC框架 | https://dubbo.apache.org | ❌ 未使用（项目用Feign） |
| **Alibaba Cloud OSS** | 对象存储 | https://aliyun.com/product/oss | ❌ 未使用（可扩展） |

---

### 8.2 版本兼容矩阵

**SpringCloud Alibaba版本兼容表**：

| SpringCloud Alibaba | SpringCloud | SpringBoot |
|--------------------|-------------|------------|
| **2021.0.5.0** | 2021.0.x | 2.6.x + 2.7.x |
| **2022.0.0.0** | 2022.0.x | 3.0.x |
| **2.2.x** | Hoxton | 2.2.x |

**项目版本**：
- SpringBoot：2.7.18
- SpringCloud：2021.0.8
- SpringCloud Alibaba：2021.0.5.0
- 版本兼容：✅ 正确（SpringBoot 2.7.x + SpringCloud 2021.0.x + SpringCloud Alibaba 2021.0.5.0）

---

### 8.3 本章小结

**核心要点**：
- ✅ SpringCloud Alibaba组件：Nacos、Sentinel、Seata、RocketMQ、Dubbo、OSS
- ✅ 版本兼容：SpringBoot + SpringCloud + SpringCloud Alibaba版本匹配

---

## 全文总结

### 核心知识回顾

通过8章学习，你掌握了微服务架构的核心知识：

| 知识领域 | 学习重点 | 项目中应用 |
|---------|---------|-----------|
| **微服务架构** | 服务拆分、服务通信、服务注册发现、Gateway网关 | 项目5个微服务架构理解 |
| **服务发现** | Nacos Discovery、负载均衡策略 | 所有微服务注册到Nacos |
| **Feign远程调用** | @FeignClient、接口定义、降级工厂 | 商品服务调用库存服务 |
| **Gateway网关** | 路由配置、Predicate断言、Filter过滤器 | sca-gateway网关服务 |
| **负载均衡** | Ribbon策略（轮询、随机、权重） | Feign和Gateway内置Ribbon |
| **熔断降级** | Sentinel流量控制、熔断策略 | 可扩展使用 |
| **分布式事务** | Seata框架、AT模式、TCC模式 | 可扩展使用 |

---

### 下一步学习建议

- **实战练习**：打开项目代码，查看Gateway路由配置、Feign接口定义、降级工厂实现
- **深入学习**：阅读SpringCloud Alibaba官方文档，了解更多组件细节
- **扩展学习**：集成Sentinel熔断降级、Seata分布式事务（项目扩展）

---

**文档结束**

> 作者：Senior Developer（高级开发工程师）
> 
> 项目：sca-sale-demo（Java微服务商城系统）
> 
> 文档版本：v1.0
> 
> 最后更新：2026-06-30