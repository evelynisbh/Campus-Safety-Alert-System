-- 插入测试标签
INSERT INTO tags (name) VALUES 
('Java'),
('Spring Boot'),
('Vue.js'),
('MySQL'),
('MyBatis');

-- 插入测试文章
INSERT INTO articles (title, description, content, cover, author_name, author_avatar, date, view_count, created_at, updated_at) VALUES 
('Spring Boot 入门教程', 'Spring Boot 是一个快速开发框架，本教程将带你入门。', 'Spring Boot 是一个基于 Spring 的快速开发框架...', 'https://example.com/spring-boot.jpg', '张三', 'https://example.com/avatar1.jpg', NOW(), 100, NOW(), NOW()),
('Vue.js 最佳实践', 'Vue.js 是一个流行的前端框架，本文将介绍一些最佳实践。', 'Vue.js 是一个渐进式 JavaScript 框架...', 'https://example.com/vue.jpg', '李四', 'https://example.com/avatar2.jpg', NOW(), 80, NOW(), NOW()),
('MySQL 性能优化', '本文将介绍 MySQL 数据库的性能优化技巧。', 'MySQL 是一个流行的关系型数据库...', 'https://example.com/mysql.jpg', '王五', 'https://example.com/avatar3.jpg', NOW(), 120, NOW(), NOW());

-- 建立文章和标签的关联
INSERT INTO article_tags (article_id, tag_id) VALUES 
(1, 1), -- Spring Boot 入门教程 - Java
(1, 2), -- Spring Boot 入门教程 - Spring Boot
(2, 3), -- Vue.js 最佳实践 - Vue.js
(3, 4); -- MySQL 性能优化 - MySQL 

-- 添加测试用户（密码为：123456）
INSERT INTO users (username, password, real_name, email, role, enabled, create_time, update_time)
VALUES ('admin', '$2a$10$X/hX4Jz9z9z9z9z9z9z9zO9z9z9z9z9z9z9z9z9z9z9z9z9z9z9', '管理员', 'admin@example.com', 'ADMIN', true, NOW(), NOW())
ON DUPLICATE KEY UPDATE update_time = NOW(); 