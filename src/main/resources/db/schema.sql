-- ================================================
-- 智能电影推荐系统 - 数据库建表脚本
-- 版本: v1.0
-- 创建时间: 2026-01-14
-- ================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS `rc_movie` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `rc_movie`;

-- ================================================
-- 1. 用户表
-- ================================================
CREATE TABLE IF NOT EXISTS `user` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码（加密）',
  `email` VARCHAR(100) UNIQUE COMMENT '邮箱',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色（ADMIN/USER）',
  `is_disabled` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否禁用（0启用/1禁用）',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）',
  `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（管理员）',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_username` (`username`),
  INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ================================================
-- 2. 电影表
-- ================================================
CREATE TABLE IF NOT EXISTS `movie` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '电影ID',
  `title` VARCHAR(255) NOT NULL COMMENT '电影标题',
  `douban_id` VARCHAR(50) DEFAULT NULL COMMENT '豆瓣电影ID',
  `release_date` DATE COMMENT '上映日期',
  `runtime` INT COMMENT '时长（分钟）',
  `rating` DECIMAL(3,1) COMMENT '平均评分',
  `rating_count` INT DEFAULT 0 COMMENT '评分人数',
  `poster_url` VARCHAR(255) COMMENT '海报URL',
  `overview` TEXT COMMENT '电影简介',
  `source` VARCHAR(20) DEFAULT 'movielens' COMMENT '数据来源（movielens/crawler）',
  `imported_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '导入时间（最后同步时间）',
  `first_imported_at` DATETIME DEFAULT NULL COMMENT '首次导入时间',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX `idx_title` (`title`),
  INDEX `idx_release_date` (`release_date`),
  INDEX `idx_rating` (`rating`),
  INDEX `idx_source` (`source`),
  UNIQUE KEY `uk_douban_id` (`douban_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影表';

-- ================================================
-- 3. 评分表
-- ================================================
CREATE TABLE IF NOT EXISTS `rating` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评分ID',
  `user_id` INT NOT NULL COMMENT '用户ID',
  `movie_id` INT NOT NULL COMMENT '电影ID',
  `rating` DECIMAL(2,1) NOT NULL COMMENT '评分（0.5-5.0）',
  `timestamp` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评分时间',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）',
  `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（管理员）',
  UNIQUE KEY `uk_user_movie` (`user_id`, `movie_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_movie_id` (`movie_id`),
  INDEX `idx_rating` (`rating`),
  CONSTRAINT `fk_rating_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_rating_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评分表';

-- ================================================
-- 4. 电影类型表
-- ================================================
CREATE TABLE IF NOT EXISTS `genre` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '类型ID',
  `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '类型名称',
  `description` VARCHAR(255) COMMENT '类型描述',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）',
  `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（管理员）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影类型表';

-- ================================================
-- 5. 电影类型关联表
-- ================================================
CREATE TABLE IF NOT EXISTS `movie_genre` (
  `movie_id` INT NOT NULL COMMENT '电影ID',
  `genre_id` INT NOT NULL COMMENT '类型ID',
  PRIMARY KEY (`movie_id`, `genre_id`),
  INDEX `idx_genre_id` (`genre_id`),
  CONSTRAINT `fk_movie_genre_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_movie_genre_genre` FOREIGN KEY (`genre_id`) REFERENCES `genre` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影类型关联表';

-- ================================================
-- 6. 导演表
-- ================================================
CREATE TABLE IF NOT EXISTS `director` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '导演ID',
  `name` VARCHAR(100) NOT NULL COMMENT '导演姓名',
  `birth_date` DATE COMMENT '出生日期',
  `nationality` VARCHAR(50) COMMENT '国籍',
  `bio` TEXT COMMENT '简介',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）',
  `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（管理员）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导演表';

-- ================================================
-- 7. 演员表
-- ================================================
CREATE TABLE IF NOT EXISTS `actor` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '演员ID',
  `name` VARCHAR(100) NOT NULL COMMENT '演员姓名',
  `birth_date` DATE COMMENT '出生日期',
  `nationality` VARCHAR(50) COMMENT '国籍',
  `gender` VARCHAR(10) COMMENT '性别',
  `bio` TEXT COMMENT '简介',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）',
  `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（管理员）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='演员表';

-- ================================================
-- 8. 电影导演关联表
-- ================================================
CREATE TABLE IF NOT EXISTS `movie_director` (
  `movie_id` INT NOT NULL COMMENT '电影ID',
  `director_id` INT NOT NULL COMMENT '导演ID',
  `order` INT DEFAULT 0 COMMENT '排序（多位导演时）',
  PRIMARY KEY (`movie_id`, `director_id`),
  INDEX `idx_director_id` (`director_id`),
  CONSTRAINT `fk_movie_director_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_movie_director_director` FOREIGN KEY (`director_id`) REFERENCES `director` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影导演关联表';

-- ================================================
-- 9. 电影演员关联表
-- ================================================
CREATE TABLE IF NOT EXISTS `movie_actor` (
  `movie_id` INT NOT NULL COMMENT '电影ID',
  `actor_id` INT NOT NULL COMMENT '演员ID',
  `character_name` VARCHAR(100) COMMENT '角色名称',
  `order` INT DEFAULT 0 COMMENT '排序（主演顺序）',
  PRIMARY KEY (`movie_id`, `actor_id`),
  INDEX `idx_actor_id` (`actor_id`),
  CONSTRAINT `fk_movie_actor_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_movie_actor_actor` FOREIGN KEY (`actor_id`) REFERENCES `actor` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影演员关联表';

-- ================================================
-- 初始化数据：电影类型
-- ================================================
INSERT INTO `genre` (`name`, `description`) VALUES
('Action', '动作片'),
('Adventure', '冒险片'),
('Animation', '动画片'),
('Children', '儿童片'),
('Comedy', '喜剧片'),
('Crime', '犯罪片'),
('Documentary', '纪录片'),
('Drama', '剧情片'),
('Fantasy', '奇幻片'),
('Film-Noir', '黑色电影'),
('Horror', '恐怖片'),
('Musical', '音乐片'),
('Mystery', '悬疑片'),
('Romance', '爱情片'),
('Sci-Fi', '科幻片'),
('Thriller', '惊悚片'),
('War', '战争片'),
('Western', '西部片');

-- ================================================
-- 完成
-- ================================================
-- 表结构创建完成！
-- 下一步：导入 MovieLens 数据集
-- ================================================

-- ================================================
-- 10. 管理员审计日志表
-- ================================================
CREATE TABLE IF NOT EXISTS `admin_audit_log` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '审计日志ID',
  `admin_user_id` INT NOT NULL COMMENT '管理员用户ID',
  `action` VARCHAR(50) NOT NULL COMMENT '动作类型，例如 DELETE_COMMENT / DISABLE_USER / RESET_PASSWORD',
  `target_type` VARCHAR(50) NOT NULL COMMENT '目标类型，例如 COMMENT / USER / MOVIE',
  `target_id` BIGINT COMMENT '目标ID',
  `metadata` TEXT COMMENT '元数据（JSON字符串）',
  `ip` VARCHAR(64) COMMENT '请求来源IP',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX `idx_admin_user_id` (`admin_user_id`),
  INDEX `idx_action` (`action`),
  INDEX `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员审计日志表';