-- -*- coding: utf-8 -*-
-- 个性化资源系统 (PRS) 数据库初始化脚本
-- 字符集: utf8mb4

CREATE DATABASE IF NOT EXISTS prs_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE prs_db;

-- ============================================
-- 建表语句
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    nickname VARCHAR(50) COMMENT '昵称',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(500) COMMENT '头像URL',
    role VARCHAR(20) DEFAULT 'user' COMMENT '角色: admin/user',
    status TINYINT DEFAULT 1 COMMENT '状态: 0=禁用 1=正常',
    interests VARCHAR(500) COMMENT '兴趣分类ID,逗号分隔',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 资源分类表
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID, 0=顶级',
    icon VARCHAR(50) COMMENT '图标名称',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态: 0=禁用 1=正常',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源分类表';

-- 资源表
CREATE TABLE IF NOT EXISTS resources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '资源标题',
    description TEXT COMMENT '资源描述',
    url VARCHAR(500) COMMENT '资源链接/文件路径',
    cover_image VARCHAR(500) COMMENT '封面图片URL',
    file_type VARCHAR(50) COMMENT '类型: document/video/link/audio/image',
    file_size BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    category_id BIGINT COMMENT '所属分类ID',
    user_id BIGINT COMMENT '上传用户ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    download_count INT DEFAULT 0 COMMENT '下载次数',
    favorite_count INT DEFAULT 0 COMMENT '收藏次数',
    avg_rating DECIMAL(3,1) DEFAULT 0.0 COMMENT '平均评分',
    status TINYINT DEFAULT 1 COMMENT '状态: 0=隐藏 1=正常 2=待审',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category_id),
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源表';

-- 标签表
CREATE TABLE IF NOT EXISTS tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE COMMENT '标签名称',
    use_count INT DEFAULT 0 COMMENT '使用次数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签表';

-- 资源-标签关联表
CREATE TABLE IF NOT EXISTS resource_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    resource_id BIGINT NOT NULL COMMENT '资源ID',
    tag_id BIGINT NOT NULL COMMENT '标签ID',
    UNIQUE KEY uk_resource_tag (resource_id, tag_id),
    INDEX idx_tag (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资源标签关联表';

-- 收藏表
CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    resource_id BIGINT NOT NULL COMMENT '资源ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_resource (user_id, resource_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 评分表
CREATE TABLE IF NOT EXISTS ratings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    resource_id BIGINT NOT NULL COMMENT '资源ID',
    score TINYINT NOT NULL COMMENT '评分1-5',
    comment VARCHAR(500) COMMENT '评价内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_resource (user_id, resource_id),
    INDEX idx_resource (resource_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评分表';

-- 浏览历史表
CREATE TABLE IF NOT EXISTS browse_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    resource_id BIGINT NOT NULL COMMENT '资源ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='浏览历史表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(200) COMMENT '操作描述',
    method VARCHAR(200) COMMENT '请求方法',
    params TEXT COMMENT '请求参数',
    ip VARCHAR(50) COMMENT 'IP地址',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================
-- 示例数据 - 测试账号
-- 密码使用BCrypt加密:
--   admin123 → $2a$10$X/Vh5/vycTnmknMtpOCAl.bzXGntyEA2DSncqadiJN7cWir7.VqYS
--   user123  → $2a$10$QXSl.nKg7HdFzM52k8XBVeupX6ySrgIkZE6Vy9DNf3wjmuf2GVzlO
-- ============================================

INSERT INTO users (username, password, nickname, email, avatar, role, status, interests) VALUES
('admin', '$2a$10$X/Vh5/vycTnmknMtpOCAl.bzXGntyEA2DSncqadiJN7cWir7.VqYS', '系统管理员', 'admin@prs.com', 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=100&h=100&fit=crop&crop=face', 'admin', 1, '1,2,3'),
('user', '$2a$10$QXSl.nKg7HdFzM52k8XBVeupX6ySrgIkZE6Vy9DNf3wjmuf2GVzlO', '张三', 'zhangsan@prs.com', 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop&crop=face', 'user', 1, '1,3,5'),
('lisi', '$2a$10$QXSl.nKg7HdFzM52k8XBVeupX6ySrgIkZE6Vy9DNf3wjmuf2GVzlO', '李四', 'lisi@prs.com', 'https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100&h=100&fit=crop&crop=face', 'user', 1, '2,4,6'),
('wangwu', '$2a$10$QXSl.nKg7HdFzM52k8XBVeupX6ySrgIkZE6Vy9DNf3wjmuf2GVzlO', '王五', 'wangwu@prs.com', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100&h=100&fit=crop&crop=face', 'user', 1, '1,5,7'),
('zhaoliu', '$2a$10$QXSl.nKg7HdFzM52k8XBVeupX6ySrgIkZE6Vy9DNf3wjmuf2GVzlO', '赵六', 'zhaoliu@prs.com', 'https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100&h=100&fit=crop&crop=face', 'user', 1, '3,6,8');

-- ============================================
-- 示例数据 - 分类 (2层结构)
-- ============================================

INSERT INTO categories (id, name, parent_id, icon, sort_order, status) VALUES
(1, '编程开发', 0, 'Code', 1, 1),
(2, '数据科学', 0, 'BarChart', 2, 1),
(3, '设计创意', 0, 'Palette', 3, 1),
(4, '学术研究', 0, 'GraduationCap', 4, 1),
(5, 'Java开发', 1, 'Coffee', 1, 1),
(6, 'Python编程', 1, 'Terminal', 2, 1),
(7, '机器学习', 2, 'Brain', 1, 1),
(8, 'UI/UX设计', 3, 'Figma', 1, 1);

-- ============================================
-- 示例数据 - 标签
-- ============================================

INSERT INTO tags (id, name, use_count) VALUES
(1, 'Spring Boot', 3),
(2, 'Vue.js', 2),
(3, 'Python', 3),
(4, '机器学习', 2),
(5, 'MySQL', 2),
(6, '深度学习', 1),
(7, 'Docker', 2),
(8, 'React', 1),
(9, 'JavaScript', 2),
(10, '算法', 2);

-- ============================================
-- 示例数据 - 资源 (10条, 覆盖不同分类和类型)
-- ============================================

INSERT INTO resources (id, title, description, url, cover_image, file_type, file_size, category_id, user_id, view_count, download_count, favorite_count, avg_rating, status, created_at) VALUES
(1, 'Spring Boot 3 实战教程', '从零开始学习Spring Boot 3，涵盖自动配置、数据访问、安全认证、微服务等核心内容。适合有Java基础的开发者。', 'https://spring.io/guides', 'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=400&h=300&fit=crop', 'link', 0, 5, 1, 156, 45, 12, 4.5, 1, DATE_SUB(NOW(), INTERVAL 21 DAY)),
(2, 'Vue 3 组合式API完全指南', '深入理解Vue 3 Composition API，包括ref、reactive、computed、watch等核心概念，配合TypeScript实践。', 'https://vuejs.org/guide/', 'https://images.unsplash.com/photo-1627398242454-45a1465c2479?w=400&h=300&fit=crop', 'link', 0, 5, 2, 203, 67, 18, 4.8, 1, DATE_SUB(NOW(), INTERVAL 18 DAY)),
(3, 'Python数据分析入门到精通', '使用Pandas、NumPy、Matplotlib进行数据处理与可视化，附带实战案例和Jupyter Notebook。', 'https://pandas.pydata.org/docs/', 'https://images.unsplash.com/photo-1526379095098-d400fd0bf935?w=400&h=300&fit=crop', 'document', 15728640, 6, 3, 189, 52, 15, 4.3, 1, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(4, '机器学习算法详解与实现', '系统讲解监督学习、无监督学习和强化学习的经典算法，配有Python代码实现和数学推导。', 'https://scikit-learn.org/', 'https://images.unsplash.com/photo-1555949963-aa79dcee981c?w=400&h=300&fit=crop', 'document', 20971520, 7, 1, 245, 89, 22, 4.7, 1, DATE_SUB(NOW(), INTERVAL 12 DAY)),
(5, 'MySQL高性能优化指南', '涵盖索引优化、查询优化、分库分表、主从复制等MySQL高级特性，助力数据库性能提升。', 'https://dev.mysql.com/doc/', 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=400&h=300&fit=crop', 'document', 8388608, 5, 4, 132, 38, 9, 4.2, 1, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(6, 'Docker容器化部署实践', '学习Docker基础命令、Dockerfile编写、Docker Compose编排，以及生产环境最佳实践。', 'https://docs.docker.com/', 'https://images.unsplash.com/photo-1605745341112-85968b19335b?w=400&h=300&fit=crop', 'video', 524288000, 5, 2, 178, 56, 14, 4.6, 1, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(7, 'UI/UX设计原理与Figma实战', '从设计原理出发，结合Figma工具实操，打造专业级用户界面设计能力。', 'https://www.figma.com/resources/', 'https://images.unsplash.com/photo-1561070791-2526d30994b5?w=400&h=300&fit=crop', 'video', 1073741824, 8, 3, 167, 43, 11, 4.4, 1, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(8, '深度学习与神经网络入门', '使用PyTorch框架从零搭建神经网络，包括CNN、RNN、Transformer等模型架构详解。', 'https://pytorch.org/tutorials/', 'https://images.unsplash.com/photo-1620712943543-bcc4688e7485?w=400&h=300&fit=crop', 'link', 0, 7, 4, 198, 71, 19, 4.6, 1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(9, 'JavaScript ES6+新特性全解', '系统梳理ES6至ES2024的全部新语法特性，包括解构、Promise、async/await、模块化等。', 'https://developer.mozilla.org/zh-CN/docs/Web/JavaScript', 'https://images.unsplash.com/photo-1579468118864-1b9ea3c0db4a?w=400&h=300&fit=crop', 'document', 5242880, 5, 5, 143, 41, 10, 4.1, 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(10, '算法与数据结构进阶指南', '涵盖常见算法思想（贪心、分治、动态规划）和高级数据结构（红黑树、图、堆），LeetCode实战配套。', 'https://leetcode.cn/', 'https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=400&h=300&fit=crop', 'link', 0, 4, 1, 267, 95, 25, 4.9, 1, DATE_SUB(NOW(), INTERVAL 1 DAY));

-- ============================================
-- 示例数据 - 资源标签关联
-- ============================================

INSERT INTO resource_tags (resource_id, tag_id) VALUES
(1, 1), (1, 5),
(2, 2), (2, 9),
(3, 3), (3, 5),
(4, 4), (4, 3),
(5, 5), (5, 1),
(6, 7), (6, 1),
(7, 8), (7, 2),
(8, 6), (8, 3),
(9, 9), (9, 2),
(10, 10), (10, 3);

-- ============================================
-- 示例数据 - 收藏
-- ============================================

INSERT INTO favorites (user_id, resource_id, created_at) VALUES
(2, 1, '2026-02-08 10:00:00'),
(2, 4, '2026-02-09 11:00:00'),
(2, 10, '2026-02-12 12:00:00'),
(3, 2, '2026-02-09 09:00:00'),
(3, 7, '2026-02-10 16:00:00'),
(4, 3, '2026-02-09 15:00:00'),
(4, 6, '2026-02-10 12:00:00'),
(5, 8, '2026-02-11 10:00:00');

-- ============================================
-- 示例数据 - 评分
-- ============================================

INSERT INTO ratings (user_id, resource_id, score, comment, created_at) VALUES
(2, 1, 5, '非常详细的Spring Boot教程，受益匪浅！', '2026-02-08 11:00:00'),
(2, 4, 4, '算法讲解很清晰，代码示例也很实用。', '2026-02-09 12:00:00'),
(3, 2, 5, 'Vue 3的组合式API讲得太棒了！', '2026-02-09 10:00:00'),
(3, 7, 4, 'Figma教程很实用，设计原理部分可以更深入。', '2026-02-10 17:00:00'),
(4, 3, 4, '数据分析入门很好，案例丰富。', '2026-02-09 16:00:00'),
(4, 6, 5, 'Docker入门必看，实践性强。', '2026-02-10 13:00:00'),
(4, 1, 4, 'Spring Boot讲得不错，适合有基础的人。', '2026-02-11 09:00:00'),
(5, 8, 5, '深度学习入门推荐，PyTorch讲解很清楚。', '2026-02-11 11:00:00'),
(5, 10, 5, '算法指南必收藏，LeetCode配套很棒！', '2026-02-12 11:00:00'),
(2, 6, 5, 'Docker容器化讲得很好，部署一步到位。', '2026-02-11 14:00:00'),
(3, 5, 4, 'MySQL优化指南，DBA入门必读。', '2026-02-11 15:00:00'),
(5, 9, 4, 'JS新特性总结得很全面。', '2026-02-12 09:00:00');

-- ============================================
-- 示例数据 - 浏览历史 (近7天 + 今日)
-- ============================================

INSERT INTO browse_history (user_id, resource_id, created_at) VALUES
-- 6天前
(2, 1, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(3, 2, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(4, 3, DATE_SUB(NOW(), INTERVAL 6 DAY)),
-- 5天前
(2, 4, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(3, 5, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(5, 6, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(4, 1, DATE_SUB(NOW(), INTERVAL 5 DAY)),
-- 4天前
(2, 7, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(3, 8, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(4, 9, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(5, 10, DATE_SUB(NOW(), INTERVAL 4 DAY)),
-- 3天前
(2, 10, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(3, 1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(4, 2, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(5, 3, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 6, DATE_SUB(NOW(), INTERVAL 3 DAY)),
-- 2天前
(3, 4, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, 5, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(5, 7, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 9, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 10, DATE_SUB(NOW(), INTERVAL 2 DAY)),
-- 1天前
(4, 8, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, 3, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 6, DATE_SUB(NOW(), INTERVAL 1 DAY)),
-- 今日浏览
(2, 2, NOW()),
(3, 7, NOW()),
(4, 10, NOW()),
(5, 4, NOW()),
(2, 8, NOW()),
(3, 9, NOW()),
(4, 6, NOW()),
(5, 5, NOW());

-- ============================================
-- 示例数据 - 操作日志
-- ============================================

INSERT INTO operation_logs (user_id, username, operation, method, params, ip, created_at) VALUES
(1, 'admin', '创建资源: Spring Boot 3 实战教程', 'POST /api/resources', '{"title":"Spring Boot 3 实战教程"}', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 21 DAY)),
(1, 'admin', '创建分类: 编程开发', 'POST /api/admin/categories', '{"name":"编程开发"}', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 21 DAY)),
(1, 'admin', '更新用户状态: lisi', 'PUT /api/admin/users/3/status', '{"status":1}', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 14 DAY)),
(1, 'admin', '创建资源: 机器学习算法详解与实现', 'POST /api/resources', '{"title":"机器学习算法详解与实现"}', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 12 DAY)),
(1, 'admin', '审核通过资源: Docker容器化部署实践', 'PUT /api/admin/resources/6/approve', '', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(1, 'admin', '审核通过资源: UI/UX设计原理与Figma实战', 'PUT /api/admin/resources/7/approve', '', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 4 DAY)),
(1, 'admin', '更新用户状态: wangwu', 'PUT /api/admin/users/4/status', '{"status":1}', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1, 'admin', '审核通过资源: 算法与数据结构进阶指南', 'PUT /api/admin/resources/10/approve', '', '127.0.0.1', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(1, 'admin', '删除分类: 测试分类', 'DELETE /api/admin/categories/99', '{"id":99}', '127.0.0.1', NOW());
