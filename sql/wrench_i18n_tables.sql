SET NAMES utf8mb4;

-- ============================================================
-- Wrench i18n 控制面表结构（在已选数据库内执行，不切换库）
-- 来源：wrench-i18n/docs/sql/schema.sql
-- ============================================================
-- ============================================================

-- 1. 语言注册
CREATE TABLE IF NOT EXISTS `i18n_locale`
(
    `locale_tag`     VARCHAR(35)  NOT NULL COMMENT 'BCP 47 规范标签，如 zh-CN / en-US',
    `alias_codes`    VARCHAR(255) NOT NULL DEFAULT '' COMMENT '逗号分隔别名，如 CN,zh-Hans-CN',
    `fallback`       VARCHAR(35)  NULL COMMENT '显式回退父级；空表示走通用裁剪回退',
    `direction`      VARCHAR(3)   NOT NULL DEFAULT 'ltr' COMMENT '文字方向：ltr / rtl',
    `enabled`        TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用：1=启用，0=停用',
    `display_name`   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '语言显示名',
    `sort`           INT          NOT NULL DEFAULT 0 COMMENT '排序号，越小越靠前',
    `create_time`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `update_time`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`locale_tag`)
) ENGINE = InnoDB COMMENT = '语言注册表';

-- 2. 命名空间
CREATE TABLE IF NOT EXISTS `i18n_namespace`
(
    `namespace`               VARCHAR(64)  NOT NULL COMMENT '命名空间标识',
    `app_channel`             VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '所属渠道，如 web / app',
    `missing_policy`          VARCHAR(16)  NOT NULL DEFAULT 'DEFAULT_LOCALE' COMMENT '缺词策略：DEFAULT_LOCALE / EMPTY / READABLE_KEY',
    `embedded_marker_enabled` TINYINT      NOT NULL DEFAULT 0 COMMENT '是否允许字符串内嵌入标记：1=允许，0=仅整值标记',
    `description`             VARCHAR(255) NOT NULL DEFAULT '' COMMENT '说明',
    `enabled`                 TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用：1=启用，0=停用',
    `create_time`             DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `update_time`             DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`namespace`)
) ENGINE = InnoDB COMMENT = '命名空间（场景分组）';

-- 3. 词条定义
CREATE TABLE IF NOT EXISTS `i18n_key`
(
    `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `namespace`       VARCHAR(64)  NOT NULL COMMENT '所属命名空间',
    `module`          VARCHAR(64)  NOT NULL COMMENT '模块名，分桶依据',
    `name`            VARCHAR(64)  NOT NULL COMMENT '词条名',
    `full_key`        VARCHAR(200) NOT NULL COMMENT '完整 key：namespace.module.name',
    `key_type`        VARCHAR(16)  NOT NULL DEFAULT 'UI' COMMENT '词条类型：UI / ERROR / CONTENT_META',
    `description`     VARCHAR(255) NOT NULL DEFAULT '' COMMENT '说明',
    `context`         VARCHAR(255) NOT NULL DEFAULT '' COMMENT '使用场景说明，供译者参考',
    `placeholder_sig` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '参数签名，如 n:NUMBER,g:SELECT',
    `max_length`      INT          NOT NULL DEFAULT 0 COMMENT '译文最大长度（0 不限制）',
    `lifecycle`       VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE' COMMENT '生命周期：ACTIVE / DEPRECATED',
    `row_version`     INT          NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `created_by`      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time`     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `updated_by`      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '最后修改人',
    `update_time`     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_key_full_key` (`full_key`),
    KEY `idx_key_namespace` (`namespace`)
) ENGINE = InnoDB COMMENT = '词条定义';

-- 4. 译文
CREATE TABLE IF NOT EXISTS `i18n_translation`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `key_id`      BIGINT       NOT NULL COMMENT '词条 id',
    `locale`      VARCHAR(35)  NOT NULL COMMENT '语言标签',
    `channel`     VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '渠道，空表示通用',
    `tenant`      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '租户，空表示通用',
    `value`       TEXT         NOT NULL COMMENT '译文模板',
    `format`      VARCHAR(8)   NOT NULL DEFAULT 'PLAIN' COMMENT '模板格式：PLAIN / ICU',
    `status`      VARCHAR(16)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT / REVIEWED',
    `source`      VARCHAR(16)  NOT NULL DEFAULT 'HUMAN' COMMENT '来源：HUMAN / MT / IMPORT',
    `updated_by`  VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '最后修改人',
    `create_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `update_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_translation_key_locale` (`key_id`, `locale`, `channel`, `tenant`),
    KEY `idx_translation_locale` (`locale`)
) ENGINE = InnoDB COMMENT = '译文（key × locale 独立行）';

-- 5. 规则
CREATE TABLE IF NOT EXISTS `i18n_rule`
(
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `scope`          VARCHAR(64)  NOT NULL DEFAULT 'default' COMMENT '作用域，默认 default',
    `priority`       INT          NOT NULL DEFAULT 100 COMMENT '优先级，升序，先命中先生效',
    `enabled`        TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用：1=启用，0=停用',
    `name`           VARCHAR(128) NOT NULL DEFAULT '' COMMENT '规则名',
    `condition_json` JSON         NOT NULL COMMENT '匹配条件 JSON',
    `action_json`    JSON         NOT NULL COMMENT '动作配置 JSON',
    `remark`         VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    `row_version`    INT          NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `updated_by`     VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '最后修改人',
    `create_time`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `update_time`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_rule_scope_priority` (`scope`, `priority`)
) ENGINE = InnoDB COMMENT = '转换规则';

-- 6. 映射集
CREATE TABLE IF NOT EXISTS `i18n_mapping_set`
(
    `id`                VARCHAR(64)  NOT NULL COMMENT '映射集标识',
    `namespace`         VARCHAR(64)  NOT NULL COMMENT '所属命名空间',
    `match_whole_value` TINYINT      NOT NULL DEFAULT 0 COMMENT '匹配方式：0=按字段选择器作用，1=整值匹配',
    `enabled`           TINYINT      NOT NULL DEFAULT 1 COMMENT '是否启用：1=启用，0=停用',
    `description`       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '说明',
    `row_version`       INT          NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `updated_by`        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '最后修改人',
    `create_time`       DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `update_time`       DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '映射集';

-- 7. 映射条目
CREATE TABLE IF NOT EXISTS `i18n_mapping_entry`
(
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `set_id`       VARCHAR(64)   NOT NULL COMMENT '所属映射集 id',
    `source_value` VARCHAR(255)  NOT NULL COMMENT '源值（精确匹配）',
    `locale`       VARCHAR(35)   NOT NULL COMMENT '语言标签',
    `target_value` VARCHAR(1024) NOT NULL COMMENT '目标译文',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_mapping_source_locale` (`set_id`, `source_value`, `locale`)
) ENGINE = InnoDB COMMENT = '映射条目（精确值）';

-- 8. 发布版本（不可变）
CREATE TABLE IF NOT EXISTS `i18n_release`
(
    `version`           BIGINT       NOT NULL COMMENT '单调递增版本号',
    `status`            VARCHAR(16)  NOT NULL COMMENT '状态：BUILDING / READY / FAILED',
    `manifest_checksum` VARCHAR(80)  NOT NULL DEFAULT '' COMMENT 'manifest 校验和（sha256）',
    `shard_count`       INT          NOT NULL DEFAULT 0 COMMENT '分片数',
    `key_count`         INT          NOT NULL DEFAULT 0 COMMENT '词条数',
    `summary_json`      JSON         NULL COMMENT '发布摘要 JSON',
    `created_by`        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '发布人',
    `create_time`       DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    `note`              VARCHAR(500) NOT NULL DEFAULT '' COMMENT '发布备注',
    PRIMARY KEY (`version`)
) ENGINE = InnoDB COMMENT = '发布版本';

-- 9. 发布分片明细
CREATE TABLE IF NOT EXISTS `i18n_release_shard`
(
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    `version`    BIGINT      NOT NULL COMMENT '所属发布版本',
    `namespace`  VARCHAR(64) NOT NULL COMMENT '命名空间',
    `locale`     VARCHAR(35) NOT NULL COMMENT '语言标签',
    `bucket`     INT         NOT NULL COMMENT '分桶编号',
    `sha256`     VARCHAR(80) NOT NULL COMMENT '产物 sha256（64 位十六进制）',
    `key_count`  INT         NOT NULL DEFAULT 0 COMMENT '分片词条数',
    `size_bytes` BIGINT      NOT NULL DEFAULT 0 COMMENT '分片压缩后字节数',
    PRIMARY KEY (`id`),
    KEY `idx_shard_version` (`version`)
) ENGINE = InnoDB COMMENT = '发布分片明细';

-- 10. 生效指针（单行 CAS）
CREATE TABLE IF NOT EXISTS `i18n_active_pointer`
(
    `scope`              VARCHAR(64) NOT NULL DEFAULT 'default' COMMENT '作用域，默认 default',
    `active_version`     BIGINT      NOT NULL DEFAULT 0 COMMENT '当前生效版本，0 表示尚无可用快照',
    `previous_version`   BIGINT      NULL COMMENT '上一个生效版本，用于回滚',
    `emergency_disabled` TINYINT     NOT NULL DEFAULT 0 COMMENT '应急总闸：1=数据面按默认语言（en-US）渲染，不返回原始标记',
    `row_version`        INT         NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
    `updated_by`         VARCHAR(64) NOT NULL DEFAULT '' COMMENT '最后修改人',
    `update_time`        DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (`scope`)
) ENGINE = InnoDB COMMENT = '生效版本指针';

-- 11. 审计
CREATE TABLE IF NOT EXISTS `i18n_audit_log`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `target_type` VARCHAR(32)  NOT NULL COMMENT '对象类型',
    `target_id`   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '对象 id',
    `action`      VARCHAR(32)  NOT NULL COMMENT '动作',
    `before_json` JSON         NULL COMMENT '变更前快照 JSON',
    `after_json`  JSON         NULL COMMENT '变更后快照 JSON',
    `operator`    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '操作人',
    `trace_id`    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '链路 id',
    `create_time` DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_audit_target` (`target_type`, `target_id`),
    KEY `idx_audit_time` (`create_time`)
) ENGINE = InnoDB COMMENT = '审计日志';

-- 12. 线上缺失词条统计
CREATE TABLE IF NOT EXISTS `i18n_missing_key_stat`
(
    `namespace`     VARCHAR(64)  NOT NULL COMMENT '命名空间',
    `key_name`      VARCHAR(191) NOT NULL COMMENT '词条完整 key',
    `locale`        VARCHAR(32)  NOT NULL COMMENT '请求语言',
    `missing_count` BIGINT       NOT NULL DEFAULT 0 COMMENT '累计缺失次数',
    `first_seen`    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '首次出现时间',
    `last_seen`     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '最近出现时间',
    PRIMARY KEY (`namespace`, `key_name`, `locale`),
    KEY `idx_missing_count` (`missing_count`)
) ENGINE = InnoDB COMMENT = '线上缺失词条统计';

-- 13. 转换模拟调试样例
CREATE TABLE IF NOT EXISTS `i18n_simulate_sample`
(
    `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`                VARCHAR(100) NOT NULL COMMENT '样例名称',
    `route`               VARCHAR(255) NOT NULL DEFAULT '' COMMENT '模拟路由',
    `content_type`        VARCHAR(128) NOT NULL DEFAULT 'application/json' COMMENT '响应内容类型',
    `locale`              VARCHAR(32)  NULL COMMENT '显式语言',
    `accept_language`     VARCHAR(128) NULL COMMENT 'Accept-Language',
    `user_locale`         VARCHAR(32)  NULL COMMENT '用户偏好语言',
    `cookie_locale`       VARCHAR(32)  NULL COMMENT 'Cookie 语言',
    `route_default_locale` VARCHAR(32) NULL COMMENT '路由默认语言',
    `opt_out`             TINYINT      NOT NULL DEFAULT 0 COMMENT '是否跳过转换',
    `body`                MEDIUMTEXT   NOT NULL COMMENT '示例响应体',
    `created_by`          VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建人',
    `create_time`         DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB COMMENT = '转换模拟调试样例';

-- ============================================================
-- 初始化数据
-- ============================================================
INSERT IGNORE INTO `i18n_locale` (`locale_tag`, `alias_codes`, `fallback`, `direction`, `enabled`, `display_name`, `sort`)
VALUES ('zh-CN', 'CN,zh-Hans-CN,zh', NULL, 'ltr', 1, '简体中文', 1),
       ('en-US', 'US,en', NULL, 'ltr', 1, 'English', 2);

INSERT IGNORE INTO `i18n_namespace` (`namespace`, `app_channel`, `missing_policy`, `embedded_marker_enabled`, `description`)
VALUES ('default', '', 'DEFAULT_LOCALE', 0, '默认命名空间'),
       ('web', 'web', 'DEFAULT_LOCALE', 1, 'Web 前端文案'),
       ('err', '', 'DEFAULT_LOCALE', 0, '错误消息');

INSERT IGNORE INTO `i18n_active_pointer` (`scope`, `active_version`, `previous_version`, `emergency_disabled`, `row_version`, `updated_by`)
VALUES ('default', 0, NULL, 0, 0, 'system');
