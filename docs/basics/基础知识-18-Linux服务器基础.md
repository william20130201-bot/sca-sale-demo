# 基础知识-18：Linux服务器基础 ⭐⭐

> **适用对象**：零基础小白（能看懂Java代码，但不懂Linux服务器）
> **前置知识**：第16册测试与调试（理解项目部署需求）
> **学习目标**：掌握Linux服务器基础操作，学会项目部署必备技能
> **学习时长**：1天（建议第29天）

---

## 📖 目录导航

1. [Linux基础概念](#第1章linux基础概念)
2. [CentOS安装详解](#第2章centos安装详解-核心)
3. [Linux文件系统详解](#第3章linux文件系统详解)
4. [Linux常用命令详解](#第4章linux常用命令详解-核心)
5. [Linux进程管理详解](#第5章linux进程管理详解)
6. [Linux用户管理详解](#第6章linux用户管理详解)
7. [Linux网络配置详解](#第7章linux网络配置详解-重要)
8. [项目部署实战](#第8章项目部署实战-核心)
9. [小白避坑指南](#第9章小白避坑指南)

---

## 第1章：Linux基础概念

### 1.1 什么是Linux？

**Linux定义**：
- Linux是一种操作系统（和Windows、macOS一样是操作系统）
- Linux是开源免费的操作系统（任何人都能免费使用和修改）
- Linux是服务器最常用的操作系统（90%服务器使用Linux）

**小白类比**：
- Linux = 公共图书馆（免费开放，任何人都能使用）
- Windows = 私人书店（收费使用，需要购买）
- macOS = 会员书店（苹果会员专属使用）

---

### 1.2 为什么服务器用Linux？

**Linux vs Windows对比表**：

| 对比项 | Linux | Windows | macOS |
|--------|-------|---------|-------|
| **价格** | 免费 ⭐ | 收费（几百到几千元） | 收费（苹果电脑自带） |
| **稳定性** | 高（服务器稳定运行） ⭐ | 低（家用电脑重启频繁） | 中（家用电脑） |
| **安全性** | 高（病毒少） ⭐ | 低（病毒多） | 中（病毒较少） |
| **性能** | 高（资源占用少） ⭐ | 低（资源占用多） | 中（资源占用适中） |
| **开源** | 开源（可修改源代码） ⭐ | 不开源（不能修改） | 不开源 |
| **应用场景** | 服务器（90%服务器） ⭐ | 家用电脑（个人办公） | 家用电脑（苹果用户） |

**服务器选择Linux原因**：
- ✅ **免费**：公司节省成本（不用花钱买Windows服务器）
- ✅ **稳定**：服务器稳定运行（不用频繁重启）
- ✅ **安全**：病毒少（不用担心服务器中毒）
- ✅ **性能**：资源占用少（服务器性能更好）

---

### 1.3 Linux发行版对比

**Linux发行版定义**：
- Linux内核（核心）+ 应用软件 = Linux发行版
- 不同公司/组织打包的Linux系统称为"发行版"

**常见Linux发行版对比表**：

| 发行版 | 特点 | 应用场景 | 推荐指数 |
|--------|------|---------|---------|
| **CentOS** | 免费、稳定、企业级 ⭐ | 服务器部署（企业首选） | ⭐⭐⭐ 推荐 |
| Ubuntu | 免费、桌面友好、更新快 | 个人电脑、开发环境 | ⭐⭐ |
| Debian | 免费、稳定、纯开源 | 服务器、嵌入式设备 | ⭐ |
| Fedora | 免费、最新技术、更新快 | 开发测试环境 | ⭐ |
| Red Hat Enterprise Linux | 收费、企业级、官方支持 | 企业生产环境（收费） | ⭐⭐ |

**项目选择CentOS原因**：
- ✅ **免费**：企业级服务器免费使用
- ✅ **稳定**：长期支持版本（稳定运行多年）
- ✅ **兼容**：企业级软件兼容性好（MySQL、Nacos、Docker等）

---

### 1.4 Linux应用场景

**Linux主要应用场景**：

| 应用场景 | Linux用途 | 典型案例 |
|---------|---------|---------|
| **Web服务器** | 部署Java/PHP/Python网站 | 电商网站、企业官网 |
| **数据库服务器** | 运行MySQL/Redis数据库 | 用户数据存储、缓存数据 |
| **应用服务器** | 运行Java微服务应用 | SCA销售系统微服务 |
| **容器服务器** | 运行Docker容器 | Kubernetes集群 |
| **大数据服务器** | 运行Hadoop/Spark大数据 | 数据分析、机器学习 |

---

## 第2章：CentOS安装详解 ⭐核心

### 2.1 CentOS安装方式对比

**三种安装方式对比表**：

| 安装方式 | 优点 | 缺点 | 推荐指数 |
|---------|------|------|---------|
| **虚拟机安装** | 学习成本低、不影响主系统 | 性能不如真实服务器 | ⭐⭐⭐ 推荐 |
| 云服务器安装 | 真实服务器环境、性能好 | 收费（阿里云/腾讯云） | ⭐⭐ |
| 双系统安装 | 真实Linux系统、性能好 | 影响主系统、安装复杂 | ⭐ |

**小白推荐虚拟机安装原因**：
- ✅ **学习成本低**：免费学习Linux操作
- ✅ **不影响主系统**：虚拟机独立运行（不影响Windows系统）
- ✅ **随时删除**：学习完成后可删除虚拟机（不占空间）

---

### 2.2 VMware虚拟机安装

**VMware虚拟机定义**：
- VMware是一款虚拟机软件（在Windows电脑上虚拟出一台Linux电脑）
- VMware Workstation Pro是收费版（ VMware Workstation Player是免费版）

**VMware安装步骤**：

```
步骤1：下载VMware Workstation Player（免费版）
官网：https://www.vmware.com/products/workstation-player.html
点击"Download" → 下载Windows版本安装包

步骤2：安装VMware Workstation Player
双击安装包 → 点击"Next" → 选择安装路径 → 点击"Install" → 等待安装完成

步骤3：启动VMware Workstation Player
桌面双击VMware图标 → 启动虚拟机软件
```

---

### 2.3 CentOS系统安装

**CentOS下载地址**：
```
官网：https://www.centos.org/download/
选择：CentOS Linux 7（稳定版本） ← 推荐
下载：CentOS-7-x86_64-DVD-2009.iso（完整安装包，约4GB）
```

---

**CentOS安装步骤详解**：

```
步骤1：创建虚拟机
VMware点击"Create a New Virtual Machine" → 选择"Installer disc image file" → 选择CentOS ISO文件 → 点击"Next"

步骤2：配置虚拟机基本信息
Guest OS：Linux ← 选择Linux操作系统
Version：CentOS 7 64-bit ← 选择CentOS 7 64位版本
Virtual machine name：CentOS-7-Linux ← 虚拟机名称
Location：D:\VMware\CentOS-7-Linux ← 虚拟机存储路径（建议不要放在C盘）

步骤3：配置虚拟机硬件
Disk size：20GB ← 虚拟硬盘大小（学习环境20GB足够）
Memory：2GB ← 内存大小（2GB足够）
Processors：2 ← CPU核心数（2核足够）

步骤4：开始安装CentOS
点击"Finish" → VMware自动启动CentOS安装 → 选择"Install CentOS 7" → 按Enter键

步骤5：语言选择
选择"中文" → 点击"继续" ← 安装过程中显示中文提示

步骤6：安装信息配置
点击"安装位置" → 选择"自动配置分区" → 点击"完成"
点击"网络和主机名" → 打开网络连接（ON） ← 重要：必须打开网络连接
点击"开始安装" ← 开始安装CentOS系统

步骤7：设置用户密码
ROOT密码：root123 ← 设置root用户密码（管理员密码）
用户创建：不创建 ← 学习环境不需要创建普通用户（直接用root）

步骤8：等待安装完成
安装过程约10-20分钟 → 安装完成后点击"重启" ← 重启进入CentOS系统

步骤9：登录CentOS
用户名：root ← 登录root用户（管理员）
密码：root123 ← 输入root密码
登录成功后显示命令行提示符：[root@localhost ~]#
```

---

### 2.4 CentOS网络配置

**网络配置检查**：

```bash
# 查看网络IP地址（ifconfig命令）
[root@localhost ~]# ifconfig
# ↑ 解释：
# ifconfig：查看网络接口配置命令
# 显示内容：
# ens33: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500
#        inet 192.168.1.100  netmask 255.255.255.0  broadcast 192.168.1.255
# ↑ 解释：
# ens33：网络接口名称（虚拟机网卡名称）
# inet 192.168.1.100：IP地址（192.168.1.100）
# netmask 255.255.255.0：子网掩码
# broadcast 192.168.1.255：广播地址

# 检查网络连通性（ping命令）
[root@localhost ~]# ping www.baidu.com
# ↑ 解释：
# ping www.baidu.com：测试网络连通性（ping百度服务器）
# 显示内容：
# PING www.baidu.com (14.215.177.38) 56(84) bytes of data.
# 64 bytes from 14.215.177.38: icmp_seq=1 ttl=56 time=25.3 ms
# ↑ 解释：
# 64 bytes from 14.215.177.38：收到百度服务器响应（网络连通）
# time=25.3 ms：响应时间25.3毫秒（网络正常）

# 如果ping不通（网络不通） → 需要重启网络服务
[root@localhost ~]# systemctl restart network
# ↑ 解释：
# systemctl restart network：重启网络服务命令
# 重启网络服务后再次ping测试（ping www.baidu.com）
```

---

### 2.5 SSH远程连接配置

**SSH远程连接定义**：
- SSH是一种远程连接协议（在Windows电脑上远程连接Linux服务器）
- SSH使用命令行操作Linux服务器（不用在虚拟机里操作）

**SSH工具对比表**：

| SSH工具 | 特点 | 推荐指数 |
|---------|------|---------|
| **Xshell** | 免费、功能强大、中文界面 ⭐ | ⭐⭐⭐ 推荐 |
| PuTTY | 免费、英文界面、轻量 | ⭐⭐ |
| MobaXterm | 免费、功能丰富、中文界面 | ⭐⭐⭐ |

---

**Xshell安装和连接步骤**：

```
步骤1：下载Xshell
官网：https://www.xshell.com/zh/xshell-download/
点击"下载" → 下载Xshell免费版（家庭/学校免费）

步骤2：安装Xshell
双击安装包 → 点击"下一步" → 选择安装路径 → 点击"安装" → 等待安装完成

步骤3：创建SSH连接
启动Xshell → 点击"新建" → 配置连接信息：
名称：CentOS-7 ← 连接名称
主机：192.168.1.100 ← Linux服务器IP地址（ifconfig查看的IP）
端口号：22 ← SSH默认端口22
协议：SSH ← 选择SSH协议

步骤4：连接Linux服务器
点击"连接" → 输入用户名：root → 输入密码：root123 → 点击"确定"
连接成功后显示命令行提示符：[root@localhost ~]#
```

---

## 第3章：Linux文件系统详解

### 3.1 Linux文件系统结构

**Linux文件系统树状结构**：

```
Linux文件系统根目录：/ ← 根目录（最顶层目录）

文件系统树状结构：
/
├── bin/ ← 可执行命令目录（ls、cd、mkdir等命令）
├── boot/ ← 系统启动文件目录（内核文件、启动配置）
├── dev/ ← 设备文件目录（硬盘、USB设备）
├── etc/ ← 系统配置文件目录 ⭐重要（网络配置、服务配置）
├── home/ ← 用户主目录（普通用户目录）
├── lib/ ← 系统库文件目录（系统运行需要的库文件）
├── media/ ← 可移动设备挂载目录（USB、光盘）
├── mnt/ ← 临时挂载目录（挂载硬盘分区）
├── opt/ ← 第三方软件安装目录 ⭐重要（JDK、MySQL、Nacos安装目录）
├── proc/ ← 进程信息目录（系统进程信息）
├── root/ ← root用户主目录 ⭐重要（管理员目录）
├── run/ ← 运行时数据目录（系统运行时产生的临时文件）
├── sbin/ ← 系统管理命令目录（systemctl、ifconfig等管理员命令）
├── srv/ ← 服务数据目录（Web服务数据）
├── sys/ ← 系统内核信息目录（内核参数信息）
├── tmp/ ← 临时文件目录（临时文件，重启后清空）
├── usr/ ← 用户程序目录 ⭐重要（用户安装的程序）
└── var/ ← 可变数据目录 ⭐重要（日志文件、缓存数据）
```

---

### 3.2 Linux重要目录详解

**重要目录1：/etc/ 系统配置文件目录**

```
/etc/目录重要作用：
- 系统网络配置：/etc/sysconfig/network-scripts/ifcfg-ens33 ← 网卡配置文件
- 系统主机名：/etc/hostname ← 主机名配置文件
- 系统环境变量：/etc/profile ← 系统环境变量配置文件 ⭐重要
- SSH配置：/etc/ssh/sshd_config ← SSH服务配置文件
- 防火墙配置：/etc/firewalld/ ← 防火墙配置目录

小白理解：
/etc/ = Windows的"控制面板"（系统配置都在这里）
```

---

**重要目录2：/opt/ 第三方软件安装目录**

```
/opt/目录重要作用：
- JDK安装：/opt/jdk1.8.0_292/ ← JDK安装目录 ⭐重要
- MySQL安装：/opt/mysql/ ← MySQL安装目录
- Nacos安装：/opt/nacos/ ← Nacos安装目录
- 应用部署：/opt/sca-sale-demo/ ← 项目部署目录

小白理解：
/opt/ = Windows的"D:\DevelopmentTools"（第三方软件安装目录）
```

---

**重要目录3：/var/ 可变数据目录**

```
/var/目录重要作用：
- 日志文件：/var/log/ ← 系统日志目录 ⭐重要
  - /var/log/messages ← 系统主日志文件（查看系统错误日志）
  - /var/log/secure ← 安全日志文件（查看SSH登录日志）
- 缓存数据：/var/cache/ ← 缓存数据目录
- 临时数据：/var/tmp/ ← 临时数据目录（重启后不清空）

小白理解：
/var/log/ = Windows的"C:\Windows\Logs"（系统日志文件目录）
```

---

### 3.3 Linux文件权限详解

**Linux文件权限概念**：
- Linux每个文件都有权限（读r、写w、执行x）
- Linux文件权限控制谁能访问文件（root用户、普通用户、其他用户）

**文件权限表示法**：

```
文件权限显示：
[root@localhost ~]# ls -l install.log
-rw-r--r--. 1 root root 12345 6月  1 10:00 install.log
↑  ↑  ↑  ↑
|  |  |  |
|  |  |  其他用户权限（r--：只读）
|  |  所属组权限（r--：只读）
|  所属用户权限（rw-：读写）
文件类型（-：普通文件）

权限解释：
-rw-r--r--：
-：文件类型（-普通文件、d目录文件）
rw-：所属用户权限（root用户可读可写）
r--：所属组权限（root组可读）
r--：其他用户权限（其他用户可读）

权限字符含义：
r：读权限（read，查看文件内容）
w：写权限（write，修改文件内容）
x：执行权限（execute，执行文件）
-：无权限（没有对应权限）
```

---

**权限数字表示法**：

| 权限组合 | 数字表示 | 说明 |
|---------|---------|------|
| **rwx** | 7 | 读+写+执行（最大权限）|
| **rw-** | 6 | 读+写（普通文件权限）|
| **r-x** | 5 | 读+执行（脚本文件权限）|
| **r--** | 4 | 只读（日志文件权限）|
| **-wx** | 3 | 写+执行（少见）|
| **-w-** | 2 | 只写（少见）|
| **--x** | 1 | 只执行（少见）|
| **---** | 0 | 无权限（禁止访问）|

---

## 第4章：Linux常用命令详解 ⭐核心

### 4.1 文件管理命令

**命令1：pwd 查看当前目录**

```bash
# pwd命令：查看当前所在目录（print working directory）
[root@localhost ~]# pwd
/root
# ↑ 解释：
# pwd：显示当前目录路径
# /root：当前在/root目录（root用户主目录）

# 小白理解：
# pwd = Windows的"地址栏"（显示当前文件夹路径）
```

---

**命令2：ls 列出目录内容**

```bash
# ls命令：列出当前目录的文件和子目录（list）
[root@localhost ~]# ls
anaconda-ks.cfg  install.log  install.log.syslog
# ↑ 解释：
# ls：列出当前目录的文件和目录
# anaconda-ks.cfg：文件名
# install.log：文件名
# install.log.syslog：文件名

# ls -l命令：列出文件详细信息（long format）
[root@localhost ~]# ls -l
-rw-r--r--. 1 root root 12345 6月  1 10:00 install.log
# ↑ 解释：
# -rw-r--r--：文件权限（root用户读写，其他用户只读）
# 1：文件硬链接数
# root：文件所属用户
# root：文件所属组
# 12345：文件大小（字节）
# 6月  1 10:00：文件修改时间
# install.log：文件名

# ls -a命令：列出所有文件（包括隐藏文件，all）
[root@localhost ~]# ls -a
.  ..  anaconda-ks.cfg  .bash_history  install.log
# ↑ 解释：
# .：当前目录（隐藏文件）
# ..：上级目录（隐藏文件）
# .bash_history：隐藏文件（文件名以.开头是隐藏文件）

# 小白理解：
# ls = Windows的"文件列表显示"
# ls -l = Windows的"详细信息视图"
# ls -a = Windows的"显示隐藏文件"
```

---

**命令3：cd 切换目录**

```bash
# cd命令：切换目录（change directory）
[root@localhost ~]# cd /opt
[root@localhost opt]#
# ↑ 解释：
# cd /opt：切换到/opt目录
# [root@localhost opt]#：提示符显示当前目录是opt

# cd ..命令：切换到上级目录
[root@localhost opt]# cd ..
[root@localhost /]#
# ↑ 解释：
# cd ..：切换到上级目录（从/opt切换到/根目录）
# [root@localhost /]#：提示符显示当前目录是/根目录

# cd ~命令：切换到用户主目录
[root@localhost /]# cd ~
[root@localhost ~]#
# ↑ 解释：
# cd ~：切换到用户主目录（root用户主目录是/root）
# [root@localhost ~]#：提示符显示当前目录是~（主目录）

# cd -命令：切换到上一个目录
[root@localhost ~]# cd /opt
[root@localhost opt]# cd -
[root@localhost ~]#
# ↑ 解释：
# cd -：切换到上一个目录（从/opt切换回/root）

# 小白理解：
# cd = Windows的"双击文件夹进入"
# cd .. = Windows的"返回上级文件夹"
# cd ~ = Windows的"回到桌面"
```

---

**命令4：mkdir 创建目录**

```bash
# mkdir命令：创建目录（make directory）
[root@localhost ~]# mkdir test
[root@localhost ~]# ls
test
# ↑ 解释：
# mkdir test：创建test目录
# ls显示test目录已创建

# mkdir -p命令：创建多级目录（parent）
[root@localhost ~]# mkdir -p /opt/test/subtest
[root@localhost ~]# ls /opt/test/
subtest
# ↑ 解释：
# mkdir -p /opt/test/subtest：创建多级目录（如果/opt/test不存在，自动创建）
# ls /opt/test/显示subtest目录已创建

# 小白理解：
# mkdir = Windows的"新建文件夹"
# mkdir -p = Windows的"新建多级文件夹"
```

---

**命令5：rm 删除文件/目录**

```bash
# rm命令：删除文件（remove）
[root@localhost ~]# rm install.log
rm：是否删除普通文件 "install.log"？y
[root@localhost ~]# ls
# ↑ 解释：
# rm install.log：删除install.log文件
# rm提示是否删除：输入y确认删除
# ls显示文件已删除

# rm -f命令：强制删除文件（force，不提示确认）
[root@localhost ~]# rm -f install.log.syslog
[root@localhost ~]# ls
# ↑ 解释：
# rm -f install.log.syslog：强制删除install.log.syslog文件（不提示确认）
# ls显示文件已删除

# rm -r命令：删除目录（recursive，递归删除目录内容）
[root@localhost ~]# rm -r test
rm：是否删除目录 "test"？y
[root@localhost ~]# ls
# ↑ 解释：
# rm -r test：删除test目录（递归删除目录里的所有文件）
# rm提示是否删除：输入y确认删除

# rm -rf命令：强制删除目录（force + recursive，不提示确认） ⭐谨慎使用
[root@localhost ~]# rm -rf /opt/test
[root@localhost ~]# ls /opt/
# ↑ 解释：
# rm -rf /opt/test：强制删除/opt/test目录（不提示确认）
# ⚠️ 警告：rm -rf命令非常危险（删除后无法恢复）
# ⚠️ 注意：不要执行 rm -rf / 命令（会删除整个系统）

# 小白理解：
# rm = Windows的"删除文件"
# rm -r = Windows的"删除文件夹"
# rm -rf = Windows的"Shift+Delete永久删除"（危险）
```

---

**命令6：cp 复制文件/目录**

```bash
# cp命令：复制文件（copy）
[root@localhost ~]# cp install.log install.log.backup
[root@localhost ~]# ls
install.log  install.log.backup
# ↑ 解释：
# cp install.log install.log.backup：复制install.log文件为install.log.backup
# ls显示两个文件都存在

# cp -r命令：复制目录（recursive）
[root@localhost ~]# mkdir test
[root@localhost ~]# cp -r test test.backup
[root@localhost ~]# ls
test  test.backup
# ↑ 解释：
# cp -r test test.backup：复制test目录为test.backup目录
# ls显示两个目录都存在

# 小白理解：
# cp = Windows的"复制粘贴文件"
# cp -r = Windows的"复制粘贴文件夹"
```

---

**命令7：mv 移动文件/目录**

```bash
# mv命令：移动文件（move）
[root@localhost ~]# mv install.log /opt/
[root@localhost ~]# ls
[root@localhost ~]# ls /opt/
install.log
# ↑ 解释：
# mv install.log /opt/：移动install.log文件到/opt目录
# ls /opt/显示文件已移动到/opt目录

# mv命令：重命名文件（move to same directory）
[root@localhost ~]# mv install.log install.log.new
[root@localhost ~]# ls
install.log.new
# ↑ 解释：
# mv install.log install.log.new：重命名install.log为install.log.new
# ls显示文件名已更改

# 小白理解：
# mv = Windows的"剪切粘贴文件"
# mv重命名 = Windows的"重命名文件"
```

---

### 4.2 文本查看命令

**命令1：cat 查看文件内容**

```bash
# cat命令：查看文件全部内容（concatenate）
[root@localhost ~]# cat install.log
安装过程日志...
# ↑ 解释：
# cat install.log：查看install.log文件的全部内容
# 显示文件所有内容（一次性显示全部内容，适合小文件）

# 小白理解：
# cat = Windows的"记事本打开文件"（显示全部内容）
```

---

**命令2：more 分页查看文件内容**

```bash
# more命令：分页查看文件内容（适合大文件）
[root@localhost ~]# more install.log
安装过程日志第一页...
--More--(20%)
# ↑ 解释：
# more install.log：分页查看install.log文件内容
# --More--(20%)：显示已浏览20%，等待用户操作

# more操作快捷键：
# Space键：下一页（翻页查看）
# Enter键：下一行（逐行查看）
# q键：退出（退出查看）
# /关键字：搜索（例如/ERROR搜索ERROR关键字）

# 小白理解：
# more = Windows的"分页阅读器"（适合查看大文件）
```

---

**命令3：less 分页查看文件内容（增强版）**

```bash
# less命令：分页查看文件内容（增强版more）
[root@localhost ~]# less install.log
安装过程日志第一页...
# ↑ 解释：
# less install.log：分页查看install.log文件内容
# less比more功能强大（支持向上翻页、搜索）

# less操作快捷键：
# Space键：下一页（翻页查看）
# b键：上一页（向上翻页）← more不支持向上翻页
# Enter键：下一行（逐行查看）
# q键：退出（退出查看）
# /关键字：向下搜索（例如/ERROR搜索ERROR）
# ?关键字：向上搜索（例如?ERROR向上搜索ERROR）

# 小白理解：
# less = Windows的"高级分页阅读器"（支持向上翻页）
```

---

**命令4：tail 查看文件末尾内容**

```bash
# tail命令：查看文件末尾10行（默认）
[root@localhost ~]# tail install.log
末尾10行内容...
# ↑ 解释：
# tail install.log：查看install.log文件末尾10行
# 适合查看日志文件最新日志

# tail -n命令：查看文件末尾n行（number）
[root@localhost ~]# tail -20 install.log
末尾20行内容...
# ↑ 解释：
# tail -20 install.log：查看install.log文件末尾20行

# tail -f命令：实时监控文件新增内容（follow） ⭐重要
[root@localhost ~]# tail -f /var/log/messages
实时显示新增日志...
# ↑ 解释：
# tail -f /var/log/messages：实时监控messages日志文件新增内容
# 实时显示最新日志（监控系统日志、应用日志）

# Ctrl+C退出tail -f监控

# 小白理解：
# tail = Windows的"查看文件末尾"
# tail -f = Windows的"实时监控日志"（监控日志更新）
```

---

**命令5：head 查看文件开头内容**

```bash
# head命令：查看文件开头10行（默认）
[root@localhost ~]# head install.log
开头10行内容...
# ↑ 解释：
# head install.log：查看install.log文件开头10行

# head -n命令：查看文件开头n行（number）
[root@localhost ~]# head -20 install.log
开头20行内容...
# ↑ 解释：
# head -20 install.log：查看install.log文件开头20行

# 小白理解：
# head = Windows的"查看文件开头"
```

---

### 4.3 文件查找命令

**命令1：find 查找文件**

```bash
# find命令：查找文件（根据文件名查找）
[root@localhost ~]# find / -name install.log
/root/install.log
# ↑ 解释：
# find / -name install.log：在/根目录查找install.log文件
# /root/install.log：找到文件路径

# find命令：查找目录
[root@localhost ~]# find / -name test -type d
/opt/test
# ↑ 解释：
# find / -name test -type d：查找test目录（type d表示目录）
# /opt/test：找到目录路径

# find命令：查找最近修改的文件
[root@localhost ~]# find / -mtime -1
/var/log/messages
/opt/install.log
# ↑ 解释：
# find / -mtime -1：查找最近1天内修改的文件
# -mtime -1：最近1天内修改
# -mtime +1：1天前修改

# 小白理解：
# find = Windows的"搜索文件"（按文件名、修改时间搜索）
```

---

**命令2：grep 搜索文件内容**

```bash
# grep命令：搜索文件内容（根据关键字搜索）
[root@localhost ~]# grep "ERROR" install.log
ERROR: 安装失败
# ↑ 解释：
# grep "ERROR" install.log：在install.log文件中搜索ERROR关键字
# ERROR: 安装失败：显示包含ERROR的行

# grep -n命令：显示行号（number）
[root@localhost ~]# grep -n "ERROR" install.log
123:ERROR: 安装失败
# ↑ 解释：
# grep -n "ERROR" install.log：搜索ERROR并显示行号
# 123:ERROR: 安装失败：ERROR在第123行

# grep -i命令：忽略大小写（ignore case）
[root@localhost ~]# grep -i "error" install.log
ERROR: 安装失败
error: 小写错误
# ↑ 解释：
# grep -i "error" install.log：搜索error（忽略大小写，ERROR和error都能匹配）

# grep -r命令：递归搜索目录（recursive） ⭐重要
[root@localhost ~]# grep -r "ERROR" /var/log/
/var/log/messages:123:ERROR: 系统错误
/var/log/secure:456:ERROR: 登录错误
# ↑ 解释：
# grep -r "ERROR" /var/log/：在/var/log目录及其子目录递归搜索ERROR
# 显示所有包含ERROR的文件和行

# 小白理解：
# grep = Windows的"文件内容搜索"（Ctrl+F搜索文件内容）
# grep -r = Windows的"多文件搜索"（搜索多个文件）
```

---

### 4.4 权限管理命令

**命令1：chmod 修改文件权限**

```bash
# chmod命令：修改文件权限（change mode）
[root@localhost ~]# chmod 644 install.log
[root@localhost ~]# ls -l install.log
-rw-r--r--. 1 root root 12345 6月  1 10:00 install.log
# ↑ 解释：
# chmod 644 install.log：设置文件权限为644
# 644：
# 6：所属用户权限（rw-读写）
# 4：所属组权限（r--只读）
# 4：其他用户权限（r--只读）
# ls -l显示权限已修改

# chmod命令：添加执行权限（chmod +x）
[root@localhost ~]# chmod +x script.sh
[root@localhost ~]# ls -l script.sh
-rwxr-xr-x. 1 root root 12345 6月  1 10:00 script.sh
# ↑ 解释：
# chmod +x script.sh：给script.sh添加执行权限（所有用户都能执行）
# rwxr-xr-x：所属用户rwx（读+写+执行），所属组r-x（读+执行），其他用户r-x（读+执行）

# chmod命令：递归修改目录权限（chmod -R）
[root@localhost ~]# chmod -R 755 /opt/test/
[root@localhost ~]# ls -l /opt/test/
-rwxr-xr-x. 1 root root root 12345 6月  1 10:00 file.txt
# ↑ 解释：
# chmod -R 755 /opt/test/：递归修改/opt/test目录及其子文件权限为755
# 755：
# 7：所属用户权限（rwx读+写+执行）
# 5：所属组权限（r-x读+执行）
# 5：其他用户权限（r-x读+执行）

# 小白理解：
# chmod = Windows的"文件属性-权限设置"
```

---

**命令2：chown 修改文件所属用户**

```bash
# chown命令：修改文件所属用户（change owner）
[root@localhost ~]# chown user1 install.log
[root@localhost ~]# ls -l install.log
-rw-r--r--. 1 user1 root 12345 6月  1 10:00 install.log
# ↑ 解释：
# chown user1 install.log：修改install.log所属用户为user1
# ls -l显示所属用户已修改为user1

# chown命令：修改文件所属用户和所属组
[root@localhost ~]# chown user1:group1 install.log
[root@localhost ~]# ls -l install.log
-rw-r--r--. 1 user1 group1 12345 6月  1 10:00 install.log
# ↑ 解释：
# chown user1:group1 install.log：修改install.log所属用户为user1、所属组为group1
# ls -l显示所属用户和所属组已修改

# chown -R命令：递归修改目录所属用户（recursive）
[root@localhost ~]# chown -R user1:group1 /opt/test/
[root@localhost ~]# ls -l /opt/test/
-rw-r--r--. 1 user1 group1 12345 6月  1 10:00 file.txt
# ↑ 解释：
# chown -R user1:group1 /opt/test/：递归修改/opt/test目录及其子文件所属用户和所属组

# 小白理解：
# chown = Windows的"文件属性-所有者设置"
```

---

## 第5章：Linux进程管理详解

### 5.1 进程查看命令

**命令1：ps 查看进程**

```bash
# ps命令：查看当前用户进程（process status）
[root@localhost ~]# ps
PID TTY          TIME CMD
1234 pts/0    00:00:00 bash
5678 pts/0    00:00:00 ps
# ↑ 解释：
# ps：查看当前用户进程
# PID：进程ID（进程唯一标识）
# TTY：终端（pts/0表示伪终端）
# TIME：进程运行时间
# CMD：进程命令（bash表示Shell进程，ps表示ps命令进程）

# ps -ef命令：查看所有进程详情（every process, full format） ⭐重要
[root@localhost ~]# ps -ef
UID   PID  PPID  C STIME TTY          TIME CMD
root     1     0  0 10:00 ?        00:00:01 /sbin/init
root  1234     1  0 10:00 pts/0    00:00:00 bash
root  5678  1234  0 10:00 pts/0    00:00:00 ps
# ↑ 解释：
# ps -ef：查看所有进程详情
# UID：进程所属用户（root表示root用户）
# PID：进程ID
# PPID：父进程ID（进程的父进程）
# C：CPU使用率
# STIME：进程启动时间
# TTY：终端（?表示无终端，后台进程）
# TIME：进程运行时间
# CMD：进程命令

# ps -ef | grep命令：查找特定进程 ⭐重要
[root@localhost ~]# ps -ef | grep java
root  12345     1  0 10:00 ?        00:00:10 java -jar app.jar
# ↑ 解释：
# ps -ef | grep java：查找java进程
# |：管道符（将ps -ef输出传递给grep过滤）
# grep java：过滤包含java的行
# 显示java进程详情（PID 12345）

# 小白理解：
# ps = Windows的"任务管理器-进程列表"
# ps -ef = Windows的"任务管理器-详细信息"
```

---

**命令2：top 实时监控进程**

```bash
# top命令：实时监控进程（动态显示进程状态） ⭐重要
[root@localhost ~]# top
top - 10:00:00 up 1:00,  1 user,  load average: 0.00, 0.01, 0.05
Tasks: 100 total,   1 running,  99 sleeping,   0 stopped,   0 zombie
%Cpu(s):  0.0 us,  0.0 sy,  0.0 ni, 99.9 id,  0.0 wa,  0.0 hi,  0.0 si
KiB Mem :  2048000 total,   500000 free,  1548000 used,        0 buff/cache
KiB Swap:  1024000 total,  1024000 free,        0 used.   500000 avail Mem

  PID USER      PR  NI    VIRT    RES    SHR S  %CPU %MEM     TIME+ COMMAND
 1234 root      20   0  123456  12345   1234 S   0.0  0.6   0:00.00 bash
# ↑ 解释：
# top：实时监控进程（动态刷新，3秒刷新一次）
# top - 10:00:00 up 1:00：当前时间10:00:00，系统运行1小时
# load average：系统负载（0.00表示负载很低）
# Tasks：进程统计（100个进程，1个运行，99个睡眠）
# %Cpu(s)：CPU使用率（0.0 us用户进程CPU占用，99.9 id空闲）
# KiB Mem：内存使用（2048000 total总内存2GB，500000 free空闲500MB）
# PID USER PR NI VIRT RES SHR S %CPU %MEM TIME+ COMMAND：进程详情
# PID：进程ID
# USER：进程所属用户
# %CPU：CPU使用率（0.0表示CPU占用很低）
# %MEM：内存使用率（0.6表示内存占用0.6%）
# COMMAND：进程命令

# top快捷键：
# q键：退出（退出top监控）
# P键：按CPU使用率排序（查看CPU占用最高的进程）
# M键：按内存使用率排序（查看内存占用最高的进程）
# k键：杀死进程（输入PID杀死进程）

# 小白理解：
# top = Windows的"任务管理器-性能监控"（实时刷新）
```

---

### 5.2 进程管理命令

**命令1：kill 杀死进程**

```bash
# kill命令：杀死进程（根据PID杀死进程）
[root@localhost ~]# ps -ef | grep java
root  12345     1  0 10:00 ?        00:00:10 java -jar app.jar
[root@localhost ~]# kill 12345
[root@localhost ~]# ps -ef | grep java
# ↑ 解释：
# ps -ef | grep java：查找java进程（PID 12345）
# kill 12345：杀死PID 12345的java进程
# ps -ef | grep java：验证进程已杀死（没有java进程）

# kill -9命令：强制杀死进程（强制杀死，不等待进程正常退出） ⭐重要
[root@localhost ~]# kill -9 12345
[root@localhost ~]# ps -ef | grep java
# ↑ 解释：
# kill -9 12345：强制杀死PID 12345的进程（不等待进程退出）
# -9：信号编号（SIGKILL强制杀死信号）
# ⚠️ 注意：kill -9可能导致数据丢失（进程没有机会保存数据）

# kill -15命令：正常杀死进程（等待进程正常退出）
[root@localhost ~]# kill -15 12345
[root@localhost ~]# ps -ef | grep java
# ↑ 解释：
# kill -15 12345：正常杀死PID 12345的进程（等待进程正常退出）
# -15：信号编号（SIGTERM正常终止信号）
# 进程收到信号后保存数据然后退出（安全终止）

# 小白理解：
# kill = Windows的"任务管理器-结束进程"
# kill -9 = Windows的"强制结束进程"（不等待进程退出）
```

---

**命令2：killall 杀死所有同名进程**

```bash
# killall命令：杀死所有同名进程（根据进程名杀死）
[root@localhost ~]# ps -ef | grep java
root  12345     1  0 10:00 ?        00:00:10 java -jar app.jar
root  23456     1  0 10:00 ?        00:00:05 java -jar app2.jar
[root@localhost ~]# killall java
[root@localhost ~]# ps -ef | grep java
# ↑ 解释：
# ps -ef | grep java：查找所有java进程（2个java进程）
# killall java：杀死所有java进程（杀死所有名为java的进程）
# ps -ef | grep java：验证进程已杀死（没有java进程）

# killall -9命令：强制杀死所有同名进程
[root@localhost ~]# killall -9 java
# ↑ 解释：
# killall -9 java：强制杀死所有java进程（不等待进程退出）

# 小白理解：
# killall = Windows的"结束所有同名进程"
```

---

### 5.3 服务管理命令

**命令1：systemctl 管理系统服务 ⭐重要**

```bash
# systemctl start命令：启动服务
[root@localhost ~]# systemctl start firewalld
[root@localhost ~]# systemctl status firewalld
● firewalld.service - firewalld - dynamic firewall daemon
   Loaded: loaded (/usr/lib/systemd/system/firewalld.service; enabled)
   Active: active (running) since 一 2026-06-30 10:00:00 CST; 10s ago
# ↑ 解释：
# systemctl start firewalld：启动firewalld防火墙服务
# systemctl status firewalld：查看firewalld服务状态
# Active: active (running)：服务正在运行

# systemctl stop命令：停止服务
[root@localhost ~]# systemctl stop firewalld
[root@localhost ~]# systemctl status firewalld
● firewalld.service - firewalld - dynamic firewall daemon
   Loaded: loaded (/usr/lib/systemd/system/firewalld.service; enabled)
   Active: inactive (dead) since 一 2026-06-30 10:00:10 CST; 1s ago
# ↑ 解释：
# systemctl stop firewalld：停止firewalld防火墙服务
# Active: inactive (dead)：服务已停止

# systemctl restart命令：重启服务
[root@localhost ~]# systemctl restart firewalld
[root@localhost ~]# systemctl status firewalld
● firewalld.service - firewalld - dynamic firewall daemon
   Loaded: loaded (/usr/lib/systemd/system/firewalld.service; enabled)
   Active: active (running) since 一 2026-06-30 10:00:20 CST; 1s ago
# ↑ 解释：
# systemctl restart firewalld：重启firewalld防火墙服务
# Active: active (running)：服务重启后正在运行

# systemctl enable命令：开机自启动服务
[root@localhost ~]# systemctl enable firewalld
Created symlink from /etc/systemd/system/multi-user.target.wants/firewalld.service to /usr/lib/systemd/system/firewalld.service.
# ↑ 解释：
# systemctl enable firewalld：设置firewalld开机自启动
# Created symlink：创建软链接（开机自动启动服务）

# systemctl disable命令：禁用开机自启动
[root@localhost ~]# systemctl disable firewalld
Removed symlink /etc/systemd/system/multi-user.target.wants/firewalld.service.
# ↑ 解释：
# systemctl disable firewalld：禁用firewalld开机自启动
# Removed symlink：删除软链接（开机不启动服务）

# systemctl status命令：查看服务状态
[root@localhost ~]# systemctl status firewalld
● firewalld.service - firewalld - dynamic firewall daemon
   Loaded: loaded (/usr/lib/systemd/system/firewalld.service; enabled)
   Active: active (running) since 一 2026-06-30 10:00:00 CST; 1min ago
 Main PID: 12345 (firewalld)
   CGroup: /system.slice/firewalld.service
           └─12345 /usr/bin/python -Es /usr/sbin/firewalld --nofork
# ↑ 解释：
# systemctl status firewalld：查看firewalld服务详细状态
# Loaded: loaded：服务配置已加载
# Active: active (running)：服务正在运行
# Main PID: 12345：服务主进程PID 12345

# 小白理解：
# systemctl = Windows的"服务管理器"（启动/停止/重启服务）
# systemctl enable = Windows的"服务自动启动设置"
```

---

## 第6章：Linux用户管理详解

### 6.1 用户管理命令

**命令1：useradd 创建用户**

```bash
# useradd命令：创建用户（add user）
[root@localhost ~]# useradd user1
[root@localhost ~]# id user1
uid=1000(user1) gid=1000(user1) 组=1000(user1)
# ↑ 解释：
# useradd user1：创建user1用户
# id user1：查看user1用户信息
# uid=1000：用户ID 1000
# gid=1000：用户所属组ID 1000

# useradd命令：创建用户并设置密码
[root@localhost ~]# useradd user2
[root@localhost ~]# passwd user2
更改用户 user2 的密码。
新的密码：user123
重新输入新的密码：user123
passwd：所有的身份验证令牌已经成功更新。
# ↑ 解释：
# useradd user2：创建user2用户
# passwd user2：设置user2密码（输入两次密码）
# 新的密码：user123：输入密码user123
# passwd：所有的身份验证令牌已经成功更新：密码设置成功

# useradd -d命令：创建用户并指定主目录（home directory）
[root@localhost ~]# useradd -d /opt/user3 user3
[root@localhost ~]# ls /opt/
user3
# ↑ 解释：
# useradd -d /opt/user3 user3：创建user3用户，主目录指定为/opt/user3
# ls /opt/显示user3目录已创建

# 小白理解：
# useradd = Windows的"新建用户账户"
```

---

**命令2：userdel 删除用户**

```bash
# userdel命令：删除用户（delete user）
[root@localhost ~]# userdel user1
[root@localhost ~]# id user1
id: user1：无此用户
# ↑ 解释：
# userdel user1：删除user1用户
# id user1：验证用户已删除（无此用户）

# userdel -r命令：删除用户并删除主目录（recursive）
[root@localhost ~]# userdel -r user3
[root@localhost ~]# ls /opt/
# ↑ 解释：
# userdel -r user3：删除user3用户并删除主目录/opt/user3
# ls /opt/显示user3目录已删除

# 小白理解：
# userdel = Windows的"删除用户账户"
# userdel -r = Windows的"删除用户账户并删除用户文件夹"
```

---

**命令3：usermod 修改用户**

```bash
# usermod命令：修改用户信息（modify user）
[root@localhost ~]# usermod -l usernew user1
[root@localhost ~]# id usernew
uid=1000(usernew) gid=1000(user1) 组=1000(user1)
# ↑ 解释：
# usermod -l usernew user1：修改user1用户名为usernew
# -l：修改用户名（login name）
# id usernew：验证用户名已修改

# usermod -d命令：修改用户主目录（home directory）
[root@localhost ~]# usermod -d /opt/usernew usernew
[root@localhost ~]# ls /opt/
usernew
# ↑ 解释：
# usermod -d /opt/usernew usernew：修改usernew主目录为/opt/usernew

# 小白理解：
# usermod = Windows的"修改用户账户属性"
```

---

### 6.2 用户组管理命令

**命令1：groupadd 创建用户组**

```bash
# groupadd命令：创建用户组（add group）
[root@localhost ~]# groupadd group1
[root@localhost ~]# cat /etc/group | grep group1
group1:x:1001:
# ↑ 解释：
# groupadd group1：创建group1用户组
# cat /etc/group | grep group1：验证用户组已创建
# group1:x:1001：用户组group1，组ID 1001

# 小白理解：
# groupadd = Windows的"新建用户组"
```

---

**命令2：groupdel 删除用户组**

```bash
# groupdel命令：删除用户组（delete group）
[root@localhost ~]# groupdel group1
[root@localhost ~]# cat /etc/group | grep group1
# ↑ 解释：
# groupdel group1：删除group1用户组
# cat /etc/group | grep group1：验证用户组已删除（没有group1）

# 小白理解：
# groupdel = Windows的"删除用户组"
```

---

### 6.3 用户权限管理命令

**命令1：sudo 以管理员权限执行命令**

```bash
# sudo命令：以管理员权限执行命令（superuser do）
[user1@localhost ~]$ sudo ifconfig
[sudo] password for user1: user123
ens33: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500
       inet 192.168.1.100  netmask 255.255.255.0  broadcast 192.168.1.255
# ↑ 解释：
# sudo ifconfig：普通用户user1以管理员权限执行ifconfig命令
# [sudo] password for user1：输入user1密码
# ens33: ...：ifconfig命令执行成功（普通用户执行管理员命令）

# 小白理解：
# sudo = Windows的"以管理员身份运行"
```

---

## 第7章：Linux网络配置详解 ⭐重要

### 7.1 网络配置命令

**命令1：ifconfig 查看网络接口配置**

```bash
# ifconfig命令：查看网络接口配置（interface configuration）
[root@localhost ~]# ifconfig
ens33: flags=4163<UP,BROADCAST,RUNNING,MULTICAST>  mtu 1500
       inet 192.168.1.100  netmask 255.255.255.0  broadcast 192.168.1.255
       inet6 fe80::20c:29ff:fe3e:1234  prefixlen 64  scopeid 0x20<link>
       ether 00:0c:29:3e:12:34  txqueuelen 1000  (Ethernet)
       RX packets 12345  bytes 1234567 (1.2 MB)
       TX packets 23456  bytes 2345678 (2.3 MB)

lo: flags=73<UP,LOOPBACK,RUNNING>  mtu 65536
    inet 127.0.0.1  netmask 255.0.0.0
    inet6 ::1  prefixlen 128  scopeid 0x10<host>
# ↑ 解释：
# ifconfig：查看网络接口配置
# ens33：网络接口名称（虚拟机网卡名称）
# inet 192.168.1.100：IP地址（192.168.1.100）
# netmask 255.255.255.0：子网掩码
# broadcast 192.168.1.255：广播地址
# ether 00:0c:29:3e:12:34：MAC地址（网卡物理地址）
# lo：本地回环接口（127.0.0.1本地测试地址）

# 小白理解：
# ifconfig = Windows的"ipconfig"（查看IP地址）
```

---

**命令2：ip 查看网络接口配置（增强版）**

```bash
# ip addr命令：查看网络接口配置（address）
[root@localhost ~]# ip addr
1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 qdisc noqueue state UNKNOWN
    link/loopback 00:00:00:00:00:00 brd 00:00:00:00:00:00
    inet 127.0.0.1/8 scope host lo
2: ens33: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc pfifo_fast state UP
    link/ether 00:0c:29:3e:12:34 brd ff:ff:ff:ff:ff:ff
    inet 192.168.1.100/24 brd 192.168.1.255 scope global ens33
# ↑ 解释：
# ip addr：查看网络接口配置（比ifconfig功能强大）
# 1: lo：本地回环接口
# inet 127.0.0.1/8：IP地址127.0.0.1，子网掩码/8（255.0.0.0）
# 2: ens33：网络接口ens33
# inet 192.168.1.100/24：IP地址192.168.1.100，子网掩码/24（255.255.255.0）

# ip link命令：查看网络接口链路状态（link layer）
[root@localhost ~]# ip link
1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 qdisc noqueue state UNKNOWN mode DEFAULT
2: ens33: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc pfifo_fast state UP mode DEFAULT
# ↑ 解释：
# ip link：查看网络接口链路状态（UP表示接口已启用）

# 小白理解：
# ip addr = Windows的"ipconfig /all"（查看详细网络配置）
```

---

### 7.2 防火墙配置命令

**命令1：firewall-cmd 防火墙配置 ⭐重要**

```bash
# firewall-cmd --state命令：查看防火墙状态
[root@localhost ~]# firewall-cmd --state
running
# ↑ 解释：
# firewall-cmd --state：查看防火墙状态
# running：防火墙正在运行

# firewall-cmd --list-ports命令：查看开放的端口
[root@localhost ~]# firewall-cmd --list-ports
22/tcp 80/tcp
# ↑ 解释：
# firewall-cmd --list-ports：查看防火墙开放的端口
# 22/tcp：SSH端口22已开放
# 80/tcp：HTTP端口80已开放

# firewall-cmd --add-port命令：开放端口（add port） ⭐重要
[root@localhost ~]# firewall-cmd --add-port=8080/tcp --permanent
success
[root@localhost ~]# firewall-cmd --reload
success
[root@localhost ~]# firewall-cmd --list-ports
22/tcp 80/tcp 8080/tcp
# ↑ 解释：
# firewall-cmd --add-port=8080/tcp --permanent：永久开放8080端口（重启后仍然开放）
# --permanent：永久生效（重启后仍然有效）
# firewall-cmd --reload：重新加载防火墙配置（使配置生效）
# firewall-cmd --list-ports：验证8080端口已开放

# firewall-cmd --remove-port命令：关闭端口（remove port）
[root@localhost ~]# firewall-cmd --remove-port=8080/tcp --permanent
success
[root@localhost ~]# firewall-cmd --reload
success
[root@localhost ~]# firewall-cmd --list-ports
22/tcp 80/tcp
# ↑ 解释：
# firewall-cmd --remove-port=8080/tcp --permanent：永久关闭8080端口
# firewall-cmd --reload：重新加载防火墙配置
# firewall-cmd --list-ports：验证8080端口已关闭

# 小白理解：
# firewall-cmd = Windows的"防火墙设置"（开放/关闭端口）
# --add-port = Windows的"允许应用通过防火墙"
```

---

### 7.3 SSH远程连接详解

**SSH连接原理**：
- SSH（Secure Shell）是一种加密远程连接协议
- SSH使用加密传输（用户名、密码加密传输，防止窃听）

**SSH连接步骤**：

```
步骤1：查看Linux服务器IP地址
[root@localhost ~]# ifconfig
inet 192.168.1.100 ← IP地址192.168.1.100

步骤2：查看SSH服务状态
[root@localhost ~]# systemctl status sshd
● sshd.service - OpenSSH server daemon
   Active: active (running) ← SSH服务正在运行

步骤3：Windows电脑使用Xshell连接Linux
Xshell → 新建连接 → 主机：192.168.1.100 → 端口：22 → 用户名：root → 密码：root123

步骤4：连接成功后操作Linux
[root@localhost ~]# pwd
/root ← 远程连接成功，执行Linux命令
```

---

## 第8章：项目部署实战 ⭐核心

### 8.1 JDK安装配置

**JDK安装步骤详解**：

```bash
# 步骤1：下载JDK 8安装包（Windows下载后上传到Linux）
官网：https://www.oracle.com/java/technologies/javase/javase8-archive-downloads.html
下载：jdk-8u292-linux-x64.tar.gz（Linux 64位安装包）

# 步骤2：上传JDK安装包到Linux（使用Xshell上传）
Xshell → 点击"Xftp"按钮 → 左侧选择jdk-8u292-linux-x64.tar.gz → 右侧选择/opt目录 → 点击"传输"

# 步骤3：解压JDK安装包
[root@localhost ~]# cd /opt
[root@localhost opt]# tar -zxvf jdk-8u292-linux-x64.tar.gz
jdk1.8.0_292/
jdk1.8.0_292/bin/
jdk1.8.0_292/lib/
...
[root@localhost opt]# ls
jdk1.8.0_292
# ↑ 解释：
# tar -zxvf jdk-8u292-linux-x64.tar.gz：解压JDK安装包
# -z：gzip压缩文件
# -x：解压文件
# -v：显示解压过程
# -f：指定文件名
# jdk1.8.0_292：JDK解压目录

# 步骤4：配置JDK环境变量
[root@localhost opt]# vi /etc/profile
# ↑ 解释：
# vi /etc/profile：编辑系统环境变量配置文件

# 在文件末尾添加以下内容：
export JAVA_HOME=/opt/jdk1.8.0_292
export PATH=$JAVA_HOME/bin:$PATH
# ↑ 解释：
# export JAVA_HOME=/opt/jdk1.8.0_292：设置JAVA_HOME环境变量（JDK安装目录）
# export PATH=$JAVA_HOME/bin:$PATH：设置PATH环境变量（JDK命令路径）

# vi编辑器操作：
# 按i键：进入编辑模式（插入内容）
# 添加内容后按Esc键：退出编辑模式
# 输入:wq：保存并退出（write and quit）

# 步骤5：重新加载环境变量
[root@localhost opt]# source /etc/profile
[root@localhost opt]# java -version
java version "1.8.0_292"
Java(TM) SE Runtime Environment (build 1.8.0_292-b10)
Java HotSpot(TM) 64-Bit Server VM (build 25.292-b10, mixed mode)
# ↑ 解释：
# source /etc/profile：重新加载环境变量配置文件
# java -version：验证JDK安装成功
# java version "1.8.0_292"：JDK版本1.8.0_292

# 小白理解：
# JDK安装 = Windows的"安装JDK并配置环境变量"
```

---

### 8.2 MySQL安装配置

**MySQL安装步骤详解**：

```bash
# 步骤1：下载MySQL 8安装包
官网：https://dev.mysql.com/downloads/mysql/
下载：mysql-8.0.29-linux-glibc2.12-x86_64.tar.xz（Linux 64位安装包）

# 步骤2：上传MySQL安装包到Linux
Xshell → Xftp → 上传mysql-8.0.29-linux-glibc2.12-x86_64.tar.xz到/opt目录

# 步骤3：解压MySQL安装包
[root@localhost opt]# tar -Jxvf mysql-8.0.29-linux-glibc2.12-x86_64.tar.xz
[root@localhost opt]# mv mysql-8.0.29-linux-glibc2.12-x86_64 mysql
[root@localhost opt]# ls
mysql
# ↑ 解释：
# tar -Jxvf：解压.xz压缩文件（-J表示xz压缩）
# mv mysql-8.0.29-linux-glibc2.12-x86_64 mysql：重命名目录为mysql（简化目录名）

# 步骤4：创建MySQL用户和用户组
[root@localhost opt]# groupadd mysql
[root@localhost opt]# useradd -r -g mysql mysql
# ↑ 解释：
# groupadd mysql：创建mysql用户组
# useradd -r -g mysql mysql：创建mysql用户（系统用户，所属mysql组）

# 步骤5：初始化MySQL数据库
[root@localhost opt]# cd mysql
[root@localhost mysql]# bin/mysqld --initialize --user=mysql --basedir=/opt/mysql --datadir=/opt/mysql/data
2026-06-30T10:00:00.123456Z 0 [Warning] [MY-013242] [Server] --initialize is deprecated. Please consider using --initialize-insecure.
2026-06-30T10:00:00.123456Z 1 [System] [MY-013169] [Server] /opt/mysql/bin/mysqld (mysqld 8.0.29) initializing of server in progress as process 12345
...
A temporary password is generated for root@localhost: Abc123!@#
# ↑ 解释：
# bin/mysqld --initialize：初始化MySQL数据库
# --user=mysql：指定mysql用户运行
# --basedir=/opt/mysql：指定MySQL安装目录
# --datadir=/opt/mysql/data：指定数据目录
# A temporary password is generated for root@localhost: Abc123!@#：临时密码Abc123!@# ← 记录临时密码

# 步骤6：启动MySQL服务
[root@localhost mysql]# support-files/mysql.server start
Starting MySQL. SUCCESS!
[root@localhost mysql]# support-files/mysql.server status
 SUCCESS! MySQL running (12345)
# ↑ 解释：
# support-files/mysql.server start：启动MySQL服务
# SUCCESS! MySQL running：MySQL服务启动成功

# 步骤7：登录MySQL并修改密码
[root@localhost mysql]# bin/mysql -uroot -p
Enter password: Abc123!@# ← 输入临时密码
mysql> ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123';
Query OK, 0 rows affected (0.00 sec)
mysql> FLUSH PRIVILEGES;
Query OK, 0 rows affected (0.00 sec)
mysql> exit
Bye
# ↑ 解释：
# bin/mysql -uroot -p：登录MySQL（用户root）
# ALTER USER 'root'@'localhost' IDENTIFIED BY 'root123'：修改root密码为root123
# FLUSH PRIVILEGES：刷新权限（使修改生效）
# exit：退出MySQL

# 步骤8：配置MySQL开机自启动
[root@localhost mysql]# cp support-files/mysql.server /etc/init.d/mysql
[root@localhost mysql]# chkconfig --add mysql
[root@localhost mysql]# chkconfig mysql on
[root@localhost mysql]# chkconfig --list mysql
mysql           0:关    1:关    2:开    3:开    4:开    5:开    6:关
# ↑ 解释：
# cp support-files/mysql.server /etc/init.d/mysql：复制MySQL服务脚本到系统服务目录
# chkconfig --add mysql：添加MySQL服务到系统服务
# chkconfig mysql on：设置MySQL开机自启动
# chkconfig --list mysql：验证MySQL开机自启动配置（2-5开表示开机启动）

# 小白理解：
# MySQL安装 = Windows的"安装MySQL并配置自启动"
```

---

### 8.3 Nacos安装配置

**Nacos安装步骤详解**：

```bash
# 步骤1：下载Nacos 2.5.2安装包
官网：https://github.com/alibaba/nacos/releases
下载：nacos-server-2.5.2.tar.gz

# 步骤2：上传Nacos安装包到Linux
Xshell → Xftp → 上传nacos-server-2.5.2.tar.gz到/opt目录

# 步骤3：解压Nacos安装包
[root@localhost opt]# tar -zxvf nacos-server-2.5.2.tar.gz
[root@localhost opt]# ls
nacos
# ↑ 解释：
# tar -zxvf nacos-server-2.5.2.tar.gz：解压Nacos安装包
# nacos：Nacos解压目录

# 步骤4：启动Nacos（单机模式）
[root@localhost opt]# cd nacos/bin
[root@localhost bin]# sh startup.sh -m standalone
nacos is starting with standalone
nacos is starting，you can check the /opt/nacos/logs/start.out
[root@localhost bin]# tail -f /opt/nacos/logs/start.out
2026-06-30 10:00:00,000 INFO Nacos started successfully in standalone mode.
# ↑ 解释：
# sh startup.sh -m standalone：启动Nacos（单机模式）
# -m standalone：单机模式（学习环境用单机模式）
# tail -f /opt/nacos/logs/start.out：查看Nacos启动日志
# Nacos started successfully in standalone mode：Nacos启动成功

# 步骤5：访问Nacos控制台
浏览器打开：http://192.168.1.100:8848/nacos
用户名：nacos
密码：nacos
登录成功后显示Nacos控制台

# 步骤6：关闭防火墙（或开放8848端口）
[root@localhost ~]# systemctl stop firewalld
[root@localhost ~]# systemctl disable firewalld
# ↑ 解释：
# systemctl stop firewalld：关闭防火墙（学习环境关闭防火墙简化配置）
# systemctl disable firewalld：禁用防火墙开机自启动

# 或开放8848端口
[root@localhost ~]# firewall-cmd --add-port=8848/tcp --permanent
[root@localhost ~]# firewall-cmd --reload
# ↑ 解释：
# firewall-cmd --add-port=8848/tcp --permanent：永久开放8848端口（Nacos默认端口）
# firewall-cmd --reload：重新加载防火墙配置

# 小白理解：
# Nacos安装 = Windows的"解压Nacos并启动"
```

---

### 8.4 项目上传部署

**项目部署步骤详解**：

```bash
# 步骤1：Windows电脑打包项目（Maven打包）
VSCode → 终端 → mvn clean package
打包成功后生成：sca-sale-demo.jar（在target目录）

# 步骤2：上传项目jar包到Linux
Xshell → Xftp → 上传sca-sale-demo.jar到/opt/sca-sale-demo目录

# 步骤3：启动项目
[root@localhost opt]# cd /opt/sca-sale-demo
[root@localhost sca-sale-demo]# java -jar sca-sale-demo.jar
项目启动日志...
Started ScaSaleDemoApplication in 10.123 seconds
# ↑ 解释：
# java -jar sca-sale-demo.jar：启动Java项目
# Started ScaSaleDemoApplication in 10.123 seconds：项目启动成功

# 步骤4：查看项目进程
[root@localhost ~]# ps -ef | grep java
root  12345     1  0 10:00 ?        00:00:10 java -jar sca-sale-demo.jar
# ↑ 解释：
# ps -ef | grep java：查看java进程
# PID 12345：项目进程ID

# 步骤5：停止项目
[root@localhost ~]# kill 12345
[root@localhost ~]# ps -ef | grep java
# ↑ 解释：
# kill 12345：杀死项目进程PID 12345
# ps -ef | grep java：验证进程已停止

# 小白理解：
# 项目部署 = Windows的"上传jar包并启动"
```

---

## 第9章：小白避坑指南

### 9.1 Linux常见错误

**错误1：命令找不到（command not found）**

```bash
# ❌ 错误：命令找不到
[root@localhost ~]# ifconfig
bash: ifconfig: command not found
# ↑ 解释：
# ifconfig: command not found：ifconfig命令找不到（命令未安装或命令路径错误）

# 解决方法1：检查命令是否安装
[root@localhost ~]# rpm -qa | grep net-tools
# ↑ 解释：
# rpm -qa | grep net-tools：查看net-tools包是否安装（ifconfig命令在net-tools包）
# 如果没有显示net-tools，说明未安装

# 解决方法2：安装命令包
[root@localhost ~]# yum install -y net-tools
# ↑ 解释：
# yum install -y net-tools：安装net-tools包（包含ifconfig命令）
# -y：自动确认安装（不提示确认）

# 解决方法3：使用替代命令
[root@localhost ~]# ip addr
# ↑ 解释：
# ip addr：ifconfig替代命令（查看网络接口配置）
```

---

**错误2：权限不足（Permission denied）**

```bash
# ❌ 错误：权限不足
[user1@localhost ~]$ cat /var/log/messages
cat: /var/log/messages: Permission denied
# ↑ 解释：
# Permission denied：权限不足（普通用户无法查看系统日志文件）

# 解决方法1：使用sudo命令
[user1@localhost ~]$ sudo cat /var/log/messages
[sudo] password for user1: user123
系统日志内容...
# ↑ 解释：
# sudo cat /var/log/messages：以管理员权限查看日志文件
# 输入user1密码后可查看

# 解决方法2：切换到root用户
[user1@localhost ~]$ su root
密码：root123
[root@localhost ~]# cat /var/log/messages
系统日志内容...
# ↑ 解释：
# su root：切换到root用户（管理员）
# 输入root密码后切换成功
```

---

**错误3：文件不存在（No such file or directory）**

```bash
# ❌ 错误：文件不存在
[root@localhost ~]# ls /opt/test
ls: cannot access /opt/test: No such file or directory
# ↑ 解释：
# No such file or directory：文件或目录不存在（/opt/test目录不存在）

# 解决方法1：创建目录
[root@localhost ~]# mkdir /opt/test
[root@localhost ~]# ls /opt/test
# ↑ 解释：
# mkdir /opt/test：创建/opt/test目录
# ls /opt/test：验证目录已创建

# 解决方法2：检查文件路径（可能路径拼写错误）
[root@localhost ~]# ls /opt/
test123 ← 发现目录名是test123，不是test
[root@localhost ~]# ls /opt/test123
# ↑ 解释：
# ls /opt/：列出/opt目录内容，发现目录名是test123
# ls /opt/test123：查看正确路径的目录
```

---

### 9.2 Linux性能优化建议

**优化建议1：关闭不必要的服务**

```bash
# 关闭防火墙（学习环境）
[root@localhost ~]# systemctl stop firewalld
[root@localhost ~]# systemctl disable firewalld
# ↑ 解释：
# 关闭防火墙减少系统资源占用（学习环境不需要防火墙）

# 关闭不必要的服务
[root@localhost ~]# systemctl list-unit-files --type=service | grep enabled
列出所有开机自启动的服务
关闭不必要的服务：
[root@localhost ~]# systemctl disable bluetooth
[root@localhost ~]# systemctl disable cups
# ↑ 解释：
# systemctl disable bluetooth：禁用蓝牙服务（虚拟机不需要蓝牙）
# systemctl disable cups：禁用打印服务（虚拟机不需要打印）
```

---

**优化建议2：定期清理临时文件**

```bash
# 清理/tmp临时目录
[root@localhost ~]# rm -rf /tmp/*
# ↑ 解释：
# rm -rf /tmp/*：删除/tmp目录下的所有临时文件（重启后自动清空）

# 清理/var/log日志目录（删除旧日志）
[root@localhost ~]# find /var/log -mtime +30 -name "*.log" -exec rm -f {} \;
# ↑ 解释：
# find /var/log -mtime +30 -name "*.log"：查找30天前的日志文件
# -exec rm -f {} \;：删除找到的日志文件
```

---

### 9.3 Linux命令速查表

| 命令分类 | 常用命令 | 说明 |
|---------|---------|------|
| **文件管理** | pwd | 查看当前目录 |
| | ls -l | 列出文件详细信息 |
| | cd | 切换目录 |
| | mkdir | 创建目录 |
| | rm -rf | 删除目录（谨慎使用）|
| | cp | 复制文件 |
| | mv | 移动文件/重命名 |
| **文本查看** | cat | 查看文件全部内容 |
| | more | 分页查看文件 |
| | tail -f | 实时监控日志 ⭐重要 |
| | head | 查看文件开头 |
| **文件查找** | find | 查找文件 |
| | grep -r | 搜索文件内容 ⭐重要 |
| **权限管理** | chmod 755 | 修改文件权限 |
| | chown | 修改文件所属用户 |
| **进程管理** | ps -ef | 查看所有进程 ⭐重要 |
| | top | 实时监控进程 ⭐重要 |
| | kill -9 | 强制杀死进程 |
| **服务管理** | systemctl start | 启动服务 ⭐重要 |
| | systemctl stop | 停止服务 |
| | systemctl restart | 重启服务 |
| | systemctl enable | 开机自启动 ⭐重要 |
| **网络配置** | ifconfig | 查看IP地址 |
| | firewall-cmd --add-port | 开放端口 ⭐重要 |
| **用户管理** | useradd | 创建用户 |
| | passwd | 设置密码 |
| **压缩解压** | tar -zxvf | 解压.tar.gz文件 ⭐重要 |
| **软件安装** | yum install | 安装软件包 ⭐重要 |

---

## 📚 参考资料

### 官方文档
- CentOS官网：https://www.centos.org/
- Linux命令大全：https://man.linuxde.net/
- Linux教程：https://www.linux.org/

### 命令速查表

| 命令 | 作用 | 示例 |
|------|------|------|
| pwd | 查看当前目录 | pwd |
| ls -l | 列出文件详细信息 | ls -l |
| cd | 切换目录 | cd /opt |
| mkdir | 创建目录 | mkdir test |
| rm -rf | 删除目录 | rm -rf test |
| cp | 复制文件 | cp file1 file2 |
| mv | 移动文件 | mv file1 /opt/ |
| cat | 查看文件内容 | cat file.txt |
| tail -f | 实时监控日志 | tail -f /var/log/messages |
| grep -r | 搜索文件内容 | grep -r "ERROR" /var/log/ |
| find | 查找文件 | find / -name file.txt |
| chmod | 修改权限 | chmod 755 file.sh |
| ps -ef | 查看进程 | ps -ef |
| top | 实时监控进程 | top |
| kill -9 | 强制杀死进程 | kill -9 12345 |
| systemctl start | 启动服务 | systemctl start firewalld |
| firewall-cmd --add-port | 开放端口 | firewall-cmd --add-port=8080/tcp --permanent |
| yum install | 安装软件 | yum install -y net-tools |
| tar -zxvf | 解压文件 | tar -zxvf file.tar.gz |

---

## ✅ 学习检查清单

完成本章学习后，请检查是否掌握以下知识点：

### 第1-3章检查项
- [ ] 理解Linux基础概念（Linux定义、为什么服务器用Linux）
- [ ] 理解Linux发行版对比（CentOS vs Ubuntu）
- [ ] 掌握CentOS虚拟机安装（VMware安装CentOS步骤）
- [ ] 掌握SSH远程连接（Xshell连接Linux）
- [ ] 理解Linux文件系统结构（根目录/、重要目录/etc/opt/var）
- [ ] 理解Linux文件权限（权限表示法rwx、数字表示法755）

### 第4-6章检查项
- [ ] 掌握文件管理命令（pwd、ls、cd、mkdir、rm、cp、mv）
- [ ] 掌握文本查看命令（cat、more、tail -f实时监控日志）
- [ ] 掌握文件查找命令（find查找文件、grep搜索文件内容）
- [ ] 掌握权限管理命令（chmod修改权限、chown修改所属用户）
- [ ] 掌握进程管理命令（ps查看进程、top实时监控、kill杀死进程）
- [ ] 掌握服务管理命令（systemctl启动/停止/重启服务）
- [ ] 掌握用户管理命令（useradd创建用户、passwd设置密码）

### 第7-8章检查项
- [ ] 掌握网络配置命令（ifconfig查看IP、ip addr查看详细配置）
- [ ] 掌握防火墙配置命令（firewall-cmd开放端口）
- [ ] 掌握SSH远程连接原理（SSH加密传输）
- [ ] 掌握JDK安装配置（解压JDK、配置环境变量）
- [ ] 掌握MySQL安装配置（解压MySQL、初始化数据库、修改密码）
- [ ] 掌握Nacos安装配置（解压Nacos、启动单机模式）
- [ ] 掌握项目部署流程（上传jar包、启动项目）

### 第9章检查项
- [ ] 掌握Linux常见错误解决（命令找不到、权限不足、文件不存在）
- [ ] 掌握Linux性能优化建议（关闭不必要服务、清理临时文件）
- [ ] 掌握Linux命令速查表（常用命令分类记忆）

---

**老爹，第18册Linux服务器基础完成！你现在掌握了Linux服务器基础操作，学会CentOS安装、常用命令、网络配置、项目部署核心技能。下一册是第19册Docker容器化部署，继续加油！💪**