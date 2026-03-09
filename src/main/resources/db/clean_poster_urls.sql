-- 清理无效的电影海报URL
-- 将所有 example.com 的URL设置为NULL

UPDATE movie 
SET poster_url = NULL 
WHERE poster_url LIKE 'https://example.com/%';

-- 验证清理结果
SELECT COUNT(*) as total_movies,
       SUM(CASE WHEN poster_url IS NULL THEN 1 ELSE 0 END) as movies_without_poster,
       SUM(CASE WHEN poster_url IS NOT NULL THEN 1 ELSE 0 END) as movies_with_poster
FROM movie;