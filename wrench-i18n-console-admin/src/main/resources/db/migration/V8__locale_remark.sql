-- 语言注册新增中文备注字段
ALTER TABLE `i18n_locale`
    ADD COLUMN `remark` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '中文备注，说明这是什么语言' AFTER `display_name`;

-- 已有语言补充中文备注
UPDATE `i18n_locale` SET `remark` = '简体中文' WHERE `locale_tag` = 'zh-CN';
UPDATE `i18n_locale` SET `remark` = '英语（美国）' WHERE `locale_tag` = 'en-US';
UPDATE `i18n_locale` SET `remark` = '繁体中文（台湾）' WHERE `locale_tag` = 'zh-TW';
UPDATE `i18n_locale` SET `remark` = '繁体中文（香港）' WHERE `locale_tag` = 'zh-HK';
UPDATE `i18n_locale` SET `remark` = '英语（英国）' WHERE `locale_tag` = 'en-GB';
UPDATE `i18n_locale` SET `remark` = '日语' WHERE `locale_tag` = 'ja-JP';
UPDATE `i18n_locale` SET `remark` = '韩语' WHERE `locale_tag` = 'ko-KR';
UPDATE `i18n_locale` SET `remark` = '德语' WHERE `locale_tag` = 'de-DE';
UPDATE `i18n_locale` SET `remark` = '法语' WHERE `locale_tag` = 'fr-FR';
UPDATE `i18n_locale` SET `remark` = '西班牙语（西班牙）' WHERE `locale_tag` = 'es-ES';
UPDATE `i18n_locale` SET `remark` = '西班牙语（墨西哥）' WHERE `locale_tag` = 'es-MX';
UPDATE `i18n_locale` SET `remark` = '葡萄牙语（巴西）' WHERE `locale_tag` = 'pt-BR';
UPDATE `i18n_locale` SET `remark` = '俄语' WHERE `locale_tag` = 'ru-RU';
UPDATE `i18n_locale` SET `remark` = '意大利语' WHERE `locale_tag` = 'it-IT';
UPDATE `i18n_locale` SET `remark` = '荷兰语' WHERE `locale_tag` = 'nl-NL';
UPDATE `i18n_locale` SET `remark` = '波兰语' WHERE `locale_tag` = 'pl-PL';
UPDATE `i18n_locale` SET `remark` = '土耳其语' WHERE `locale_tag` = 'tr-TR';
UPDATE `i18n_locale` SET `remark` = '越南语' WHERE `locale_tag` = 'vi-VN';
UPDATE `i18n_locale` SET `remark` = '泰语' WHERE `locale_tag` = 'th-TH';
UPDATE `i18n_locale` SET `remark` = '印尼语' WHERE `locale_tag` = 'id-ID';
UPDATE `i18n_locale` SET `remark` = '马来语' WHERE `locale_tag` = 'ms-MY';
UPDATE `i18n_locale` SET `remark` = '印地语' WHERE `locale_tag` = 'hi-IN';
UPDATE `i18n_locale` SET `remark` = '阿拉伯语' WHERE `locale_tag` = 'ar-SA';
UPDATE `i18n_locale` SET `remark` = '希伯来语' WHERE `locale_tag` = 'he-IL';
UPDATE `i18n_locale` SET `remark` = '波斯语' WHERE `locale_tag` = 'fa-IR';
UPDATE `i18n_locale` SET `remark` = '乌克兰语' WHERE `locale_tag` = 'uk-UA';
UPDATE `i18n_locale` SET `remark` = '捷克语' WHERE `locale_tag` = 'cs-CZ';
UPDATE `i18n_locale` SET `remark` = '瑞典语' WHERE `locale_tag` = 'sv-SE';
UPDATE `i18n_locale` SET `remark` = '丹麦语' WHERE `locale_tag` = 'da-DK';
UPDATE `i18n_locale` SET `remark` = '芬兰语' WHERE `locale_tag` = 'fi-FI';
UPDATE `i18n_locale` SET `remark` = '挪威语（书面）' WHERE `locale_tag` = 'nb-NO';
UPDATE `i18n_locale` SET `remark` = '希腊语' WHERE `locale_tag` = 'el-GR';
UPDATE `i18n_locale` SET `remark` = '匈牙利语' WHERE `locale_tag` = 'hu-HU';
UPDATE `i18n_locale` SET `remark` = '罗马尼亚语' WHERE `locale_tag` = 'ro-RO';
