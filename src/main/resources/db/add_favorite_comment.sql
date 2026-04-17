-- ================================================
-- 收藏表、评论表（在 schema 已存在前提下执行）
-- ================================================
USE `rc_movie`;

-- 收藏表
CREATE TABLE IF NOT EXISTS `user_favorite` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` INT NOT NULL COMMENT '用户ID',
  `movie_id` INT NOT NULL COMMENT '电影ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）',
  `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（管理员）',
  UNIQUE KEY `uk_user_movie` (`user_id`, `movie_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_movie_id` (`movie_id`),
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_favorite_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';

-- 评论表
CREATE TABLE IF NOT EXISTS `movie_comment` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
  `user_id` INT NOT NULL COMMENT '用户ID',
  `movie_id` INT NOT NULL COMMENT '电影ID',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）',
  `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（用户/管理员）',
  INDEX `idx_movie_id` (`movie_id`),
  INDEX `idx_user_id` (`user_id`),
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_comment_movie` FOREIGN KEY (`movie_id`) REFERENCES `movie` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影评论表';
