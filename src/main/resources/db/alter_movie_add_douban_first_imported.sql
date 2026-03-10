USE `rc_movie`;

-- 为电影表增加豆瓣ID和首导入时间字段（如果尚未存在）
ALTER TABLE `movie`
  ADD COLUMN IF NOT EXISTS `douban_id` VARCHAR(50) DEFAULT NULL COMMENT '豆瓣电影ID',
  ADD COLUMN IF NOT EXISTS `first_imported_at` DATETIME DEFAULT NULL COMMENT '首次导入时间';

-- 为豆瓣ID增加唯一索引，避免重复插入同一部电影
ALTER TABLE `movie`
  ADD UNIQUE KEY IF NOT EXISTS `uk_douban_id` (`douban_id`);

-- 初始化首导入时间：对已有的爬虫数据，用 imported_at 回填 first_imported_at
UPDATE `movie`
SET first_imported_at = imported_at
WHERE source = 'crawler'
  AND first_imported_at IS NULL;

