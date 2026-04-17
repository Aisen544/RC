USE `rc_movie`;

-- user 软删字段增量迁移（存量库执行）
ALTER TABLE `user`
ADD COLUMN IF NOT EXISTS `deleted_at` DATETIME DEFAULT NULL COMMENT '删除时间（软删）';

ALTER TABLE `user`
ADD COLUMN IF NOT EXISTS `deleted_by` INT DEFAULT NULL COMMENT '删除操作者ID（管理员）';

