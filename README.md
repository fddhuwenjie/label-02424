# 个性化资源系统 (PRS - Personalized Resource System)

一个基于 Spring Boot + Vue 3 的全栈 JavaWeb 个性化资源管理与推荐系统。

## 1. How to Run

### 使用 Docker（推荐）

```bash
docker-compose up --build -d
```

服务启动后：
- 管理后台: http://localhost:8081
- 用户端: http://localhost:8082
- 后端API: http://localhost:8080
- MySQL: localhost:3306

### 本地开发

> **环境要求：** 前端使用 Vite 5 构建，**需要 Node.js ≥ 18**（推荐 Node 20 LTS）。Node 16 及以下版本会因缺少 `crypto.getRandomValues` 等 API 导致构建失败。

#### 后端

```bash
cd backend
./mvnw spring-boot:run
```

#### 前端-管理后台

```bash
cd frontend-admin
npm install
npm run dev
```

#### 前端-用户端

```bash
cd frontend-user
npm install
npm run dev
```

## 2. Services

| 服务 | 端口 | 说明 |
|------|------|------|
| backend | 8080 | Spring Boot 后端 API |
| frontend-admin | 8081 | 管理后台 (Vue 3) |
| frontend-user | 8082 | 用户端 (Vue 3) |
| MySQL | 3306 | 数据库 (MySQL 8.0) |

## 3. 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 拥有所有权限 |
| 普通用户 | user | user123 | 基本功能权限 |

> 其他测试用户：lisi / wangwu / zhaoliu，密码均为对应的 user123

## 4. 题目内容

我要做一个全栈的Javaweb作业，题目是个性化资源系统，所有的工作交给你了

## 5. 项目结构

```
label-02424/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml                       # Maven 配置
│   ├── Dockerfile                    # 后端容器构建
│   └── src/main/java/com/prs/
│       ├── PrsApplication.java       # 启动类
│       ├── common/                   # 公共模块
│       │   ├── Result.java           # 统一响应格式
│       │   ├── JwtUtils.java         # JWT 工具类
│       │   ├── JwtInterceptor.java   # JWT 拦截器
│       │   ├── BusinessException.java# 业务异常
│       │   └── GlobalExceptionHandler.java # 全局异常处理
│       ├── config/                   # 配置类
│       │   ├── CorsConfig.java       # 跨域配置
│       │   ├── MyBatisPlusConfig.java# MyBatis-Plus 分页配置
│       │   └── WebMvcConfig.java     # MVC 配置
│       ├── controller/               # 控制器层
│       │   ├── AuthController.java   # 认证接口
│       │   ├── ResourceController.java# 资源接口
│       │   ├── CategoryController.java# 分类接口
│       │   ├── TagController.java    # 标签接口
│       │   ├── FavoriteController.java# 收藏接口
│       │   ├── RatingController.java # 评分接口
│       │   └── AdminController.java  # 管理员接口
│       ├── dto/                      # 数据传输对象
│       │   ├── LoginRequest.java     # 登录请求
│       │   ├── RegisterRequest.java  # 注册请求
│       │   └── ResourceRequest.java  # 资源请求
│       ├── entity/                   # 数据实体
│       │   ├── User.java
│       │   ├── Resource.java
│       │   ├── Category.java
│       │   ├── Tag.java
│       │   ├── ResourceTag.java
│       │   ├── Favorite.java
│       │   ├── Rating.java
│       │   ├── BrowseHistory.java
│       │   └── OperationLog.java
│       ├── mapper/                   # MyBatis-Plus Mapper
│       │   ├── UserMapper.java
│       │   ├── ResourceMapper.java
│       │   ├── CategoryMapper.java
│       │   ├── TagMapper.java
│       │   ├── ResourceTagMapper.java
│       │   ├── FavoriteMapper.java
│       │   ├── RatingMapper.java
│       │   ├── BrowseHistoryMapper.java
│       │   └── OperationLogMapper.java
│       └── service/                  # 业务逻辑层
│           ├── AuthService.java
│           ├── ResourceService.java
│           ├── CategoryService.java
│           ├── FavoriteService.java
│           ├── RatingService.java
│           ├── DashboardService.java
│           └── LogService.java
├── frontend-admin/                   # Vue 3 管理后台
│   ├── package.json
│   ├── Dockerfile                    # 前端容器构建
│   ├── nginx.conf                    # Nginx 配置
│   ├── vite.config.ts
│   ├── index.html
│   └── src/
│       ├── main.ts                   # 入口文件
│       ├── App.vue                   # 根组件
│       ├── api/                      # API 请求
│       ├── views/                    # 页面组件
│       ├── router/                   # 路由配置
│       ├── stores/                   # Pinia 状态管理
│       ├── layouts/                  # 布局组件
│       └── styles/                   # 全局样式
├── frontend-user/                    # Vue 3 用户端
│   ├── package.json
│   ├── Dockerfile                    # 前端容器构建
│   ├── nginx.conf                    # Nginx 配置
│   ├── vite.config.ts
│   ├── index.html
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       ├── api/
│       ├── views/
│       ├── router/
│       ├── stores/
│       ├── layouts/
│       ├── components/               # 公共组件
│       └── styles/
├── database-mysql/                   # 数据库
│   ├── Dockerfile                    # MySQL 容器构建
│   └── init.sql                      # 初始化脚本（建表+示例数据）
├── docs/                             # 文档
│   ├── project_design.md             # 项目设计文档
│   └── api_documentation.md          # API 接口文档
├── docker-compose.yml                # Docker Compose 编排
├── README.md                         # 项目说明
└── .gitignore
```

## 6. 功能清单

### 管理后台 (frontend-admin)

- **仪表盘统计** — 用户总数、资源总数、今日浏览量、收藏总数、近7天趋势图表 (ECharts)
- **资源管理** — 资源列表 CRUD、状态切换（正常/隐藏/待审）、关键词搜索
- **分类管理** — 分类树 CRUD、层级管理、排序与状态控制
- **用户管理** — 用户列表查询、账号状态切换（启用/禁用）
- **操作日志查询** — 管理操作日志分页查询、关键词搜索

### 用户端 (frontend-user)

- **用户注册/登录** — JWT 认证、表单验证
- **资源浏览与搜索** — 分页列表、关键词搜索、分类过滤、标签过滤
- **个性化推荐** — 基于浏览历史和兴趣偏好的资源推荐
- **资源收藏与评分** — 添加/取消收藏、1-5星评分与评价
- **个人中心** — 个人信息查看、兴趣偏好设置、我的收藏

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.2 (Java 17) |
| ORM | MyBatis-Plus |
| 数据库 | MySQL 8.0 |
| 认证 | JWT (JSON Web Token) |
| 前端框架 | Vue 3 + TypeScript |
| 构建工具 | Vite 5 |
| UI 组件库 | Element Plus |
| 状态管理 | Pinia |
| 图表 | ECharts 5 (管理后台) |
| 图标 | Lucide Icons (用户端) |
| 容器化 | Docker + Docker Compose |

## 编码说明

本项目所有文件使用 **UTF-8** 编码。数据库字符集为 `utf8mb4`，确保支持中文及特殊字符。前端页面、后端源码、配置文件、SQL 脚本均统一采用 UTF-8 编码格式。
