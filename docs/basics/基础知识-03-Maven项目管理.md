# 基础知识-03-Maven项目管理

> **适用人群**: 零基础小白,从零开始学习Maven项目构建工具  
> **学习目标**: 掌握Maven核心概念、pom.xml配置、依赖管理、构建生命周期  
> **配套练习**: 项目sca-sale-demo的pom.xml文件为主线讲解  
> **验证工具**: 命令行执行mvn命令(Maven已安装:老爹电脑D:\DevelopmentTools\apache-maven-3.8.8)  
> **学习时长**: 建议1天,重点理解pom.xml配置和依赖管理

---

## 📚 本册知识结构

```mermaid
graph TD
    A[Maven基础概念] --> A1[Maven是什么]
    A --> A2[为什么用Maven]
    A --> A3[Maven核心概念]
    
    B[Maven安装配置] --> B1[安装Maven]
    B --> B2[配置环境变量]
    B --> B3[配置settings.xml]
    
    C[pom.xml详解] --> C1[项目坐标GAV]
    C --> C2[依赖管理dependency]
    C --> C3[构建插件plugin]
    C --> C4[项目属性properties]
    
    D[Maven生命周期] --> D1[三大生命周期]
    D --> D2[常用命令mvn]
    D --> D3[多模块构建]
    
    E[实战应用] --> E1[依赖冲突解决]
    E --> E2[私服配置]
    E --> E3[项目构建实战]
    
    style A fill:#E6F3FF,stroke:#1890FF,color:#0050B3
    style B fill:#F6FFED,stroke:#52C41A,color:#389E0D
    style C fill:#FFF7E6,stroke:#FA8C16,color:#D46B08
    style D fill:#F9F0FF,stroke:#722ED1,color:#531DAB
    style E fill:#E6FFFB,stroke:#13C2C2,color:#08979C
```

---

## 🎯 学习路线设计

### 上午:Maven基础+安装配置
- **第1章**: Maven基础概念(Maven是什么、为什么用Maven、核心概念)
- **第2章**: Maven安装配置(老爹电脑已安装、环境变量、settings.xml配置)

### 下午:pom.xml详解+构建实战
- **第3章**: pom.xml详解(项目坐标、依赖管理、构建插件、项目属性)
- **第4章**: Maven生命周期(三大生命周期、常用命令、多模块构建)
- **第5章**: 实战应用(依赖冲突解决、私服配置、项目构建实战)

---

## 第1章 Maven基础概念

### 1.1 Maven是什么?

#### 【核心概念】Maven定义
Maven是Apache开源项目构建管理工具:
- **项目构建**:编译、测试、打包、部署自动化
- **依赖管理**:自动下载第三方jar包、解决版本冲突
- **项目信息管理**:项目文档、报告、依赖关系

#### 【小白类比】Maven就像"智能采购管家"
传统手工管理jar包就像"手工记账采购":
- 每次需要jar包都要手工下载
- 不知道哪个版本兼容哪个版本
- jar包版本冲突需要手工解决
- jar包存放路径混乱,找不到

Maven就像"智能采购管家":
- 一份清单(pom.xml)告诉管家需要什么jar包
- 管家自动去仓库(中央仓库/私服)下载jar包
- 管家自动解决版本冲突(依赖传递、版本调解)
- 管家统一存放jar包(本地仓库~/.m2/repository)

#### 【传统jar包管理痛点】
```
项目开发传统方式(不推荐):
1. 手工下载jar包
   - 百度搜索"spring-webmvc.jar download"
   - 找到下载链接,下载到本地
   - 不确定哪个版本兼容SpringBoot

2. 手工复制jar包到项目
   - 将jar包复制到项目libs目录
   - 需要的jar包可能几十个(Spring、MyBatis、MySQL驱动...)
   - libs目录可能上百个jar包,管理混乱

3. 手工解决版本冲突
   - 项目用了spring-webmvc-5.3.20.jar
   - 项目又用了spring-webmvc-5.2.8.jar(不知道冲突)
   - 编译时报错:类冲突、方法不存在

4. jar包无法共享
   - 每个项目都要复制一套jar包
   - 项目A和项目B用了相同的jar包,要复制两份
   - 占用磁盘空间,浪费资源

5. 项目构建手工操作
   - 编译:javac编译Java源码(手工执行)
   - 测试:手工运行测试用例
   - 打包:手工执行jar命令打包
   - 部署:手工复制jar包到服务器

Maven解决所有痛点(推荐):
1. 自动下载依赖:pom.xml声明依赖,Maven自动下载
2. 自动版本管理:Maven自动选择兼容版本
3. 自动解决冲突:Maven依赖调解机制
4. jar包共享:本地仓库统一存放,多个项目共享
5. 自动化构建:mvn命令一键编译测试打包部署
```

---

### 1.2 为什么用Maven?

#### 【Maven核心优势】
```xml
<!-- ========== 优势1:依赖管理自动化 ========== -->

<!-- 传统方式(不推荐):手工下载jar包 -->
<!-- 
1. 百度搜索下载spring-webmvc-5.3.20.jar
2. 百度搜索下载mysql-connector-java-8.0.29.jar
3. 百度搜索下载mybatis-plus-core-3.5.3.jar
4. 手工复制到项目libs目录
5. Eclipse/IDEA手工添加jar包到classpath
-->

<!-- Maven方式(推荐):pom.xml声明依赖 -->
<dependency>
    <groupId>org.springframework</groupId>  <!-- 组织ID:Spring组织 -->
    <artifactId>spring-webmvc</artifactId>   <!-- 项目ID:Spring Web MVC -->
    <version>5.3.20</version>                <!-- 版本号:5.3.20 -->
</dependency>
<!-- Maven自动下载spring-webmvc-5.3.20.jar到本地仓库 -->

<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.29</version>
</dependency>
<!-- Maven自动下载MySQL驱动 -->

<!-- ========== 优势2:依赖传递自动管理 ========== -->

<!-- 项目依赖spring-webmvc -->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-webmvc</artifactId>
    <version>5.3.20</version>
</dependency>

<!-- spring-webmvc依赖spring-core(自动传递) -->
<!-- Maven自动下载spring-webmvc依赖的所有jar包 -->
<!-- 不需要手工声明spring-core,Maven自动引入 -->
<!-- 依赖传递链:spring-webmvc → spring-core → spring-jcl -->

<!-- ========== 优势3:版本冲突自动解决 ========== -->

<!-- 项目同时依赖两个版本(冲突场景) -->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-core</artifactId>
    <version>5.3.20</version>  <!-- 版本5.3.20 -->
</dependency>

<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-webmvc</artifactId>
    <version>5.2.8.RELEASE</version>  <!-- spring-webmvc依赖spring-core-5.2.8 -->
</dependency>

<!-- Maven依赖调解机制 -->
<!-- 规则1:最短路径优先(路径短者优先) -->
<!-- spring-core-5.3.20路径:项目→spring-core(路径长度1) -->
<!-- spring-core-5.2.8路径:项目→spring-webmvc→spring-core(路径长度2) -->
<!-- 结果:Maven选择spring-core-5.3.20(路径短) -->

<!-- 规则2:声明顺序优先(相同路径,先声明者优先) -->
<!-- 如果两个依赖路径长度相同,先声明的版本生效 -->

<!-- ========== 优势4:本地仓库共享jar包 ========== -->

<!-- 本地仓库路径:C:\Users\用户名\.m2\repository -->
<!-- 所有项目jar包统一存放在本地仓库 -->
<!-- 项目A和项目B都用spring-webmvc-5.3.20.jar -->
<!-- 本地仓库只保存一份jar包,两个项目共享 -->
<!-- 避免每个项目复制一份jar包浪费空间 -->

<!-- ========== 优势5:自动化构建流程 ========== -->

<!-- Maven命令一键构建 -->
<!-- mvn compile:编译源码 -->
<!-- mvn test:运行测试 -->
<!-- mvn package:打包(jar/war) -->
<!-- mvn install:安装到本地仓库 -->
<!-- mvn deploy:部署到远程仓库 -->

<!-- 不需要手工执行javac、jar命令 -->
<!-- Maven自动执行完整构建流程 -->
```

---

### 1.3 Maven核心概念

#### 【Maven核心概念速查表】
```
概念1:POM(Project Object Model,项目对象模型)
- pom.xml:Maven项目核心配置文件
- 定义项目坐标(groupId/artifactId/version)
- 定义项目依赖(dependencies)
- 定义构建插件(plugins)
- 定义项目属性(properties)

概念2:项目坐标(GAV)
- groupId:组织ID(如org.springframework)
- artifactId:项目ID(如spring-webmvc)
- version:版本号(如5.3.20)
- 三者组合唯一标识一个jar包

概念3:仓库(Repository)
- 本地仓库:C:\Users\用户名\.m2\repository(存放下载的jar包)
- 中央仓库:https://repo.maven.apache.org/maven2(Maven官方仓库)
- 私服:公司内部仓库(如Nexus,加速下载、存储内部jar包)

概念4:依赖管理(Dependency Management)
- dependency:声明项目依赖的jar包
- scope:依赖范围(compile/test/provided/runtime)
- 依赖传递:依赖的依赖自动引入
- 依赖调解:版本冲突自动解决

概念5:构建生命周期(Build Lifecycle)
- default:构建生命周期(compile→test→package→install→deploy)
- clean:清理生命周期(clean删除target目录)
- site:站点生命周期(生成项目文档站点)

概念6:构建插件(Build Plugin)
- maven-compiler-plugin:Java编译插件
- maven-surefire-plugin:单元测试插件
- maven-jar-plugin:jar打包插件
- maven-war-plugin:war打包插件

概念7:多模块项目(Multi-Module Project)
- parent:父工程(管理公共配置)
- module:子工程(继承父工程配置)
- 模块间依赖:子工程可依赖其他子工程
```

---

## 第2章 Maven安装配置

### 2.1 Maven安装检查

#### 【老爹电脑Maven安装情况】
根据用户长期记忆,老爹电脑已安装:
- **Maven 3.8.8**: D:\DevelopmentTools\apache-maven-3.8.8(推荐版本)
- **Maven 3.9.6**: 已安装但配置坏了(不使用)

#### 【验证Maven安装】
```bash
# ========== 步骤1:打开命令行 ==========

# Windows:按Win+R,输入cmd,回车打开命令行

# ========== 步骤2:验证Maven版本 ==========

mvn -v
# mvn -v:查看Maven版本信息
# 输出内容(如果正确安装):
# Apache Maven 3.8.8
# Maven home: D:\DevelopmentTools\apache-maven-3.8.8
# Java version: 1.8.0_492, vendor: Eclipse Adoptium
# Java home: D:\DevelopmentTools\jdk-8\jre

# 如果输出"mvn不是内部或外部命令":
# 原因:环境变量未配置或配置错误
# 解决:配置Maven环境变量(下节讲解)

# ========== 步骤3:查看Maven安装目录 ==========

dir D:\DevelopmentTools\apache-maven-3.8.8
# Maven安装目录结构:
# bin/:可执行文件目录(mvn命令)
# boot/:Maven启动类加载器
# conf/:配置文件目录(settings.xml)
# lib/:Maven核心jar包

# ========== 步骤4:查看Maven配置文件 ==========

dir D:\DevelopmentTools\apache-maven-3.8.8\conf
# conf目录包含:
# settings.xml:Maven全局配置文件
# logging/:日志配置目录
```

---

### 2.2 Maven环境变量配置

#### 【配置Maven环境变量】
```bash
# ========== Windows环境变量配置步骤 ==========

# 步骤1:右键"此电脑"→属性→高级系统设置→环境变量

# 步骤2:配置MAVEN_HOME
# 新建系统变量:
# 变量名:MAVEN_HOME
# 变量值:D:\DevelopmentTools\apache-maven-3.8.8
# 注意:路径是Maven安装根目录(不包含bin)

# 步骤3:配置Path
# 编辑系统变量Path,添加:
# %MAVEN_HOME%\bin
# 注意:路径要包含bin目录(才能执行mvn命令)

# 步骤4:验证配置
# 打开新的命令行窗口(环境变量生效需重启窗口)
mvn -v
# 输出Maven版本信息表示配置成功

# ========== 验证Java环境变量 ==========

# Maven依赖Java环境,必须配置JAVA_HOME
# 查看Java版本
java -version
# 输出:java version "1.8.0_492"(JDK 8)

# 查看JAVA_HOME环境变量
echo %JAVA_HOME%
# 输出:D:\DevelopmentTools\jdk-8
# 如果JAVA_HOME未配置,Maven无法运行
```

---

### 2.3 Maven配置文件settings.xml详解

#### 【settings.xml核心配置】
```xml
<!-- 文件路径:D:\DevelopmentTools\apache-maven-3.8.8\conf\settings.xml -->

<!-- ========== 配置1:本地仓库路径 ========== -->

<!-- 默认本地仓库路径:C:\Users\用户名\.m2\repository -->
<!-- 可修改为自定义路径(可选配置) -->

<settings>
    <!-- 本地仓库路径配置 -->
    <localRepository>D:\maven-repository</localRepository>
    <!-- localRepository:本地仓库路径 -->
    <!-- D:\maven-repository:自定义本地仓库路径 -->
    <!-- 如果不配置,默认路径:C:\Users\wh_zouj\.m2\repository -->
    <!-- 推荐修改到非C盘路径(避免占用C盘空间) -->
    
    <!-- ========== 配置2:镜像仓库配置 ========== -->
    
    <!-- 镜像仓库:加速jar包下载 -->
    <!-- 阿里云镜像(国内最快) -->
    
    <mirrors>
        <mirror>
            <id>aliyun</id>  <!-- 镜像ID:aliyun -->
            <name>阿里云公共仓库</name>  <!-- 镜像名称 -->
            <url>https://maven.aliyun.com/repository/public</url>  <!-- 镜像地址 -->
            <mirrorOf>central</mirrorOf>  <!-- 镜像中央仓库 -->
            <!-- mirrorOf:central:镜像Maven中央仓库 -->
            <!-- 所有访问central的请求都会转到阿里云镜像 -->
            <!-- 加速下载:阿里云国内服务器,下载速度更快 -->
        </mirror>
        
        <!-- 其他镜像配置 -->
        <mirror>
            <id>aliyun-spring</id>
            <name>阿里云Spring仓库</name>
            <url>https://maven.aliyun.com/repository/spring</url>
            <mirrorOf>spring</mirrorOf>
            <!-- spring仓库镜像:Spring相关jar包 -->
        </mirror>
    </mirrors>
    
    <!-- ========== 配置3:私服配置 ========== -->
    
    <!-- 私服:公司内部仓库(可选配置) -->
    <!-- 用于存储公司内部jar包、加速下载 -->
    
    <mirrors>
        <mirror>
            <id>company-nexus</id>  <!-- 私服ID -->
            <name>公司私服</name>
            <url>http://nexus.company.com/repository/maven-public/</url>
            <!-- url:私服地址(公司内部Nexus地址) -->
            <mirrorOf>*</mirrorOf>
            <!-- mirrorOf:*:镜像所有仓库 -->
            <!-- 所有jar包下载都走私服(包括中央仓库和第三方仓库) -->
        </mirror>
    </mirrors>
    
    <!-- ========== 配置4:JDK版本配置 ========== -->
    
    <!-- Maven默认JDK版本1.5(太旧) -->
    <!-- 配置JDK版本为1.8 -->
    
    <profiles>
        <profile>
            <id>jdk-1.8</id>  <!-- Profile ID -->
            
            <activation>
                <activeByDefault>true</activeByDefault>
                <!-- activeByDefault:true:默认激活此Profile -->
            </activation>
            
            <properties>
                <maven.compiler.source>1.8</maven.compiler.source>
                <!-- maven.compiler.source:编译源码JDK版本 -->
                <!-- 1.8:JDK 8版本 -->
                
                <maven.compiler.target>1.8</maven.compiler.target>
                <!-- maven.compiler.target:生成字节码JDK版本 -->
                <!-- 1.8:字节码兼容JDK 8 -->
                
                <maven.compiler.compilerVersion>1.8</maven.compiler.compilerVersion>
                <!-- maven.compiler.compilerVersion:编译器版本 -->
                <!-- 1.8:JDK 8编译器 -->
            </properties>
        </profile>
    </profiles>
</settings>
```

#### 【小白避坑指南】
```
避坑1:镜像仓库配置顺序
- settings.xml中多个mirror配置,第一个生效
- 阿里云镜像要放在最前面(优先使用最快镜像)
- mirrorOf=*会镜像所有仓库(慎用)

避坑2:本地仓库路径修改
- 修改localRepository后,原有.m2目录jar包需手工迁移
- 新路径要确保磁盘空间足够(jar包可能几GB)
- 路径不要包含中文或空格(避免路径问题)

避坑3:JDK版本配置
- Maven默认JDK 1.5,编译会报错(语法不支持Lambda)
- 必须配置JDK版本为项目实际版本(如JDK 8)
- maven.compiler.source和target必须一致(避免版本不一致)

避坑4:私服配置
- 私服地址要可访问(公司内网环境)
- 私服认证需配置username/password(如果私服需要认证)
- mirrorOf=*会让所有仓库都走私服(私服不可用会影响所有下载)

避坑5:settings.xml备份
- 修改settings.xml前先备份原文件
- settings.xml配置错误会导致Maven无法下载jar包
- 备份文件可在配置出错时恢复
```

---

## 第3章 pom.xml详解

### 3.1 项目坐标GAV详解

#### 【核心概念】项目坐标是什么?
项目坐标(GAV)是jar包唯一标识:
- **groupId**:组织ID(公司/组织域名倒写)
- **artifactId**:项目ID(项目名称)
- **version**:版本号(版本标识)

#### 【项目坐标实例详解】
```xml
<!-- 文件路径:sca-sale-demo/pom.xml -->

<!-- ========== 项目坐标配置 ========== -->

<project>
    <!-- 父工程坐标 -->
    <groupId>com.qq</groupId>
    <!-- groupId:组织ID -->
    <!-- com.qq:腾讯公司域名倒写 -->
    <!-- 命名规范:域名倒写(如com.qq、org.springframework) -->
    <!-- 作用:标识jar包所属组织 -->
    
    <artifactId>sca-sale-demo</artifactId>
    <!-- artifactId:项目ID -->
    <!-- sca-sale-demo:项目名称(sca=SpringCloud Alibaba) -->
    <!-- 命名规范:项目名称(小写字母,可用-分隔) -->
    <!-- 作用:标识具体项目 -->
    
    <version>1.0.0</version>
    <!-- version:版本号 -->
    <!-- 1.0.0:项目版本 -->
    <!-- 版本号规范:主版本.次版本.修订号 -->
    <!-- 1:主版本(重大功能变更) -->
    <!-- 0:次版本(新增功能) -->
    <!-- 0:修订号(Bug修复) -->
    <!-- 作用:标识项目版本 -->
    
    <!-- ========== 版本号特殊标识 ========== -->
    
    <!-- SNAPSHOT:快照版本(开发版本) -->
    <version>1.0.0-SNAPSHOT</version>
    <!-- SNAPSHOT:快照版本,不稳定版本 -->
    <!-- 用于开发阶段,频繁更新 -->
    <!-- Maven每次构建都会检查SNAPSHOT版本更新 -->
    <!-- 不推荐生产环境使用SNAPSHOT版本 -->
    
    <!-- RELEASE:发布版本(稳定版本) -->
    <version>1.0.0-RELEASE</version>
    <!-- RELEASE:发布版本,稳定版本 -->
    <!-- 用于生产环境,不再更新 -->
    <!-- Maven不会检查RELEASE版本更新 -->
    <!-- 推荐生产环境使用RELEASE版本 -->
    
    <!-- LATEST:最新版本(自动选择) -->
    <!-- 不推荐使用LATEST(版本不确定,可能不稳定) -->
    
    <!-- ========== 项目坐标作用 ========== -->
    
    <!-- 项目坐标GAV组合唯一标识一个jar包 -->
    <!-- com.qq:sca-sale-demo:1.0.0 -->
    <!-- Maven根据坐标在仓库查找jar包 -->
    
    <!-- 其他项目依赖本项目 -->
    <dependency>
        <groupId>com.qq</groupId>
        <artifactId>sca-sale-demo</artifactId>
        <version>1.0.0</version>
    </dependency>
    <!-- 其他项目通过坐标引用本项目jar包 -->
</project>
```

---

### 3.2 依赖管理dependency详解

#### 【核心概念】依赖是什么?
依赖是项目需要第三方jar包:
- Spring框架jar包
- MySQL驱动jar包
- MyBatis Plus jar包
- 其他工具jar包

#### 【pom.xml依赖配置详解】
```xml
<!-- 文件路径:sca-sale-demo/pom.xml -->

<project>
    <!-- ========== 依赖管理配置 ========== -->
    
    <dependencies>
        <!-- dependencies:依赖管理容器 -->
        <!-- 包含项目所有依赖jar包 -->
        
        <!-- ========== 依赖1:SpringBoot Web ========== -->
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <!-- groupId:组织ID -->
            <!-- org.springframework.boot:SpringBoot组织 -->
            
            <artifactId>spring-boot-starter-web</artifactId>
            <!-- artifactId:项目ID -->
            <!-- spring-boot-starter-web:SpringBoot Web Starter -->
            <!-- Starter:SpringBoot自动配置 starter包 -->
            <!-- 包含:Spring MVC、Tomcat、Jackson等 -->
            
            <version>2.7.18</version>
            <!-- version:版本号 -->
            <!-- 2.7.18:SpringBoot 2.7.18版本 -->
            <!-- 版本选择:与SpringCloud Alibaba兼容 -->
            
            <!-- scope:依赖范围(默认compile) -->
            <!-- compile:编译范围(编译、测试、运行都有效) -->
            <!-- test:测试范围(只测试有效) -->
            <!-- provided:已提供范围(编译测试有效,运行无效) -->
            <!-- runtime:运行范围(测试运行有效,编译无效) -->
            <!-- system:系统范围(本地jar包,不从仓库下载) -->
        </dependency>
        
        <!-- ========== 依赖2:Nacos服务注册 ========== -->
        
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <!-- com.alibaba.cloud:SpringCloud Alibaba组织 -->
            
            <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
            <!-- spring-cloud-starter-alibaba-nacos-discovery -->
            <!-- Nacos服务注册发现Starter -->
            <!-- 包含:Nacos Client、服务注册发现功能 -->
            
            <version>2021.0.5.0</version>
            <!-- 2021.0.5.0:SpringCloud Alibaba版本 -->
            <!-- 版本兼容:SpringBoot 2.7.18 + SpringCloud 2021.x -->
        </dependency>
        
        <!-- ========== 依赖3:MySQL驱动 ========== -->
        
        <dependency>
            <groupId>mysql</groupId>
            <!-- mysql:MySQL组织 -->
            
            <artifactId>mysql-connector-java</artifactId>
            <!-- mysql-connector-java:MySQL JDBC驱动 -->
            <!-- JDBC驱动:Java连接MySQL数据库 -->
            
            <version>8.0.29</version>
            <!-- 8.0.29:MySQL 8.0.29驱动版本 -->
            <!-- 版本匹配:MySQL数据库版本8.0.29 -->
            
            <scope>runtime</scope>
            <!-- scope:runtime -->
            <!-- runtime:运行时范围 -->
            <!-- 编译时不需要(只有编译SQL语句) -->
            <!-- 运行时需要(连接数据库) -->
            <!-- 测试时需要(测试数据库操作) -->
        </dependency>
        
        <!-- ========== 依赖4:MyBatis Plus ========== -->
        
        <dependency>
            <groupId>com.baomidou</groupId>
            <!-- com.baomidou:MyBatis Plus组织 -->
            
            <artifactId>mybatis-plus-boot-starter</artifactId>
            <!-- mybatis-plus-boot-starter:MyBatis Plus SpringBoot Starter -->
            <!-- 包含:MyBatis Plus核心、自动配置 -->
            
            <version>3.5.3</version>
            <!-- 3.5.3:MyBatis Plus版本 -->
        </dependency>
        
        <!-- ========== 依赖5:Lombok工具 ========== -->
        
        <dependency>
            <groupId>org.projectlombok</groupId>
            <!-- org.projectlombok:Lombok组织 -->
            
            <artifactId>lombok</artifactId>
            <!-- lombok:Lombok工具jar包 -->
            <!-- 作用:简化Java代码(getter/setter/toString) -->
            
            <version>1.18.24</version>
            <!-- 1.18.24:Lombok版本 -->
            
            <scope>provided</scope>
            <!-- scope:provided -->
            <!-- provided:已提供范围 -->
            <!-- 编译时需要(生成getter/setter) -->
            <!-- 测试时需要(测试代码简化) -->
            <!-- 运行时不需要(编译后代码已包含getter/setter) -->
        </dependency>
        
        <!-- ========== 依赖6:JUnit测试 ========== -->
        
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <!-- org.junit.jupiter:JUnit 5组织 -->
            
            <artifactId>junit-jupiter</artifactId>
            <!-- junit-jupiter:JUnit 5测试框架 -->
            <!-- 包含:JUnit Jupiter API、Engine -->
            
            <version>5.8.2</version>
            <!-- 5.8.2:JUnit 5版本 -->
            
            <scope>test</scope>
            <!-- scope:test -->
            <!-- test:测试范围 -->
            <!-- 编译主代码不需要 -->
            <!-- 编译测试代码需要 -->
            <!-- 运行测试代码需要 -->
            <!-- 运行主代码不需要 -->
        </dependency>
        
    </dependencies>
</project>
```

---

### 3.3 依赖范围scope详解

#### 【依赖范围对比表】
```
依赖范围    编译有效    测试有效    运行有效    示例
compile     ✅         ✅         ✅         spring-webmvc(默认)
test        ❌         ✅         ❌         junit
provided    ✅         ✅         ❌         lombok、servlet-api
runtime     ❌         ✅         ✅         mysql-connector-java
system      ✅         ✅         ❌         本地jar包(不推荐)

详细解释:
compile(编译范围):
- 编译主代码有效(编译src/main/java需要)
- 编译测试代码有效(编译src/test/java需要)
- 运行主代码有效(运行项目需要)
- 运行测试代码有效(运行测试需要)
- 打包有效(jar包会包含依赖)
- 示例:spring-boot-starter-web、mybatis-plus-boot-starter
- 大多数依赖使用compile范围(默认)

test(测试范围):
- 编译主代码无效(编译src/main/java不需要)
- 编译测试代码有效(编译src/test/java需要)
- 运行主代码无效(运行项目不需要)
- 运行测试代码有效(运行测试需要)
- 打包无效(jar包不包含依赖)
- 示例:junit、mockito(测试框架)
- 只用于测试代码,不影响主代码

provided(已提供范围):
- 编译主代码有效(编译src/main/java需要)
- 编译测试代码有效(编译src/test/java需要)
- 运行主代码无效(运行项目不需要,已由容器提供)
- 运行测试代码无效(运行测试不需要)
- 打包无效(jar包不包含依赖)
- 示例:lombok、servlet-api、jsp-api
- Lombok编译时生成代码,运行时不需要
- Servlet API由Tomcat容器提供,不需要打包

runtime(运行范围):
- 编译主代码无效(编译src/main/java不需要)
- 编译测试代码有效(编译src/test/java需要)
- 运行主代码有效(运行项目需要)
- 运行测试代码有效(运行测试需要)
- 打包有效(jar包会包含依赖)
- 示例:mysql-connector-java、jdbc驱动
- JDBC驱动编译时不需要(只编译SQL语句)
- JDBC驱动运行时需要(连接数据库)

system(系统范围):
- 编译主代码有效
- 编译测试代码有效
- 运行主代码无效
- 打包无效
- 需要配置systemPath(本地jar包路径)
- 不推荐使用(依赖不在仓库,管理混乱)
```

---

### 3.4 依赖传递详解

#### 【核心概念】依赖传递是什么?
依赖传递是依赖的依赖自动引入:
- 项目依赖A
- A依赖B
- Maven自动引入B(依赖传递)

#### 【依赖传递实例详解】
```xml
<!-- ========== 依赖传递链演示 ========== -->

<!-- 项目依赖:spring-boot-starter-web -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <version>2.7.18</version>
</dependency>

<!-- Maven依赖传递链(自动引入所有依赖) -->
<!-- 
spring-boot-starter-web → 依赖传递引入:
1. spring-boot-starter(SpringBoot核心Starter)
   ↓
2. spring-boot(SpringBoot核心)
   ↓
3. spring-core(Spring核心)
   ↓
4. spring-jcl(Spring日志)
   
spring-boot-starter-web → 依赖传递引入:
1. spring-boot-starter-tomcat(Tomcat Starter)
   ↓
2. tomcat-embed-core(Tomcat核心)
   
spring-boot-starter-web → 依赖传递引入:
1. spring-webmvc(Spring MVC)
   ↓
2. spring-web(Spring Web)
   
spring-boot-starter-web → 依赖传递引入:
1. spring-boot-starter-json(JSON Starter)
   ↓
2. jackson-databind(JSON处理)
-->

<!-- 查看依赖传递树命令 -->
<!-- mvn dependency:tree -->
<!-- 打印完整依赖传递树 -->

<!-- ========== 依赖传递控制 ========== -->

<!-- 排除依赖传递 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <version>2.7.18</version>
    
    <exclusions>
        <!-- exclusions:排除依赖传递 -->
        
        <exclusion>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-tomcat</artifactId>
            <!-- 排除Tomcat Starter -->
            <!-- 不引入Tomcat依赖 -->
            <!-- 用于替换其他服务器(如Jetty、Undertow) -->
        </exclusion>
        
    </exclusions>
</dependency>

<!-- 替换Tomcat为Jetty -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jetty</artifactId>
    <!-- spring-boot-starter-jetty:Jetty服务器 -->
    <!-- 替换Tomcat -->
</dependency>

<!-- ========== 依赖传递范围影响 ========== -->

<!-- 依赖传递受scope范围影响 -->
<!-- 
依赖A(scope=compile) → 依赖B(scope=compile)
结果:依赖B传递到项目(scope=compile)

依赖A(scope=compile) → 依赖B(scope=test)
结果:依赖B不传递到项目(test范围不传递)

依赖A(scope=compile) → 依赖B(scope=provided)
结果:依赖B不传递到项目(provided范围不传递)

依赖A(scope=test) → 依赖B(scope=compile)
结果:依赖B不传递到项目(test范围不传递)

规则:
- compile范围依赖传递compile范围依赖
- test、provided范围依赖不传递
-->

<!-- ========== 依赖可选控制 ========== -->

<!-- optional:可选依赖(不传递) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
    <version>2.7.18</version>
    <optional>true</optional>
    <!-- optional:true:可选依赖 -->
    <!-- 可选依赖不会传递到其他项目 -->
    <!-- 其他项目依赖本项目时,不会引入此依赖 -->
    <!-- 用于可选功能(如日志框架选择) -->
</dependency>
```

---

### 3.5 依赖冲突解决详解

#### 【核心概念】依赖冲突是什么?
依赖冲突是同一个jar包不同版本冲突:
- 项目直接依赖spring-core-5.3.20
- 项目间接依赖spring-core-5.2.8(通过spring-webmvc传递)
- Maven需要选择一个版本(依赖调解)

#### 【依赖调解规则】
```
规则1:最短路径优先(路径短者优先)

项目依赖路径:
路径1:项目 → spring-core-5.3.20(路径长度1)
路径2:项目 → spring-webmvc → spring-core-5.2.8(路径长度2)

结果:Maven选择spring-core-5.3.20(路径短)


规则2:声明顺序优先(相同路径,先声明者优先)

项目依赖路径:
路径1:项目 → A → spring-core-5.3.20(路径长度2)
路径2:项目 → B → spring-core-5.2.8(路径长度2)

两个依赖路径长度相同(都是2)
先声明的依赖生效:

<dependency>
    <groupId>A</groupId>
    <artifactId>A</artifactId>
</dependency>
<!-- A先声明,A依赖的spring-core-5.3.20生效 -->

<dependency>
    <groupId>B</groupId>
    <artifactId>B</artifactId>
</dependency>
<!-- B后声明,B依赖的spring-core-5.2.8不生效 -->


规则3:父工程依赖优先(父工程版本覆盖子工程)

父工程pom.xml:
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-core</artifactId>
            <version>5.3.20</version>
        </dependency>
    </dependencies>
</dependencyManagement>
<!-- dependencyManagement:父工程统一管理版本 -->
<!-- 子工程依赖spring-core时,版本继承父工程 -->
<!-- 子工程不需要写版本号,自动使用父工程版本 -->

子工程pom.xml:
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-core</artifactId>
    <!-- 不写版本号,继承父工程版本5.3.20 -->
</dependency>
```

#### 【依赖冲突解决实战】
```xml
<!-- ========== 依赖冲突排查命令 ========== -->

<!-- 查看依赖树 -->
mvn dependency:tree
<!-- dependency:tree:打印依赖树 -->
<!-- 输出完整依赖传递链 -->
<!-- 显示每个依赖的路径和版本 -->

<!-- 查看依赖树示例输出 -->
<!-- 
[INFO] com.qq:sca-sale-demo:jar:1.0.0
[INFO] +- org.springframework.boot:spring-boot-starter-web:jar:2.7.18:compile
[INFO] |  +- org.springframework.boot:spring-boot-starter:jar:2.7.18:compile
[INFO] |  |  +- org.springframework.boot:spring-boot:jar:2.7.18:compile
[INFO] |  |  |  +- org.springframework:spring-core:jar:5.3.20:compile
[INFO] +- com.baomidou:mybatis-plus-boot-starter:jar:3.5.3:compile
[INFO] |  +- org.springframework:spring-core:jar:5.3.9:compile
-->

<!-- 发现冲突:spring-core同时出现5.3.20和5.3.9 -->
<!-- Maven会根据调解规则选择版本 -->

<!-- ========== 依赖冲突解决方法 ========== -->

<!-- 方法1:排除冲突依赖 -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <version>3.5.3</version>
    
    <exclusions>
        <exclusion>
            <groupId>org.springframework</groupId>
            <artifactId>spring-core</artifactId>
            <!-- 排除MyBatis Plus传递的spring-core-5.3.9 -->
            <!-- 只保留SpringBoot传递的spring-core-5.3.20 -->
        </exclusion>
    </exclusions>
</dependency>

<!-- 方法2:直接声明依赖版本(覆盖传递版本) -->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-core</artifactId>
    <version>5.3.20</version>
    <!-- 直接声明spring-core-5.3.20 -->
    <!-- 覆盖所有传递的spring-core版本 -->
    <!-- 最短路径优先(直接依赖路径长度1) -->
</dependency>

<!-- 方法3:父工程统一管理版本 -->
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework</groupId>
            <artifactId>spring-core</artifactId>
            <version>5.3.20</version>
        </dependency>
    </dependencies>
</dependencyManagement>
<!-- 父工程统一版本,子工程继承 -->
<!-- 所有子工程spring-core版本统一5.3.20 -->
```

---

## 第4章 Maven生命周期详解

### 4.1 Maven三大生命周期

#### 【核心概念】Maven生命周期
Maven生命周期是构建阶段有序序列:
- **default生命周期**:构建核心(compile→test→package→install→deploy)
- **clean生命周期**:清理项目(clean)
- **site生命周期**:生成文档(site)

#### 【default生命周期阶段详解】
```
default生命周期阶段(完整顺序):
validate         → 验证项目结构
initialize       → 初始化构建状态
generate-sources → 生成源码
process-sources  → 处理源码
generate-resources → 生成资源
process-resources → 处理资源
compile          → 编译源码 ⭐核心阶段
process-classes  → 处理编译后字节码
generate-test-sources → 生成测试源码
process-test-sources → 处理测试源码
generate-test-resources → 生成测试资源
process-test-resources → 处理测试资源
test-compile     → 编译测试代码
process-test-classes → 处理测试字节码
test             → 运行单元测试 ⭐核心阶段
prepare-package  → 准备打包
package          → 打包(jar/war) ⭐核心阶段
pre-integration-test → 集成测试前准备
integration-test → 运行集成测试
post-integration-test → 集成测试后处理
verify           → 验证打包有效性
install          → 安装到本地仓库 ⭐核心阶段
deploy           → 部署到远程仓库 ⭐核心阶段

核心阶段(常用):
compile  → 编译源码(src/main/java)
test     → 运行测试(src/test/java)
package  → 打包(target/*.jar)
install  → 安装到本地仓库(~/.m2/repository)
deploy   → 部署到远程仓库(私服/Nexus)

阶段执行规则:
执行某个阶段,前面所有阶段自动执行
例:mvn package会自动执行validate→compile→test→package
例:mvn install会自动执行validate→compile→test→package→install
```

---

### 4.2 Maven常用命令详解

#### 【Maven命令速查表】
```bash
# ========== Maven核心命令 ==========

# 编译源码
mvn compile
# compile:编译src/main/java源码
# 生成target/classes目录(存放字节码.class文件)
# 不执行测试、不打包

# 清理编译结果
mvn clean
# clean:删除target目录
# 清理所有编译、打包生成的文件
# 常用于重新构建前清理

# 运行测试
mvn test
# test:运行src/test/java测试代码
# 自动执行compile阶段(编译测试代码)
# 运行JUnit测试用例
# 生成target/surefire-reports目录(测试报告)

# 打包项目
mvn package
# package:打包项目
# 自动执行compile→test阶段
# 生成target/*.jar或target/*.war文件
# 打包类型由pom.xml<packaging>决定(jar/war)

# 安装到本地仓库
mvn install
# install:安装jar包到本地仓库
# 自动执行compile→test→package阶段
# 安装到:C:\Users\用户名\.m2\repository\com\qq\sca-sale-demo\1.0.0\
# 其他项目可通过坐标引用本项目jar包

# 部署到远程仓库
mvn deploy
# deploy:部署jar包到远程仓库(私服/Nexus)
# 自动执行compile→test→package→install阶段
# 需配置pom.xml<distributionManagement>(私服地址)
# 用于团队共享jar包

# ========== Maven组合命令 ==========

# 清理+打包
mvn clean package
# 先执行clean(删除target)
# 再执行package(重新编译打包)
# 常用于确保构建干净(避免旧文件影响)

# 清理+安装
mvn clean install
# 先清理再安装
# 常用于重新安装jar包到本地仓库

# 清理+部署
mvn clean deploy
# 先清理再部署
# 常用于重新部署到私服

# ========== Maven跳过测试命令 ==========

# 打包跳过测试
mvn package -Dmaven.test.skip=true
# -Dmaven.test.skip=true:跳过测试(不编译测试代码,不运行测试)
# 快速打包(测试代码可能有问题或测试耗时长)

# 打包跳过测试运行
mvn package -DskipTests
# -DskipTests:跳过测试运行(编译测试代码,但不运行测试)
# 测试代码编译但不执行

# ========== Maven依赖管理命令 ==========

# 查看依赖树
mvn dependency:tree
# dependency:tree:打印依赖树
# 显示所有依赖及传递依赖
# 用于排查依赖冲突

# 查看有效pom
mvn help:effective-pom
# effective-pom:显示有效pom配置
# 包含父工程继承配置、默认配置
# 用于查看完整pom配置

# 分析依赖
mvn dependency:analyze
# dependency:analyze:分析依赖使用情况
# 显示未使用依赖、未声明依赖
# 用于优化依赖配置

# ========== Maven项目信息命令 ==========

# 查看项目版本
mvn versions:display-dependency-updates
# 查看依赖版本更新建议

# 查看pom信息
mvn help:describe -Dplugin=compiler
# describe:描述插件信息
```

---

### 4.3 Maven多模块构建详解

#### 【核心概念】多模块项目是什么?
多模块项目是父工程管理多个子工程:
- **父工程**:管理公共配置(依赖版本、插件配置)
- **子工程**:继承父工程配置,独立功能模块

#### 【多模块项目pom.xml详解】
```xml
<!-- ========== 父工程pom.xml配置 ========== -->

<project>
    <groupId>com.qq</groupId>
    <artifactId>sca-sale-demo-parent</artifactId>
    <!-- parent:父工程 -->
    
    <version>1.0.0</version>
    
    <packaging>pom</packaging>
    <!-- packaging:pom -->
    <!-- pom:父工程打包类型(不生成jar包,只管理子工程) -->
    <!-- jar:普通Java项目打包类型 -->
    <!-- war:Web项目打包类型 -->
    
    <!-- ========== 子工程模块列表 ========== -->
    
    <modules>
        <module>sca-auth</module>
        <!-- module:sca-auth子工程 -->
        <!-- 子工程目录:sca-auth/ -->
        <!-- 子工程pom.xml:sca-auth/pom.xml -->
        
        <module>sca-gateway</module>
        <!-- module:sca-gateway子工程 -->
        
        <module>sca-product</module>
        <!-- module:sca-product子工程 -->
        
        <module>sca-order</module>
        <!-- module:sca-order子工程 -->
    </modules>
    
    <!-- ========== 公共依赖管理 ========== -->
    
    <dependencyManagement>
        <!-- dependencyManagement:依赖版本管理 -->
        <!-- 只声明版本,不实际引入依赖 -->
        <!-- 子工程引用依赖时继承版本 -->
        
        <dependencies>
            <!-- 统一管理SpringBoot版本 -->
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>2.7.18</version>
                <type>pom</type>
                <!-- type:pom:导入pom类型依赖 -->
                <scope>import</scope>
                <!-- scope:import:导入依赖管理 -->
                <!-- 导入SpringBoot官方依赖管理 -->
                <!-- SpringBoot官方管理所有依赖版本 -->
            </dependency>
            
            <!-- 统一管理SpringCloud Alibaba版本 -->
            <dependency>
                <groupId>com.alibaba.cloud</groupId>
                <artifactId>spring-cloud-alibaba-dependencies</artifactId>
                <version>2021.0.5.0</version>
                <type>pom</type>
                <scope>import</scope>
                <!-- 导入SpringCloud Alibaba官方依赖管理 -->
            </dependency>
            
            <!-- 统一管理MyBatis Plus版本 -->
            <dependency>
                <groupId>com.baomidou</groupId>
                <artifactId>mybatis-plus-boot-starter</artifactId>
                <version>3.5.3</version>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <!-- ========== 公共插件管理 ========== -->
    
    <build>
        <pluginManagement>
            <!-- pluginManagement:插件版本管理 -->
            <!-- 只声明版本,不实际执行插件 -->
            <!-- 子工程引用插件时继承版本 -->
            
            <plugins>
                <!-- SpringBoot Maven插件 -->
                <plugin>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-maven-plugin</artifactId>
                    <version>2.7.18</version>
                </plugin>
                
                <!-- Maven编译插件 -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>3.8.1</version>
                    <configuration>
                        <source>1.8</source>
                        <!-- source:编译JDK版本 -->
                        <target>1.8</target>
                        <!-- target:字节码JDK版本 -->
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
</project>

<!-- ========== 子工程pom.xml配置 ========== -->

<project>
    <parent>
        <!-- parent:父工程配置 -->
        
        <groupId>com.qq</groupId>
        <artifactId>sca-sale-demo-parent</artifactId>
        <!-- 引用父工程坐标 -->
        
        <version>1.0.0</version>
        <!-- 父工程版本 -->
        
        <relativePath>../pom.xml</relativePath>
        <!-- relativePath:父工程pom.xml相对路径 -->
        <!-- ../pom.xml:父工程pom.xml在上级目录 -->
    </parent>
    
    <artifactId>sca-auth</artifactId>
    <!-- artifactId:子工程ID -->
    <!-- 不写groupId和version,继承父工程 -->
    <!-- groupId继承父工程:com.qq -->
    <!-- version继承父工程:1.0.0 -->
    
    <dependencies>
        <!-- 引用依赖,不写版本号,继承父工程版本 -->
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
            <!-- 不写version,继承父工程版本2.7.18 -->
        </dependency>
        
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-boot-starter</artifactId>
            <!-- 不写version,继承父工程版本3.5.3 -->
        </dependency>
    </dependencies>
</project>
```

---

## 第5章 Maven实战应用

### 5.1 项目构建实战

#### 【项目构建完整流程】
```bash
# ========== 步骤1:验证Maven配置 ==========

mvn -v
# 验证Maven版本、Java版本
# 确保环境配置正确

# ========== 步骤2:清理项目 ==========

mvn clean
# 删除target目录
# 清理旧编译结果、旧打包文件
# target目录结构:
# target/
# ├── classes/          (编译字节码)
# ├── test-classes/     (测试字节码)
# ├── surefire-reports/ (测试报告)
# ├── sca-sale-demo.jar (打包jar文件)

# ========== 步骤3:编译源码 ==========

mvn compile
# 编译src/main/java源码
# 生成target/classes目录
# 编译过程:
# 1. 加载pom.xml配置
# 2. 解析依赖,下载缺失jar包到本地仓库
# 3. 编译Java源码为字节码(.class文件)
# 4. 复制src/main/resources资源文件到target/classes

# 编译成功标志:
# [INFO] BUILD SUCCESS
# [INFO] Total time: 10.532 s
# [INFO] Finished at: 2026-06-30T14:00:00+08:00

# 编译失败原因:
# 1. Java语法错误(编译报错)
# 2. 依赖缺失(jar包找不到)
# 3. JDK版本不匹配(语法不支持)

# ========== 步骤4:运行测试 ==========

mvn test
# 运行src/test/java测试代码
# 自动执行compile阶段(编译测试代码)
# 测试过程:
# 1. 编译src/test/java测试代码
# 2. 复制src/test/resources测试资源
# 3. 运行JUnit测试用例
# 4. 生成测试报告target/surefire-reports/

# 测试成功标志:
# Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
# 运行10个测试,0失败,0错误,0跳过

# 测试失败处理:
# 查看target/surefire-reports/测试报告
# 找到失败测试用例
# 修复测试代码或业务代码

# ========== 步骤5:打包项目 ==========

mvn package
# 打包项目为jar/war文件
# 自动执行compile→test阶段
# 打包过程:
# 1. 编译源码
# 2. 运行测试
# 3. 打包为jar文件:target/sca-sale-demo-1.0.0.jar
# 4. 打包类型由pom.xml<packaging>决定(默认jar)

# SpringBoot打包特殊性:
# SpringBoot打包为可执行jar包
# 包含所有依赖jar包(jar包内嵌依赖)
# 可直接运行:java -jar sca-sale-demo-1.0.0.jar

# ========== 步骤6:安装到本地仓库 ==========

mvn install
# 安装jar包到本地仓库
# 自动执行compile→test→package阶段
# 安装路径:C:\Users\用户名\.m2\repository\com\qq\sca-sale-demo\1.0.0\
# 安装文件:
# sca-sale-demo-1.0.0.jar (项目jar包)
# sca-sale-demo-1.0.0.pom (项目pom文件)

# 安装作用:
# 其他项目可引用本项目jar包
# <dependency>
#     <groupId>com.qq</groupId>
#     <artifactId>sca-sale-demo</artifactId>
#     <version>1.0.0</version>
# </dependency>

# ========== 步骤7:完整构建(推荐) ==========

mvn clean install
# 清理+安装(完整构建)
# 先删除target目录
# 再执行完整构建流程
# 常用于确保构建干净(避免旧文件影响)

# ========== 步骤8:跳过测试构建 ==========

mvn clean install -Dmaven.test.skip=true
# 跳过测试快速构建
# 适用场景:
# 1. 测试代码有问题(测试失败)
# 2. 快速打包(测试耗时长)
# 3. 生产环境构建(测试已通过)
```

---

### 5.2 私服配置实战

#### 【核心概念】私服是什么?
私服是公司内部Maven仓库(Nexus):
- **加速下载**:国内私服下载速度快
- **存储内部jar包**:公司内部项目jar包
- **节省带宽**:jar包缓存,避免重复下载中央仓库

#### 【私服配置步骤】
```xml
<!-- ========== 步骤1:配置私服镜像(settings.xml) ========== -->

<!-- 文件路径:D:\DevelopmentTools\apache-maven-3.8.8\conf\settings.xml -->

<mirrors>
    <mirror>
        <id>company-nexus</id>
        <!-- 私服ID(唯一标识) -->
        
        <name>公司私服</name>
        <!-- 私服名称 -->
        
        <url>http://nexus.company.com/repository/maven-public/</url>
        <!-- 私服地址(公司Nexus地址) -->
        <!-- nexus.company.com:公司Nexus服务器 -->
        <!-- repository/maven-public/:公开仓库路径 -->
        
        <mirrorOf>*</mirrorOf>
        <!-- mirrorOf:*:镜像所有仓库 -->
        <!-- 所有jar包下载都走私服 -->
        <!-- central(中央仓库) -->
        <!-- third-party(第三方仓库) -->
        <!-- 所有请求都转发到私服 -->
    </mirror>
</mirrors>

<!-- ========== 步骤2:配置私服认证(settings.xml) ========== -->

<!-- 如果私服需要认证(用户名密码) -->
<servers>
    <server>
        <id>company-nexus</id>
        <!-- server ID要与mirror ID一致 -->
        
        <username>admin</username>
        <!-- 私服用户名 -->
        
        <password>admin123</password>
        <!-- 私服密码 -->
    </server>
    
    <server>
        <id>company-nexus-releases</id>
        <!-- 发布仓库认证 -->
        <username>admin</username>
        <password>admin123</password>
    </server>
    
    <server>
        <id>company-nexus-snapshots</id>
        <!-- 快照仓库认证 -->
        <username>admin</username>
        <password>admin123</password>
    </server>
</servers>

<!-- ========== 步骤3:配置部署仓库(pom.xml) ========== -->

<!-- 项目pom.xml配置部署地址 -->
<project>
    <distributionManagement>
        <!-- distributionManagement:部署配置 -->
        
        <repository>
            <!-- repository:发布版本仓库 -->
            
            <id>company-nexus-releases</id>
            <!-- 仓库ID(与settings.xml server ID一致) -->
            
            <name>公司私服发布仓库</name>
            <!-- 仓库名称 -->
            
            <url>http://nexus.company.com/repository/maven-releases/</url>
            <!-- 发布仓库地址 -->
            <!-- 用于部署RELEASE版本jar包 -->
        </repository>
        
        <snapshotRepository>
            <!-- snapshotRepository:快照版本仓库 -->
            
            <id>company-nexus-snapshots</id>
            <!-- 快照仓库ID -->
            
            <name>公司私服快照仓库</name>
            
            <url>http://nexus.company.com/repository/maven-snapshots/</url>
            <!-- 快照仓库地址 -->
            <!-- 用于部署SNAPSHOT版本jar包 -->
        </snapshotRepository>
    </distributionManagement>
</project>

<!-- ========== 步骤4:部署jar包到私服 ========== -->

mvn clean deploy
# deploy:部署jar包到私服
# 自动执行compile→test→package→install阶段
# 部署过程:
# 1. 编译源码
# 2. 运行测试
# 3. 打包项目
# 4. 安装到本地仓库
# 5. 上传jar包到私服
#    RELEASE版本上传到maven-releases仓库
#    SNAPSHOT版本上传到maven-snapshots仓库

# 部署成功标志:
# [INFO] Uploading to company-nexus-releases: http://nexus.company.com/repository/maven-releases/com/qq/sca-sale-demo/1.0.0/sca-sale-demo-1.0.0.jar
# [INFO] BUILD SUCCESS
```

---

## 🎯 本册学习总结

### 核心知识回顾

```mermaid
graph TB
    A[Maven基础] --> A1[Maven定义与作用]
    A --> A2[传统jar包管理痛点]
    A --> A3[Maven核心概念]
    
    B[Maven安装] --> B1[环境变量配置]
    B --> B2[settings.xml配置]
    B --> B3[阿里云镜像配置]
    
    C[pom.xml配置] --> C1[项目坐标GAV]
    C --> C2[依赖管理dependency]
    C --> C3[依赖范围scope]
    C --> C4[依赖传递与冲突解决]
    
    D[Maven命令] --> D1[三大生命周期]
    D --> D2[常用构建命令]
    D --> D3[多模块项目构建]
    
    E[实战应用] --> E1[项目构建流程]
    E --> E2[私服配置实战]
    
    style A fill:#E6F3FF,stroke:#1890FF
    style B fill:#F6FFED,stroke:#52C41A
    style C fill:#FFF7E6,stroke:#FA8C16
    style D fill:#F9F0FF,stroke:#722ED1
    style E fill:#E6FFFB,stroke:#13C2C2
```

### 学习成果清单

#### ✅ 第1章:Maven基础概念
- [x] 掌握Maven定义(项目构建工具、依赖管理、项目信息管理)
- [x] 理解传统jar包管理痛点(手工下载、版本冲突、jar包无法共享)
- [x] 掌握Maven核心优势(自动下载依赖、依赖传递、版本冲突解决、jar包共享、自动化构建)
- [x] 掌握Maven核心概念(POM、项目坐标、仓库、依赖管理、生命周期、插件、多模块)

#### ✅ 第2章:Maven安装配置
- [x] 掌握Maven安装验证(mvn -v命令)
- [x] 掌握环境变量配置(MAVEN_HOME、Path)
- [x] 掌握settings.xml配置(本地仓库路径、阿里云镜像、JDK版本)
- [x] 理解小白避坑指南(镜像配置顺序、本地仓库路径、JDK版本、私服配置、备份文件)

#### ✅ 第3章:pom.xml详解
- [x] 掌握项目坐标GAV(groupId、artifactId、version、SNAPSHOT/RELEASE)
- [x] 掌握依赖管理dependency(依赖配置、版本选择)
- [x] 掌握依赖范围scope(compile、test、provided、runtime、system)
- [x] 掌握依赖传递(依赖传递链、排除依赖、可选依赖)
- [x] 掌握依赖冲突解决(最短路径优先、声明顺序优先、父工程依赖优先、冲突排查命令)

#### ✅ 第4章:Maven生命周期
- [x] 掌握三大生命周期(default、clean、site)
- [x] 掌握default生命周期阶段(validate→compile→test→package→install→deploy)
- [x] 掌握常用Maven命令(compile、clean、test、package、install、deploy、组合命令)
- [x] 掌握多模块项目构建(父工程配置、子工程配置、dependencyManagement、pluginManagement)

#### ✅ 第5章:实战应用
- [x] 掌握项目构建完整流程(验证→清理→编译→测试→打包→安装)
- [x] 掌握私服配置实战(settings.xml镜像配置、认证配置、pom.xml部署配置、mvn deploy命令)

---

## 🚀 下册预告

### 第4册:MySQL数据库基础
下一册将学习MySQL数据库核心知识:
- 数据库基础概念(数据库定义、表结构、SQL语句分类)
- MySQL安装配置(老爹电脑已安装MySQL 8.0.29)
- SQL语句详解(DDL建表、DML增删改、DQL查询、DCL权限)
- 数据库设计实战(商城项目表结构设计)
- 多表查询与索引优化

---

**老爹,这一册带你掌握了Maven项目管理核心知识!**

**下一步学习建议**:
1. 验证Maven配置:命令行执行`mvn -v`验证环境
2. 验证项目构建:在sca-sale-demo项目目录执行`mvn clean install`
3. 理解pom.xml依赖:查看项目pom.xml配置,理解每个依赖作用
4. 准备学习第4册MySQL数据库基础

**继续加油,Maven学习完成!** 💪