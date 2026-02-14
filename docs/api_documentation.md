# 个性化资源系统 (PRS) - API 接口文档

## 基础信息

| 项目 | 说明 |
|------|------|
| 基础URL | `http://localhost:8080` |
| 数据格式 | JSON (`Content-Type: application/json`) |
| 认证方式 | JWT Bearer Token |
| 认证Header | `Authorization: Bearer {token}` |
| 字符编码 | UTF-8 |

## 通用响应格式

所有接口均返回以下统一格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": ...
}
```

### 状态码说明

| code | 含义 |
|------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未认证 / Token 过期 |
| 403 | 权限不足 |
| 500 | 服务器内部错误 |

### 分页响应格式

分页接口的 `data` 字段结构：

```json
{
  "records": [],
  "total": 100,
  "size": 10,
  "current": 1,
  "pages": 10
}
```

---

## 一、认证模块 (`/api/auth`)

### 1.1 用户登录

- **URL**: `POST /api/auth/login`
- **认证**: 无需认证
- **描述**: 用户登录，返回 JWT Token

**请求参数**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 是 | 用户名 |
| password | string | 是 | 密码 |

**请求示例**:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "系统管理员",
      "email": "admin@prs.com",
      "avatar": "https://...",
      "role": "admin",
      "status": 1,
      "interests": "1,2,3",
      "createdAt": "2026-02-07T09:00:00",
      "updatedAt": "2026-02-07T09:00:00"
    }
  }
}
```

### 1.2 用户注册

- **URL**: `POST /api/auth/register`
- **认证**: 无需认证
- **描述**: 新用户注册

**请求参数**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | string | 是 | 用户名（3-20位） |
| password | string | 是 | 密码（6-20位） |
| nickname | string | 是 | 昵称 |
| email | string | 否 | 邮箱 |

**请求示例**:

```json
{
  "username": "newuser",
  "password": "123456",
  "nickname": "新用户",
  "email": "newuser@prs.com"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 1.3 获取当前用户信息

- **URL**: `GET /api/auth/info`
- **认证**: 需要认证
- **描述**: 获取当前登录用户的详细信息

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "系统管理员",
    "email": "admin@prs.com",
    "avatar": "https://...",
    "role": "admin",
    "status": 1,
    "interests": "1,2,3",
    "createdAt": "2026-02-07T09:00:00",
    "updatedAt": "2026-02-07T09:00:00"
  }
}
```

---

## 二、资源模块 (`/api/resources`)

### 2.1 分页查询资源列表

- **URL**: `GET /api/resources`
- **认证**: 无需认证
- **描述**: 分页查询资源列表，支持关键词搜索、分类过滤、标签过滤

**请求参数** (Query):

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 12 | 每页数量 |
| keyword | string | 否 | - | 搜索关键词 |
| categoryId | long | 否 | - | 分类ID |
| tagId | long | 否 | - | 标签ID |

**请求示例**:

```
GET /api/resources?page=1&size=12&keyword=Spring&categoryId=5
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "Spring Boot 3 实战教程",
        "description": "从零开始学习Spring Boot 3...",
        "url": "https://spring.io/guides",
        "coverImage": "https://...",
        "fileType": "link",
        "fileSize": 0,
        "categoryId": 5,
        "userId": 1,
        "viewCount": 156,
        "downloadCount": 45,
        "favoriteCount": 12,
        "avgRating": 4.5,
        "status": 1,
        "createdAt": "2026-02-07T09:00:00",
        "updatedAt": "2026-02-07T09:00:00"
      }
    ],
    "total": 10,
    "size": 12,
    "current": 1,
    "pages": 1
  }
}
```

### 2.2 获取资源详情

- **URL**: `GET /api/resources/{id}`
- **认证**: 需要认证
- **描述**: 获取资源详情，同时记录浏览历史

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 资源ID |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 1,
    "title": "Spring Boot 3 实战教程",
    "description": "从零开始学习Spring Boot 3...",
    "url": "https://spring.io/guides",
    "coverImage": "https://...",
    "fileType": "link",
    "fileSize": 0,
    "categoryId": 5,
    "userId": 1,
    "viewCount": 157,
    "downloadCount": 45,
    "favoriteCount": 12,
    "avgRating": 4.5,
    "status": 1,
    "createdAt": "2026-02-07T09:00:00",
    "updatedAt": "2026-02-07T09:00:00"
  }
}
```

### 2.3 创建资源

- **URL**: `POST /api/resources`
- **认证**: 需要认证
- **描述**: 创建新资源

**请求参数**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 是 | 资源标题 |
| description | string | 否 | 资源描述 |
| url | string | 否 | 资源链接/文件路径 |
| coverImage | string | 否 | 封面图片URL |
| fileType | string | 否 | 类型: document/video/link/audio/image |
| fileSize | long | 否 | 文件大小(字节) |
| categoryId | long | 否 | 所属分类ID |
| tagIds | long[] | 否 | 标签ID列表 |

**请求示例**:

```json
{
  "title": "新资源标题",
  "description": "这是一个新资源",
  "url": "https://example.com",
  "coverImage": "https://example.com/cover.jpg",
  "fileType": "link",
  "fileSize": 0,
  "categoryId": 5,
  "tagIds": [1, 2]
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 2.4 更新资源

- **URL**: `PUT /api/resources/{id}`
- **认证**: 需要认证
- **描述**: 更新已有资源信息

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 资源ID |

**请求参数**: 同创建资源

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 2.5 删除资源

- **URL**: `DELETE /api/resources/{id}`
- **认证**: 需要认证
- **描述**: 删除指定资源

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 资源ID |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 2.6 个性化推荐资源

- **URL**: `GET /api/resources/recommend`
- **认证**: 需要认证
- **描述**: 根据用户浏览历史和兴趣偏好，返回个性化推荐资源列表

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 4,
      "title": "机器学习算法详解与实现",
      "description": "...",
      "coverImage": "https://...",
      "avgRating": 4.7,
      "viewCount": 245,
      "favoriteCount": 22
    }
  ]
}
```

---

## 三、分类模块 (`/api/categories`)

### 3.1 获取分类树

- **URL**: `GET /api/categories`
- **认证**: 无需认证
- **描述**: 获取树形结构的分类列表（含子分类嵌套）

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "编程开发",
      "parentId": 0,
      "icon": "Code",
      "sortOrder": 1,
      "status": 1,
      "children": [
        {
          "id": 5,
          "name": "Java开发",
          "parentId": 1,
          "icon": "Coffee",
          "sortOrder": 1,
          "status": 1,
          "children": []
        },
        {
          "id": 6,
          "name": "Python编程",
          "parentId": 1,
          "icon": "Terminal",
          "sortOrder": 2,
          "status": 1,
          "children": []
        }
      ]
    }
  ]
}
```

### 3.2 获取分类平铺列表

- **URL**: `GET /api/categories/list`
- **认证**: 无需认证
- **描述**: 获取所有分类的平铺列表（不含嵌套）

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "编程开发",
      "parentId": 0,
      "icon": "Code",
      "sortOrder": 1,
      "status": 1
    }
  ]
}
```

---

## 四、标签模块 (`/api/tags`)

### 4.1 获取所有标签

- **URL**: `GET /api/tags`
- **认证**: 无需认证
- **描述**: 获取所有标签，按使用次数降序排列

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "Spring Boot",
      "useCount": 3,
      "createdAt": "2026-02-07T00:00:00"
    }
  ]
}
```

### 4.2 获取热门标签

- **URL**: `GET /api/tags/hot`
- **认证**: 无需认证
- **描述**: 获取使用次数最多的前 10 个标签

**成功响应**: 同获取所有标签（最多返回 10 条）

---

## 五、收藏模块 (`/api/favorites`)

### 5.1 我的收藏列表

- **URL**: `GET /api/favorites`
- **认证**: 需要认证
- **描述**: 分页获取当前用户的收藏资源列表

**请求参数** (Query):

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 12 | 每页数量 |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "title": "Spring Boot 3 实战教程",
        "coverImage": "https://...",
        "avgRating": 4.5,
        "viewCount": 156
      }
    ],
    "total": 3,
    "size": 12,
    "current": 1,
    "pages": 1
  }
}
```

### 5.2 添加收藏

- **URL**: `POST /api/favorites/{resourceId}`
- **认证**: 需要认证
- **描述**: 将指定资源添加到收藏

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| resourceId | long | 资源ID |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 5.3 取消收藏

- **URL**: `DELETE /api/favorites/{resourceId}`
- **认证**: 需要认证
- **描述**: 取消收藏指定资源

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| resourceId | long | 资源ID |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 5.4 检查是否已收藏

- **URL**: `GET /api/favorites/check/{resourceId}`
- **认证**: 需要认证
- **描述**: 检查当前用户是否已收藏指定资源

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| resourceId | long | 资源ID |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": true
}
```

---

## 六、评分模块 (`/api/ratings`)

### 6.1 评分资源

- **URL**: `POST /api/ratings`
- **认证**: 需要认证
- **描述**: 对资源进行评分（每用户每资源仅一次）

**请求参数**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| resourceId | long | 是 | 资源ID |
| score | int | 是 | 评分（1-5） |
| comment | string | 否 | 评价内容 |

**请求示例**:

```json
{
  "resourceId": 1,
  "score": 5,
  "comment": "非常好的资源！"
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 6.2 获取资源评分列表

- **URL**: `GET /api/ratings/resource/{resourceId}`
- **认证**: 无需认证
- **描述**: 获取指定资源的所有评分记录

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| resourceId | long | 资源ID |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "userId": 2,
      "resourceId": 1,
      "score": 5,
      "comment": "非常详细的Spring Boot教程，受益匪浅！",
      "createdAt": "2026-02-08T11:00:00"
    }
  ]
}
```

---

## 七、管理员模块 (`/api/admin`)

> 以下接口均需要管理员权限（role = admin）

### 7.1 用户管理

#### 7.1.1 分页查询用户列表

- **URL**: `GET /api/admin/users`
- **认证**: 需要认证（管理员）
- **描述**: 分页查询用户列表，支持关键词搜索

**请求参数** (Query):

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |
| keyword | string | 否 | - | 搜索关键词（用户名/昵称） |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "username": "admin",
        "password": null,
        "nickname": "系统管理员",
        "email": "admin@prs.com",
        "avatar": "https://...",
        "role": "admin",
        "status": 1,
        "interests": "1,2,3",
        "createdAt": "2026-02-07T09:00:00",
        "updatedAt": "2026-02-07T09:00:00"
      }
    ],
    "total": 5,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

#### 7.1.2 切换用户状态

- **URL**: `PUT /api/admin/users/{id}/status`
- **认证**: 需要认证（管理员）
- **描述**: 启用/禁用用户账号

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 用户ID |

**请求参数**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| status | int | 是 | 状态：0=禁用，1=正常 |

**请求示例**:

```json
{
  "status": 0
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 7.2 资源管理

#### 7.2.1 管理员资源列表

- **URL**: `GET /api/admin/resources`
- **认证**: 需要认证（管理员）
- **描述**: 管理员查看所有资源（含所有状态）

**请求参数** (Query):

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |
| keyword | string | 否 | - | 搜索关键词（标题） |
| status | int | 否 | - | 状态过滤：0=隐藏 1=正常 2=待审 |

**成功响应**: 同资源列表分页响应格式

#### 7.2.2 切换资源状态

- **URL**: `PUT /api/admin/resources/{id}/status`
- **认证**: 需要认证（管理员）
- **描述**: 切换资源的发布/隐藏/待审状态

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 资源ID |

**请求参数**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| status | int | 是 | 状态：0=隐藏 1=正常 2=待审 |

**请求示例**:

```json
{
  "status": 1
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 7.3 分类管理

#### 7.3.1 创建分类

- **URL**: `POST /api/admin/categories`
- **认证**: 需要认证（管理员）
- **描述**: 创建新的资源分类

**请求参数**:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | string | 是 | 分类名称 |
| parentId | long | 否 | 父分类ID（0=顶级） |
| icon | string | 否 | 图标名称 |
| sortOrder | int | 否 | 排序序号 |
| status | int | 否 | 状态：0=禁用 1=正常 |

**请求示例**:

```json
{
  "name": "人工智能",
  "parentId": 2,
  "icon": "Cpu",
  "sortOrder": 2,
  "status": 1
}
```

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

#### 7.3.2 更新分类

- **URL**: `PUT /api/admin/categories/{id}`
- **认证**: 需要认证（管理员）
- **描述**: 更新分类信息

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 分类ID |

**请求参数**: 同创建分类

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

#### 7.3.3 删除分类

- **URL**: `DELETE /api/admin/categories/{id}`
- **认证**: 需要认证（管理员）
- **描述**: 删除指定分类（需确保无子分类和关联资源）

**路径参数**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | long | 分类ID |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

### 7.4 仪表盘

#### 7.4.1 获取统计概览

- **URL**: `GET /api/admin/dashboard/stats`
- **认证**: 需要认证（管理员）
- **描述**: 获取系统核心统计数据

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "userCount": 5,
    "resourceCount": 10,
    "todayViews": 20,
    "favoriteCount": 8
  }
}
```

#### 7.4.2 获取趋势数据

- **URL**: `GET /api/admin/dashboard/trends`
- **认证**: 需要认证（管理员）
- **描述**: 获取近7天的数据趋势（新增资源数、浏览量）

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "dates": ["02-07", "02-08", "02-09", "02-10", "02-11", "02-12", "02-13"],
    "resources": [1, 2, 2, 2, 2, 1, 0],
    "views": [2, 4, 3, 4, 3, 3, 1]
  }
}
```

### 7.5 操作日志

#### 7.5.1 分页查询操作日志

- **URL**: `GET /api/admin/logs`
- **认证**: 需要认证（管理员）
- **描述**: 分页查询系统操作日志

**请求参数** (Query):

| 字段 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页数量 |
| keyword | string | 否 | - | 搜索关键词（操作描述/用户名） |

**成功响应**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userId": 1,
        "username": "admin",
        "operation": "创建资源: Spring Boot 3 实战教程",
        "method": "POST /api/resources",
        "params": "{\"title\":\"Spring Boot 3 实战教程\"}",
        "ip": "127.0.0.1",
        "createdAt": "2026-02-07T09:00:00"
      }
    ],
    "total": 5,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

## 附录：数据模型

### User 用户

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| username | varchar(50) | 用户名（唯一） |
| password | varchar(100) | 密码（BCrypt加密，接口不返回） |
| nickname | varchar(50) | 昵称 |
| email | varchar(100) | 邮箱 |
| avatar | varchar(500) | 头像URL |
| role | varchar(20) | 角色：admin/user |
| status | tinyint | 状态：0=禁用 1=正常 |
| interests | varchar(500) | 兴趣分类ID（逗号分隔） |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

### Resource 资源

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| title | varchar(200) | 资源标题 |
| description | text | 资源描述 |
| url | varchar(500) | 资源链接/文件路径 |
| coverImage | varchar(500) | 封面图片URL |
| fileType | varchar(50) | 类型：document/video/link/audio/image |
| fileSize | bigint | 文件大小（字节） |
| categoryId | bigint | 所属分类ID |
| userId | bigint | 上传用户ID |
| viewCount | int | 浏览次数 |
| downloadCount | int | 下载次数 |
| favoriteCount | int | 收藏次数 |
| avgRating | decimal(3,1) | 平均评分 |
| status | tinyint | 状态：0=隐藏 1=正常 2=待审 |
| createdAt | datetime | 创建时间 |
| updatedAt | datetime | 更新时间 |

### Category 分类

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| name | varchar(100) | 分类名称 |
| parentId | bigint | 父分类ID（0=顶级） |
| icon | varchar(50) | 图标名称 |
| sortOrder | int | 排序序号 |
| status | tinyint | 状态：0=禁用 1=正常 |
| createdAt | datetime | 创建时间 |

### Tag 标签

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| name | varchar(50) | 标签名称（唯一） |
| useCount | int | 使用次数 |
| createdAt | datetime | 创建时间 |

### Rating 评分

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| userId | bigint | 用户ID |
| resourceId | bigint | 资源ID |
| score | tinyint | 评分（1-5） |
| comment | varchar(500) | 评价内容 |
| createdAt | datetime | 创建时间 |

---

## 10. 文件上传模块

### 10.1 上传文件

- **URL**: `/api/files/upload`
- **Method**: `POST`
- **认证**: 需要
- **Content-Type**: `multipart/form-data`

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | ✅ | 上传的文件（最大 50MB） |

**响应示例**:

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "filename": "a1b2c3d4e5f6.pdf",
    "url": "/api/files/a1b2c3d4e5f6.pdf"
  }
}
```

### 10.2 下载/预览文件

- **URL**: `/api/files/{filename}`
- **Method**: `GET`
- **认证**: 不需要

**路径参数**:

| 参数 | 类型 | 说明 |
|------|------|------|
| filename | string | 文件名 |

**响应**: 文件二进制流

---

## 11. 资源审核模块

### 11.1 审核通过

- **URL**: `/api/admin/resources/{id}/approve`
- **Method**: `PUT`
- **认证**: 需要（管理员）

### 11.2 审核拒绝

- **URL**: `/api/admin/resources/{id}/reject`
- **Method**: `PUT`
- **认证**: 需要（管理员）

---

### OperationLog 操作日志

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| userId | bigint | 操作用户ID |
| username | varchar(50) | 操作用户名 |
| operation | varchar(200) | 操作描述 |
| method | varchar(200) | 请求方法 |
| params | text | 请求参数 |
| ip | varchar(50) | IP地址 |
| createdAt | datetime | 创建时间 |
