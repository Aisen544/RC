-- ================================================
-- 数据库索引优化脚本
-- 版本: v1.0
-- 创建时间: 2026-01-16
-- ================================================

USE `rc_movie`;

-- ================================================
-- movie 表索引
-- ================================================

-- 评分和评分数量索引（用于热门电影查询）
CREATE INDEX idx_movie_rating_count ON movie(rating DESC, rating_count DESC);

-- 上映日期索引（用于最新电影查询）
CREATE INDEX idx_movie_release_date ON movie(release_date DESC);

-- 数据来源和导入时间索引（用于新片查询）
CREATE INDEX idx_movie_source_imported ON movie(source, imported_at DESC);

-- 标题索引（用于搜索）
CREATE INDEX idx_movie_title ON movie(title);

-- ================================================
-- rating 表索引
-- ================================================

-- 用户ID索引（用于查询用户的所有评分）
CREATE INDEX idx_rating_user_id ON rating(user_id);

-- 电影ID索引（用于查询电影的所有评分）
CREATE INDEX idx_rating_movie_id ON rating(movie_id);

-- 用户和电影联合索引（用于查询用户对某部电影的评分）
CREATE INDEX idx_rating_user_movie ON rating(user_id, movie_id);

-- 评分索引（用于统计）
CREATE INDEX idx_rating_value ON rating(rating);

-- 时间戳索引
CREATE INDEX idx_rating_timestamp ON rating(timestamp);

-- ================================================
-- 关联表索引
-- ================================================

-- 电影导演关联表索引
CREATE INDEX idx_movie_director_movie_id ON movie_director(movie_id);
CREATE INDEX idx_movie_director_director_id ON movie_director(director_id);

-- 电影演员关联表索引
CREATE INDEX idx_movie_actor_movie_id ON movie_actor(movie_id);
CREATE INDEX idx_movie_actor_actor_id ON movie_actor(actor_id);

-- 电影类型关联表索引
CREATE INDEX idx_movie_genre_movie_id ON movie_genre(movie_id);
CREATE INDEX idx_movie_genre_genre_id ON movie_genre(genre_id);

-- ================================================
-- user 表索引
-- ================================================

-- 用户名索引（用于登录和注册）
CREATE INDEX idx_user_username ON user(username);

-- 邮箱索引（用于注册）
CREATE INDEX idx_user_email ON user(email);

-- ================================================
-- director 表索引
-- ================================================

-- 导演名索引
CREATE INDEX idx_director_name ON director(name);

-- ================================================
-- actor 表索引
-- ================================================

-- 演员名索引
CREATE INDEX idx_actor_name ON actor(name);

-- ================================================
-- genre 表索引
-- ================================================

-- 类型名索引
CREATE INDEX idx_genre_name ON genre(name);

-- ================================================
-- 完成
-- ================================================
-- 索引创建完成！
-- ================================================