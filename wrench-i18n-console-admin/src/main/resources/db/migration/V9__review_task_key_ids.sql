-- V9：审校任务关联待审校词条 ID（逗号分隔），用于勾选具体译文并计算审校进度
ALTER TABLE `i18n_review_task`
    ADD COLUMN `key_ids` TEXT NULL COMMENT '关联待审校的词条 ID 列表，逗号分隔' AFTER `note`;
