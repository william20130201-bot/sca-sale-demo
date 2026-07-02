# 基础知识-19：Docker容器化部署 ⭐⭐

> **适用对象**：零基础小白（能看懂Java代码，但不懂Docker容器化）
> **前置知识**：第18册Linux服务器基础（理解Linux服务器部署）
> **学习目标**：掌握Docker容器化部署，学会微服务容器化部署技能
> **学习时长**：1天（建议第30天）

---

## 📖 目录导航

1. [Docker基础概念](#第1章docker基础概念)
2. [Docker安装配置详解](#第2章docker安装配置详解-核心)
3. [Docker镜像管理详解](#第3章docker镜像管理详解-核心)
4. [Docker容器管理详解](#第4章docker容器管理详解-核心)
5. [Dockerfile镜像构建详解](#第5章dockerfile镜像构建详解-核心)
6. [Docker Compose容器编排详解](#第6章docker-compose容器编排详解-重要)
7. [微服务容器化部署实战](#第7章微服务容器化部署实战-核心)
8. [Docker网络与数据管理](#第8章docker网络与数据管理-重要)
9. [小白避坑指南](#第9章小白避坑指南)

---

## 第1章：Docker基础概念

### 1.1 什么是Docker？

**Docker定义**：
- Docker是一种容器化技术（把应用程序打包成"集装箱"运行）
- Docker容器轻量级（比虚拟机占用资源少）
- Docker容器启动快（秒级启动，虚拟机分钟级启动）

**小白类比**：
- Docker容器 = 移动集装箱房屋（标准化集装箱，随处部署）
- 虚拟机 = 传统砖瓦房屋（固定地基，搬迁困难）
- 传统部署 = 毛坯房（环境杂乱，配置复杂）

---

### 1.2 Docker vs 传统部署对比

**传统部署方式的问题**：

| 问题 | 传统部署 | Docker部署 |
|------|---------|-----------|
| **环境配置复杂** | 手工安装JDK/MySQL/Nacos ⏰耗时 | Docker镜像自动包含环境 ⭐快速 |
| **环境不一致** | 开发环境≠生产环境 ⚠️报错 | Docker镜像保证环境一致 ⭐稳定 |
| **部署效率低** | 手工上传jar包、启动服务 ⏰耗时 | Docker一键部署 ⭐秒级 |
| **资源占用高** | 虚拟机占用GB级内存 ⚠️浪费 | Docker容器占用MB级内存 ⭐节省 |
| **扩展困难** | 手工复制虚拟机 ⏰耗时 | Docker复制容器 ⭐秒级 |

---

**Docker容器 vs 虚拟机对比表**：

| 对比项 | 虚拟机 | Docker容器 |
|--------|-------|-----------|
| **启动速度** | 分钟级（启动Guest OS） | 秒级（不启动OS）⭐ |
| **资源占用** | GB级内存（Guest OS占用） | MB级内存（共享宿主机OS）⭐ |
| **隔离性** | 完全隔离（Guest OS独立） | 进程级隔离（Namespace隔离）|
| **迁移性** | 差（迁移整个VM文件） | 好（迁移Docker镜像）⭐ |
| **部署效率** | 低（手工配置环境） | 高（镜像自动包含环境）⭐ |
| **适用场景** | 强隔离需求（银行、政府） | 微服务部署（企业应用）⭐ |

---

### 1.3 Docker核心概念

**Docker三大核心概念**：

| 概念 | 定义 | 小白类比 |
|------|------|---------|
| **镜像（Image）** | 应用程序的"安装包"（包含代码+环境） | 集装箱模板（标准化打包）⭐ |
| **容器（Container）** | 镜像运行后的"实例"（运行的程序） | 集装箱实例（实际运行的集装箱）⭐ |
| **仓库（Registry）** | 存储镜像的"仓库"（Docker Hub） | 集装箱仓库（存储集装箱模板）⭐ |

---

**Docker镜像详解**：
- Docker镜像是一个只读文件（包含应用程序+运行环境）
- Docker镜像分层存储（每层只记录差异，节省空间）
- Docker镜像可以从Docker Hub下载（类似GitHub下载代码）

**小白类比**：
- Docker镜像 = 零件组装图纸（标准化图纸，批量生产）
- Docker镜像分层 = 乐高积木拼装（一层一层叠加）

---

**Docker容器详解**：
- Docker容器是镜像运行的实例（镜像→容器，类似图纸→房屋）
- Docker容器相互隔离（容器之间互不影响）
- Docker容器可以启动/停止/删除（灵活管理）

**小白类比**：
- Docker容器 = 乐高拼装成品（图纸拼装后的实际成品）
- Docker容器隔离 = 乐高成品互不影响（每个成品独立）

---

**Docker仓库详解**：
- Docker仓库存储镜像（类似GitHub存储代码）
- Docker Hub是官方仓库（免费下载官方镜像）
- Docker Registry是私有仓库（企业内部存储镜像）

**小白类比**：
- Docker Hub = 公共图书馆（免费借阅书籍）
- Docker Registry = 企业图书馆（企业内部书籍）

---

### 1.4 Docker应用场景

**Docker主要应用场景**：

| 应用场景 | Docker用途 | 优势 |
|---------|-----------|------|
| **微服务部署** | 每个微服务打包成容器 | 独立部署、快速扩展 ⭐ |
| **CI/CD持续集成** | 自动化构建Docker镜像 | 自动化部署、减少错误 ⭐ |
| **开发环境统一** | 开发环境打包成镜像 | 开发环境=生产环境 ⭐ |
| **快速扩容** | 复制容器快速扩容 | 秒级扩容、应对高并发 ⭐ |
| **混合云部署** | 镜像随处部署 | 跨云平台部署 ⭐ |

---

## 第2章：Docker安装配置详解 ⭐核心

### 2.1 CentOS安装Docker

**Docker安装步骤详解**：

```bash
# 步骤1：安装依赖包
[root@localhost ~]# yum install -y yum-utils device-mapper-persistent-data lvm2
# ↑ 解释：
# yum-utils：yum工具包（提供yum-config-manager命令）
# device-mapper-persistent-data：设备映射器持久化数据（Docker存储驱动依赖）
# lvm2：逻辑卷管理器（Docker存储驱动依赖）

# 步骤2：添加Docker官方yum源
[root@localhost ~]# yum-config-manager --add-repo https://download.docker.com/linux/centos/docker-ce.repo
# ↑ 解释：
# yum-config-manager --add-repo：添加yum源仓库
# https://download.docker.com/linux/centos/docker-ce.repo：Docker官方yum源地址

# 步骤3：安装Docker CE（社区版）
[root@localhost ~]# yum install -y docker-ce docker-ce-cli containerd.io
# ↑ 解释：
# docker-ce：Docker社区版（免费版）
# docker-ce-cli：Docker命令行工具
# containerd.io：容器运行时核心组件

# 步骤4：启动Docker服务
[root@localhost ~]# systemctl start docker
[root@localhost ~]# systemctl enable docker
Created symlink from /etc/systemd/system/multi-user.target.wants/docker.service to /usr/lib/systemd/system/docker.service.
[root@localhost ~]# systemctl status docker
● docker.service - Docker Application Container Engine
   Loaded: loaded (/usr/lib/systemd/system/docker.service; enabled)
   Active: active (running) since 一 2026-06-30 10:00:00 CST; 10s ago
# ↑ 解释：
# systemctl start docker：启动Docker服务
# systemctl enable docker：设置Docker开机自启动
# systemctl status docker：查看Docker服务状态（active running表示运行中）

# 步骤5：验证Docker安装成功
[root@localhost ~]# docker version
Client: Docker Engine - Community
 Version:           20.10.7
 API version:       1.41
Server: Docker Engine - Community
 Engine:
  Version:          20.10.7
  API version:      1.41 (minimum version 1.12)
# ↑ 解释：
# docker version：查看Docker版本信息
# Client版本20.10.7：Docker客户端版本
# Server版本20.10.7：Docker服务器版本

# 步骤6：运行Hello World测试镜像
[root@localhost ~]# docker run hello-world
Unable to find image 'hello-world:latest' locally
latest: Pulling from library/hello-world
b8dfde127a29: Pull complete
Digest: sha256:0fe98d7de5d5a8c3c5e6c5d1d5e6c5d1d5e6c5d1d5e6c5d1d5e6c5d1d5e6c5d1
Status: Downloaded newer image for hello-world:latest

Hello from Docker!
This message shows that your installation appears to be working correctly.
# ↑ 解释：
# docker run hello-world：运行hello-world测试镜像
# Unable to find image 'hello-world:latest' locally：本地没有hello-world镜像
# Pulling from library/hello-world：从Docker Hub下载hello-world镜像
# Hello from Docker!：Docker安装成功提示
```

---

### 2.2 Docker配置优化

**Docker镜像加速配置**（国内访问Docker Hub慢，配置阿里云镜像加速）：

```bash
# 步骤1：创建Docker配置目录
[root@localhost ~]# mkdir -p /etc/docker

# 步骤2：配置镜像加速器
[root@localhost ~]# vi /etc/docker/daemon.json
{
  "registry-mirrors": ["https://阿里云镜像加速地址"]
}
# ↑ 解释：
# registry-mirrors：镜像加速器地址列表
# 阿里云镜像加速地址：登录阿里云控制台获取专属加速地址
# https://cr.console.aliyun.com/cn-hangzhou/instances/mirrors

# 步骤3：重启Docker服务
[root@localhost ~]# systemctl daemon-reload
[root@localhost ~]# systemctl restart docker
[root@localhost ~]# systemctl status docker
● docker.service - Docker Application Container Engine
   Active: active (running)
# ↑ 解释：
# systemctl daemon-reload：重新加载systemd配置
# systemctl restart docker：重启Docker服务（使镜像加速配置生效）
# systemctl status docker：查看Docker状态（active running表示运行中）

# 步骤4：验证镜像加速配置生效
[root@localhost ~]# docker info | grep "Registry Mirrors"
Registry Mirrors:
  https://阿里云镜像加速地址/
# ↑ 解释：
# docker info：查看Docker详细配置信息
# Registry Mirrors：显示镜像加速器地址（配置成功）
```

---

## 第3章：Docker镜像管理详解 ⭐核心

### 3.1 Docker镜像搜索与下载

**命令1：docker search 搜索镜像**

```bash
# docker search命令：搜索Docker Hub镜像
[root@localhost ~]# docker search mysql
NAME                 DESCRIPTION                                     STARS     OFFICIAL   AUTOMATED
mysql                MySQL is a widely used, open-source relation…   10000+    [OK]
mariadb              MariaDB is a community-developed fork of MyS…   3000+     [OK]
percona              Percona Server is a fork of the MySQL rela…     500+      [OK]
# ↑ 解释：
# docker search mysql：搜索mysql镜像（搜索Docker Hub）
# NAME：镜像名称（mysql、mariadb、percona）
# DESCRIPTION：镜像描述（MySQL数据库镜像）
# STARS：镜像收藏数（mysql收藏10000+）
# OFFICIAL：官方镜像（[OK]表示官方镜像，推荐使用官方镜像）
# AUTOMATED：自动构建镜像（自动构建的镜像）

# 小白理解：
# docker search = GitHub搜索项目（搜索Docker Hub镜像）
```

---

**命令2：docker pull 下载镜像 ⭐重要**

```bash
# docker pull命令：下载Docker镜像
[root@localhost ~]# docker pull mysql:8.0
8.0: Pulling from library/mysql
e1acdded3809: Pull complete
8390e2b3e3d0: Pull complete
a3f5e3d5d5e6: Pull complete
Digest: sha256:0fe98d7de5d5a8c3c5e6c5d1d5e6c5d1d5e6c5d1d5e6c5d1d5e6c5d1d5e6c5d1
Status: Downloaded newer image for mysql:8.0
[root@localhost ~]# docker images
REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
mysql        8.0       0fe98d7de5d5   2 weeks ago    546MB
# ↑ 解释：
# docker pull mysql:8.0：下载mysql:8.0镜像（指定版本8.0）
# Pulling from library/mysql：从Docker Hub官方仓库下载
# e1acdded3809: Pull complete：镜像分层下载（每层下载完成）
# Status: Downloaded newer image for mysql:8.0：镜像下载成功
# docker images：查看本地镜像列表
# REPOSITORY mysql：镜像仓库mysql
# TAG 8.0：镜像标签8.0（版本号）
# IMAGE ID 0fe98d7de5d5：镜像ID（唯一标识）
# SIZE 546MB：镜像大小546MB

# docker pull命令：下载镜像不指定版本（默认下载latest版本）
[root@localhost ~]# docker pull nginx
Using default tag: latest
latest: Pulling from library/nginx
e1acdded3809: Pull complete
Digest: sha256:0fe98d7de5d5
Status: Downloaded newer image for nginx:latest
[root@localhost ~]# docker images
REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
nginx        latest    0fe98d7de5d5   2 weeks ago    133MB
# ↑ 解释：
# docker pull nginx：下载nginx镜像（不指定版本，默认latest）
# Using default tag: latest：使用默认标签latest
# nginx:latest：最新版本nginx镜像

# 小白理解：
# docker pull = GitHub下载项目代码（下载Docker镜像）
```

---

### 3.2 Docker镜像查看与管理

**命令3：docker images 查看本地镜像**

```bash
# docker images命令：查看本地镜像列表
[root@localhost ~]# docker images
REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
mysql        8.0       0fe98d7de5d5   2 weeks ago    546MB
nginx        latest    1fe98d7de5d5   1 week ago     133MB
hello-world  latest    2fe98d7de5d5   3 months ago   13.3kB
# ↑ 解释：
# REPOSITORY：镜像仓库名称（mysql、nginx、hello-world）
# TAG：镜像标签（8.0、latest）
# IMAGE ID：镜像ID（唯一标识，前12位）
# CREATED：镜像创建时间（2 weeks ago）
# SIZE：镜像大小（546MB、133MB）

# docker images命令：只显示镜像ID
[root@localhost ~]# docker images -q
0fe98d7de5d5
1fe98d7de5d5
2fe98d7de5d5
# ↑ 解释：
# docker images -q：只显示镜像ID（quiet模式）
# 用于批量删除镜像：docker rmi $(docker images -q)

# 小白理解：
# docker images = Windows的"查看已下载软件列表"
```

---

**命令4：docker rmi 删除镜像 ⭐重要**

```bash
# docker rmi命令：删除镜像（remove image）
[root@localhost ~]# docker rmi hello-world:latest
Untagged: hello-world:latest
Untagged: hello-world@sha256:0fe98d7de5d5
Deleted: sha256:2fe98d7de5d5
[root@localhost ~]# docker images
REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
mysql        8.0       0fe98d7de5d5   2 weeks ago    546MB
nginx        latest    1fe98d7de5d5   1 week ago     133MB
# ↑ 解释：
# docker rmi hello-world:latest：删除hello-world:latest镜像
# Untagged: hello-world:latest：取消镜像标签
# Deleted: sha256:2fe98d7de5d5：删除镜像ID
# docker images：验证镜像已删除（没有hello-world镜像）

# docker rmi命令：删除镜像（使用镜像ID）
[root@localhost ~]# docker rmi 0fe98d7de5d5
Untagged: mysql:8.0
Deleted: sha256:0fe98d7de5d5
[root@localhost ~]# docker images
REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
nginx        latest    1fe98d7de5d5   1 week ago     133MB
# ↑ 解释：
# docker rmi 0fe98d7de5d5：删除镜像ID 0fe98d7de5d5（mysql镜像）
# 验证mysql镜像已删除

# docker rmi命令：强制删除镜像（镜像有容器运行时需强制删除）
[root@localhost ~]# docker rmi -f nginx:latest
Untagged: nginx:latest
Deleted: sha256:1fe98d7de5d5
# ↑ 解释：
# docker rmi -f nginx:latest：强制删除nginx镜像（-f force强制）
# -f：强制删除（即使镜像有容器运行）

# docker rmi命令：批量删除所有镜像
[root@localhost ~]# docker rmi $(docker images -q)
Deleted: sha256:0fe98d7de5d5
Deleted: sha256:1fe98d7de5d5
[root@localhost ~]# docker images
REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
# ↑ 解释：
# docker rmi $(docker images -q)：批量删除所有镜像
# $(docker images -q)：获取所有镜像ID
# docker images：验证所有镜像已删除（空列表）

# 小白理解：
# docker rmi = Windows的"卸载软件"
# docker rmi -f = Windows的"强制卸载"
```

---

### 3.3 Docker镜像导出与导入

**命令5：docker save 导出镜像**

```bash
# docker save命令：导出镜像为tar文件
[root@localhost ~]# docker save -o mysql.tar mysql:8.0
[root@localhost ~]# ls -lh mysql.tar
-rw-------. 1 root root 546M 6月  1 10:00 mysql.tar
# ↑ 解释：
# docker save -o mysql.tar mysql:8.0：导出mysql:8.0镜像为mysql.tar文件
# -o mysql.tar：指定输出文件名mysql.tar
# mysql:8.0：要导出的镜像
# ls -lh mysql.tar：查看导出文件大小（546M）

# 小白理解：
# docker save = Windows的"导出安装包"
```

---

**命令6：docker load 导入镜像**

```bash
# docker load命令：导入镜像tar文件
[root@localhost ~]# docker load -i mysql.tar
Loaded image: mysql:8.0
[root@localhost ~]# docker images
REPOSITORY   TAG       IMAGE ID       CREATED        SIZE
mysql        8.0       0fe98d7de5d5   2 weeks ago    546MB
# ↑ 解释：
# docker load -i mysql.tar：导入mysql.tar镜像文件
# -i mysql.tar：指定输入文件名mysql.tar
# Loaded image: mysql:8.0：导入成功提示
# docker images：验证镜像已导入（mysql:8.0镜像存在）

# 小白理解：
# docker load = Windows的"导入安装包"
```

---

## 第4章：Docker容器管理详解 ⭐核心

### 4.1 Docker容器创建与启动

**命令1：docker run 创建并启动容器 ⭐重要**

```bash
# docker run命令：创建并启动容器（run = create + start）
[root@localhost ~]# docker run -d --name mysql-container -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root123 mysql:8.0
e1acdded380912345678901234567890123456789012345678901234567890
[root@localhost ~]# docker ps
CONTAINER ID   NAME             IMAGE      STATUS          PORTS                    NAMES
e1acdded3809   mysql-container  mysql:8.0  Up 10 seconds   0.0.0.0:3306->3306/tcp   mysql-container
# ↑ 解释：
# docker run：创建并启动容器
# -d：后台运行容器（detached模式，容器在后台运行）
# --name mysql-container：容器名称mysql-container
# -p 3306:3306：端口映射（宿主机3306端口映射到容器3306端口）
#   -p 宿主机端口:容器端口（格式：hostPort:containerPort）
#   例如：宿主机IP 192.168.1.100:3306 → 容器内部3306端口
# -e MYSQL_ROOT_PASSWORD=root123：环境变量（设置MySQL root密码）
#   -e 环境变量名=环境变量值
#   MYSQL_ROOT_PASSWORD=root123：MySQL root用户密码root123
# mysql:8.0：使用的镜像（mysql:8.0镜像）
# e1acdded3809：容器ID（唯一标识）
# docker ps：查看运行中的容器
# CONTAINER ID：容器ID（前12位）
# NAME：容器名称mysql-container
# IMAGE：使用的镜像mysql:8.0
# STATUS：容器状态（Up 10 seconds表示运行中）
# PORTS：端口映射（0.0.0.0:3306->3306/tcp）
# NAMES：容器名称

# docker run命令：前台运行容器（不使用-d参数）
[root@localhost ~]# docker run --name nginx-container -p 80:80 nginx:latest
# ↑ 解释：
# 前台运行容器（容器在前台运行，Ctrl+C停止容器）
# 不使用-d参数：前台运行（attached模式）
# 适合调试场景（查看容器实时日志）

# 小白理解：
# docker run = Windows的"安装并运行软件"
# -d = 后台运行（不显示窗口）
# -p = 端口映射（软件端口暴露）
```

---

**命令2：docker ps 查看容器**

```bash
# docker ps命令：查看运行中的容器
[root@localhost ~]# docker ps
CONTAINER ID   IMAGE      COMMAND                  CREATED        STATUS        PORTS                NAMES
e1acdded3809   mysql:8.0  "docker-entrypoint.s…"   10 seconds ago Up 10 seconds 0.0.0.0:3306->3306/tcp mysql-container
# ↑ 解释：
# CONTAINER ID：容器ID（前12位）
# IMAGE：使用的镜像mysql:8.0
# COMMAND：容器启动命令（docker-entrypoint.sh）
# CREATED：容器创建时间（10 seconds ago）
# STATUS：容器状态（Up 10 seconds运行中）
# PORTS：端口映射（0.0.0.0:3306->3306/tcp）
# NAMES：容器名称mysql-container

# docker ps命令：查看所有容器（包括已停止容器）
[root@localhost ~]# docker ps -a
CONTAINER ID   IMAGE      STATUS                   NAMES
e1acdded3809   mysql:8.0  Up 10 minutes            mysql-container
1acdded3809    nginx      Exited (0) 5 minutes ago nginx-container
# ↑ 解释：
# docker ps -a：查看所有容器（all，包括已停止容器）
# Exited (0)：容器已停止（退出状态码0表示正常停止）

# docker ps命令：只显示容器ID
[root@localhost ~]# docker ps -q
e1acdded3809
1acdded3809
# ↑ 解释：
# docker ps -q：只显示容器ID（quiet模式）
# 用于批量停止容器：docker stop $(docker ps -q)

# 小白理解：
# docker ps = Windows的"查看运行中的软件"
# docker ps -a = Windows的"查看所有软件（包括已关闭）"
```

---

### 4.2 Docker容器启动与停止

**命令3：docker start 启动容器**

```bash
# docker start命令：启动已停止的容器
[root@localhost ~]# docker start nginx-container
nginx-container
[root@localhost ~]# docker ps
CONTAINER ID   IMAGE      STATUS        NAMES
1acdded3809    nginx      Up 2 seconds  nginx-container
# ↑ 解释：
# docker start nginx-container：启动nginx-container容器
# nginx-container：启动成功提示（容器名称）
# docker ps：验证容器已启动（Up 2 seconds运行中）

# 小白理解：
# docker start = Windows的"启动已关闭的软件"
```

---

**命令4：docker stop 停止容器**

```bash
# docker stop命令：停止运行中的容器
[root@localhost ~]# docker stop nginx-container
nginx-container
[root@localhost ~]# docker ps -a
CONTAINER ID   IMAGE      STATUS                   NAMES
1acdded3809    nginx      Exited (0) 2 seconds ago nginx-container
# ↑ 解释：
# docker stop nginx-container：停止nginx-container容器
# nginx-container：停止成功提示（容器名称）
# docker ps -a：验证容器已停止（Exited (0)已停止）

# docker stop命令：批量停止所有容器
[root@localhost ~]# docker stop $(docker ps -q)
e1acdded3809
1acdded3809
[root@localhost ~]# docker ps
CONTAINER ID   IMAGE      COMMAND   CREATED   STATUS    PORTS     NAMES
# ↑ 解释：
# docker stop $(docker ps -q)：批量停止所有运行中的容器
# $(docker ps -q)：获取所有运行中容器ID
# docker ps：验证所有容器已停止（空列表）

# 小白理解：
# docker stop = Windows的"关闭运行中的软件"
```

---

**命令5：docker restart 重启容器**

```bash
# docker restart命令：重启容器
[root@localhost ~]# docker restart mysql-container
mysql-container
[root@localhost ~]# docker ps
CONTAINER ID   IMAGE      STATUS        NAMES
e1acdded3809   mysql:8.0  Up 2 seconds  mysql-container
# ↑ 解释：
# docker restart mysql-container：重启mysql-container容器
# mysql-container：重启成功提示（容器名称）
# docker ps：验证容器已重启（Up 2 seconds运行中）

# 小白理解：
# docker restart = Windows的"重启软件"
```

---

### 4.3 Docker容器删除与进入

**命令6：docker rm 删除容器**

```bash
# docker rm命令：删除已停止的容器
[root@localhost ~]# docker rm nginx-container
nginx-container
[root@localhost ~]# docker ps -a
CONTAINER ID   IMAGE      STATUS        NAMES
e1acdded3809   mysql:8.0  Up 10 minutes mysql-container
# ↑ 解释：
# docker rm nginx-container：删除nginx-container容器（已停止容器）
# nginx-container：删除成功提示（容器名称）
# docker ps -a：验证容器已删除（没有nginx-container容器）

# docker rm命令：强制删除运行中的容器
[root@localhost ~]# docker rm -f mysql-container
mysql-container
[root@localhost ~]# docker ps -a
CONTAINER ID   IMAGE      COMMAND   CREATED   STATUS    PORTS     NAMES
# ↑ 解释：
# docker rm -f mysql-container：强制删除mysql-container容器（运行中容器）
# -f：强制删除（force，停止容器后删除）
# docker ps -a：验证容器已删除（空列表）

# docker rm命令：批量删除所有容器
[root@localhost ~]# docker rm $(docker ps -a -q)
e1acdded3809
1acdded3809
[root@localhost ~]# docker ps -a
CONTAINER ID   IMAGE      COMMAND   CREATED   STATUS    PORTS     NAMES
# ↑ 解释：
# docker rm $(docker ps -a -q)：批量删除所有容器（包括已停止容器）
# $(docker ps -a -q)：获取所有容器ID
# docker ps -a：验证所有容器已删除（空列表）

# 小白理解：
# docker rm = Windows的"卸载软件"
# docker rm -f = Windows的"强制卸载运行中的软件"
```

---

**命令7：docker exec 进入容器 ⭐重要**

```bash
# docker exec命令：进入容器内部（执行命令）
[root@localhost ~]# docker exec -it mysql-container /bin/bash
root@e1acdded3809:/# pwd
/
root@e1acdded3809:/# ls
bin  boot  dev  etc  home  lib  media  mnt  opt  proc  root  run  sbin  srv  sys  tmp  usr  var
root@e1acdded3809:/# exit
exit
[root@localhost ~]#
# ↑ 解释：
# docker exec -it mysql-container /bin/bash：进入mysql-container容器内部
# -it：交互式终端模式（interactive + tty）
#   -i：保持STDIN打开（交互模式）
#   -t：分配伪TTY终端（终端模式）
# mysql-container：容器名称
# /bin/bash：容器内执行的命令（启动bash shell）
# root@e1acdded3809:/#：容器内命令提示符（容器ID前12位）
# pwd：容器内查看当前目录（/根目录）
# ls：容器内列出文件（Linux文件系统）
# exit：退出容器（返回宿主机）

# docker exec命令：容器内执行单条命令（不进入容器）
[root@localhost ~]# docker exec mysql-container ls /var/log
alternatives.log  bootstrap.log  dpkg.log  faillog  fontconfig.log
# ↑ 解释：
# docker exec mysql-container ls /var/log：容器内执行ls /var/log命令
# 不使用-it参数：执行单条命令后返回宿主机

# 小白理解：
# docker exec = Windows的"进入软件内部操作"
# docker exec -it = 打开软件内部控制台
```

---

### 4.4 Docker容器日志查看

**命令8：docker logs 查看容器日志**

```bash
# docker logs命令：查看容器日志
[root@localhost ~]# docker logs mysql-container
2026-06-30T10:00:00.123456Z 0 [System] [MY-013169] [Server] /usr/sbin/mysqld (mysqld 8.0.29) initializing of server in progress as process 123
2026-06-30T10:00:00.234567Z 1 [System] [MY-013576] [InnoDB] InnoDB initialization has started.
2026-06-30T10:00:00.345678Z 1 [System] [MY-013577] [InnoDB] InnoDB initialization has ended.
# ↑ 解释：
# docker logs mysql-container：查看mysql-container容器日志
# 显示MySQL启动日志（初始化过程）

# docker logs命令：实时监控容器日志（类似tail -f）
[root@localhost ~]# docker logs -f mysql-container
2026-06-30T10:00:00.123456Z 0 [System] [MY-013169] [Server] /usr/sbin/mysqld (mysqld 8.0.29) initializing...
2026-06-30T10:00:00.234567Z 1 [System] [MY-013576] [InnoDB] InnoDB initialization has started.
# ↑ 解释：
# docker logs -f mysql-container：实时监控容器日志（follow模式）
# -f：实时监控（类似tail -f）
# Ctrl+C退出监控

# docker logs命令：查看最近n行日志
[root@localhost ~]# docker logs --tail 20 mysql-container
最近20行日志...
# ↑ 解释：
# docker logs --tail 20 mysql-container：查看最近20行日志
# --tail 20：只显示最近20行日志

# 小白理解：
# docker logs = Windows的"查看软件日志"
# docker logs -f = Windows的"实时监控日志更新"
```

---

## 第5章：Dockerfile镜像构建详解 ⭐核心

### 5.1 Dockerfile基础概念

**Dockerfile定义**：
- Dockerfile是一个文本文件（包含构建镜像的指令）
- Dockerfile每行一个指令（FROM、RUN、CMD等）
- Dockerfile用于构建自定义镜像

**小白类比**：
- Dockerfile = 乐高组装图纸（一步步组装镜像）
- Dockerfile指令 = 乐高组装步骤（每一步做什么）

---

### 5.2 Dockerfile常用指令详解

**Dockerfile常用指令表**：

| 指令 | 作用 | 示例 |
|------|------|------|
| **FROM** | 指定基础镜像 | FROM java:8 |
| **RUN** | 执行命令（构建时执行） | RUN yum install -y vim |
| **CMD** | 容器启动命令（运行时执行） | CMD ["java", "-jar", "app.jar"] |
| **EXPOSE** | 声明暴露端口 | EXPOSE 8080 |
| **ENV** | 设置环境变量 | ENV JAVA_HOME /opt/jdk1.8.0_292 |
| **ADD** | 复制文件（自动解压tar） | ADD app.tar.gz /opt/ |
| **COPY** | 复制文件（不自动解压） | COPY app.jar /opt/ |
| **ENTRYPOINT** | 容器入口命令（固定命令） | ENTRYPOINT ["java", "-jar"] |
| **VOLUME** | 声明挂载目录 | VOLUME /data |
| **WORKDIR** | 设置工作目录 | WORKDIR /opt/app |

---

**FROM指令详解**：
```dockerfile
# FROM指令：指定基础镜像（Dockerfile第一条指令必须FROM）
FROM java:8
# ↑ 解释：
# FROM java:8：使用java:8作为基础镜像（包含JDK 8）
# 基础镜像：Docker Hub下载的官方镜像（java:8、mysql:8.0、nginx等）
```

---

**RUN指令详解**：
```dockerfile
# RUN指令：构建时执行命令（安装软件、配置环境）
RUN yum install -y vim
RUN mkdir -p /opt/app
# ↑ 解释：
# RUN yum install -y vim：安装vim文本编辑器
# RUN mkdir -p /opt/app：创建/opt/app目录
# RUN指令在构建镜像时执行（镜像构建完成后不再执行）
```

---

**CMD指令详解**：
```dockerfile
# CMD指令：容器启动命令（运行时执行）
CMD ["java", "-jar", "/opt/app/app.jar"]
# ↑ 解释：
# CMD ["java", "-jar", "/opt/app/app.jar"]：容器启动时执行java -jar app.jar命令
# CMD指令格式：CMD ["命令", "参数1", "参数2"]（exec格式，推荐）
# CMD指令在容器启动时执行（每次启动容器都执行）
```

---

**EXPOSE指令详解**：
```dockerfile
# EXPOSE指令：声明暴露端口（声明容器内部端口）
EXPOSE 8080
# ↑ 解释：
# EXPOSE 8080：声明容器内部暴露8080端口
# EXPOSE只是声明端口（不会自动映射端口，需要docker run -p映射）
```

---

**ENV指令详解**：
```dockerfile
# ENV指令：设置环境变量
ENV JAVA_HOME /opt/jdk1.8.0_292
ENV PATH $JAVA_HOME/bin:$PATH
# ↑ 解释：
# ENV JAVA_HOME /opt/jdk1.8.0_292：设置JAVA_HOME环境变量
# ENV PATH $JAVA_HOME/bin:$PATH：设置PATH环境变量（添加JDK bin目录）
```

---

**ADD/COPY指令详解**：
```dockerfile
# ADD指令：复制文件（自动解压tar文件）
ADD app.tar.gz /opt/
# ↑ 解释：
# ADD app.tar.gz /opt/：复制app.tar.gz到/opt/并自动解压

# COPY指令：复制文件（不自动解压）
COPY app.jar /opt/app/
# ↑ 解释：
# COPY app.jar /opt/app/：复制app.jar到/opt/app/（不解压）
# 推荐：需要解压用ADD，不需要解压用COPY
```

---

**WORKDIR指令详解**：
```dockerfile
# WORKDIR指令：设置工作目录（后续指令的工作目录）
WORKDIR /opt/app
RUN pwd
# ↑ 解释：
# WORKDIR /opt/app：设置工作目录为/opt/app
# RUN pwd：在/opt/app目录执行pwd命令（输出/opt/app）
```

---

### 5.3 Dockerfile实战案例：构建Java应用镜像

**Dockerfile完整案例**：

```dockerfile
# Dockerfile文件位置：项目根目录/Dockerfile

# 第1步：指定基础镜像（包含JDK 8）
FROM java:8
# ↑ 解释：
# FROM java:8：使用java:8作为基础镜像（Docker Hub官方JDK 8镜像）
# java:8镜像包含：JDK 8运行环境（无需手动安装JDK）

# 第2步：设置环境变量
ENV JAVA_HOME /usr/lib/jvm/java-8-openjdk-amd64
ENV PATH $JAVA_HOME/bin:$PATH
# ↑ 解释：
# ENV JAVA_HOME：设置JAVA_HOME环境变量（JDK安装目录）
# ENV PATH：设置PATH环境变量（添加JDK bin目录）

# 第3步：设置工作目录
WORKDIR /opt/app
# ↑ 解释：
# WORKDIR /opt/app：设置工作目录为/opt/app
# 后续所有操作都在/opt/app目录下进行

# 第4步：复制jar包到容器
COPY sca-sale-demo.jar /opt/app/app.jar
# ↑ 解释：
# COPY sca-sale-demo.jar /opt/app/app.jar：复制jar包到容器
# COPY：复制宿主机jar包到容器内/opt/app/app.jar

# 第5步：声明暴露端口
EXPOSE 8080
# ↑ 解释：
# EXPOSE 8080：声明容器暴露8080端口
# 应用监听8080端口，需要声明端口（方便docker run -p映射）

# 第6步：容器启动命令
CMD ["java", "-jar", "/opt/app/app.jar"]
# ↑ 解释：
# CMD ["java", "-jar", "/opt/app/app.jar"]：容器启动时执行java -jar app.jar
# CMD指令：容器启动命令（每次启动容器都执行）
# exec格式：["命令", "参数1", "参数2"]（推荐使用exec格式）
```

---

### 5.4 Dockerfile构建镜像命令

**docker build构建镜像命令 ⭐重要**：

```bash
# docker build命令：构建镜像（根据Dockerfile）
[root@localhost sca-sale-demo]# docker build -t sca-sale-demo:v1.0 .
Sending build context to Docker daemon  123.5MB
Step 1/6 : FROM java:8
 ---> 0fe98d7de5d5
Step 2/6 : ENV JAVA_HOME /usr/lib/jvm/java-8-openjdk-amd64
 ---> Running in e1acdded3809
Removing intermediate container e1acdded3809
 ---> 1acdded3809
Step 3/6 : WORKDIR /opt/app
 ---> Running in 2acdded3809
Removing intermediate container 2acdded3809
 ---> 2acdded3809
Step 4/6 : COPY sca-sale-demo.jar /opt/app/app.jar
 ---> 3acdded3809
Step 5/6 : EXPOSE 8080
 ---> Running in 4acdded3809
Removing intermediate container 4acdded3809
 ---> 4acdded3809
Step 6/6 : CMD ["java", "-jar", "/opt/app/app.jar"]
 ---> Running in 5acdded3809
Removing intermediate container 5acdded3809
 ---> 5acdded3809
Successfully built 5acdded3809
Successfully tagged sca-sale-demo:v1.0
[root@localhost sca-sale-demo]# docker images
REPOSITORY        TAG       IMAGE ID       CREATED        SIZE
sca-sale-demo     v1.0      5acdded3809    1 minute ago   546MB
# ↑ 解释：
# docker build -t sca-sale-demo:v1.0 .：构建镜像并命名sca-sale-demo:v1.0
# -t sca-sale-demo:v1.0：镜像名称sca-sale-demo，标签v1.0（版本号）
# .：Dockerfile所在目录（当前目录，点表示当前目录）
# Step 1/6 : FROM java:8：执行第1步FROM指令
# Step 2/6 : ENV JAVA_HOME：执行第2步ENV指令
# Successfully built 5acdded3809：构建成功提示
# Successfully tagged sca-sale-demo:v1.0：镜像命名成功
# docker images：查看构建的镜像（sca-sale-demo:v1.0镜像已创建）

# 小白理解：
# docker build = Windows的"编译代码生成exe文件"
# -t = 设置文件名和版本号
```

---

## 第6章：Docker Compose容器编排详解 ⭐重要

### 6.1 Docker Compose基础概念

**Docker Compose定义**：
- Docker Compose是多容器编排工具（一次启动多个容器）
- Docker Compose使用YAML文件配置容器（docker-compose.yml）
- Docker Compose适合微服务部署（多个微服务容器同时启动）

**小白类比**：
- Docker Compose = 自动化生产线（多个容器一起启动）
- docker-compose.yml = 生产流程图纸（定义容器启动顺序和配置）

---

### 6.2 docker-compose.yml文件详解

**docker-compose.yml文件结构**：

```yaml
# docker-compose.yml文件位置：项目根目录/docker-compose.yml

version: '3'  # ← Docker Compose版本（version 3支持最新特性）

services:  # ← 服务定义（定义多个容器）
  
  # ↓ 定义MySQL容器服务
  mysql-service:  # ← 服务名称mysql-service
    image: mysql:8.0  # ← 使用mysql:8.0镜像
    container_name: mysql-container  # ← 容器名称mysql-container
    ports:  # ← 端口映射配置
      - "3306:3306"  # ← 宿主机3306端口映射到容器3306端口
    environment:  # ← 环境变量配置
      MYSQL_ROOT_PASSWORD: root123  # ← MySQL root密码root123
      MYSQL_DATABASE: sca_sale  # ← 创建数据库sca_sale
    volumes:  # ← 数据卷挂载配置
      - mysql-data:/var/lib/mysql  # ← 挂载mysql-data数据卷到/var/lib/mysql
    networks:  # ← 网络配置
      - sca-network  # ← 加入sca-network网络
  
  # ↓ 定义Nacos容器服务
  nacos-service:  # ← 服务名称nacos-service
    image: nacos/nacos-server:2.5.2  # ← 使用nacos:2.5.2镜像
    container_name: nacos-container  # ← 容器名称nacos-container
    ports:  # ← 端口映射配置
      - "8848:8848"  # ← 宿主机8848端口映射到容器8848端口
    environment:  # ← 环境变量配置
      MODE: standalone  # ← 单机模式（standalone）
    networks:  # ← 网络配置
      - sca-network  # ← 加入sca-network网络（与MySQL容器通信）
  
  # ↓ 定义应用容器服务
  app-service:  # ← 服务名称app-service
    build:  # ← 构建镜像配置（不使用现成镜像，自己构建）
      context: .  # ← Dockerfile所在目录（当前目录）
      dockerfile: Dockerfile  # ← Dockerfile文件名
    image: sca-sale-demo:v1.0  # ← 构建后的镜像名称sca-sale-demo:v1.0
    container_name: app-container  # ← 容器名称app-container
    ports:  # ← 端口映射配置
      - "8080:8080"  # ← 宿主机8080端口映射到容器8080端口
    depends_on:  # ← 依赖配置（启动顺序）
      - mysql-service  # ← 依赖mysql-service（先启动MySQL容器）
      - nacos-service  # ← 依赖nacos-service（先启动Nacos容器）
    networks:  # ← 网络配置
      - sca-network  # ← 加入sca-network网络

# ↓ 定义数据卷（持久化数据）
volumes:
  mysql-data:  # ← 数据卷名称mysql-data

# ↓ 定义网络（容器通信网络）
networks:
  sca-network:  # ← 网络名称sca-network
```

---

### 6.3 Docker Compose常用命令

**命令1：docker-compose up 启动所有容器 ⭐重要**

```bash
# docker-compose up命令：启动所有容器（根据docker-compose.yml）
[root@localhost sca-sale-demo]# docker-compose up -d
Creating network "sca-network" with the default driver
Creating volume "mysql-data" with default driver
Creating mysql-container ... done
Creating nacos-container ... done
Creating app-container  ... done
[root@localhost sca-sale-demo]# docker-compose ps
Name                Command               State           Ports
mysql-container    docker-entrypoint.sh mysqld   Up      0.0.0.0:3306->3306/tcp
nacos-container    bin/docker-entrypoint.sh      Up      0.0.0.0:8848->8848/tcp
app-container      java -jar /opt/app/app.jar    Up      0.0.0.0:8080->8080/tcp
# ↑ 解释：
# docker-compose up -d：启动所有容器（后台运行-d）
# Creating network "sca-network"：创建sca-network网络
# Creating volume "mysql-data"：创建mysql-data数据卷
# Creating mysql-container ... done：创建MySQL容器完成
# Creating nacos-container ... done：创建Nacos容器完成
# Creating app-container ... done：创建应用容器完成
# docker-compose ps：查看所有容器状态（全部Up运行中）

# docker-compose up命令：前台启动所有容器（不使用-d参数）
[root@localhost sca-sale-demo]# docker-compose up
# ↑ 解释：
# 前台启动所有容器（显示所有容器日志）
# Ctrl+C停止所有容器

# 小白理解：
# docker-compose up = Windows的"一键启动所有软件"
# -d = 后台启动（不显示窗口）
```

---

**命令2：docker-compose down 停止并删除所有容器**

```bash
# docker-compose down命令：停止并删除所有容器
[root@localhost sca-sale-demo]# docker-compose down
Stopping app-container  ... done
Stopping nacos-container ... done
Stopping mysql-container ... done
Removing app-container  ... done
Removing nacos-container ... done
Removing mysql-container ... done
Removing network sca-network
[root@localhost sca-sale-demo]# docker-compose ps
Name   Command   State   Ports
# ↑ 解释：
# docker-compose down：停止并删除所有容器（删除网络、删除容器）
# Stopping app-container ... done：停止应用容器
# Removing app-container ... done：删除应用容器
# Removing network sca-network：删除sca-network网络
# docker-compose ps：验证容器已删除（空列表）

# 小白理解：
# docker-compose down = Windows的"一键关闭并卸载所有软件"
```

---

**命令3：docker-compose ps 查看容器状态**

```bash
# docker-compose ps命令：查看容器状态
[root@localhost sca-sale-demo]# docker-compose ps
Name                Command               State           Ports
mysql-container    docker-entrypoint.sh mysqld   Up      0.0.0.0:3306->3306/tcp
nacos-container    bin/docker-entrypoint.sh      Up      0.0.0.0:8848->8848/tcp
app-container      java -jar /opt/app/app.jar    Up      0.0.0.0:8080->8080/tcp
# ↑ 解释：
# docker-compose ps：查看docker-compose.yml定义的所有容器状态
# Name：容器名称
# Command：容器启动命令
# State：容器状态（Up运行中）
# Ports：端口映射

# 小白理解：
# docker-compose ps = Windows的"查看所有软件运行状态"
```

---

**命令4：docker-compose logs 查看容器日志**

```bash
# docker-compose logs命令：查看所有容器日志
[root@localhost sca-sale-demo]# docker-compose logs
Attaching to mysql-container, nacos-container, app-container
mysql-container    | 2026-06-30T10:00:00.123456Z 0 [System] [MY-013169] [Server] ...
nacos-container    | 2026-06-30T10:00:00.234567Z 0 [Nacos] Nacos is starting...
app-container      | Started ScaSaleDemoApplication in 10.123 seconds
# ↑ 解释：
# docker-compose logs：查看所有容器日志（合并显示）
# mysql-container日志：MySQL启动日志
# nacos-container日志：Nacos启动日志
# app-container日志：应用启动日志

# docker-compose logs命令：实时监控所有容器日志
[root@localhost sca-sale-demo]# docker-compose logs -f
# ↑ 解释：
# docker-compose logs -f：实时监控所有容器日志（follow模式）
# Ctrl+C退出监控

# 小白理解：
# docker-compose logs = Windows的"查看所有软件日志"
```

---

**命令5：docker-compose restart 重启所有容器**

```bash
# docker-compose restart命令：重启所有容器
[root@localhost sca-sale-demo]# docker-compose restart
Restarting mysql-container ... done
Restarting nacos-container ... done
Restarting app-container  ... done
[root@localhost sca-sale-demo]# docker-compose ps
Name                Command               State           Ports
mysql-container    docker-entrypoint.sh mysqld   Up      0.0.0.0:3306->3306/tcp
nacos-container    bin/docker-entrypoint.sh      Up      0.0.0.0:8848->8848/tcp
app-container      java -jar /opt/app/app.jar    Up      0.0.0.0:8080->8080/tcp
# ↑ 解释：
# docker-compose restart：重启所有容器
# Restarting mysql-container ... done：重启MySQL容器
# docker-compose ps：验证容器已重启（全部Up运行中）

# 小白理解：
# docker-compose restart = Windows的"一键重启所有软件"
```

---

## 第7章：微服务容器化部署实战 ⭐核心

### 7.1 完整微服务容器化部署流程

**微服务容器化部署完整流程**：

```
步骤1：Windows开发环境
- 编写微服务代码（SpringBoot微服务项目）
- Maven打包（mvn package生成jar包）
- 编写Dockerfile（构建镜像的配置文件）
- 编写docker-compose.yml（编排多个微服务容器）

步骤2：上传文件到Linux服务器
- 上传jar包到Linux（Xshell Xftp上传）
- 上传Dockerfile到Linux（Xshell Xftp上传）
- 上传docker-compose.yml到Linux（Xshell Xftp上传）

步骤3：构建Docker镜像
- 执行docker build构建镜像（根据Dockerfile）

步骤4：启动Docker容器
- 执行docker-compose up启动所有容器（MySQL+Nacos+微服务应用）

步骤5：验证部署成功
- 查看容器状态（docker-compose ps）
- 查看容器日志（docker-compose logs）
- 浏览器访问应用（http://192.168.1.100:8080）
```

---

### 7.2 实战案例：sca-sale-demo微服务容器化部署

**步骤1：项目结构准备**

```
sca-sale-demo/
├── Dockerfile               ← Docker镜像构建文件
├── docker-compose.yml       ← Docker Compose编排文件
├── sca-sale-demo.jar        ← Maven打包生成的jar包
└── config/
    └── application.yml      ← 应用配置文件（Nacos地址等）
```

---

**步骤2：编写Dockerfile**

```dockerfile
# Dockerfile内容（构建Java应用镜像）

FROM java:8
ENV JAVA_HOME /usr/lib/jvm/java-8-openjdk-amd64
ENV PATH $JAVA_HOME/bin:$PATH
WORKDIR /opt/app
COPY sca-sale-demo.jar /opt/app/app.jar
EXPOSE 8080
CMD ["java", "-jar", "-Dspring.profiles.active=docker", "/opt/app/app.jar"]
# ↑ 解释：
# -Dspring.profiles.active=docker：激活docker环境配置（application-docker.yml）
```

---

**步骤3：编写docker-compose.yml**

```yaml
# docker-compose.yml内容（编排MySQL+Nacos+微服务应用）

version: '3'
services:
  
  mysql-service:
    image: mysql:8.0
    container_name: sca-mysql
    ports:
      - "3306:3306"
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: sca_sale
    volumes:
      - sca-mysql-data:/var/lib/mysql
    networks:
      - sca-network
  
  nacos-service:
    image: nacos/nacos-server:v2.5.2
    container_name: sca-nacos
    ports:
      - "8848:8848"
    environment:
      MODE: standalone
    networks:
      - sca-network
  
  app-service:
    build:
      context: .
      dockerfile: Dockerfile
    image: sca-sale-demo:v1.0
    container_name: sca-app
    ports:
      - "8080:8080"
    depends_on:
      - mysql-service
      - nacos-service
    networks:
      - sca-network

volumes:
  sca-mysql-data:

networks:
  sca-network:
```

---

**步骤4：上传文件到Linux服务器**

```bash
# Windows上传文件到Linux
Xshell → Xftp → 上传文件到/opt/sca-sale-demo/目录
上传文件：
- Dockerfile
- docker-compose.yml
- sca-sale-demo.jar
- config/application.yml

# Linux查看上传的文件
[root@localhost ~]# cd /opt/sca-sale-demo/
[root@localhost sca-sale-demo]# ls
Dockerfile  docker-compose.yml  sca-sale-demo.jar  config
```

---

**步骤5：构建Docker镜像**

```bash
# 构建Docker镜像
[root@localhost sca-sale-demo]# docker build -t sca-sale-demo:v1.0 .
Successfully built 5acdded3809
Successfully tagged sca-sale-demo:v1.0
[root@localhost sca-sale-demo]# docker images
REPOSITORY        TAG       IMAGE ID       CREATED        SIZE
sca-sale-demo     v1.0      5acdded3809    1 minute ago   546MB
```

---

**步骤6：启动Docker容器**

```bash
# 启动所有容器
[root@localhost sca-sale-demo]# docker-compose up -d
Creating network "sca-network" with the default driver
Creating volume "sca-mysql-data" with default driver
Creating sca-mysql  ... done
Creating sca-nacos  ... done
Creating sca-app    ... done
[root@localhost sca-sale-demo]# docker-compose ps
Name          Command               State           Ports
sca-mysql    docker-entrypoint.sh mysqld   Up      0.0.0.0:3306->3306/tcp
sca-nacos    bin/docker-entrypoint.sh      Up      0.0.0.0:8848->8848/tcp
sca-app      java -jar /opt/app/app.jar    Up      0.0.0.0:8080->8080/tcp
```

---

**步骤7：验证部署成功**

```bash
# 查看容器日志
[root@localhost sca-sale-demo]# docker-compose logs sca-app
Attaching to sca-app
sca-app | Started ScaSaleDemoApplication in 10.123 seconds
# ↑ 解释：
# Started ScaSaleDemoApplication：应用启动成功

# 浏览器访问应用
浏览器打开：http://192.168.1.100:8080
显示：SCA销售系统首页（部署成功）

# 浏览器访问Nacos控制台
浏览器打开：http://192.168.1.100:8848/nacos
用户名：nacos
密码：nacos
显示：Nacos控制台首页（服务注册成功）
```

---

## 第8章：Docker网络与数据管理 ⭐重要

### 8.1 Docker网络管理

**Docker网络类型详解**：

| 网络类型 | 作用 | 应用场景 |
|---------|------|---------|
| **bridge** | 默认网络（容器间隔离） | 单机部署 ⭐默认 |
| **host** | 容器共享宿主机网络 | 高性能部署 |
| **none** | 无网络（容器完全隔离） | 安全场景 |
| **自定义网络** | 容器间通信（容器名称访问） | 微服务部署 ⭐推荐 |

---

**创建自定义网络命令**：

```bash
# docker network create命令：创建自定义网络
[root@localhost ~]# docker network create sca-network
[root@localhost ~]# docker network ls
NETWORK ID     NAME          DRIVER    SCOPE
e1acdded3809   bridge        bridge    local
1acdded3809    host          host      local
2acdded3809    none          null      local
3acdded3809    sca-network   bridge    local
# ↑ 解释：
# docker network create sca-network：创建sca-network网络
# docker network ls：查看所有网络
# sca-network：自定义网络（容器间可以用容器名称通信）

# 小白理解：
# Docker自定义网络 = 局域网（容器间互相通信）
```

---

### 8.2 Docker数据卷管理

**Docker数据卷定义**：
- Docker数据卷是持久化存储（容器删除后数据不丢失）
- Docker数据卷挂载到容器目录（容器内部目录映射到宿主机）
- Docker数据卷适合数据库数据持久化（MySQL数据不丢失）

**小白类比**：
- Docker数据卷 = 外部硬盘（数据独立存储，不依赖容器）

---

**创建数据卷命令**：

```bash
# docker volume create命令：创建数据卷
[root@localhost ~]# docker volume create mysql-data
[root@localhost ~]# docker volume ls
DRIVER    VOLUME NAME
local     mysql-data
# ↑ 解释：
# docker volume create mysql-data：创建mysql-data数据卷
# docker volume ls：查看所有数据卷
# mysql-data：数据卷名称

# docker volume inspect命令：查看数据卷详情
[root@localhost ~]# docker volume inspect mysql-data
[
    {
        "CreatedAt": "2026-06-30T10:00:00Z",
        "Driver": "local",
        "Mountpoint": "/var/lib/docker/volumes/mysql-data/_data",
        "Name": "mysql-data",
        "Scope": "local"
    }
]
# ↑ 解释：
# Mountpoint：数据卷在宿主机的存储路径
# /var/lib/docker/volumes/mysql-data/_data：数据卷实际存储位置

# 小白理解：
# Docker数据卷 = Windows的"外部硬盘挂载"
```

---

**挂载数据卷到容器命令**：

```bash
# docker run命令：挂载数据卷到容器
[root@localhost ~]# docker run -d --name mysql-container -v mysql-data:/var/lib/mysql mysql:8.0
# ↑ 解释：
# -v mysql-data:/var/lib/mysql：挂载mysql-data数据卷到容器/var/lib/mysql目录
# -v 数据卷名称:容器目录（格式：volumeName:containerPath）
# MySQL数据存储在/var/lib/mysql目录（挂载到数据卷，容器删除后数据不丢失）

# 小白理解：
# -v = Windows的"挂载外部硬盘到软件目录"
```

---

## 第9章：小白避坑指南

### 9.1 Docker常见错误

**错误1：镜像下载失败（网络问题）**

```bash
# ❌ 错误：镜像下载失败（Docker Hub网络连接超时）
[root@localhost ~]# docker pull mysql:8.0
Error response from daemon: Get https://registry-1.docker.io/v2/mysql/manifests/8.0: net/http: request canceled while waiting for connection (Client.Timeout exceeded while awaiting headers)

# 解决方法：配置镜像加速器（阿里云镜像加速）
[root@localhost ~]# vi /etc/docker/daemon.json
{
  "registry-mirrors": ["https://阿里云镜像加速地址"]
}
[root@localhost ~]# systemctl restart docker
[root@localhost ~]# docker pull mysql:8.0
# ↑ 解释：
# 配置镜像加速器后重新下载镜像（下载速度提升）
```

---

**错误2：容器启动失败（端口冲突）**

```bash
# ❌ 错误：容器启动失败（宿主机端口已被占用）
[root@localhost ~]# docker run -d --name mysql-container -p 3306:3306 mysql:8.0
Error starting userland proxy: listen tcp 0.0.0.0:3306: bind: address already in use

# 解决方法1：停止占用端口的容器
[root@localhost ~]# docker ps
CONTAINER ID   IMAGE      PORTS                    NAMES
1acdded3809    mysql:8.0  0.0.0.0:3306->3306/tcp   old-mysql-container
[root@localhost ~]# docker stop old-mysql-container
[root@localhost ~]# docker run -d --name mysql-container -p 3306:3306 mysql:8.0

# 解决方法2：修改端口映射（使用其他端口）
[root@localhost ~]# docker run -d --name mysql-container -p 3307:3306 mysql:8.0
# ↑ 解释：
# -p 3307:3306：宿主机3307端口映射到容器3306端口（避免端口冲突）
```

---

**错误3：容器无法访问（网络问题）**

```bash
# ❌ 错误：容器无法访问（防火墙阻止端口）
[root@localhost ~]# curl http://192.168.1.100:8080
curl: (7) Failed connect to 192.168.1.100:8080; Connection refused

# 解决方法：开放防火墙端口
[root@localhost ~]# firewall-cmd --add-port=8080/tcp --permanent
[root@localhost ~]# firewall-cmd --reload
[root@localhost ~]# curl http://192.168.1.100:8080
# ↑ 解释：
# firewall-cmd --add-port=8080/tcp：开放8080端口
# firewall-cmd --reload：重新加载防火墙配置
# curl验证端口可访问
```

---

### 9.2 Docker性能优化建议

**优化建议1：清理无用镜像和容器**

```bash
# 清理停止的容器
[root@localhost ~]# docker container prune
WARNING! This will remove all stopped containers.
Are you sure you want to continue? [y/N] y
Deleted Containers:
1acdded3809 2acdded3809
# ↑ 解释：
# docker container prune：清理所有停止的容器

# 清理无用镜像
[root@localhost ~]# docker image prune
WARNING! This will remove all dangling images.
Are you sure you want to continue? [y/N] y
Deleted Images:
untagged: mysql:8.0
deleted: sha256:0fe98d7de5d5
# ↑ 解释：
# docker image prune：清理所有悬空镜像（dangling images，没有标签的镜像）
```

---

**优化建议2：限制容器资源**

```bash
# docker run命令：限制容器内存和CPU
[root@localhost ~]# docker run -d --name mysql-container --memory="1g" --cpus="1.5" mysql:8.0
# ↑ 解释：
# --memory="1g"：限制容器内存1GB（防止容器占用过多内存）
# --cpus="1.5"：限制容器CPU 1.5核（防止容器占用过多CPU）

# 小白理解：
# --memory = Windows的"限制软件内存使用"
# --cpus = Windows的"限制软件CPU使用"
```

---

### 9.3 Docker命令速查表

| 命令分类 | 常用命令 | 说明 |
|---------|---------|------|
| **镜像管理** | docker pull | 下载镜像 ⭐重要 |
| | docker images | 查看本地镜像 |
| | docker rmi | 删除镜像 |
| | docker save | 导出镜像 |
| | docker load | 导入镜像 |
| **容器管理** | docker run | 创建并启动容器 ⭐重要 |
| | docker ps | 查看运行中的容器 |
| | docker start | 启动容器 |
| | docker stop | 停止容器 |
| | docker rm | 删除容器 |
| | docker exec | 进入容器 ⭐重要 |
| | docker logs | 查看容器日志 ⭐重要 |
| **镜像构建** | docker build | 构建镜像 ⭐重要 |
| **容器编排** | docker-compose up | 启动所有容器 ⭐重要 |
| | docker-compose down | 停止并删除所有容器 |
| | docker-compose ps | 查看容器状态 |
| | docker-compose logs | 查看容器日志 |
| **网络管理** | docker network create | 创建自定义网络 |
| | docker network ls | 查看所有网络 |
| **数据卷管理** | docker volume create | 创建数据卷 |
| | docker volume ls | 查看所有数据卷 |

---

## 📚 参考资料

### 官方文档
- Docker官网：https://www.docker.com/
- Docker Hub：https://hub.docker.com/
- Docker文档：https://docs.docker.com/

### Dockerfile指令速查表

| 指令 | 作用 | 示例 |
|------|------|------|
| FROM | 指定基础镜像 | FROM java:8 |
| RUN | 构建时执行命令 | RUN yum install -y vim |
| CMD | 容器启动命令 | CMD ["java", "-jar", "app.jar"] |
| EXPOSE | 声明暴露端口 | EXPOSE 8080 |
| ENV | 设置环境变量 | ENV JAVA_HOME /opt/jdk1.8.0_292 |
| ADD | 复制文件（自动解压） | ADD app.tar.gz /opt/ |
| COPY | 复制文件（不自动解压） | COPY app.jar /opt/ |
| WORKDIR | 设置工作目录 | WORKDIR /opt/app |

---

## ✅ 学习检查清单

完成本章学习后，请检查是否掌握以下知识点：

### 第1-2章检查项
- [ ] 理解Docker基础概念（Docker定义、Docker vs传统部署对比、Docker核心概念3个）
- [ ] 理解Docker三大核心概念（镜像、容器、仓库）
- [ ] 掌握Docker安装配置（CentOS安装Docker、Docker镜像加速配置）
- [ ] 验证Docker安装成功（docker version、docker run hello-world）

### 第3-4章检查项
- [ ] 掌握Docker镜像管理命令（docker search搜索、docker pull下载、docker images查看、docker rmi删除）
- [ ] 掌握Docker镜像导出导入（docker save导出、docker load导入）
- [ ] 掌握Docker容器管理命令（docker run创建启动、docker ps查看、docker start/stop/restart启动停止重启、docker rm删除、docker exec进入容器、docker logs查看日志）
- [ ] 掌握Docker容器端口映射（-p宿主机端口:容器端口）
- [ ] 掌握Docker容器环境变量设置（-e环境变量名=环境变量值）

### 第5-6章检查项
- [ ] 掌握Dockerfile基础概念（Dockerfile定义、常用指令10个）
- [ ] 掌握Dockerfile常用指令详解（FROM、RUN、CMD、EXPOSE、ENV、ADD/COPY、WORKDIR）
- [ ] 掌握Dockerfile实战案例（构建Java应用镜像）
- [ ] 掌握docker build构建镜像命令（docker build -t镜像名:标签 .）
- [ ] 掌握Docker Compose基础概念（Docker Compose定义、docker-compose.yml文件结构）
- [ ] 掌握Docker Compose常用命令（docker-compose up启动、docker-compose down停止删除、docker-compose ps查看、docker-compose logs查看日志）

### 第7-8章检查项
- [ ] 掌握微服务容器化部署流程（完整部署流程5步骤）
- [ ] 掌握实战案例（sca-sale-demo微服务容器化部署完整步骤）
- [ ] 掌握Docker网络管理（Docker网络类型4个、创建自定义网络）
- [ ] 掌握Docker数据卷管理（Docker数据卷定义、创建数据卷、挂载数据卷到容器）

### 第9章检查项
- [ ] 掌握Docker常见错误解决（镜像下载失败、容器启动失败端口冲突、容器无法访问防火墙阻止）
- [ ] 掌握Docker性能优化建议（清理无用镜像和容器、限制容器资源）
- [ ] 掌握Docker命令速查表（常用命令分类记忆）

---

**老爹，第19册Docker容器化部署完成！你现在掌握了Docker容器化部署核心技能，学会Docker镜像管理、容器管理、Dockerfile构建镜像、Docker Compose容器编排、微服务容器化部署实战。下一册是第20册项目实战总结，最后一册，完成全部20册文档！💪**