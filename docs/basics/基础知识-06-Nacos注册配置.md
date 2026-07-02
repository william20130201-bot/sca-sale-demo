# 基础知识-06-Nacos注册配置

> **文档说明**：本文档是基础知识补课系列的第6册，讲解Nacos注册中心与配置中心的核心概念和实际应用。
> 
> **前置知识**：需先学完第1册（Java现代基础）、第2册（SpringBoot核心）
> 
> **对应项目代码**：所有5个微服务的bootstrap.yml配置 + Nacos控制台操作
> 
> **学习目标**：理解服务注册发现原理、掌握Nacos配置中心用法、学会命名空间和分组管理

---

## 目录

- [第1章：服务注册中心概述](#第1章-服务注册中心概述)
- [第2章：Nacos安装与启动](#第2章-nacos安装与启动)
- [第3章：服务注册发现](#第3章-服务注册发现)
- [第4章：配置中心用法](#第4章-配置中心用法)
- [第5章：Nacos集群部署](#第5章-nacos集群部署)
- [第6章：Nacos vs Eureka vs Consul](#第6章-nacos-vs-eureka-vs-consul)

---

## 第1章 服务注册中心概述

### 1.1 为什么需要服务注册中心？

#### **小白类比：从"手工通信录"到"智能通讯录"**

**传统方式（手工通信录）**：
```java
// ❌ 传统方式：硬编码服务地址（手工通信录）
@RestController
public class ProductController {
    
    // ↓ 硬编码库存服务地址（手工写死）
    private final String INVENTORY_SERVICE_URL = "http://192.168.1.100:8004";  // ← 库存服务IP和端口写死
    
    @GetMapping("/product/{id}/stock")
    public Integer getStock(@PathVariable Long id) {
        // ↓ 手工调用库存服务（需要知道IP和端口）
        String url = INVENTORY_SERVICE_URL + "/inventory/stock/" + id;  // ← 拼接URL
        Integer stock = restTemplate.getForObject(url, Integer.class);  // ← 手工HTTP调用
        return stock;
    }
}
// ↑ 问题1：IP地址变化时，所有调用方都需要修改代码
// ↑ 问题2：库存服务扩容时（新增8005、8006端口），无法自动发现新服务
// ↑ 问题3：库存服务宕机时（8004不可用），无法自动切换到其他实例
// ↑ 问题4：手工维护通信录（IP列表），容易出错且难以管理
```

---

**注册中心方式（智能通讯录）**：
```java
// ✅ 注册中心方式：自动发现服务地址（智能通讯录）
@RequiredArgsConstructor  // ← Lombok注解（自动生成构造器注入）
@RestController
public class ProductController {

    private final DiscoveryClient discoveryClient;  // ← SpringCloud服务发现客户端（智能通讯录，构造器注入最佳实践）
    
    @GetMapping("/product/{id}/stock")
    public Integer getStock(@PathVariable Long id) {
        // ↓ 从注册中心获取库存服务实例列表（自动查询通讯录）
        List<ServiceInstance> instances = discoveryClient.getInstances("sca-inventory");  // ← 根据服务名查询实例列表
        // ↑ discoveryClient.getInstances("sca-inventory")：从Nacos查询服务名="sca-inventory"的所有实例
        // ↑ 返回List<ServiceInstance>：包含IP、端口、元数据等信息
        
        // ↓ 选择一个实例（负载均衡选择）
        ServiceInstance instance = instances.get(0);  // ← 选择第一个实例（实际项目用Ribbon负载均衡）
        // ↑ instances.get(0)：简单选择第一个实例（生产环境会用负载均衡策略选择最优实例）
        
        // ↓ 使用实例地址调用服务（自动获取IP和端口）
        String url = instance.getUri() + "/inventory/stock/" + id;  // ← instance.getUri()返回http://IP:端口
        Integer stock = restTemplate.getForObject(url, Integer.class);  // ← HTTP调用（地址自动获取）
        return stock;
    }
}
// ↑ 优势1：服务地址变化时，注册中心自动更新，调用方无需修改代码
// ↑ 优势2：服务扩容时，新实例自动注册到Nacos，调用方自动发现新实例
// ↑ 优势3：服务宕机时，Nacos自动剔除失效实例，调用方自动切换到健康实例
// ↑ 优势4：无需手工维护通信录，注册中心自动管理服务列表
```

---

#### **对比总结**

| 维度 | 传统硬编码方式 | 注册中心方式 |
|------|--------------|-------------|
| **服务地址管理** | 手工维护IP列表 | 自动注册发现 |
| **服务扩容** | 手工添加新IP | 自动注册新实例 |
| **服务宕机处理** | 手工删除失效IP | 自动剔除失效实例 |
| **负载均衡** | 手工编写负载逻辑 | 注册中心+Ribbon自动负载 |
| **配置维护成本** | 高（每次变化都需修改代码） | 低（注册中心自动管理） |
| **适用场景** | 单体架构（服务数量少） | 微服务架构（服务数量多） |

---

### 1.2 服务注册中心演进历程

#### **演进阶段1：手工配置（JDK1.6时代）**

**场景**：单体架构，服务数量少（如用户服务、订单服务2-3个）

**方式**：
```properties
# application.properties（手工配置服务地址）
order.service.url=http://192.168.1.100:8001
user.service.url=http://192.168.1.101:8002
```

**问题**：
- ❌ IP地址变化时需要修改配置文件并重启服务
- ❌ 服务扩容时需要手工添加新配置
- ❌ 无法自动感知服务健康状态（宕机无法自动切换）

---

#### **演进阶段2：注册中心（微服务时代）**

**场景**：微服务架构，服务数量多（如项目中的5个微服务）

**方式**：
```yaml
# bootstrap.yml（配置注册中心地址）
spring:
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848  # ← Nacos注册中心地址（所有服务自动注册到这里）
```

**优势**：
- ✅ 服务启动时自动注册IP和端口到Nacos
- ✅ 服务停止时自动从Nacos剔除
- ✅ 服务调用方自动从Nacos获取实例列表
- ✅ 支持负载均衡、健康检查、元数据管理

---

### 1.3 注册中心核心概念

#### **核心概念表格**

| 概念 | 定义 | 类比 | 示例 |
|------|------|------|------|
| **服务注册** | 服务启动时将IP、端口、服务名写入注册中心 | 新员工入职登记 | `sca-system` 启动时注册IP:192.168.1.100 端口:8002 |
| **服务发现** | 服务调用方从注册中心查询目标服务实例列表 | 查通讯录找人 | `sca-product` 查询 `sca-inventory` 实例列表 |
| **健康检查** | 注册中心定期检测服务是否存活 | 定期打卡检查员工在职状态 | Nacos每5秒心跳检测服务健康状态 |
| **服务实例** | 一个服务的具体运行实例（IP+端口） | 一个员工的具体工位 | `sca-inventory` 实例1：192.168.1.100:8004 |
| **负载均衡** | 从多个实例中选择一个实例调用 | 从多个员工中选择一个处理请求 | Ribbon轮询选择实例1、实例2、实例3... |
| **元数据** | 服务实例的附加信息（如版本、权重） | 员工的附加信息（如部门、职位） | `sca-inventory` 元数据：version=1.0, weight=80 |

---

#### **注册中心工作流程图**

```mermaid
flowchart TD
    A[服务启动] --> B[服务注册<br/>发送IP、端口、服务名到Nacos]
    B --> C[Nacos存储服务实例列表<br/>服务名 → 实例列表]
    C --> D[服务调用方查询<br/>根据服务名查询实例列表]
    D --> E[负载均衡选择实例<br/>从多个实例中选择一个]
    E --> F[调用目标服务<br/>使用实例IP和端口调用]
    F --> G[健康检查<br/>Nacos定期心跳检测]
    G --> H{服务是否存活?}
    H -->|存活| I[保持注册状态]
    H -->|宕机| J[剔除失效实例]
    
    style A fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style C fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style D fill:#F9F0FF,stroke:#722ED1,color:#531DAB
    style E fill:#FFF1F0,stroke:#F5222D,color:#CF1322
    style F fill:#E6FFFB,stroke:#13C2C2,color:#08979C
    style G fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style H fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style I fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style J fill:#FFF1F0,stroke:#F5222D,color:#CF1322
```

---

### 1.4 Nacos是什么？

#### **官方定义**

**Nacos**（Dynamic Naming and Configuration Service）：阿里巴巴开源的动态服务发现、配置管理和服务管理平台。

**通俗解释**：Nacos = 注册中心 + 配置中心（两个功能合一）

---

#### **Nacos两大核心功能**

**功能1：服务注册发现（注册中心）**
- 服务启动时自动注册IP、端口到Nacos
- 服务调用方自动从Nacos获取实例列表
- 支持健康检查、负载均衡、元数据管理

**功能2：动态配置管理（配置中心）**
- 配置文件集中存储在Nacos（如数据库配置、Redis配置）
- 配置修改后自动推送到所有服务实例（无需重启）
- 支持命名空间、分组、多环境配置管理

---

#### **为什么项目选择Nacos？**

**理由1：阿里生态兼容**
- 项目使用SpringCloud Alibaba全家桶
- Nacos是SpringCloud Alibaba官方推荐的注册+配置中心
- 与SpringCloud无缝集成

**理由2：功能全面**
- 同时提供注册中心 + 配置中心（一个组件解决两个问题）
- 支持持久化存储（MySQL存储配置和服务数据）
- 支持集群部署（生产环境高可用）

**理由3：国内生态完善**
- 阿里开源项目，中文文档完善
- 国内大量企业使用（阿里、腾讯、华为等）
- 社区活跃，问题容易解决

---

### 1.5 本章小结

**核心要点**：
- ✅ 注册中心解决服务地址管理问题（从硬编码 → 自动发现）
- ✅ 注册中心演进：手工配置 → 注册中心（微服务时代必备）
- ✅ 核心概念：服务注册、服务发现、健康检查、服务实例、负载均衡、元数据
- ✅ Nacos = 注册中心 + 配置中心（两大功能合一）
- ✅ 项目选择Nacos原因：阿里生态、功能全面、国内生态完善

**下章预告**：第2章详细讲解Nacos安装与启动（Windows环境、端口配置、控制台访问）

---

## 第2章 Nacos安装与启动

### 2.1 Nacos版本选择

#### **项目Nacos版本**

**项目使用版本**：Nacos 2.5.2（已在01-环境安装手册中安装）

**版本兼容关系**：
```yaml
# 项目技术栈版本对应关系
SpringBoot: 2.7.18
SpringCloud: 2021.0.8
SpringCloud Alibaba: 2021.0.5.0
Nacos: 2.5.2  # ← 与SpringCloud Alibaba版本兼容
```

**VSCode查看项目Nacos版本**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-gateway/pom.xml`
3. 搜索 `<nacos.version>` 关键字
4. 查看 `<version>2.5.2</version>` 标签

---

### 2.2 Nacos安装位置

#### **项目Nacos安装路径**

**安装位置**：`D:\DevelopmentTools\nacos-server-2.5.2\`（Windows免安装版）

**VSCode查看安装路径**：
1. 打开VSCode
2. 在左侧文件树展开 `docs/01-环境安装手册.md`
3. 搜索 "Nacos安装位置" 关键字
4. 查看 `D:\DevelopmentTools\nacos-server-2.5.2\` 路径

---

#### **Nacos目录结构**

```
D:\DevelopmentTools\nacos-server-2.5.2\
├── bin/                           ← 启动脚本目录
│   ├── startup.cmd                ← Windows启动脚本（单机模式）
│   ├── startup.sh                 ← Linux启动脚本（单机模式）
│   ├── shutdown.cmd               ← Windows停止脚本
│   └── shutdown.sh                ← Linux停止脚本
├── conf/                          ← 配置文件目录
│   ├── application.properties     ← Nacos自身配置（端口、数据库等）
│   ├── nacos-log.properties       ← 日志配置
│   └── schema.sql                 ← 数据库表结构（MySQL持久化）
├── logs/                          ← 日志目录
│   ├── nacos.log                  ← Nacos运行日志
│   └── naming-server.log          ← 服务注册日志
├── data/                          ← 数据目录（默认存储）
│   ├── config-data/               ← 配置数据存储（默认Derby数据库）
│   └── naming-data/               ← 服务注册数据存储
└── target/                        ← Nacos核心Jar包
    └── nacos-server.jar           ← Nacos服务Jar包
```

---

### 2.3 Nacos启动方式

#### **启动方式1：单机模式（开发环境推荐）** ⭐

**启动命令**：
```bash
# Windows PowerShell启动（单机模式）
cd D:\DevelopmentTools\nacos-server-2.5.2\bin
.\startup.cmd -m standalone
# ↑ cd：切换到Nacos bin目录
# ↑ startup.cmd：Windows启动脚本
# ↑ -m standalone：单机模式启动（不依赖集群，适合开发环境）
```

**启动日志输出**：
```log
# ↓ Nacos启动日志（PowerShell输出）
,--.  ,--. ,--.   ,--. ,--.       ,--. ,--.   ,--.   ,--.
|   '--'  | '   '--'  | '--'  '--'    '--' '   '--'  | '--'
|        --'        --'  --'        --'       --'  --'
`--'   '--'    `--'   '--' `--'  '--'    `--' `--'   '--'

Nacos is starting with standalone mode...

Nacos started successfully in stand alone mode.  # ← 启动成功提示
```

---

#### **启动方式2：集群模式（生产环境推荐）**

**启动命令**：
```bash
# Linux启动（集群模式）
cd /opt/nacos/bin
sh startup.sh
# ↑ 不加 -m standalone 参数，默认集群模式
# ↑ 需要配置集群节点（cluster.conf文件）
```

---

### 2.4 Nacos端口配置

#### **默认端口**

**Nacos默认端口**：8848

**端口说明**：
- **8848端口**：Nacos主端口（HTTP API + Web控制台）
- **9848端口**：Nacos客户端gRPC端口（服务注册通信）
- **9849端口**：Nacos服务端gRPC端口（集群间通信）

---

#### **修改端口方式**

**修改配置文件**：
```properties
# conf/application.properties（Nacos配置文件）
server.port=8848  # ← Nacos主端口（可修改为其他端口，如8849）
```

**VSCode查看配置文件**：
1. 打开VSCode
2. 在左侧文件树展开 `D:\DevelopmentTools\nacos-server-2.5.2\conf\`
3. 双击 `application.properties` 文件打开
4. 搜索 `server.port` 关键字
5. 查看端口配置 `8848`

---

### 2.5 Nacos控制台访问

#### **控制台地址**

**Web控制台**：http://127.0.0.1:8848/nacos

**访问步骤**：
1. 启动Nacos服务（执行 `startup.cmd -m standalone`）
2. 打开浏览器（Chrome或Edge）
3. 输入地址：http://127.0.0.1:8848/nacos
4. 进入Nacos控制台登录页

---

#### **控制台登录**

**默认账号密码**：
- **用户名**：`nacos`
- **密码**：`nacos`

**登录步骤**：
1. 在登录页输入用户名：`nacos`
2. 输入密码：`nacos`
3. 点击"登录"按钮
4. 进入Nacos控制台首页

---

#### **控制台首页界面**

**控制台左侧菜单**：
- **配置管理**：配置列表、历史版本、监听查询
- **服务管理**：服务列表、详情、订阅者列表
- **命名空间**：命名空间管理（多环境隔离）
- **集群管理**：集群节点列表（集群部署时查看）

**控制台右侧内容**：
- **服务列表**：显示所有注册的服务（如 sca-gateway、sca-auth、sca-system等）
- **配置列表**：显示所有配置文件（如 application-dev.yml、application-prod.yml）
- **健康状态**：显示Nacos集群健康状态（单机模式显示单个节点）

---

### 2.6 Nacos停止方式

#### **停止命令**

```bash
# Windows PowerShell停止
cd D:\DevelopmentTools\nacos-server-2.5.2\bin
.\shutdown.cmd
# ↑ shutdown.cmd：Windows停止脚本
# ↑ 执行后Nacos服务停止，端口8848释放
```

---

### 2.7 本章小结

**核心要点**：
- ✅ Nacos版本选择：2.5.2（与项目SpringCloud Alibaba版本兼容）
- ✅ 安装位置：`D:\DevelopmentTools\nacos-server-2.5.2\`（Windows免安装版）
- ✅ 启动方式：单机模式 `startup.cmd -m standalone`（开发环境推荐）
- ✅ 默认端口：8848（主端口 + 9848/9849 gRPC端口）
- ✅ 控制台访问：http://127.0.0.1:8848/nacos（用户名密码：nacos/nacos）
- ✅ 停止方式：`shutdown.cmd`（停止脚本）

**下章预告**：第3章详细讲解服务注册发现（项目中5个微服务如何注册到Nacos）

---

## 第3章 服务注册发现

### 3.1 服务注册核心注解

#### **核心注解：@EnableDiscoveryClient**

**注解作用**：开启SpringCloud服务注册发现功能（服务启动时自动注册到Nacos）

**注解位置**：微服务启动类上

---

**项目代码定位**：
- 文件：`sca-gateway/src/main/java/com/zhengyu/sca/gateway/GatewayApplication.java`
- 文件：`sca-auth/src/main/java/com/zhengyu/sca/auth/AuthApplication.java`
- 文件：`sca-system/src/main/java/com/zhengyu/sca/system/SystemApplication.java`
- 文件：`sca-product/src/main/java/com/zhengyu/sca/product/ProductApplication.java`
- 文件：`sca-inventory/src/main/java/com/zhengyu/sca/inventory/InventoryApplication.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-gateway/src/main/java/com/zhengyu/sca/gateway/`
3. 双击 `GatewayApplication.java` 文件打开
4. 查看启动类上的 `@EnableDiscoveryClient` 注解

---

**项目代码示例**：
```java
package com.zhengyu.sca.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;  // ← 导入服务发现注解

@SpringBootApplication
@EnableDiscoveryClient  // ← 开启服务注册发现（服务启动时自动注册到Nacos）
// ↑ @EnableDiscoveryClient：SpringCloud服务发现注解
// ↑ 作用1：启动时自动注册服务到Nacos（注册服务名=sca-gateway）
// ↑ 作用2：注册IP和端口（IP=本机IP，端口=application.yml配置的8000）
// ↑ 作用3：定期发送心跳到Nacos（每5秒一次，维持注册状态）
public class GatewayApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);  // ← SpringBoot启动方法
        // ↑ SpringApplication.run()：启动SpringBoot应用
        // ↑ 启动过程中自动注册服务到Nacos（由@EnableDiscoveryClient触发）
    }
}
```

---

### 3.2 服务注册配置

#### **bootstrap.yml配置详解**

**配置作用**：配置Nacos注册中心地址和服务元数据

**配置位置**：微服务的 `bootstrap.yml` 配置文件

---

**项目代码定位**：
- 文件：`sca-gateway/src/main/resources/bootstrap.yml`
- 文件：`sca-auth/src/main/resources/bootstrap.yml`
- 文件：`sca-system/src/main/resources/bootstrap.yml`
- 文件：`sca-product/src/main/resources/bootstrap.yml`
- 文件：`sca-inventory/src/main/resources/bootstrap.yml`

**VSCode查看配置**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-gateway/src/main/resources/`
3. 双击 `bootstrap.yml` 文件打开
4. 查看Nacos注册配置

---

**项目配置示例**：
```yaml
# sca-gateway/src/main/resources/bootstrap.yml（网关服务配置）
server:
  port: 8000  # ← 网关服务端口（服务注册时使用此端口）

spring:
  application:
    name: sca-gateway  # ← 服务名（注册到Nacos的名称，服务发现时根据此名称查询）
    # ↑ spring.application.name：服务名（必须配置，其他服务根据此名称发现）
  
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848  # ← Nacos注册中心地址
        # ↑ server-addr：Nacos服务器IP和端口（服务注册到这个地址）
        # ↑ 127.0.0.1：本机IP（Nacos在本机运行）
        # ↑ 8848：Nacos端口（默认端口）
        
        namespace: public  # ← 命名空间（服务注册到哪个命名空间）
        # ↑ namespace：命名空间ID（默认public命名空间）
        # ↑ 用于多环境隔离（如dev命名空间、prod命名空间）
        
        group: DEFAULT_GROUP  # ← 分组（服务注册到哪个分组）
        # ↑ group：分组名称（默认DEFAULT_GROUP）
        # ↑ 用于服务分组管理（如订单服务组、用户服务组）
        
        service: ${spring.application.name}  # ← 服务名（默认使用spring.application.name）
        # ↑ service：注册到Nacos的服务名（可自定义，默认使用应用名）
        
        weight: 1  # ← 权重（负载均衡权重，默认1）
        # ↑ weight：实例权重（权重越大，负载均衡被选中概率越高）
        # ↑ 例如：weight=80被选中概率高，weight=20被选中概率低
        
        metadata:
          version: 1.0  # ← 元数据版本
          preserved.register.source: SPRING_CLOUD  # ← 注册来源标记
          # ↑ metadata：元数据（附加信息，如版本、环境、自定义标签）
```

---

#### **配置参数详解表格**

| 参数 | 作用 | 默认值 | 示例 |
|------|------|--------|------|
| **server-addr** | Nacos注册中心地址 | 127.0.0.1:8848 | `127.0.0.1:8848` |
| **namespace** | 命名空间ID | public（默认） | `dev`、`prod` |
| **group** | 分组名称 | DEFAULT_GROUP（默认） | `ORDER_GROUP`、`USER_GROUP` |
| **service** | 注册服务名 | ${spring.application.name} | `sca-gateway` |
| **weight** | 负载均衡权重 | 1（默认） | `1`、`80`、`20` |
| **metadata** | 元数据信息 | 无 | `version: 1.0` |

---

### 3.3 服务注册流程

#### **服务注册流程图**

```mermaid
flowchart TD
    A[微服务启动<br/>SpringBoot run] --> B[加载bootstrap.yml<br/>读取Nacos配置]
    B --> C[触发@EnableDiscoveryClient<br/>开启服务注册]
    C --> D[连接Nacos Server<br/>发送注册请求]
    D --> E[Nacos接收注册请求<br/>存储服务实例信息]
    E --> F[服务实例列表更新<br/>服务名 → 实例列表]
    F --> G[Nacos返回注册成功<br/>服务注册完成]
    G --> H[启动心跳机制<br/>每5秒发送心跳]
    H --> I[Nacos健康检查<br/>维持注册状态]
    
    style A fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style C fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style D fill:#F9F0FF,stroke:#722ED1,color:#531DAB
    style E fill:#FFF1F0,stroke:#F5222D,color:#CF1322
    style F fill:#E6FFFB,stroke:#13C2C2,color:#08979C
    style G fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style H fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style I fill:#E6F3FF,stroke:#1890FF,color:#0050B3
```

---

#### **注册流程详解**

**步骤1：微服务启动**
```java
// GatewayApplication.java（网关启动类）
SpringApplication.run(GatewayApplication.class, args);
// ↑ SpringApplication.run()：启动SpringBoot应用
// ↑ 加载bootstrap.yml配置文件
```

---

**步骤2：加载bootstrap.yml配置**
```yaml
# bootstrap.yml加载过程（SpringBoot启动时）
spring:
  application:
    name: sca-gateway  # ← 第1步：读取服务名
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848  # ← 第2步：读取Nacos地址
        namespace: public  # ← 第3步：读取命名空间
        group: DEFAULT_GROUP  # ← 第4步：读取分组
```

---

**步骤3：触发@EnableDiscoveryClient注解**
```java
// @EnableDiscoveryClient注解处理过程（SpringBoot启动时）
@EnableDiscoveryClient
// ↑ SpringBoot扫描到@EnableDiscoveryClient注解
// ↑ 自动注册NacosServiceRegistry组件（服务注册实现类）
// ↑ 调用NacosServiceRegistry.register()方法执行注册
```

---

**步骤4：连接Nacos发送注册请求**
```java
// NacosServiceRegistry.register()方法源码（SpringCloud Alibaba内部实现）
public void register(NacosRegistration registration) {
    // ↓ 构造注册请求参数
    String serviceName = registration.getServiceId();  // ← 服务名：sca-gateway
    String group = registration.getGroup();  // ← 分组：DEFAULT_GROUP
    String namespace = registration.getNamespace();  // ← 命名空间：public
    Instance instance = new Instance();  // ← 实例对象（包含IP、端口、元数据）
    instance.setIp(registration.getHost());  // ← 实例IP：192.168.1.100
    instance.setPort(registration.getPort());  // ← 实例端口：8000
    instance.setWeight(registration.getWeight());  // ← 权重：1
    instance.setMetadata(registration.getMetadata());  // ← 元数据：{version: 1.0}
    
    // ↓ 发送注册请求到Nacos（HTTP POST请求）
    namingService.registerInstance(serviceName, group, instance);
    // ↑ namingService：Nacos客户端SDK（与Nacos Server通信）
    // ↑ registerInstance()：发送注册请求到Nacos（POST /nacos/v1/ns/instance）
}
```

---

**步骤5：Nacos接收注册请求**
```java
// Nacos Server接收注册请求（Nacos内部实现）
@PostMapping("/nacos/v1/ns/instance")
public String registerInstance(HttpServletRequest request) {
    // ↓ 解析注册请求参数
    String serviceName = request.getParameter("serviceName");  // ← 服务名
    String ip = request.getParameter("ip");  // ← 实例IP
    int port = Integer.parseInt(request.getParameter("port"));  // ← 实例端口
    String group = request.getParameter("groupName");  // ← 分组
    
    // ↓ 存储服务实例信息（写入内存Map + 持久化到数据库）
    serviceManager.registerInstance(namespace, serviceName, group, ip, port);
    // ↑ serviceManager：Nacos服务管理器
    // ↑ registerInstance()：存储服务实例信息到内存和数据库
    
    return "ok";  // ← 返回注册成功
}
```

---

**步骤6：服务实例列表更新**
```java
// Nacos服务实例列表存储结构（内存Map）
Map<String, Map<String, Service>> serviceMap = new ConcurrentHashMap<>();
// ↑ serviceMap：服务存储Map（数据结构）
// ↑ Key1：命名空间ID（如public）
// ↑ Key2：服务名@@分组名（如sca-gateway@@DEFAULT_GROUP）
// ↑ Value：Service对象（包含实例列表、元数据等）

// ↓ 服务实例列表存储示例
public class Service {
    private String name;  // ← 服务名：sca-gateway
    private String groupName;  // ← 分组名：DEFAULT_GROUP
    private List<Instance> instances;  // ← 实例列表（存储所有实例）
    // ↑ instances：实例列表（如[{IP:192.168.1.100, Port:8000}, {IP:192.168.1.101, Port:8000}]）
}
```

---

**步骤7：启动心跳机制**
```java
// Nacos客户端心跳线程（维持注册状态）
public class BeatTask implements Runnable {
    
    @Override
    public void run() {
        // ↓ 每5秒发送心跳到Nacos（HTTP PUT请求）
        BeatInfo beatInfo = new BeatInfo();
        beatInfo.setServiceName(serviceName);  // ← 服务名
        beatInfo.setIp(ip);  // ← 实例IP
        beatInfo.setPort(port);  // ← 实例端口
        beatInfo.setWeight(weight);  // ← 权重
        
        // ↓ 发送心跳请求（PUT /nacos/v1/ns/instance/beat）
        namingService.sendBeat(beatInfo);
        // ↑ sendBeat()：发送心跳到Nacos（每5秒一次）
        // ↑ Nacos收到心跳后更新实例健康状态为"健康"
        
        // ↓ 5秒后再次发送心跳（循环执行）
        Thread.sleep(5000);  // ← 等待5秒
        run();  // ← 递归调用（循环发送心跳）
    }
}
```

---

### 3.4 Nacos控制台查看服务列表

#### **访问控制台**

**控制台地址**：http://127.0.0.1:8848/nacos

**登录账号**：用户名 `nacos`，密码 `nacos`

---

#### **服务列表页面**

**左侧菜单**：点击"服务管理" → "服务列表"

**服务列表表格**：

| 服务名 | 分组名称 | 实例数 | 健康实例 | 触发保护阈值 | 操作 |
|--------|---------|--------|---------|-------------|------|
| **sca-gateway** | DEFAULT_GROUP | 1 | 1 | false | 详情、订阅者 |
| **sca-auth** | DEFAULT_GROUP | 1 | 1 | false | 详情、订阅者 |
| **sca-system** | DEFAULT_GROUP | 1 | 1 | false | 详情、订阅者 |
| **sca-product** | DEFAULT_GROUP | 1 | 1 | false | 详情、订阅者 |
| **sca-inventory** | DEFAULT_GROUP | 1 | 1 | false | 详情、订阅者 |

---

#### **服务详情页面**

**点击服务名"详情"按钮**：查看服务实例详情

**实例详情表格**：

| IP | 端口 | 权重 | 健康状态 | 元数据 | 注册时间 |
|----|------|------|---------|--------|---------|
| **192.168.1.100** | 8000 | 1 | 健康 | {version: 1.0} | 2026-06-30 10:00:00 |

---

### 3.5 服务发现（调用方查询服务）

#### **服务发现方式**

**方式1：DiscoveryClient查询（手工查询）**
```java
// 手工查询服务实例列表（不推荐）
@Autowired
private DiscoveryClient discoveryClient;  // ← SpringCloud服务发现客户端

public void queryInstances() {
    // ↓ 查询服务实例列表（根据服务名查询）
    List<ServiceInstance> instances = discoveryClient.getInstances("sca-inventory");
    // ↑ discoveryClient.getInstances("sca-inventory")：从Nacos查询服务名=sca-inventory的所有实例
    // ↑ 返回List<ServiceInstance>：实例列表（包含IP、端口、元数据等）
    
    // ↓ 打印实例信息（调试查看）
    for (ServiceInstance instance : instances) {
        System.out.println("IP: " + instance.getHost());  // ← 实例IP
        System.out.println("Port: " + instance.getPort());  // ← 实例端口
        System.out.println("URI: " + instance.getUri());  // ← 实例URI（http://IP:Port）
        System.out.println("Metadata: " + instance.getMetadata());  // ← 元数据
    }
}
```

---

**方式2：Feign声明式调用（推荐）** ⭐

**项目代码定位**：
- 文件：`sca-api/src/main/java/com/zhengyu/sca/api/feign/InventoryFeignClient.java`

**VSCode查看代码**：
1. 打开VSCode
2. 在左侧文件树展开 `sca-api/src/main/java/com/zhengyu/sca/api/feign/`
3. 双击 `InventoryFeignClient.java` 文件打开
4. 查看Feign接口定义

---

**项目代码示例**：
```java
package com.zhengyu.sca.api.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "sca-inventory", fallbackFactory = InventoryFeignClientFallbackFactory.class)
// ↑ @FeignClient：Feign客户端注解（声明式服务调用）
// ↑ name = "sca-inventory"：服务名（Feign根据服务名从Nacos查询实例列表）
// ↑ fallbackFactory：降级工厂（服务调用失败时执行降级逻辑）
public interface InventoryFeignClient {
    
    @GetMapping("/inventory/stock/{productId}")
    Integer getStock(@PathVariable("productId") Long productId);
    // ↑ @GetMapping：Feign映射GET请求（对应sca-inventory服务的接口）
    // ↑ /inventory/stock/{productId}：目标服务接口路径
    // ↑ Feign自动执行：查询Nacos → 选择实例 → HTTP调用 → 返回结果
}
```

---

**Feign调用流程详解**：

```mermaid
flowchart TD
    A[sca-product调用<br/>inventoryFeignClient.getStock] --> B[Feign拦截调用<br/>解析接口映射]
    B --> C[查询Nacos<br/>根据服务名查询实例列表]
    C --> D[负载均衡<br/>Ribbon选择一个实例]
    D --> E[构造HTTP请求<br/>拼接URL: http://IP:Port/path]
    E --> F[发送HTTP请求<br/>调用sca-inventory服务]
    F --> G[sca-inventory处理<br/>返回库存数据]
    G --> H[Feign返回结果<br/>Integer库存值]
    
    style A fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style C fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style D fill:#F9F0FF,stroke:#722ED1,color:#531DAB
    style E fill:#FFF1F0,stroke:#F5222D,color:#CF1322
    style F fill:#E6FFFB,stroke:#13C2C2,color:#08979C
    style G fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style H fill:#E6F3FF,stroke:#1890FF,color:#0050B3
```

---

### 3.6 本章小结

**核心要点**：
- ✅ 服务注册核心注解：`@EnableDiscoveryClient`（开启服务注册发现）
- ✅ bootstrap.yml配置：`server-addr`（Nacos地址）、`namespace`（命名空间）、`group`（分组）
- ✅ 服务注册流程：启动 → 加载配置 → 注册到Nacos → 心跳维持
- ✅ Nacos控制台：查看服务列表、实例详情、健康状态
- ✅ 服务发现方式：DiscoveryClient查询、Feign声明式调用（推荐）

**下章预告**：第4章详细讲解配置中心用法（命名空间、分组、Data ID、动态配置刷新）

---

## 第4章 配置中心用法

### 4.1 为什么需要配置中心？

#### **传统配置管理问题**

**问题1：配置分散**
```yaml
# ❌ 传统方式：每个微服务都有独立的配置文件
# sca-gateway/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sca_gateway  # ← 网关数据库配置
    
# sca-system/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sca_system  # ← 系统数据库配置
    
# ↑ 问题：配置分散在5个微服务中，修改时需要逐个修改5个文件
```

---

**问题2：配置修改需要重启服务**
```yaml
# ❌ 传统方式：修改配置需要重启服务
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sca_system  # ← 数据库配置
    
# ↓ 修改数据库连接地址（如切换到生产环境数据库）
spring:
  datasource:
    url: jdbc:mysql://192.168.1.200:3306/sca_system_prod  # ← 生产数据库
    
# ↑ 修改后需要重启sca-system服务才能生效（重启过程服务不可用）
```

---

**问题3：多环境配置管理复杂**
```yaml
# ❌ 传统方式：多环境配置文件管理复杂
# application-dev.yml（开发环境）
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sca_system_dev
    
# application-prod.yml（生产环境）
spring:
  datasource:
    url: jdbc:mysql://192.168.1.200:3306/sca_system_prod
    
# ↑ 问题：切换环境时需要修改配置文件名（如dev改为prod）
# ↑ 问题：配置文件需要在代码仓库中管理（敏感信息暴露风险）
```

---

#### **配置中心解决方案**

**优势1：配置集中管理**
```yaml
# ✅ 配置中心：所有配置集中存储在Nacos
# Nacos配置列表（统一管理）
sca-gateway.yml  # ← 网关配置
sca-system.yml  # ← 系统配置
sca-product.yml  # ← 商品配置
sca-inventory.yml  # ← 库存配置

# ↑ 优势：配置集中存储在Nacos，修改时只需修改一处
# ↑ 优势：敏感信息（如数据库密码）不暴露在代码仓库中
```

---

**优势2：动态配置刷新（无需重启）**
```yaml
# ✅ 配置中心：配置修改后自动推送到服务（无需重启）
# Nacos修改配置：sca-system.yml
spring:
  datasource:
    url: jdbc:mysql://192.168.1.200:3306/sca_system_prod  # ← 修改数据库地址
    
# ↑ Nacos自动推送到sca-system服务（无需重启）
# ↑ @RefreshScope注解自动刷新配置（实时生效）
```

---

**优势3：多环境配置隔离**
```yaml
# ✅ 配置中心：命名空间隔离多环境配置
# dev命名空间（开发环境）
sca-system.yml: jdbc:mysql://localhost:3306/sca_system_dev

# prod命名空间（生产环境）
sca-system.yml: jdbc:mysql://192.168.1.200:3306/sca_system_prod

# ↑ 优势：命名空间隔离环境，切换环境只需修改namespace配置
# ↑ 优势：不同环境配置独立管理，互不影响
```

---

### 4.2 Nacos配置中心核心概念

#### **核心概念表格**

| 概念 | 定义 | 类比 | 示例 |
|------|------|------|------|
| **Data ID** | 配置文件的唯一标识（配置名称） | 文件名 | `sca-system.yml`、`sca-product.yml` |
| **Group** | 配置文件的分组（同组配置归类） | 文件夹 | `DEFAULT_GROUP`、`ORDER_GROUP` |
| **命名空间** | 配置的环境隔离（如dev、prod） | 不同仓库 | `dev`命名空间、`prod`命名空间 |
| **配置内容** | 配置文件的具体内容（YAML格式） | 文件内容 | `spring.datasource.url: jdbc:mysql://...` |
| **配置快照** | 配置的历史版本（支持回滚） | 文件版本历史 | `版本1`、`版本2`、`版本3` |

---

### 4.3 命名空间管理

#### **命名空间作用**

**作用**：多环境配置隔离（开发环境、测试环境、生产环境配置分开管理）

---

#### **创建命名空间**

**步骤1：访问Nacos控制台**
- 地址：http://127.0.0.1:8848/nacos
- 登录：用户名 `nacos`，密码 `nacos`

**步骤2：点击"命名空间"菜单**
- 左侧菜单：点击"命名空间"
- 进入命名空间管理页面

**步骤3：点击"新建命名空间"按钮**
- 命名空间ID：`dev`（自定义ID，建议用环境名）
- 命名空间名：`开发环境`（显示名称）
- 描述：`开发环境配置`（描述信息）
- 点击"确定"按钮创建

---

#### **命名空间列表**

| 命名空间ID | 命名空间名 | 配置数 | 描述 | 操作 |
|-----------|-----------|--------|------|------|
| **public** | 公有空间 | 5 | 默认命名空间（保留） | 删除（不可删除） |
| **dev** | 开发环境 | 5 | 开发环境配置 | 编辑、删除 |
| **prod** | 生产环境 | 5 | 生产环境配置 | 编辑、删除 |

---

#### **项目使用命名空间**

**bootstrap.yml配置命名空间**：
```yaml
# sca-system/src/main/resources/bootstrap.yml
spring:
  cloud:
    nacos:
      discovery:
        namespace: dev  # ← 服务注册到dev命名空间（开发环境）
        # ↑ namespace：命名空间ID（如dev、prod）
        # ↑ 服务注册和服务发现都在dev命名空间
        
      config:
        namespace: dev  # ← 配置从dev命名空间读取（开发环境配置）
        # ↑ namespace：命名空间ID（与服务注册命名空间一致）
        # ↑ 从dev命名空间读取配置文件（如sca-system.yml）
```

---

### 4.4 配置文件创建

#### **创建配置文件**

**步骤1：访问Nacos控制台**
- 地址：http://127.0.0.1:8848/nacos
- 登录：用户名 `nacos`，密码 `nacos`

**步骤2：点击"配置管理" → "配置列表"**
- 左侧菜单：点击"配置管理"
- 子菜单：点击"配置列表"
- 进入配置列表页面

**步骤3：点击"+"按钮创建配置**
- **Data ID**：`sca-system.yml`（配置文件名，建议用服务名.yml）
- **Group**：`DEFAULT_GROUP`（分组，默认分组）
- **配置格式**：`YAML`（配置文件格式）
- **配置内容**：输入YAML配置内容（见下方示例）
- 点击"发布"按钮保存配置

---

#### **配置内容示例**

```yaml
# Nacos配置文件：sca-system.yml（系统服务配置）
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver  # ← MySQL驱动类
    url: jdbc:mysql://localhost:3306/sca_system  # ← 数据库连接URL
    username: root  # ← 数据库用户名
    password: root123  # ← 数据库密码（生产环境应加密）
    
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl  # ← SQL日志输出
  global-config:
    db-config:
      logic-delete-field: deleted  # ← 逻辑删除字段
      logic-delete-value: 1  # ← 逻辑删除值
      
server:
  port: 8002  # ← 服务端口（配置中心统一管理）
```

---

### 4.5 配置文件读取

#### **bootstrap.yml配置中心配置**

```yaml
# sca-system/src/main/resources/bootstrap.yml（配置中心配置）
spring:
  application:
    name: sca-system  # ← 服务名（作为Data ID读取配置）
  
  cloud:
    nacos:
      config:
        server-addr: 127.0.0.1:8848  # ← Nacos配置中心地址
        # ↑ server-addr：Nacos服务器地址（配置中心和服务注册共用）
        
        namespace: dev  # ← 命名空间（读取dev命名空间配置）
        # ↑ namespace：命名空间ID（从dev命名空间读取配置）
        
        group: DEFAULT_GROUP  # ← 分组（读取DEFAULT_GROUP分组配置）
        # ↑ group：分组名称（默认DEFAULT_GROUP）
        
        file-extension: yml  # ← 配置文件扩展名
        # ↑ file-extension：配置文件格式（yml、yaml、properties）
        
        # ↓ 自动读取配置文件：${spring.application.name}.${file-extension}
        # ↓ 例如：sca-system.yml（服务名 + 扩展名）
```

---

#### **配置加载流程**

```mermaid
flowchart TD
    A[微服务启动<br/>加载bootstrap.yml] --> B[读取Nacos配置<br/>server-addr、namespace]
    B --> C[构造Data ID<br/>服务名.yml]
    C --> D[查询Nacos配置<br/>GET /nacos/v1/cs/configs]
    D --> E[Nacos返回配置内容<br/>YAML格式字符串]
    E --> F[解析YAML配置<br/>合并到Spring环境]
    F --> G[应用配置生效<br/>注入到Bean]
    
    style A fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style C fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style D fill:#F9F0FF,stroke:#722ED1,color:#531DAB
    style E fill:#FFF1F0,stroke:#F5222D,color:#CF1322
    style F fill:#E6FFFB,stroke:#13C2C2,color:#08979C
    style G fill:#F6FFED,stroke:#52C41A,color:#389E0D
```

---

### 4.6 动态配置刷新

#### **@RefreshScope注解**

**注解作用**：配置修改后自动刷新Bean中的配置值（无需重启服务）

**注解位置**：需要动态刷新配置的Bean类上

---

**项目代码示例**（假设）：
```java
package com.zhengyu.sca.system.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RefreshScope  // ← 动态配置刷新注解（Nacos配置修改后自动刷新）
// ↑ @RefreshScope：SpringCloud动态刷新注解
// ↑ 作用：Nacos配置修改后，SpringCloud自动销毁并重建Bean，重新注入最新配置值
// ↑ 无需重启服务，配置实时生效
public class ConfigController {
    
    @Value("${spring.datasource.url}")  // ← 注入数据库配置
    // ↑ @Value：注入配置值（从Nacos读取）
    // ↑ ${spring.datasource.url}：配置key（对应Nacos配置中的spring.datasource.url）
    private String datasourceUrl;  // ← 数据库URL字段
    
    @GetMapping("/config/datasource-url")
    public String getDatasourceUrl() {
        return datasourceUrl;  // ← 返回数据库URL（配置修改后自动刷新）
    }
}
```

---

#### **动态刷新流程**

```mermaid
flowchart TD
    A[Nacos修改配置<br/>编辑sca-system.yml] --> B[Nacos推送配置变更<br/>Long Polling通知]
    B --> C[微服务接收通知<br/>SpringCloud Config Client]
    C --> D[触发@RefreshScope<br/>销毁旧Bean]
    D --> E[重建新Bean<br/>重新注入最新配置]
    E --> F[配置生效<br/>无需重启服务]
    
    style A fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style C fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style D fill:#F9F0FF,stroke:#722ED1,color:#531DAB
    style E fill:#FFF1F0,stroke:#F5222D,color:#CF1322
    style F fill:#E6FFFB,stroke:#13C2C2,color:#08979C
```

---

### 4.7 本章小结

**核心要点**：
- ✅ 配置中心优势：集中管理、动态刷新、多环境隔离
- ✅ 核心概念：Data ID（配置名）、Group（分组）、命名空间（环境隔离）
- ✅ 命名空间管理：创建dev、prod命名空间，多环境配置隔离
- ✅ 配置文件创建：Nacos控制台创建配置文件（YAML格式）
- ✅ 配置文件读取：bootstrap.yml配置server-addr、namespace、file-extension
- ✅ 动态配置刷新：@RefreshScope注解实现配置实时刷新（无需重启）

**下章预告**：第5章详细讲解Nacos集群部署（集群配置、nginx负载均衡、数据持久化）

---

## 第5章 Nacos集群部署

### 5.1 为什么需要集群部署？

#### **单机模式问题**

**问题1：单点故障**
```
# ❌ 单机模式风险：Nacos宕机导致所有服务不可用
Nacos Server单节点（127.0.0.1:8848）
↓ Nacos宕机（服务器故障、进程崩溃）
↓ 服务无法注册（新服务启动失败）
↓ 服务无法发现（调用方无法获取实例列表）
↓ 整个微服务系统瘫痪（服务注册发现全部失效）
```

---

**问题2：性能瓶颈**
```
# ❌ 单机模式性能瓶颈：高并发场景下Nacos响应慢
微服务数量多（如50个服务）
↓ 每个服务5秒心跳（50 * 5秒 = 250次心跳/5秒）
↓ 每次心跳HTTP请求（Nacos处理250个并发请求）
↓ 单机Nacos CPU/内存压力大（响应延迟）
↓ 服务注册发现性能下降（心跳超时、注册延迟）
```

---

#### **集群部署优势**

**优势1：高可用**
```
# ✅ 集群部署：多节点冗余，单节点宕机不影响系统
Nacos集群3节点：
- Node1: 192.168.1.100:8848
- Node2: 192.168.1.101:8848
- Node3: 192.168.1.102:8848

↓ Node1宕机（服务器故障）
↓ Node2和Node3继续服务（集群自动选举Leader）
↓ 服务注册发现正常运行（无感知切换）
↓ 整个微服务系统正常（高可用保障）
```

---

**优势2：性能提升**
```
# ✅ 集群部署：负载均衡，并发请求分散到多个节点
Nginx负载均衡：
- 请求分散到Node1、Node2、Node3
- 每个节点处理部分心跳请求（并发压力降低）
- Nacos集群整体吞吐量提升（性能瓶颈消除）
```

---

### 5.2 Nacos集群架构

#### **集群架构图**

```mermaid
flowchart TD
    subgraph "微服务实例"
        A1[sca-gateway:8000]
        A2[sca-auth:8001]
        A3[sca-system:8002]
        A4[sca-product:8003]
        A5[sca-inventory:8004]
    end
    
    subgraph "Nginx负载均衡"
        B[Nginx<br/>192.168.1.200:80]
    end
    
    subgraph "Nacos集群"
        C1[Nacos Node1<br/>192.168.1.100:8848<br/>Leader]
        C2[Nacos Node2<br/>192.168.1.101:8848<br/>Follower]
        C3[Nacos Node3<br/>192.168.1.102:8848<br/>Follower]
    end
    
    subgraph "MySQL持久化"
        D[MySQL<br/>192.168.1.200:3306<br/>nacos_config数据库]
    end
    
    A1 --> B
    A2 --> B
    A3 --> B
    A4 --> B
    A5 --> B
    
    B --> C1
    B --> C2
    B --> C3
    
    C1 --> D
    C2 --> D
    C3 --> D
    
    C1 -.Raft协议.- C2
    C2 -.Raft协议.- C3
    
    style A1 fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style A2 fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style A3 fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style A4 fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style A5 fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style C1 fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style C2 fill:#F9F0FF,stroke:#722ED1,color:#531DAB
    style C3 fill:#FFF1F0,stroke:#F5222D,color:#CF1322
    style D fill:#E6FFFB,stroke:#13C2C2,color:#08979C
```

---

#### **集群节点角色**

| 角色 | 作用 | 数量 | 说明 |
|------|------|------|------|
| **Leader** | 主节点（处理写请求） | 1个 | Raft协议选举，处理注册/配置修改请求 |
| **Follower** | 从节点（处理读请求） | 多个 | 同步Leader数据，处理查询请求 |
| **Candidate** | 候选节点（选举中） | 临时 | Leader宕机时，Follower转为Candidate参与选举 |

---

### 5.3 集群配置步骤

#### **步骤1：配置cluster.conf**

**配置文件位置**：`conf/cluster.conf`（Nacos安装目录）

**配置内容**：
```properties
# conf/cluster.conf（集群节点IP列表）
192.168.1.100:8848  # ← Node1 IP和端口
192.168.1.101:8848  # ← Node2 IP和端口
192.168.1.102:8848  # ← Node3 IP和端口
# ↑ cluster.conf：集群节点配置文件（所有节点IP列表）
# ↑ 每个节点启动时会读取此文件，识别其他节点
```

---

#### **步骤2：配置MySQL持久化**

**配置文件位置**：`conf/application.properties`

**配置内容**：
```properties
# conf/application.properties（MySQL持久化配置）
spring.datasource.platform=mysql  # ← 使用MySQL持久化（默认Derby）
# ↑ spring.datasource.platform：数据库类型（mysql或derby）

db.num=1  # ← MySQL数据库数量
# ↑ db.num：数据库实例数量（单实例为1）

db.url.0=jdbc:mysql://192.168.1.200:3306/nacos_config?characterEncoding=utf8&connectTimeout=1000&socketTimeout=3000&autoReconnect=true&useSSL=false&serverTimezone=Asia/Shanghai
# ↑ db.url.0：MySQL连接URL（nacos_config数据库）
# ↑ characterEncoding=utf8：UTF8编码
# ↑ serverTimezone=Asia/Shanghai：时区设置

db.user.0=root  # ← MySQL用户名
# ↑ db.user.0：数据库用户名

db.password.0=root123  # ← MySQL密码
# ↑ db.password.0：数据库密码
```

---

#### **步骤3：创建MySQL数据库**

**SQL脚本位置**：`conf/schema.sql`（Nacos安装目录）

**执行SQL脚本**：
```sql
-- 创建nacos_config数据库
CREATE DATABASE nacos_config;

-- 使用nacos_config数据库
USE nacos_config;

-- 执行schema.sql脚本（创建表结构）
-- 表结构包括：config_info（配置表）、tenant_info（命名空间表）、users（用户表）等
```

---

#### **步骤4：启动集群节点**

**启动命令**（每个节点分别启动）：
```bash
# Node1启动（192.168.1.100）
cd /opt/nacos/bin
sh startup.sh

# Node2启动（192.168.1.101）
cd /opt/nacos/bin
sh startup.sh

# Node3启动（192.168.1.102）
cd /opt/nacos/bin
sh startup.sh

# ↑ startup.sh：默认集群模式启动（不加-m standalone参数）
# ↑ 每个节点启动时会读取cluster.conf，识别其他节点
# ↑ Raft协议自动选举Leader节点
```

---

### 5.4 Nginx负载均衡配置

#### **Nginx配置文件**

**配置文件位置**：`/etc/nginx/nginx.conf`（Linux）或 `nginx.conf`（Windows）

**配置内容**：
```nginx
# nginx.conf（Nginx负载均衡配置）
upstream nacos_cluster {
    server 192.168.1.100:8848 weight=1;  # ← Node1（权重1）
    server 192.168.1.101:8848 weight=1;  # ← Node2（权重1）
    server 192.168.1.102:8848 weight=1;  # ← Node3（权重1）
    # ↑ upstream：负载均衡组（nacos_cluster）
    # ↑ server：Nacos节点IP和端口
    # ↑ weight：权重（权重相同，轮询负载均衡）
}

server {
    listen 80;  # ← Nginx监听80端口
    server_name 192.168.1.200;  # ← Nginx服务器IP
    
    location /nacos/ {
        proxy_pass http://nacos_cluster/nacos/;  # ← 代理到Nacos集群
        # ↑ proxy_pass：转发请求到nacos_cluster组
        # ↑ 负载均衡策略：轮询（默认）
        
        proxy_set_header Host $host;  # ← 设置Host头
        proxy_set_header X-Real-IP $remote_addr;  # ← 设置真实IP
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;  # ← 设置转发IP链
    }
}
```

---

#### **微服务配置Nginx地址**

**bootstrap.yml配置**：
```yaml
# bootstrap.yml（微服务配置Nginx地址）
spring:
  cloud:
    nacos:
      discovery:
        server-addr: 192.168.1.200:80  # ← Nginx地址（负载均衡）
        # ↑ server-addr：Nginx IP和端口（不直接配置Nacos节点IP）
        # ↑ Nginx负载均衡转发到Nacos集群
        
      config:
        server-addr: 192.168.1.200:80  # ← Nginx地址（配置中心）
        # ↑ server-addr：Nginx IP和端口（配置中心也通过Nginx）
```

---

### 5.5 本章小结

**核心要点**：
- ✅ 集群部署必要性：高可用（单点故障）、性能提升（负载均衡）
- ✅ 集群架构：Nacos集群（3节点）+ Nginx负载均衡 + MySQL持久化
- ✅ 集群配置步骤：cluster.conf（节点列表）+ MySQL配置 + 启动节点
- ✅ Nginx负载均衡：upstream配置 + proxy_pass转发
- ✅ 微服务配置：server-addr配置Nginx地址（负载均衡）

**下章预告**：第6章对比Nacos与其他注册中心（Eureka、Consul、Zookeeper）

---

## 第6章 Nacos vs Eureka vs Consul

### 6.1 注册中心对比表格

| 维度 | Nacos | Eureka | Consul | Zookeeper |
|------|-------|--------|--------|-----------|
| **开发公司** | 阿里巴巴 | Netflix | HashiCorp | Apache |
| **开源协议** | Apache 2.0 | Apache 2.0 | Mozilla MPL | Apache 2.0 |
| **核心功能** | 注册中心 + 配置中心 | 注册中心 | 注册中心 + 配置中心 | 协调服务（注册中心需改造） |
| **健康检查** | TCP/HTTP/MySQL主动检测 | 客户端心跳（被动） | TCP/HTTP/Script主动检测 | TCP长连接（被动） |
| **负载均衡** | Ribbon + 权重策略 | Ribbon | Fabio（内置） | 无（需客户端实现） |
| **配置中心** | ✅支持（动态刷新） | ❌不支持 | ✅支持（KV存储） | ❌不支持（需改造） |
| **多环境隔离** | ✅命名空间 + 分组 | ❌不支持 | ❌不支持 | ❌不支持 |
| **持久化存储** | ✅MySQL持久化 | ❌内存存储（重启丢失） | ✅持久化 | ✅持久化（ZAB协议） |
| **集群部署** | ✅Raft协议（强一致性） | ❌AP模式（最终一致性） | ✅Raft协议 | ✅ZAB协议 |
| **管理界面** | ✅Web控制台（完善） | ✅Web控制台（简陋） | ✅Web控制台（完善） | ❌无控制台（需第三方） |
| **SpringCloud集成** | ✅SpringCloud Alibaba | ✅SpringCloud Netflix | ✅SpringCloud Consul | ❌需第三方集成 |
| **国内生态** | ✅阿里生态完善 | ❌Netflix停止维护 | ❌国外生态 | ❌国内生态弱 |
| **适用场景** | 国内微服务架构（推荐） | SpringCloud Netflix（已淘汰） | 国外微服务架构 | 分布式协调（非注册中心） |

---

### 6.2 为什么项目选择Nacos？

#### **理由1：SpringCloud Alibaba生态**

**项目技术栈**：
```yaml
# 项目pom.xml（SpringCloud Alibaba全家桶）
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    <version>2021.0.5.0</version>
</dependency>
# ↑ SpringCloud Alibaba官方推荐Nacos作为注册+配置中心
# ↑ 与SpringCloud无缝集成，开箱即用
```

---

#### **理由2：功能全面（注册+配置合一）**

**Nacos两大功能**：
```yaml
# bootstrap.yml（注册+配置合一）
spring:
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848  # ← 注册中心
      config:
        server-addr: 127.0.0.1:8848  # ← 配置中心（同一地址）
# ↑ 注册中心和配置中心使用同一组件（减少运维成本）
# ↑ 一个Nacos解决两个问题（服务注册 + 配置管理）
```

---

#### **理由3：国内生态完善**

**阿里开源项目优势**：
- ✅ 中文文档完善（官方中文文档、社区教程多）
- ✅ 国内大量企业使用（阿里、腾讯、华为、小米等）
- ✅ 社区活跃（GitHub Issues响应快、中文社区问答多）
- ✅ 阿里云支持（阿里云MSE Nacos企业版）

---

### 6.3 Eureka淘汰原因

#### **Eureka 2.0停止维护**

**官方声明**（Netflix 2018年）：
> "Eureka 2.0 has been discontinued. The existing 2.0 source will be retained in a separate branch in GitHub."
> 
> （Eureka 2.0已停止维护，现有源码保留在GitHub分支中）

**淘汰原因**：
- ❌ Netflix停止维护（无官方支持）
- ❌ 功能单一（仅注册中心，无配置中心）
- ❌ 性能瓶颈（内存存储，重启丢失）
- ❌ SpringCloud Netflix模块逐步淘汰（Eureka、Hystrix、Zuul等）

---

### 6.4 本章小结

**核心要点**：
- ✅ 注册中心对比：Nacos功能全面（注册+配置）、Eureka已淘汰、Consul国外生态、Zookeeper非注册中心
- ✅ 项目选择Nacos原因：SpringCloud Alibaba生态、功能全面、国内生态完善
- ✅ Eureka淘汰原因：Netflix停止维护、功能单一、性能瓶颈
- ✅ 注册中心演进趋势：Nacos（国内主流）→ Consul（国外主流）

---

## 全文总结

### 核心知识回顾

通过6章学习，你掌握了Nacos注册中心与配置中心的核心概念和实际应用：

| 章节 | 学习重点 | 项目中应用 |
|------|---------|-----------|
| **第1章** | 注册中心演进历程、核心概念、Nacos定义 | 理解为什么需要注册中心 |
| **第2章** | Nacos安装启动、端口配置、控制台访问 | 启动项目依赖的Nacos服务 |
| **第3章** | @EnableDiscoveryClient注解、bootstrap.yml配置、服务注册发现流程 | 所有5个微服务注册到Nacos |
| **第4章** | 命名空间管理、配置文件创建、动态配置刷新 | 配置中心统一管理配置 |
| **第5章** | 集群部署架构、cluster.conf配置、Nginx负载均衡 | 生产环境高可用部署 |
| **第6章** | Nacos vs Eureka vs Consul对比、选择Nacos原因 | 理解项目技术选型依据 |

---

### 下一步学习建议

- **实战练习**：启动Nacos服务，查看控制台服务列表和配置列表
- **深入学习**：阅读Nacos官方文档，了解更多高级特性（如灰度发布、流量控制）
- **扩展学习**：学习Nacos 2.x新特性（如长连接机制、gRPC协议）

---

**文档结束**

> 作者：Senior Developer（高级开发工程师）
> 
> 项目：sca-sale-demo（Java微服务商城系统）
> 
> 文档版本：v1.0
> 
> 最后更新：2026-06-30