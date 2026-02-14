# 项目设计文档 - 个性化资源系统 (PRS)

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Client["客户端"]
        A[管理后台 - Vue3+ElementPlus]
        B[用户端 - Vue3+ElementPlus]
    end
    subgraph Server["后端服务"]
        C[Spring Boot 3.2]
        D[JWT 认证]
        E[MyBatis-Plus ORM]
        F[推荐引擎]
    end
    subgraph Data["数据层"]
        G[(MySQL 8.0)]
    end
    A -->|HTTP/REST| C
    B -->|HTTP/REST| C
    C --> D
    C --> E
    C --> F
    E --> G
    F --> E
```

## 2. 数据模型

```mermaid
erDiagram
    users ||--o{ resources : "上传"
    users ||--o{ favorites : "收藏"
    users ||--o{ ratings : "评分"
    users ||--o{ browse_history : "浏览"
    users ||--o{ operation_logs : "操作"
    resources ||--o{ resource_tags : "标签"
    resources ||--o{ favorites : "被收藏"
    resources ||--o{ ratings : "被评分"
    resources ||--o{ browse_history : "被浏览"
    resources }o--|| categories : "分类"
    tags ||--o{ resource_tags : "关联"

    users {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar email
        varchar avatar
        varchar role
        tinyint status
        varchar interests
        datetime created_at
        datetime updated_at
    }
    resources {
        bigint id PK
        varchar title
        text description
        varchar url
        varchar cover_image
        varchar file_type
        bigint file_size
        bigint category_id FK
        bigint user_id FK
        int view_count
        int download_count
        int favorite_count
        decimal avg_rating
        tinyint status
        datetime created_at
        datetime updated_at
    }
    categories {
        bigint id PK
        varchar name
        bigint parent_id
        varchar icon
        int sort_order
        tinyint status
        datetime created_at
    }
    tags {
        bigint id PK
        varchar name UK
        int use_count
        datetime created_at
    }
    resource_tags {
        bigint id PK
        bigint resource_id FK
        bigint tag_id FK
    }
    favorites {
        bigint id PK
        bigint user_id FK
        bigint resource_id FK
        datetime created_at
    }
    ratings {
        bigint id PK
        bigint user_id FK
        bigint resource_id FK
        tinyint score
        varchar comment
        datetime created_at
    }
    browse_history {
        bigint id PK
        bigint user_id FK
        bigint resource_id FK
        datetime created_at
    }
    operation_logs {
        bigint id PK
        bigint user_id
        varchar username
        varchar operation
        varchar method
        text params
        varchar ip
        datetime created_at
    }
```

## 3. 接口清单

### 认证模块
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/info` - 获取当前用户信息

### 资源模块
- `GET /api/resources` - 分页查询资源列表（支持搜索/分类/标签过滤）
- `GET /api/resources/{id}` - 获取资源详情
- `POST /api/resources` - 创建资源
- `PUT /api/resources/{id}` - 更新资源
- `DELETE /api/resources/{id}` - 删除资源
- `GET /api/resources/recommend` - 个性化推荐资源

### 分类模块
- `GET /api/categories` - 获取分类树
- `GET /api/categories/list` - 获取分类平铺列表

### 标签模块
- `GET /api/tags` - 获取所有标签
- `GET /api/tags/hot` - 获取热门标签

### 收藏模块
- `GET /api/favorites` - 我的收藏列表
- `POST /api/favorites/{resourceId}` - 添加收藏
- `DELETE /api/favorites/{resourceId}` - 取消收藏
- `GET /api/favorites/check/{resourceId}` - 检查是否已收藏

### 评分模块
- `POST /api/ratings` - 评分资源
- `GET /api/ratings/resource/{resourceId}` - 获取资源评分列表

### 管理员 - 用户管理
- `GET /api/admin/users` - 分页查询用户列表
- `PUT /api/admin/users/{id}/status` - 切换用户状态

### 管理员 - 资源管理
- `GET /api/admin/resources` - 管理员资源列表
- `PUT /api/admin/resources/{id}/status` - 切换资源状态

### 管理员 - 分类管理
- `POST /api/admin/categories` - 创建分类
- `PUT /api/admin/categories/{id}` - 更新分类
- `DELETE /api/admin/categories/{id}` - 删除分类

### 管理员 - 仪表盘
- `GET /api/admin/dashboard/stats` - 获取统计概览
- `GET /api/admin/dashboard/trends` - 获取趋势数据

### 管理员 - 操作日志
- `GET /api/admin/logs` - 分页查询操作日志

## 4. 页面清单

### 管理后台 (frontend-admin)
| 页面 | 路径 | 功能描述 |
|------|------|---------|
| 登录页 | /login | 管理员登录 |
| 仪表盘 | /dashboard | 统计概览+趋势图表 |
| 资源管理 | /resources | 资源CRUD+状态管理 |
| 分类管理 | /categories | 分类树CRUD |
| 用户管理 | /users | 用户列表+状态切换 |
| 操作日志 | /logs | 操作日志查询 |

### 用户端 (frontend-user)
| 页面 | 路径 | 功能描述 |
|------|------|---------|
| 登录页 | /login | 用户登录 |
| 注册页 | /register | 用户注册 |
| 首页 | / | 推荐资源+热门资源+分类导航 |
| 资源列表 | /resources | 搜索+分类过滤+标签过滤 |
| 资源详情 | /resources/:id | 详情+评分+收藏+相关推荐 |
| 我的收藏 | /favorites | 收藏列表 |
| 个人中心 | /profile | 个人信息+兴趣偏好设置 |

## 5. 示例数据规划

### 核心业务实体示例数据
| 实体 | 条数 | 说明 |
|------|------|------|
| users | 5 | 1管理员 + 4普通用户 |
| categories | 8 | 2层分类结构 |
| resources | 10 | 覆盖不同分类和文件类型 |
| tags | 10 | 常用技术/学科标签 |
| resource_tags | 20 | 每资源2个标签 |
| favorites | 8 | 模拟用户收藏行为 |
| ratings | 12 | 模拟用户评分 |
| browse_history | 20 | 模拟浏览记录 |
| operation_logs | 5 | 管理操作记录 |

### 仪表盘数据依赖
- 时间维度: 覆盖近7天的资源上传趋势
- 分类维度: 每个分类下至少1-2个资源
- 统计指标: 用户总数、资源总数、今日浏览量、收藏总数
- 趋势图表: 近7天每日新增资源数、浏览量趋势

### 数据载体
- 所有示例数据写入 `database-mysql/init.sql`
- 随 docker-compose 启动时自动执行初始化

## 6. 前端设计规范

### 6.1 设计方向
- 美学风格: **毛玻璃层叠 + 极简克制** — 以半透明卡片叠加于深色渐变网格背景上，配合微光泽边缘和精致排版
- 设计关键词: 知识感、通透、层次、优雅、智慧
- 情绪参考: 现代知识管理平台，融合学术严谨与科技美感

### 6.2 色彩体系
- 主色 (Primary): `#6366F1` (Indigo) — 品牌识别、主操作按钮、导航激活态
- 辅色 (Secondary): `#8B5CF6` (Violet) — 次要按钮、辅助信息
- 强调色 (Accent): `#F59E0B` (Amber) — 重要提示、评分星标、收藏高亮
- 中性色阶梯:
  - 50: `#F8FAFC`, 100: `#F1F5F9`, 200: `#E2E8F0`, 300: `#CBD5E1`
  - 400: `#94A3B8`, 500: `#64748B`, 600: `#475569`, 700: `#334155`
  - 800: `#1E293B`, 900: `#0F172A`, 950: `#020617`
- 语义色: Success `#10B981`, Warning `#F59E0B`, Error `#EF4444`, Info `#3B82F6`
- 60-30-10: 60% 深色背景(900/800), 30% 内容区(700/600/白), 10% 主色+强调色

### 6.3 字体体系
- 标题字体: `"Outfit", "Noto Sans SC"` — Google Fonts, 几何无衬线, 现代感
- 正文字体: `"DM Sans", "Noto Sans SC"` — Google Fonts, 易读性强
- 字号阶梯: xs(12px), sm(14px), base(16px), lg(18px), xl(20px), 2xl(24px), 3xl(30px), 4xl(36px)
- 行高: 正文 1.6, 标题 1.2-1.3
- 字重: Regular(400), Medium(500), Semibold(600), Bold(700)

### 6.4 间距与布局
- 基准单位: 4px
- 间距阶梯: 4 / 8 / 12 / 16 / 24 / 32 / 48 / 64
- 栅格: 管理后台侧边栏(240px) + 内容区(flex), 用户端最大宽度1280px居中
- 响应式断点: sm(640px), md(768px), lg(1024px), xl(1280px)

### 6.5 组件规范
- 圆角: sm(6px), md(10px), lg(14px), xl(20px), full(9999px)
- 阴影层级:
  - sm: `0 1px 3px rgba(0,0,0,0.12)`
  - md: `0 4px 12px rgba(0,0,0,0.15)`
  - lg: `0 8px 24px rgba(0,0,0,0.2)`
  - xl: `0 16px 48px rgba(0,0,0,0.25)`
- 边框: `1px solid rgba(255,255,255,0.08)` (暗色), `1px solid #E2E8F0` (亮色)
- 卡片: 背景 `rgba(255,255,255,0.06)`, 边框 `rgba(255,255,255,0.1)`, backdrop-filter blur(12px), hover时阴影增强

### 6.6 动效规范
- 过渡时长: 快(150ms), 中(250ms), 慢(400ms)
- 缓动函数: `cubic-bezier(0.4, 0, 0.2, 1)` (标准), `cubic-bezier(0, 0, 0.2, 1)` (减速)
- 页面级: 路由切换 fade+slide(300ms), 首屏 staggered reveal(50ms间隔)
- 区块级: 卡片从下方淡入(translateY 20px → 0), 列表交错入场(stagger 80ms)
- 元素级: 按钮 hover scale(1.02)+shadow, 输入框 focus border-color过渡

### 6.7 平台适配说明
- 目标平台: Web 浏览器
- 鼠标 hover 交互为主, 键盘快捷键辅助
- 管理后台: 固定侧边栏+顶栏布局, 最小宽度1024px
- 用户端: 响应式自适应, 支持移动端浏览

### 6.8 图片与媒体资源清单
| 场景 | 数量 | 关键词 |
|------|------|--------|
| 用户头像 | 5张 | professional portrait, business |
| 资源封面 | 10张 | technology, education, coding, data science |
| 登录页背景 | 1张 | abstract technology, blue gradient, network |
| 首页Banner | 1张 | digital library, knowledge, modern |
| 分类图标 | 8个 | 使用 Lucide Icons SVG |
