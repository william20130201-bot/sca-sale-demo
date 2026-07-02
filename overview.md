# SCA 商城微服务系统 - 项目总览

## 项目简介
一个面向Java微服务学习者的模拟商城系统，包含完整的微服务架构、前后端代码和详细教程。

## 文件统计
- **后端**：81个Java文件 + 16个XML(pom/mapper) + 10个YML配置 + 3个SQL脚本
- **前端**：14个Vue组件 + 18个JS文件 + 配置文件
- **文档**：5本白痴版操作手册（6228行）+ 设计文档 + 环境检查报告

## 工程结构

```
sca-sale-demo/
├── pom.xml                    # 父工程（统一版本管理）
├── docs/                      # 所有文档
│   ├── 00-设计文档.md
│   ├── 00a-环境检查报告.md
│   ├── 01-环境安装手册.md      # 13章 1046行
│   ├── 02-后端工程手册.md      # 11章 3487行
│   ├── 03-前端工程手册.md      # 13章 842行
│   ├── 04-运行测试手册.md      # 11章 394行
│   └── 05-发布与运维手册.md    # 13章 459行
├── sql/                       # 数据库脚本
│   ├── sca_system.sql         # 系统库（用户/角色/菜单/部门）
│   ├── sca_product.sql        # 商品库（商品/分类）
│   └── sca_inventory.sql      # 库存库（库存/出入库日志）
├── sca-common/                # 公共模块（5个子模块）
│   ├── sca-common-core        # 统一返回R、异常、工具类
│   ├── sca-common-redis       # Redis配置和工具
│   ├── sca-common-mybatis     # MyBatis-Plus配置、分页
│   ├── sca-common-security    # 安全工具、获取当前用户
│   └── sca-common-feign       # Feign配置、拦截器传Token
├── sca-api/                   # Feign接口定义
├── sca-gateway/               # 网关 :8000（路由+JWT鉴权+跨域）
├── sca-auth/                  # 认证服务 :8001（登录发Token）
├── sca-system/                # 系统服务 :8002（用户/角色/菜单/部门CRUD）
├── sca-product/               # 商品服务 :8003（商品/分类/上下架）
├── sca-inventory/             # 库存服务 :8004（入库/出库/库存）
└── sca-ui/                    # Vue2前端工程
    ├── src/
    │   ├── api/               # 后端接口定义
    │   ├── layout/            # 主布局
    │   ├── router/            # 路由+权限守卫
    │   ├── store/             # Vuex状态管理
    │   ├── utils/             # Axios封装+Token工具
    │   └── views/             # 页面组件
    ├── package.json
    └── vue.config.js
```

## 后端模块文件分布
| 模块 | Java文件数 | 说明 |
|------|-----------|------|
| sca-common | 16 | 5个子模块的公共代码 |
| sca-api | 6 | Feign接口+DTO+降级 |
| sca-gateway | 4 | 网关路由+JWT过滤器+跨域 |
| sca-auth | 7 | 登录+JWT+Redis |
| sca-system | 26 | 用户/角色/菜单/部门完整CRUD |
| sca-product | 12 | 商品/分类CRUD+上下架 |
| sca-inventory | 10 | 入库/出库/库存+Feign |

## 技术栈
- 后端：JDK8 + SpringBoot 2.7.18 + SpringCloud 2021.0.8 + SpringCloud Alibaba 2021.0.5.2
- 注册/配置中心：Nacos 2.5.2
- 数据库：MySQL 8.0.29 + MyBatis-Plus 3.5.3.1 + Druid 1.2.20
- 缓存：Redis 6.2.14
- 认证：JWT (jjwt 0.9.1) + BCrypt
- 接口文档：Knife4j 4.3.0
- 前端：Vue 2.7.16 + Element UI 2.15.14 + Axios + Vuex + Vue Router

## 快速启动
1. 执行 sql/ 下3个脚本建库建表
2. 启动 MySQL、Redis、Nacos
3. 按顺序启动后端：gateway → system → auth → product → inventory
4. 启动前端：cd sca-ui && npm install && npm run serve
5. 浏览器访问 http://localhost
6. 登录：admin / admin123

## 默认账号
- 用户名：admin
- 密码：admin123
