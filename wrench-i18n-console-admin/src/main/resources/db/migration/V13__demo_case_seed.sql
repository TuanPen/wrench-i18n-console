SET NAMES utf8mb4;

-- V13：演示案例初始化数据（首页展示页面 + 接口展示页面）
-- 首页配置：命名空间 home（正常文案）+ home_error（错误提示）
-- 订单详情：命名空间 order（正常文案）+ order_error（错误提示）
-- 规则：home-api（/api/home/** -> home,home_error）、order-api（/api/order/** -> order,order_error）

-- 1. 语言注册（34 种语言）
INSERT INTO `i18n_locale` (`locale_tag`, `alias_codes`, `fallback`, `direction`, `enabled`, `display_name`, `remark`, `sort`)
VALUES
  ('zh-CN', 'CN,zh-Hans-CN,zh', NULL, 'ltr', 1, '简体中文', '简体中文', 1),
  ('en-US', 'US,en', NULL, 'ltr', 1, 'English', '英语（美国）', 2),
  ('zh-TW', 'TW,zh-Hant-TW,zh-Hant', 'zh-CN', 'ltr', 1, '繁體中文', '繁体中文（台湾）', 3),
  ('zh-HK', 'HK,zh-Hant-HK', 'zh-TW', 'ltr', 1, '繁體中文（香港）', '繁体中文（香港）', 4),
  ('en-GB', 'GB', 'en-US', 'ltr', 1, 'English (UK)', '英语（英国）', 5),
  ('ja-JP', 'JP,ja', 'en-US', 'ltr', 1, '日本語', '日语', 6),
  ('ko-KR', 'KR,ko', 'en-US', 'ltr', 1, '한국어', '韩语', 7),
  ('de-DE', 'de', 'en-US', 'ltr', 1, 'Deutsch', '德语', 8),
  ('fr-FR', 'fr', 'en-US', 'ltr', 1, 'Français', '法语', 9),
  ('es-ES', 'es', 'en-US', 'ltr', 1, 'Español', '西班牙语（西班牙）', 10),
  ('es-MX', 'MX', 'es-ES', 'ltr', 1, 'Español (México)', '西班牙语（墨西哥）', 11),
  ('pt-BR', 'BR,pt', 'en-US', 'ltr', 1, 'Português (Brasil)', '葡萄牙语（巴西）', 12),
  ('ru-RU', 'ru', 'en-US', 'ltr', 1, 'Русский', '俄语', 13),
  ('it-IT', 'it', 'en-US', 'ltr', 1, 'Italiano', '意大利语', 14),
  ('nl-NL', 'nl', 'en-US', 'ltr', 1, 'Nederlands', '荷兰语', 15),
  ('pl-PL', 'pl', 'en-US', 'ltr', 1, 'Polski', '波兰语', 16),
  ('tr-TR', 'tr', 'en-US', 'ltr', 1, 'Türkçe', '土耳其语', 17),
  ('vi-VN', 'VN,vi', 'en-US', 'ltr', 1, 'Tiếng Việt', '越南语', 18),
  ('th-TH', 'TH', 'en-US', 'ltr', 1, 'ไทย', '泰语', 19),
  ('id-ID', 'id', 'en-US', 'ltr', 1, 'Bahasa Indonesia', '印尼语', 20),
  ('ms-MY', 'MY,ms', 'en-US', 'ltr', 1, 'Bahasa Melayu', '马来语', 21),
  ('hi-IN', 'IN,hi', 'en-US', 'ltr', 1, 'हिन्दी', '印地语', 22),
  ('ar-SA', 'SA,ar', 'en-US', 'rtl', 1, 'العربية', '阿拉伯语', 23),
  ('he-IL', 'IL,he', 'en-US', 'rtl', 1, 'עברית', '希伯来语', 24),
  ('fa-IR', 'IR,fa', 'en-US', 'rtl', 1, 'فارسی', '波斯语', 25),
  ('uk-UA', 'UA,uk', 'en-US', 'ltr', 1, 'Українська', '乌克兰语', 26),
  ('cs-CZ', 'CZ,cs', 'en-US', 'ltr', 1, 'Čeština', '捷克语', 27),
  ('sv-SE', 'SE,sv', 'en-US', 'ltr', 1, 'Svenska', '瑞典语', 28),
  ('da-DK', 'DK,da', 'en-US', 'ltr', 1, 'Dansk', '丹麦语', 29),
  ('fi-FI', 'fi', 'en-US', 'ltr', 1, 'Suomi', '芬兰语', 30),
  ('nb-NO', 'NO,nb', 'en-US', 'ltr', 1, 'Norsk bokmål', '挪威语（书面）', 31),
  ('el-GR', 'GR,el', 'en-US', 'ltr', 1, 'Ελληνικά', '希腊语', 32),
  ('hu-HU', 'hu', 'en-US', 'ltr', 1, 'Magyar', '匈牙利语', 33),
  ('ro-RO', 'ro', 'en-US', 'ltr', 1, 'Română', '罗马尼亚语', 34)
ON DUPLICATE KEY UPDATE `alias_codes` = VALUES(`alias_codes`), `fallback` = VALUES(`fallback`), `direction` = VALUES(`direction`),
  `enabled` = VALUES(`enabled`), `display_name` = VALUES(`display_name`), `remark` = VALUES(`remark`), `sort` = VALUES(`sort`);

-- 2. 命名空间：模块命名空间 + 对应的错误命名空间（移除基线中未使用的 web/err）
DELETE FROM `i18n_namespace` WHERE `namespace` IN ('web', 'err');
INSERT INTO `i18n_namespace` (`namespace`, `app_channel`, `missing_policy`, `embedded_marker_enabled`, `description`, `enabled`)
VALUES
  ('order', 'api', 'DEFAULT_LOCALE', 0, '演示案例：订单详情（订单中心）', 1),
  ('order_error', 'api', 'DEFAULT_LOCALE', 0, '演示案例：订单详情错误提示（对应 order 命名空间）', 1),
  ('home', 'web', 'DEFAULT_LOCALE', 0, '演示案例：首页配置（企业官网首页文案）', 1),
  ('home_error', 'web', 'DEFAULT_LOCALE', 0, '演示案例：首页配置错误提示（对应 home 命名空间）', 1)
ON DUPLICATE KEY UPDATE `app_channel` = VALUES(`app_channel`), `missing_policy` = VALUES(`missing_policy`),
  `embedded_marker_enabled` = VALUES(`embedded_marker_enabled`), `description` = VALUES(`description`), `enabled` = VALUES(`enabled`);

-- 3. 订单详情词条与 34 种语言译文（order.page.* / order.action.*）
-- 2. 词条（namespace=order，module=page/action）
INSERT IGNORE INTO `i18n_key`
  (`namespace`, `module`, `name`, `full_key`, `key_type`, `description`, `context`, `placeholder_sig`, `max_length`, `lifecycle`, `created_by`, `updated_by`)
VALUES
  ('order', 'page', 'title', 'order.page.title', 'UI', '订单中心页面标题', '订单列表页顶部标题', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'action', 'cancel', 'order.action.cancel', 'UI', '取消订单按钮', '订单详情页操作按钮', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'action', 'detail', 'order.action.detail', 'UI', '查看详情按钮', '订单列表行操作按钮', '', 0, 'ACTIVE', 'admin', 'admin');

-- 3. 译文（34 种语言，均已审校，PLAIN 模板）
INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '订单中心' AS value UNION ALL
  SELECT 'en-US', 'Order Center' UNION ALL
  SELECT 'zh-TW', '訂單中心' UNION ALL
  SELECT 'zh-HK', '訂單中心' UNION ALL
  SELECT 'en-GB', 'Order Centre' UNION ALL
  SELECT 'ja-JP', '注文センター' UNION ALL
  SELECT 'ko-KR', '주문 센터' UNION ALL
  SELECT 'de-DE', 'Bestellzentrum' UNION ALL
  SELECT 'fr-FR', 'Centre des commandes' UNION ALL
  SELECT 'es-ES', 'Centro de pedidos' UNION ALL
  SELECT 'es-MX', 'Centro de pedidos' UNION ALL
  SELECT 'pt-BR', 'Central de pedidos' UNION ALL
  SELECT 'ru-RU', 'Центр заказов' UNION ALL
  SELECT 'it-IT', 'Centro ordini' UNION ALL
  SELECT 'nl-NL', 'Bestellingen' UNION ALL
  SELECT 'pl-PL', 'Centrum zamówień' UNION ALL
  SELECT 'tr-TR', 'Sipariş Merkezi' UNION ALL
  SELECT 'vi-VN', 'Trung tâm đơn hàng' UNION ALL
  SELECT 'th-TH', 'ศูนย์คำสั่งซื้อ' UNION ALL
  SELECT 'id-ID', 'Pusat Pesanan' UNION ALL
  SELECT 'ms-MY', 'Pusat Pesanan' UNION ALL
  SELECT 'hi-IN', 'ऑर्डर केंद्र' UNION ALL
  SELECT 'ar-SA', 'مركز الطلبات' UNION ALL
  SELECT 'he-IL', 'מרכז ההזמנות' UNION ALL
  SELECT 'fa-IR', 'مرکز سفارش‌ها' UNION ALL
  SELECT 'uk-UA', 'Центр замовлень' UNION ALL
  SELECT 'cs-CZ', 'Centrum objednávek' UNION ALL
  SELECT 'sv-SE', 'Ordercenter' UNION ALL
  SELECT 'da-DK', 'Ordrecenter' UNION ALL
  SELECT 'fi-FI', 'Tilauskeskus' UNION ALL
  SELECT 'nb-NO', 'Ordresenter' UNION ALL
  SELECT 'el-GR', 'Κέντρο παραγγελιών' UNION ALL
  SELECT 'hu-HU', 'Rendelésközpont' UNION ALL
  SELECT 'ro-RO', 'Centru de comenzi'
) v ON 1 = 1
WHERE k.full_key = 'order.page.title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '取消订单' AS value UNION ALL
  SELECT 'en-US', 'Cancel Order' UNION ALL
  SELECT 'zh-TW', '取消訂單' UNION ALL
  SELECT 'zh-HK', '取消訂單' UNION ALL
  SELECT 'en-GB', 'Cancel Order' UNION ALL
  SELECT 'ja-JP', '注文をキャンセル' UNION ALL
  SELECT 'ko-KR', '주문 취소' UNION ALL
  SELECT 'de-DE', 'Bestellung stornieren' UNION ALL
  SELECT 'fr-FR', 'Annuler la commande' UNION ALL
  SELECT 'es-ES', 'Cancelar pedido' UNION ALL
  SELECT 'es-MX', 'Cancelar pedido' UNION ALL
  SELECT 'pt-BR', 'Cancelar pedido' UNION ALL
  SELECT 'ru-RU', 'Отменить заказ' UNION ALL
  SELECT 'it-IT', 'Annulla ordine' UNION ALL
  SELECT 'nl-NL', 'Bestelling annuleren' UNION ALL
  SELECT 'pl-PL', 'Anuluj zamówienie' UNION ALL
  SELECT 'tr-TR', 'Siparişi iptal et' UNION ALL
  SELECT 'vi-VN', 'Hủy đơn hàng' UNION ALL
  SELECT 'th-TH', 'ยกเลิกคำสั่งซื้อ' UNION ALL
  SELECT 'id-ID', 'Batalkan Pesanan' UNION ALL
  SELECT 'ms-MY', 'Batalkan Pesanan' UNION ALL
  SELECT 'hi-IN', 'ऑर्डर रद्द करें' UNION ALL
  SELECT 'ar-SA', 'إلغاء الطلب' UNION ALL
  SELECT 'he-IL', 'ביטול הזמנה' UNION ALL
  SELECT 'fa-IR', 'لغو سفارش' UNION ALL
  SELECT 'uk-UA', 'Скасувати замовлення' UNION ALL
  SELECT 'cs-CZ', 'Zrušit objednávku' UNION ALL
  SELECT 'sv-SE', 'Avbryt order' UNION ALL
  SELECT 'da-DK', 'Annuller ordre' UNION ALL
  SELECT 'fi-FI', 'Peruuta tilaus' UNION ALL
  SELECT 'nb-NO', 'Avbryt ordre' UNION ALL
  SELECT 'el-GR', 'Ακύρωση παραγγελίας' UNION ALL
  SELECT 'hu-HU', 'Rendelés törlése' UNION ALL
  SELECT 'ro-RO', 'Anulează comanda'
) v ON 1 = 1
WHERE k.full_key = 'order.action.cancel'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '查看详情' AS value UNION ALL
  SELECT 'en-US', 'View Details' UNION ALL
  SELECT 'zh-TW', '查看詳情' UNION ALL
  SELECT 'zh-HK', '查看詳情' UNION ALL
  SELECT 'en-GB', 'View Details' UNION ALL
  SELECT 'ja-JP', '詳細を見る' UNION ALL
  SELECT 'ko-KR', '상세 보기' UNION ALL
  SELECT 'de-DE', 'Details ansehen' UNION ALL
  SELECT 'fr-FR', 'Voir les détails' UNION ALL
  SELECT 'es-ES', 'Ver detalles' UNION ALL
  SELECT 'es-MX', 'Ver detalles' UNION ALL
  SELECT 'pt-BR', 'Ver detalhes' UNION ALL
  SELECT 'ru-RU', 'Подробнее' UNION ALL
  SELECT 'it-IT', 'Vedi dettagli' UNION ALL
  SELECT 'nl-NL', 'Details bekijken' UNION ALL
  SELECT 'pl-PL', 'Zobacz szczegóły' UNION ALL
  SELECT 'tr-TR', 'Ayrıntıları görüntüle' UNION ALL
  SELECT 'vi-VN', 'Xem chi tiết' UNION ALL
  SELECT 'th-TH', 'ดูรายละเอียด' UNION ALL
  SELECT 'id-ID', 'Lihat Detail' UNION ALL
  SELECT 'ms-MY', 'Lihat Butiran' UNION ALL
  SELECT 'hi-IN', 'विवरण देखें' UNION ALL
  SELECT 'ar-SA', 'عرض التفاصيل' UNION ALL
  SELECT 'he-IL', 'הצג פרטים' UNION ALL
  SELECT 'fa-IR', 'مشاهده جزئیات' UNION ALL
  SELECT 'uk-UA', 'Переглянути деталі' UNION ALL
  SELECT 'cs-CZ', 'Zobrazit podrobnosti' UNION ALL
  SELECT 'sv-SE', 'Visa detaljer' UNION ALL
  SELECT 'da-DK', 'Se detaljer' UNION ALL
  SELECT 'fi-FI', 'Näytä tiedot' UNION ALL
  SELECT 'nb-NO', 'Vis detaljer' UNION ALL
  SELECT 'el-GR', 'Προβολή λεπτομερειών' UNION ALL
  SELECT 'hu-HU', 'Részletek megtekintése' UNION ALL
  SELECT 'ro-RO', 'Vezi detalii'
) v ON 1 = 1
WHERE k.full_key = 'order.action.detail'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

-- 4. 订单详情补充词条 + 错误命名空间词条（8 种常用语言：zh-CN/en-US/zh-TW/ja-JP/ko-KR/de-DE/fr-FR/es-ES）
INSERT INTO `i18n_key` (`namespace`, `module`, `name`, `full_key`, `key_type`, `description`, `context`, `placeholder_sig`, `max_length`, `lifecycle`, `created_by`, `updated_by`)
VALUES
  ('order', 'items', 'summary', 'order.items.summary', 'UI', '订单商品数量摘要（ICU 复数）', '订单详情页商品概览', 'n:PLURAL', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'order_no_label', 'order.detail.order_no_label', 'UI', '订单编号标签', '订单详情接口字段标签', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'status_label', 'order.detail.status_label', 'UI', '订单状态标签', '订单详情接口字段标签', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'created_at_label', 'order.detail.created_at_label', 'UI', '下单时间标签', '订单详情接口字段标签', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'items_label', 'order.detail.items_label', 'UI', '商品概览标签', '订单详情接口字段标签', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'total_label', 'order.detail.total_label', 'UI', '实付金额标签', '订单详情接口字段标签', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'buyer_note_label', 'order.detail.buyer_note_label', 'UI', '买家备注标签', '订单详情接口字段标签', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'tip', 'order.detail.tip', 'UI', '接口展示页面说明', '接口展示页面说明文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'refresh', 'order.detail.refresh', 'UI', '刷新订单按钮', '接口展示页面操作按钮', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order', 'detail', 'back_home', 'order.detail.back_home', 'UI', '返回首页按钮', '接口展示页面操作按钮', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'updated_at_label', 'home.config.updated_at_label', 'UI', '首页配置更新时间标签', '首页配置字段标签', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order_error', 'order', 'not_found', 'order_error.order.not_found', 'UI', '订单不存在错误提示', '订单错误提示', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order_error', 'order', 'invalid_id', 'order_error.order.invalid_id', 'UI', '订单编号格式错误提示', '订单错误提示', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('order_error', 'order', 'service_unavailable', 'order_error.order.service_unavailable', 'UI', '订单服务不可用错误提示', '订单错误提示', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home_error', 'home', 'load_failed', 'home_error.home.load_failed', 'UI', '首页配置加载失败错误提示', '首页配置错误提示', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home_error', 'home', 'retry', 'home_error.home.retry', 'UI', '重新加载按钮', '首页配置错误提示', '', 0, 'ACTIVE', 'admin', 'admin')
ON DUPLICATE KEY UPDATE `description` = VALUES(`description`), `context` = VALUES(`context`), `placeholder_sig` = VALUES(`placeholder_sig`), `lifecycle` = 'ACTIVE';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'ICU', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '共 {n, plural, other {# 件商品}}' AS value
  UNION ALL SELECT 'en-US' AS locale, '{n, plural, one {# item} other {# items}}' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '共 {n, plural, other {# 件商品}}' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '{n, plural, other {# 点の商品}}' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '{n, plural, other {#개 상품}}' AS value
  UNION ALL SELECT 'de-DE' AS locale, '{n, plural, one {# Artikel} other {# Artikel}}' AS value
  UNION ALL SELECT 'fr-FR' AS locale, '{n, plural, one {# article} other {# articles}}' AS value
  UNION ALL SELECT 'es-ES' AS locale, '{n, plural, one {# artículo} other {# artículos}}' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.items.summary'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'ICU', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '订单编号' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Order No.' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '訂單編號' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文番号' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문 번호' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Bestellnummer' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'N° de commande' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'N.º de pedido' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.order_no_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '订单状态' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Order Status' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '訂單狀態' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文状況' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문 상태' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Bestellstatus' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Statut de la commande' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Estado del pedido' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.status_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '下单时间' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Order Time' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '下單時間' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文日時' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문 일시' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Bestellzeit' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Date de commande' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Fecha del pedido' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.created_at_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '商品概览' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Items' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '商品概覽' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '商品概要' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '상품 요약' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Artikelübersicht' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Aperçu des articles' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Resumen de artículos' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.items_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '实付金额' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Total Paid' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '實付金額' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'お支払い金額' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '결제 금액' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Gezahlter Betrag' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Montant payé' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Total pagado' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.total_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '买家备注' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Buyer Note' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '買家備註' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '購入者メモ' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '구매자 메모' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Käufernotiz' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Note de l''acheteur' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Nota del comprador' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.buyer_note_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '本接口返回订单详情，演示字段翻译、状态映射、日期格式化与 ICU 复数渲染。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'This endpoint returns order details and demonstrates field translation, status mapping, date formatting and ICU plural rendering.' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '本介面回傳訂單詳情，示範欄位翻譯、狀態對應、日期格式化與 ICU 複數渲染。' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'このAPIは注文詳細を返し、フィールド翻訳・ステータスマッピング・日付書式・ICU複数形を実演します。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '이 API는 주문 상세를 반환하며 필드 번역, 상태 매핑, 날짜 형식, ICU 복수형을 시연합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Dieser Endpunkt liefert Bestelldetails und demonstriert Feldübersetzung, Statuszuordnung, Datumsformatierung und ICU-Pluralbildung.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Cette API renvoie les détails de la commande et illustre la traduction des champs, le mappage des statuts, le formatage des dates et le rendu des pluriels ICU.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Esta API devuelve los detalles del pedido y demuestra la traducción de campos, el mapeo de estados, el formato de fechas y la representación de plurales ICU.' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.tip'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '刷新订单' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Refresh Order' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '重新整理訂單' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文を更新' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문 새로고침' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Bestellung aktualisieren' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Actualiser la commande' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Actualizar pedido' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.refresh'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '返回首页' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Back to Home' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '返回首頁' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ホームへ戻る' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '홈으로' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Zur Startseite' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Retour à l''accueil' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Volver al inicio' AS value
) v ON 1 = 1
WHERE k.full_key = 'order.detail.back_home'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '配置更新时间' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Config Updated' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '設定更新時間' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '設定更新日時' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '구성 업데이트' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Konfiguration aktualisiert' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Configuration mise à jour' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Configuración actualizada' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.updated_at_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '订单不存在或已被删除' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Order not found or has been deleted' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '訂單不存在或已被刪除' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文が見つからないか削除されています' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문을 찾을 수 없거나 삭제되었습니다' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Bestellung nicht gefunden oder gelöscht' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Commande introuvable ou supprimée' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Pedido no encontrado o eliminado' AS value
) v ON 1 = 1
WHERE k.full_key = 'order_error.order.not_found'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '订单编号格式不正确' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Invalid order number format' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '訂單編號格式不正確' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文番号の形式が正しくありません' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문 번호 형식이 올바르지 않습니다' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Ungültiges Bestellnummernformat' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Format de numéro de commande invalide' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Formato de número de pedido no válido' AS value
) v ON 1 = 1
WHERE k.full_key = 'order_error.order.invalid_id'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '订单服务暂时不可用，请稍后重试' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Order service is temporarily unavailable, please try again later' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '訂單服務暫時無法使用，請稍後重試' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文サービスは一時的に利用できません。しばらくしてから再試行してください' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문 서비스를 일시적으로 사용할 수 없습니다. 잠시 후 다시 시도하세요' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Bestelldienst vorübergehend nicht verfügbar, bitte später erneut versuchen' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Service de commande temporairement indisponible, veuillez réessayer plus tard' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Servicio de pedidos temporalmente no disponible, inténtalo de nuevo más tarde' AS value
) v ON 1 = 1
WHERE k.full_key = 'order_error.order.service_unavailable'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '首页配置加载失败，请稍后重试' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Failed to load home configuration, please try again later' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '首頁設定載入失敗，請稍後重試' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ホーム設定の読み込みに失敗しました。しばらくしてから再試行してください' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '홈 구성을 불러오지 못했습니다. 잠시 후 다시 시도하세요' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Startseitenkonfiguration konnte nicht geladen werden, bitte später erneut versuchen' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Échec du chargement de la configuration d''accueil, veuillez réessayer plus tard' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'No se pudo cargar la configuración de inicio, inténtalo de nuevo más tarde' AS value
) v ON 1 = 1
WHERE k.full_key = 'home_error.home.load_failed'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation` (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '重新加载' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Retry' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '重新載入' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '再読み込み' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '다시 시도' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Erneut laden' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Réessayer' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Reintentar' AS value
) v ON 1 = 1
WHERE k.full_key = 'home_error.home.retry'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

-- 5. 首页配置词条与 34 种语言译文（namespace=home, module=config）
-- 首页配置词条（namespace=home, module=config）
INSERT IGNORE INTO `i18n_key`
  (`namespace`, `module`, `name`, `full_key`, `key_type`, `description`, `context`, `placeholder_sig`, `max_length`, `lifecycle`, `created_by`, `updated_by`)
VALUES
  ('home', 'config', 'about_f1_desc', 'home.config.about_f1_desc', 'UI', '响应中的标记在网关侧毫秒级完成翻译，无需改动业务代码。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'about_f1_title', 'home.config.about_f1_title', 'UI', '即时翻译', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'about_f2_desc', 'home.config.about_f2_desc', 'UI', '在控制台发布新词条，数据面会自动拉取最新快照。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'about_f2_title', 'home.config.about_f2_title', 'UI', '实时更新', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'about_intro', 'home.config.about_intro', 'UI', '我们帮助团队把产品和内容送达每一个市场。一次接入，后端接口与前端页面都能说客户的语言。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'about_label', 'home.config.about_label', 'UI', '关于我们区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'about_title', 'home.config.about_title', 'UI', '关于我们区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'blog1_desc', 'home.config.blog1_desc', 'UI', '在控制台发布新版本，观察所有已连接的侧车无需重启即可切换到新版本。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'blog1_title', 'home.config.blog1_title', 'UI', '实时快照分发如何运作', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'blog2_desc', 'home.config.blog2_desc', 'UI', '显式的父级链、智能回退与清晰的诊断信息，保障各区域体验一致。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'blog2_title', 'home.config.blog2_title', 'UI', '为全球化产品设计语言回退', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'blog_label', 'home.config.blog_label', 'UI', '新闻动态区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'blog_title', 'home.config.blog_title', 'UI', '新闻动态区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'brand_tagline', 'home.config.brand_tagline', 'UI', 'i18n 演示', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'contact_address', 'home.config.contact_address', 'UI', '扳手科技 · 中国深圳', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'contact_address_label', 'home.config.contact_address_label', 'UI', '地址', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'contact_email_label', 'home.config.contact_email_label', 'UI', '邮箱', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'contact_label', 'home.config.contact_label', 'UI', '联系我们区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'contact_phone_label', 'home.config.contact_phone_label', 'UI', '电话', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'contact_title', 'home.config.contact_title', 'UI', '联系我们区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'footer', 'home.config.footer', 'UI', '© 2026 Wrench i18n 演示 · 为国际化体验而生', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'hero_cta', 'home.config.hero_cta', 'UI', '探索核心服务', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'hero_kicker', 'home.config.hero_kicker', 'UI', '企业级国际化', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'hero_subtitle', 'home.config.hero_subtitle', 'UI', '面向全球的产品与服务，为每一位客户提供快速、可靠的多语言体验。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'hero_title', 'home.config.hero_title', 'UI', '助力您的业务成功', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'mission_desc', 'home.config.mission_desc', 'UI', '让每一款产品都能被每一种语言理解，基础设施可从单个页面扩展至全球平台。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'mission_label', 'home.config.mission_label', 'UI', '我们的使命区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'mission_title', 'home.config.mission_title', 'UI', '我们的使命区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'nav_about', 'home.config.nav_about', 'UI', '关于我们', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'nav_contact', 'home.config.nav_contact', 'UI', '联系我们', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'nav_news', 'home.config.nav_news', 'UI', '新闻动态', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'nav_order_cta', 'home.config.nav_order_cta', 'UI', '订单详情演示 →', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'nav_services', 'home.config.nav_services', 'UI', '核心服务', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'nav_team', 'home.config.nav_team', 'UI', '团队', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service1_desc', 'home.config.service1_desc', 'UI', '在网关层完成 JSON 响应与页面内容的翻译，无需改动业务代码。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service1_title', 'home.config.service1_title', 'UI', 'Web 与 API 本地化', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service2_desc', 'home.config.service2_desc', 'UI', '一个平台管理词条、译文、审校流程与发布快照。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service2_title', 'home.config.service2_title', 'UI', '内容运营', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service3_desc', 'home.config.service3_desc', 'UI', '语言注册、回退链与别名规则，几分钟即可配置完成。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service3_title', 'home.config.service3_title', 'UI', '语言策略', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service4_desc', 'home.config.service4_desc', 'UI', '侧车快照、本地缓存与面向各运行时的实时分发。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'service4_title', 'home.config.service4_title', 'UI', '运行时分发', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'services_desc', 'home.config.services_desc', 'UI', '从词条管理到运行时分发，提供全球化产品说好每一种语言所需的一切。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'services_label', 'home.config.services_label', 'UI', '核心服务区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'services_title', 'home.config.services_title', 'UI', '核心服务区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'stats1_label', 'home.config.stats1_label', 'UI', '支持语言', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'stats2_label', 'home.config.stats2_label', 'UI', '交付项目', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'stats3_label', 'home.config.stats3_label', 'UI', '全球伙伴', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'team1_role', 'home.config.team1_role', 'UI', '首席执行官', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'team2_role', 'home.config.team2_role', 'UI', '本地化负责人', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'team3_role', 'home.config.team3_role', 'UI', '平台首席工程师', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'team4_role', 'home.config.team4_role', 'UI', '客户成功经理', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'team_label', 'home.config.team_label', 'UI', '我们的团队区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'team_title', 'home.config.team_title', 'UI', '我们的团队区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'testimonial1', 'home.config.testimonial1', 'UI', '网关钩子一个下午就接入了我们的系统，新语言上线无需重新部署服务。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'testimonial2', 'home.config.testimonial2', 'UI', '接口响应与页面译文保持一致，各区域团队终于共用一份数据源。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'testimonial3', 'home.config.testimonial3', 'UI', '快速、可观测、易运维——正是我们海外上线所需要的。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'testimonials_label', 'home.config.testimonials_label', 'UI', '客户评价区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'testimonials_title', 'home.config.testimonials_title', 'UI', '客户评价区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'who_desc', 'home.config.who_desc', 'UI', '一支专注于实用国际化基础设施的产品与工程团队——从文案词库、语言回退到运行时分发。', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'who_label', 'home.config.who_label', 'UI', '我们是谁区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'who_point1', 'home.config.who_point1', 'UI', '开箱即用的文案词库与语言回退', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'who_point2', 'home.config.who_point2', 'UI', '快照实时分发至运行时', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'who_point3', 'home.config.who_point3', 'UI', '适配各类架构的网关钩子与代理模式', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin'),
  ('home', 'config', 'who_title', 'home.config.who_title', 'UI', '我们是谁区块标签与标题', '演示站首页文案', '', 0, 'ACTIVE', 'admin', 'admin');

-- 译文（34 种语言，均已审校，PLAIN）
INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '响应中的标记在网关侧毫秒级完成翻译，无需改动业务代码。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '回應中的標記在閘道端毫秒級完成翻譯，無需改動業務程式碼。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '回應中的標記在閘道端毫秒級完成翻譯，無需改動業務程式碼。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Response markers are translated at the gateway in milliseconds, without changing business code.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Response markers are translated at the gateway in milliseconds, without changing business code.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'レスポンス内のマーカーは、ビジネスコードを変更せずにゲートウェイでミリ秒単位で翻訳されます。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '응답의 마커가 비즈니스 코드를 수정하지 않고도 게이트웨이에서 밀리초 단위로 번역됩니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Antwortmarkierungen werden am Gateway in Millisekunden übersetzt, ohne Geschäftscode zu ändern.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Les marqueurs de réponse sont traduits à la passerelle en quelques millisecondes, sans modifier le code métier.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Los marcadores de respuesta se traducen en la pasarela en milisegundos, sin modificar el código de negocio.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Los marcadores de respuesta se traducen en la pasarela en milisegundos, sin modificar el código de negocio.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Os marcadores de resposta são traduzidos no gateway em milissegundos, sem alterar o código de negócio.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Маркеры ответа переводятся на шлюзе за миллисекунды без изменения бизнес-кода.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'I marcatori di risposta vengono tradotti al gateway in millisecondi, senza modificare il codice applicativo.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Antwoordmarkeringen worden binnen milliseconden bij de gateway vertaald, zonder bedrijfscode aan te passen.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Znaczniki odpowiedzi są tłumaczone na bramie w milisekundach, bez zmiany kodu biznesowego.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Yanıt işaretleri, iş kodunu değiştirmeden milisaniyeler içinde ağ geçidinde çevrilir.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Các dấu trong phản hồi được dịch tại cổng trong vài mili giây mà không cần thay đổi mã nghiệp vụ.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เครื่องหมายในผลลัพธ์จะถูกแปลที่เกตเวย์ภายในไม่กี่มิลลิวินาที โดยไม่ต้องแก้โค้ดธุรกิจ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Penanda respons diterjemahkan di gateway dalam milidetik, tanpa mengubah kode bisnis.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Penanda respons diterjemahkan di pintu masuk dalam milisaat, tanpa mengubah kod perniagaan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'प्रतिक्रिया मार्कर गेटवे पर मिलीसेकंड में अनूदित होते हैं, बिना व्यावसायिक कोड बदले।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'تُترجم علامات الاستجابة على البوابة في غضون أجزاء من الثانية دون تغيير كود العمل.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'סמני התגובה מתורגמים בשער בתוך אלפיות השנייה, בלי לשנות קוד עסקי.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'نشانگرهای پاسخ در درگاه طی چند میلی‌ثانیه و بدون تغییر کد تجاری ترجمه می‌شوند.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Маркери відповіді перекладаються на шлюзі за мілісекунди без зміни бізнес-коду.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Značky odpovědí se překládají na bráně v milisekundách bez změny obchodního kódu.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Svarsmarkörer översätts vid gatewayen på millisekunder utan att affärskoden ändras.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Svarmarkører oversættes ved gatewayen på millisekunder uden at ændre forretningskode.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Vastausmerkit käännetään yhdyskäytävässä millisekunneissa ilman liiketoimintakoodin muuttamista.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Svarmarkører oversettes ved gatewayen på millisekunder uten å endre forretningskode.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Οι δείκτες απόκρισης μεταφράζονται στην πύλη σε χιλιοστά του δευτερολέπτου, χωρίς αλλαγή επιχειρηματικού κώδικα.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'A válaszjelölők átjáróban, milliszekundum alatt fordítódnak, üzleti kód módosítása nélkül.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Marcatorii din răspuns sunt traduși la gateway în milisecunde, fără a modifica codul de business.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.about_f1_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '即时翻译' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '即時翻譯' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '即時翻譯' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Instant Translation' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Instant Translation' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '即時翻訳' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '즉시 번역' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Sofortübersetzung' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Traduction instantanée' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Traducción instantánea' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Traducción instantánea' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Tradução instantânea' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Мгновенный перевод' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Traduzione istantanea' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Directe vertaling' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Natychmiastowe tłumaczenie' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Anında Çeviri' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Dịch tức thời' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การแปลทันที' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Terjemahan instan' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Terjemahan segera' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'तत्काल अनुवाद' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'ترجمة فورية' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'תרגום מיידי' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ترجمه فوری' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Миттєвий переклад' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Okamžitý překlad' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Omedelbar översättning' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Øjeblikkelig oversættelse' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Välitön käännös' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Umiddelbar oversettelse' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Άμεση μετάφραση' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Azonnali fordítás' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Traducere instantanee' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.about_f1_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '在控制台发布新词条，数据面会自动拉取最新快照。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '在控制台發布新詞條，資料面會自動拉取最新快照。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '在控制台發布新詞條，資料面會自動拉取最新快照。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Publish new words in the console and the data plane picks up the snapshot automatically.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Publish new words in the console and the data plane picks up the snapshot automatically.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'コンソールで新しい文言を公開すると、データプレーンが最新のスナップショットを自動的に取り込みます。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '콘솔에서 새 문구를 게시하면 데이터 플레인이 최신 스냅샷을 자동으로 가져옵니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Neue Texte werden in der Konsole veröffentlicht, und die Datenebene übernimmt den neuesten Snapshot automatisch.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Publiez de nouveaux libellés dans la console et le plan de données récupère automatiquement le dernier instantané.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Publique nuevas palabras en la consola y el plano de datos recogerá automáticamente la instantánea más reciente.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Publique nuevas palabras en la consola y el plano de datos recogerá automáticamente la instantánea más reciente.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Publique novos textos no console e o plano de dados busca automaticamente o snapshot mais recente.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Опубликуйте новые формулировки в консоли, и уровень данных автоматически подхватит последний снимок.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Pubblica nuove voci nella console e il piano dati recupera automaticamente l''istantanea più recente.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Publiceer nieuwe teksten in de console en het dataplan haalt automatisch de nieuwste snapshot op.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Opublikuj nowe teksty w konsoli, a warstwa danych automatycznie pobierze najnowszą migawkę.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Konsolda yeni metinler yayımlayın; veri düzlemi en son anlık görüntüyü otomatik olarak alır.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Xuất bản từ ngữ mới trong bảng điều khiển và mặt phẳng dữ liệu sẽ tự động nhận bản chụp mới nhất.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เผยแพร่ข้อความใหม่ในคอนโซล แล้วเครื่องบินข้อมูลจะดึงสแนปช็อตล่าสุดโดยอัตโนมัติ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Terbitkan kata-kata baru di konsol dan bidang data akan otomatis mengambil snapshot terbaru.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Terbitkan perkataan baharu dalam konsol dan satah data akan mengambil snapshot terkini secara automatik.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'कंसोल में नए शब्द प्रकाशित करें और डेटा प्लेन नवीनतम स्नैपशॉट अपने आप प्राप्त कर लेगा।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'انشر الكلمات الجديدة في وحدة التحكم وسيأخذ مستوى البيانات أحدث لقطة تلقائيًا.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'פרסמו מילים חדשות בקונסול ושכבת הנתונים תאסוף את תמונת המצב האחרונה אוטומטית.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'کلمات جدید را در کنسول منتشر کنید و لایه داده به‌طور خودکار آخرین نمای لحظه‌ای را برمی‌دارد.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Опублікуйте нові формулювання в консолі, і рівень даних автоматично підхопить останній знімок.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Publikujte nové texty v konzoli a datová vrstva automaticky načte nejnovější snímek.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Publicera nya texter i konsolen så hämtar dataplanet automatiskt den senaste ögonblicksbilden.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Udgiv nye tekster i konsollen, og dataplanet henter automatisk det nyeste snapshot.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Julkaise uudet tekstit konsolissa, niin datataso hakee uusimman tilannekuvan automaattisesti.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Publiser nye tekster i konsollen, og dataplanet henter automatisk det nyeste øyeblikksbildet.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Δημοσιεύστε νέες φράσεις στην κονσόλα και το επίπεδο δεδομένων λαμβάνει αυτόματα το πιο πρόσφατο στιγμιότυπο.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Tegye közzé az új szövegeket a konzolon, és az adatsík automatikusan átveszi a legfrissebb pillanatképet.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Publicați textele noi în consolă, iar planul de date preia automat cea mai recentă imagine.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.about_f2_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '实时更新' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '即時更新' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '即時更新' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Live Updates' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Live Updates' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'リアルタイム更新' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '실시간 업데이트' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Live-Updates' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Mises à jour en direct' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Actualizaciones en vivo' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Actualizaciones en vivo' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Atualizações em tempo real' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Обновления в реальном времени' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Aggiornamenti in tempo reale' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Live-updates' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Aktualizacje na żywo' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Canlı Güncellemeler' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Cập nhật trực tiếp' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การอัปเดตแบบเรียลไทม์' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Pembaruan langsung' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Kemas kini langsung' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'लाइव अपडेट' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'تحديثات فورية' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'עדכונים חיים' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'به‌روزرسانی‌های زنده' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Оновлення в реальному часі' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Živé aktualizace' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Liveuppdateringar' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Liveopdateringer' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Reaaliaikaiset päivitykset' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Liveoppdateringer' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Ζωντανές ενημερώσεις' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Élő frissítések' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Actualizări în timp real' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.about_f2_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '我们帮助团队把产品和内容送达每一个市场。一次接入，后端接口与前端页面都能说客户的语言。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '我們幫助團隊把產品與內容送達每一個市場。一次接入，後端介面與前端頁面都能說客戶的語言。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '我們幫助團隊把產品與內容送達每一個市場。一次接入，後端介面與前端頁面都能說客戶的語言。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'We help teams deliver products and content to every market. With one integration, backend responses and frontend pages speak the customer''s language.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'We help teams deliver products and content to every market. With one integration, backend responses and frontend pages speak the customer''s language.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'あらゆる市場に製品とコンテンツを届けるチームを支援します。一度の導入で、バックエンドのレスポンスもフロントエンドのページもお客様の言語で表示できます。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '팀이 모든 시장에 제품과 콘텐츠를 전달할 수 있도록 돕습니다. 한 번의 연동으로 백엔드 응답과 프론트엔드 페이지가 고객의 언어로 표시됩니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Wir helfen Teams, Produkte und Inhalte in jeden Markt zu bringen. Mit einer Integration sprechen Backend-Antworten und Frontend-Seiten die Sprache des Kunden.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Nous aidons les équipes à livrer produits et contenus sur chaque marché. Avec une seule intégration, les réponses backend et les pages frontend parlent la langue du client.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Ayudamos a los equipos a llevar productos y contenidos a cada mercado. Con una sola integración, las respuestas del backend y las páginas del frontend hablan el idioma del cliente.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Ayudamos a los equipos a llevar productos y contenidos a cada mercado. Con una sola integración, las respuestas del backend y las páginas del frontend hablan el idioma del cliente.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Ajudamos as equipes a levar produtos e conteúdos para todos os mercados. Com uma única integração, as respostas do backend e as páginas do frontend falam a língua do cliente.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Мы помогаем командам доставлять продукты и контент на каждый рынок. С одной интеграцией ответы бэкенда и страницы интерфейса говорят на языке клиента.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Aiutiamo i team a portare prodotti e contenuti in ogni mercato. Con un''unica integrazione, le risposte del backend e le pagine del frontend parlano la lingua del cliente.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'We helpen teams om producten en content naar elke markt te brengen. Met één integratie spreken backend-antwoorden en frontendpagina''s de taal van de klant.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Pomagamy zespołom dostarczać produkty i treści na każdy rynek. Dzięki jednej integracji odpowiedzi backendu i strony frontendu mówią językiem klienta.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Ekiplerin ürün ve içerikleri her pazara ulaştırmasına yardımcı oluyoruz. Tek bir entegrasyonla arka uç yanıtları ve ön uç sayfaları müşterinin dilini konuşur.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Chúng tôi giúp các đội ngũ đưa sản phẩm và nội dung đến mọi thị trường. Chỉ với một lần tích hợp, phản hồi backend và trang frontend đều nói ngôn ngữ của khách hàng.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เราช่วยให้ทีมนำผลิตภัณฑ์และเนื้อหาไปสู่ทุกตลาด ด้วยการเชื่อมต่อเพียงครั้งเดียว การตอบกลับจากแบ็กเอนด์และหน้าเว็บฟรอนต์เอนด์ก็พูดภาษาของลูกค้าได้' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Kami membantu tim menghadirkan produk dan konten ke setiap pasar. Dengan satu integrasi, respons backend dan halaman frontend berbicara dalam bahasa pelanggan.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Kami membantu pasukan menghantar produk dan kandungan ke setiap pasaran. Dengan satu integrasi, respons backend dan halaman frontend bercakap dalam bahasa pelanggan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हम टीमों को हर बाज़ार तक उत्पाद और सामग्री पहुँचाने में मदद करते हैं। एक ही इंटीग्रेशन से बैकएंड प्रतिक्रियाएँ और फ्रंटएंड पेज ग्राहक की भाषा में बोलते हैं।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'نساعد الفرق على إيصال المنتجات والمحتوى إلى كل سوق. بدمج واحد، تتحدث استجابات الخادم وصفحات الواجهة بلغة العميل.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אנחנו עוזרים לצוותים להביא מוצרים ותוכן לכל שוק. באינטגרציה אחת, תגובות השרת ודפי הממשק מדברים בשפת הלקוח.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ما به تیم‌ها کمک می‌کنیم محصولات و محتوا را به هر بازاری برسانند. با یک بار یکپارچه‌سازی، پاسخ‌های بک‌اند و صفحات فرانت‌اند به زبان مشتری صحبت می‌کنند.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Ми допомагаємо командам доставляти продукти й контент на кожен ринок. З однією інтеграцією відповіді бекенду та сторінки інтерфейсу говорять мовою клієнта.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Pomáháme týmům dodávat produkty a obsah na každý trh. S jedinou integrací odpovědi backendu i stránky frontendu mluví jazykem zákazníka.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Vi hjälper team att leverera produkter och innehåll till varje marknad. Med en enda integration talar backend-svar och frontsidor kundens språk.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Vi hjælper teams med at levere produkter og indhold til ethvert marked. Med én integration taler backend-svar og frontend-sider kundens sprog.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Autamme tiimejä toimittamaan tuotteet ja sisällöt jokaisille markkinoille. Yhdellä integraatiolla backend-vastaukset ja frontend-sivut puhuvat asiakkaan kieltä.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Vi hjelper team med å levere produkter og innhold til alle markeder. Med én integrasjon snakker backend-svar og frontend-sider kundens språk.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Βοηθάμε τις ομάδες να παραδίδουν προϊόντα και περιεχόμενο σε κάθε αγορά. Με μία ενσωμάτωση, οι απαντήσεις του backend και οι σελίδες του frontend μιλούν τη γλώσσα του πελάτη.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Segítünk a csapatoknak termékeket és tartalmakat eljuttatni minden piacra. Egyetlen integrációval a backend-válaszok és a frontend-oldalak az ügyfél nyelvén szólalnak meg.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Ajutăm echipele să livreze produse și conținut pe fiecare piață. Cu o singură integrare, răspunsurile backend și paginile frontend vorbesc limba clientului.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.about_intro'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '关于我们' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '關於我們' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '關於我們' AS value
  UNION ALL SELECT 'en-US' AS locale, 'ABOUT' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'ABOUT' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちについて' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '소개' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'ÜBER UNS' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'À PROPOS' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'SOBRE NOSOTROS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'SOBRE NOSOTROS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'SOBRE NÓS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'О НАС' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'CHI SIAMO' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'OVER ONS' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'O NAS' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'HAKKIMIZDA' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'GIỚI THIỆU' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เกี่ยวกับเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'TENTANG KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'TENTANG KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारे बारे में' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من نحن' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אודותינו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'درباره ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'ПРО НАС' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'O NÁS' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'OM OSS' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'OM OS' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'TIETOA MEISTÄ' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'OM OSS' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΣΧΕΤΙΚΑ ΜΕ ΕΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'RÓLUNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'DESPRE NOI' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.about_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '关于我们' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '關於我們' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '關於我們' AS value
  UNION ALL SELECT 'en-US' AS locale, 'ABOUT' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'ABOUT' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちについて' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '소개' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'ÜBER UNS' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'À PROPOS' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'SOBRE NOSOTROS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'SOBRE NOSOTROS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'SOBRE NÓS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'О НАС' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'CHI SIAMO' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'OVER ONS' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'O NAS' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'HAKKIMIZDA' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'GIỚI THIỆU' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เกี่ยวกับเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'TENTANG KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'TENTANG KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारे बारे में' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من نحن' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אודותינו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'درباره ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'ПРО НАС' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'O NÁS' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'OM OSS' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'OM OS' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'TIETOA MEISTÄ' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'OM OSS' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΣΧΕΤΙΚΑ ΜΕ ΕΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'RÓLUNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'DESPRE NOI' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.about_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '在控制台发布新版本，观察所有已连接的侧车无需重启即可切换到新版本。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '在控制台發布新版本，觀察所有已連接的側車無需重啟即可切換到新版本。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '在控制台發布新版本，觀察所有已連接的側車無需重啟即可切換到新版本。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Publish a version in the console and watch every connected sidecar switch to it without restart.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Publish a version in the console and watch every connected sidecar switch to it without restart.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'コンソールで新バージョンを公開すると、接続されているすべてのサイドカーが再起動なしで切り替わります。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '콘솔에서 새 버전을 게시하면 연결된 모든 사이드카가 재시작 없이 새 버전으로 전환됩니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Veröffentlichen Sie eine Version in der Konsole und beobachten Sie, wie alle verbundenen Sidecars ohne Neustart umschalten.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Publiez une version dans la console et observez chaque sidecar connecté basculer sans redémarrage.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Publique una versión en la consola y observe cómo cada sidecar conectado cambia a ella sin reiniciar.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Publique una versión en la consola y observe cómo cada sidecar conectado cambia a ella sin reiniciar.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Publique uma versão no console e veja cada sidecar conectado mudar para ela sem reiniciar.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Опубликуйте версию в консоли и посмотрите, как все подключённые сайдкары переключаются на неё без перезапуска.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Pubblica una versione nella console e osserva ogni sidecar connesso passare alla nuova versione senza riavvio.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Publiceer een versie in de console en zie elke verbonden sidecar zonder herstart overschakelen.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Opublikuj wersję w konsoli i obserwuj, jak każdy podłączony sidecar przełącza się na nią bez restartu.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Konsolda bir sürüm yayımlayın ve bağlı tüm sidecar''ların yeniden başlatmadan ona geçtiğini görün.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Xuất bản một phiên bản trong bảng điều khiển và xem mọi sidecar đã kết nối chuyển sang phiên bản đó mà không cần khởi động lại.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เผยแพร่เวอร์ชันในคอนโซล แล้วสังเกตว่าไซด์คาร์ที่เชื่อมต่อทั้งหมดสลับไปใช้เวอร์ชันนั้นโดยไม่ต้องรีสตาร์ท' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Terbitkan versi di konsol dan lihat setiap sidecar yang terhubung beralih ke versi tersebut tanpa restart.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Terbitkan versi dalam konsol dan lihat setiap sidecar yang disambungkan bertukar kepadanya tanpa mula semula.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'कंसोल में एक संस्करण प्रकाशित करें और देखें कि हर कनेक्टेड साइडकार बिना पुनरारंभ के उस पर स्विच हो जाता है।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'انشر إصدارًا في وحدة التحكم وشاهد كل Sidecar متصل ينتقل إليه دون إعادة تشغيل.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'פרסמו גרסה בקונסול וצפו בכל Sidecar מחובר עובר אליה בלי הפעלה מחדש.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'نسخه‌ای را در کنسول منتشر کنید و ببینید هر Sidecar متصل بدون راه‌اندازی مجدد به آن سوییچ می‌کند.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Опублікуйте версію в консолі та подивіться, як кожен підключений сайдкар перемикається на неї без перезапуску.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Publikujte verzi v konzoli a sledujte, jak každý připojený sidecar bez restartu přejde na ni.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Publicera en version i konsolen och se varje ansluten sidecar byta till den utan omstart.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Udgiv en version i konsollen og se hver tilsluttet sidecar skifte til den uden genstart.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Julkaise versio konsolissa ja katso, kuinka jokainen yhdistetty sidecar vaihtaa siihen uudelleenkäynnistämättä.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Publiser en versjon i konsollen og se hver tilkoblet sidecar bytte til den uten omstart.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Δημοσιεύστε μια έκδοση στην κονσόλα και δείτε κάθε συνδεδεμένο sidecar να μεταβαίνει σε αυτή χωρίς επανεκκίνηση.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Tegye közzé a verziót a konzolon, és nézze, ahogy minden csatlakoztatott sidecar újraindítás nélkül átvált rá.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Publicați o versiune în consolă și urmăriți fiecare sidecar conectat comutând la ea fără repornire.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.blog1_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '实时快照分发如何运作' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '即時快照分發如何運作' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '即時快照分發如何運作' AS value
  UNION ALL SELECT 'en-US' AS locale, 'How Real-Time Snapshot Delivery Works' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'How Real-Time Snapshot Delivery Works' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'リアルタイムスナップショット配信の仕組み' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '실시간 스냅샷 배포 작동 방식' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Wie die Echtzeit-Snapshot-Auslieferung funktioniert' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Comment fonctionne la diffusion d''instantanés en temps réel' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Cómo funciona la entrega de instantáneas en tiempo real' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Cómo funciona la entrega de instantáneas en tiempo real' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Como funciona a entrega de snapshots em tempo real' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Как работает доставка снимков в реальном времени' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Come funziona la consegna di istantanee in tempo reale' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Hoe realtime snapshotlevering werkt' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Jak działa dostarczanie migawek w czasie rzeczywistym' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Gerçek Zamanlı Anlık Görüntü Teslimi Nasıl Çalışır' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Cách hoạt động của phân phối bản chụp thời gian thực' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การส่งมอบสแนปช็อตแบบเรียลไทม์ทำงานอย่างไร' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Cara Kerja Pengiriman Snapshot Real-Time' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Cara Penghantaran Snapshot Masa Nyata Berfungsi' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'रीयल-टाइम स्नैपशॉट वितरण कैसे काम करता है' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'كيف يعمل تسليم اللقطات في الوقت الفعلي' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'איך עובדת אספקת תמונות מצב בזמן אמת' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تحویل نمای لحظه‌ای در زمان واقعی چگونه کار می‌کند' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Як працює доставка знімків у реальному часі' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Jak funguje doručování snímků v reálném čase' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Så fungerar realtidsleverans av ögonblicksbilder' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Sådan fungerer realtidslevering af snapshots' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Miten reaaliaikainen tilannekuvien toimitus toimii' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Hvordan sanntidslevering av øyeblikksbilder fungerer' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Πώς λειτουργεί η παράδοση στιγμιότυπων σε πραγματικό χρόνο' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Hogyan működik a valós idejű pillanatkép-kézbesítés' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Cum funcționează livrarea instantaneelor în timp real' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.blog1_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '显式的父级链、智能回退与清晰的诊断信息，保障各区域体验一致。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '顯式的父級鏈、智慧回退與清晰的診斷資訊，保障各區域體驗一致。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '顯式的父級鏈、智慧回退與清晰的診斷資訊，保障各區域體驗一致。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Explicit parent chains, smart fallback and clear diagnostics keep regional experiences consistent.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Explicit parent chains, smart fallback and clear diagnostics keep regional experiences consistent.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '明示的な親チェーン、スマートフォールバック、明確な診断により、地域ごとの体験を一貫させます。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '명시적 부모 체인, 스마트 폴백, 명확한 진단으로 지역별 경험의 일관성을 유지합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Explizite Elternketten, intelligentes Fallback und klare Diagnosen halten regionale Erlebnisse konsistent.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Des chaînes parentes explicites, un repli intelligent et des diagnostics clairs assurent la cohérence des expériences régionales.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Cadenas de padres explícitas, respaldo inteligente y diagnósticos claros mantienen consistentes las experiencias regionales.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Cadenas de padres explícitas, respaldo inteligente y diagnósticos claros mantienen consistentes las experiencias regionales.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Cadeias de pais explícitas, fallback inteligente e diagnósticos claros mantêm as experiências regionais consistentes.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Явные цепочки родителей, умный резерв и понятная диагностика обеспечивают единообразие регионального опыта.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Catene genitore esplicite, fallback intelligente e diagnostica chiara mantengono coerenti le esperienze regionali.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Expliciete bovenliggende ketens, slimme fallback en duidelijke diagnostiek houden regionale ervaringen consistent.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Jawne łańcuchy nadrzędne, inteligentny mechanizm zastępczy i przejrzysta diagnostyka zapewniają spójność doświadczeń regionalnych.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Açık üst zincirler, akıllı yedekleme ve net tanılama, bölgesel deneyimlerin tutarlı kalmasını sağlar.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Chuỗi cha tường minh, dự phòng thông minh và chẩn đoán rõ ràng giúp trải nghiệm theo khu vực luôn nhất quán.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ห่วงโซ่หลักที่ชัดเจน การสำรองอัจฉริยะ และการวินิจฉัยที่ชัดเจน ช่วยให้ประสบการณ์ในแต่ละภูมิภาคสอดคล้องกัน' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Rantai induk eksplisit, fallback cerdas, dan diagnostik yang jelas menjaga pengalaman regional tetap konsisten.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Rantaian induk eksplisit, sandaran pintar dan diagnostik yang jelas memastikan pengalaman serantau kekal konsisten.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'स्पष्ट पैरेंट श्रृंखलाएँ, स्मार्ट फ़ॉलबैक और स्पष्ट निदान क्षेत्रीय अनुभवों को एक जैसा रखते हैं।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'سلاسل الأصل الصريحة والاحتياط الذكي والتشخيص الواضح تحافظ على اتساق التجارب الإقليمية.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'שרשראות אב מפורשות, גיבוי חכם ואבחון ברור שומרים על עקביות החוויה האזורית.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'زنجیره‌های والد صریح، جایگزین هوشمند و تشخیص‌های روشن، تجربه‌های منطقه‌ای را یکدست نگه می‌دارند.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Явні ланцюжки батьків, розумний резерв і чітка діагностика забезпечують узгодженість регіонального досвіду.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Explicitní rodičovské řetězce, chytrý záskok a jasná diagnostika udržují regionální zážitky konzistentní.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Tydliga föräldra-kedjor, smart fallback och tydlig diagnostik håller regionala upplevelser konsekventa.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Tydelige forældrekæder, intelligent fallback og klar diagnostik holder regionale oplevelser konsistente.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Selkeät yläketjut, älykäs varavaihto ja selkeä diagnostiikka pitävät alueelliset kokemukset yhtenäisinä.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Tydelige overordnede kjeder, smart fallback og tydelig diagnostikk holder regionale opplevelser konsistente.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Ρητές αλυσίδες γονέων, έξυπνη εφεδρική λειτουργία και σαφής διαγνωστική διατηρούν συνεπείς τις περιφερειακές εμπειρίες.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Explicit szülőláncok, okos tartalék és egyértelmű diagnosztika tartják egységesen a regionális élményeket.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Lanțuri părinte explicite, fallback inteligent și diagnostice clare mențin consecvența experiențelor regionale.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.blog2_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '为全球化产品设计语言回退' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '為全球化產品設計語言回退' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '為全球化產品設計語言回退' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Designing Locale Fallback for Global Products' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Designing Locale Fallback for Global Products' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'グローバル製品のためのロケールフォールバック設計' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '글로벌 제품을 위한 로케일 폴백 설계' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Locale-Fallback für globale Produkte gestalten' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Concevoir le repli linguistique pour les produits mondiaux' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Diseñar el respaldo de idioma para productos globales' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Diseñar el respaldo de idioma para productos globales' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Projetando fallback de idioma para produtos globais' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Проектирование языкового резерва для глобальных продуктов' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Progettare il fallback della lingua per prodotti globali' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Taalfallback ontwerpen voor wereldwijde producten' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Projektowanie mechanizmu zastępczego języka dla produktów globalnych' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Küresel Ürünler için Yerel Ayar Yedeklemesi Tasarlamak' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Thiết kế dự phòng ngôn ngữ cho sản phẩm toàn cầu' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การออกแบบการสำรองภาษาสำหรับผลิตภัณฑ์ระดับโลก' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Merancang Fallback Bahasa untuk Produk Global' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Merekabentuk Sandaran Tempatan untuk Produk Global' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'वैश्विक उत्पादों के लिए लोकेल फ़ॉलबैक डिज़ाइन करना' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'تصميم الاحتياط اللغوي للمنتجات العالمية' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'תכנון גיבוי לוקליזציה למוצרים גלובליים' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'طراحی جایگزین زبان برای محصولات جهانی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Проєктування мовного резерву для глобальних продуктів' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Návrh jazykového záskoku pro globální produkty' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Utforma språkfallback för globala produkter' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Design af sprogfallback til globale produkter' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Kielivaravaihdon suunnittelu maailmanlaajuisille tuotteille' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Utforme språkfallback for globale produkter' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Σχεδιασμός εφεδρικής γλώσσας για παγκόσμια προϊόντα' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Nyelvi tartalékmechanizmus tervezése globális termékekhez' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Proiectarea fallback-ului lingvistic pentru produse globale' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.blog2_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '新闻动态' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '新聞動態' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '新聞動態' AS value
  UNION ALL SELECT 'en-US' AS locale, 'FROM THE BLOG' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'FROM THE BLOG' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ブログから' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '블로그 소식' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'AUS DEM BLOG' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'DU BLOG' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'DEL BLOG' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'DEL BLOG' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'DO BLOG' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'ИЗ БЛОГА' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'DAL BLOG' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'VAN DE BLOG' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Z BLOGA' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'BLOGDAN' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'TỪ BLOG' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'จากบล็อก' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'DARI BLOG' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'DARIPADA BLOG' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'ब्लॉग से' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من المدونة' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מהבלוג' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'از وبلاگ' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'З БЛОГУ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Z BLOGU' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'FRÅN BLOGGEN' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'FRA BLOGGEN' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'BLOGISTA' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'FRA BLOGGEN' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΑΠΟ ΤΟ BLOG' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'A BLOGBÓL' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'DIN BLOG' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.blog_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '新闻动态' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '新聞動態' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '新聞動態' AS value
  UNION ALL SELECT 'en-US' AS locale, 'FROM THE BLOG' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'FROM THE BLOG' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ブログから' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '블로그 소식' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'AUS DEM BLOG' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'DU BLOG' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'DEL BLOG' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'DEL BLOG' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'DO BLOG' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'ИЗ БЛОГА' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'DAL BLOG' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'VAN DE BLOG' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Z BLOGA' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'BLOGDAN' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'TỪ BLOG' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'จากบล็อก' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'DARI BLOG' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'DARIPADA BLOG' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'ब्लॉग से' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من المدونة' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מהבלוג' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'از وبلاگ' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'З БЛОГУ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Z BLOGU' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'FRÅN BLOGGEN' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'FRA BLOGGEN' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'BLOGISTA' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'FRA BLOGGEN' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΑΠΟ ΤΟ BLOG' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'A BLOGBÓL' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'DIN BLOG' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.blog_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, 'i18n 演示' AS value
  UNION ALL SELECT 'zh-TW' AS locale, 'i18n 示範' AS value
  UNION ALL SELECT 'zh-HK' AS locale, 'i18n 示範' AS value
  UNION ALL SELECT 'en-US' AS locale, 'i18n demo' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'i18n demo' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'i18n デモ' AS value
  UNION ALL SELECT 'ko-KR' AS locale, 'i18n 데모' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'i18n-Demo' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'démo i18n' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'demo de i18n' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'demo de i18n' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'demo de i18n' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'демо i18n' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'demo i18n' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'i18n-demo' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'demo i18n' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'i18n demosu' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'bản demo i18n' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เดโม i18n' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'demo i18n' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'demo i18n' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'i18n डेमो' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'عرض i18n التوضيحي' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'הדגמת i18n' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'دمو i18n' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'демо i18n' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'ukázka i18n' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'i18n-demo' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'i18n-demo' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'i18n-demo' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'i18n-demo' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'επίδειξη i18n' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'i18n bemutató' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'demo i18n' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.brand_tagline'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '扳手科技 · 中国深圳' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '扳手科技 · 中國深圳' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '扳手科技 · 中國深圳' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'レンチテクノロジー · 中国深圳' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '렌치 테크놀로지 · 중국 선전' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Wrench Technology · Shenzhen, Chine' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Wrench Technology · Шэньчжэнь, Китай' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Wrench Technology · Shenzhen, Cina' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Wrench Technology · Shenzhen, Chiny' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Wrench Technology · Shenzhen, Çin' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Wrench Technology · Thâm Quyến, Trung Quốc' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'Wrench Technology · เซินเจิ้น ประเทศจีน' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Wrench Technology · Shenzhen, Tiongkok' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Wrench Technology · Shenzhen, China' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'Wrench Technology · शेन्झेन, चीन' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'Wrench Technology · شنتشن، الصين' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'Wrench Technology · שנג''ן, סין' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'Wrench Technology · شنژن، چین' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Wrench Technology · Шеньчжень, Китай' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Wrench Technology · Šen-čen, Čína' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Wrench Technology · Shenzhen, Kina' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Wrench Technology · Shenzhen, Kina' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Wrench Technology · Shenzhen, Kiina' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Wrench Technology · Shenzhen, Kina' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Wrench Technology · Σεντσέν, Κίνα' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Wrench Technology · Sencsen, Kína' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Wrench Technology · Shenzhen, China' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.contact_address'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '地址' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '地址' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '地址' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Address' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Address' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '住所' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주소' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Adresse' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Adresse' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Dirección' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Dirección' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Endereço' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Адрес' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Indirizzo' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Adres' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Adres' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Adres' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Địa chỉ' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ที่อยู่' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Alamat' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Alamat' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'पता' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'العنوان' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'כתובת' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'نشانی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Адреса' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Adresa' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Adress' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Adresse' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Osoite' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Adresse' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Διεύθυνση' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Cím' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Adresă' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.contact_address_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '邮箱' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '電子郵件' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '電郵' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Email' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Email' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'メール' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '이메일' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'E-Mail' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'E-mail' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Correo electrónico' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Correo electrónico' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'E-mail' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Эл. почта' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Email' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'E-mail' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'E-mail' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'E-posta' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Email' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'อีเมล' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Email' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'E-mel' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'ईमेल' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'البريد الإلكتروني' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'דוא״ל' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ایمیل' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Ел. пошта' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'E-mail' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'E-post' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'E-mail' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Sähköposti' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'E-post' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Email' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'E-mail' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'E-mail' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.contact_email_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '联系我们' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '聯絡我們' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '聯絡我們' AS value
  UNION ALL SELECT 'en-US' AS locale, 'CONTACTS' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'CONTACTS' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'お問い合わせ' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '연락처' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'CONTACT' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'CONTACTO' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'CONTACTO' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'CONTATO' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'КОНТАКТЫ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'CONTATTI' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'CONTACT' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'İLETİŞİM' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'LIÊN HỆ' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ติดต่อ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'KONTAK' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'HUBUNGI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'संपर्क' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'اتصل بنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'צור קשר' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تماس' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'КОНТАКТИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'YHTEYSTIEDOT' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΕΠΙΚΟΙΝΩΝΙΑ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'KAPCSOLAT' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'CONTACT' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.contact_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '电话' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '電話' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '電話' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Phone' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Phone' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '電話番号' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '전화' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Téléphone' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Teléfono' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Teléfono' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Telefone' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Телефон' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Telefono' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Telefoon' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Điện thoại' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'โทรศัพท์' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Telepon' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'फ़ोन' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'الهاتف' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'טלפון' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تلفن' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Телефон' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Puhelin' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Τηλέφωνο' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Telefon' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Telefon' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.contact_phone_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '联系我们' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '聯絡我們' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '聯絡我們' AS value
  UNION ALL SELECT 'en-US' AS locale, 'CONTACTS' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'CONTACTS' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'お問い合わせ' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '연락처' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'CONTACT' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'CONTACTO' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'CONTACTO' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'CONTATO' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'КОНТАКТЫ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'CONTATTI' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'CONTACT' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'İLETİŞİM' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'LIÊN HỆ' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ติดต่อ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'KONTAK' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'HUBUNGI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'संपर्क' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'اتصل بنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'צור קשר' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تماس' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'КОНТАКТИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'YHTEYSTIEDOT' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'KONTAKT' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΕΠΙΚΟΙΝΩΝΙΑ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'KAPCSOLAT' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'CONTACT' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.contact_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '© 2026 Wrench i18n 演示 · 为国际化体验而生' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '© 2026 Wrench i18n 示範 · 為國際化體驗而生' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '© 2026 Wrench i18n 示範 · 為國際化體驗而生' AS value
  UNION ALL SELECT 'en-US' AS locale, '© 2026 Wrench i18n Demo · Built for international experiences' AS value
  UNION ALL SELECT 'en-GB' AS locale, '© 2026 Wrench i18n Demo · Built for international experiences' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '© 2026 Wrench i18n デモ · 国際体験のために' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '© 2026 Wrench i18n 데모 · 국제화 경험을 위해 제작' AS value
  UNION ALL SELECT 'de-DE' AS locale, '© 2026 Wrench i18n Demo · Für internationale Erlebnisse entwickelt' AS value
  UNION ALL SELECT 'fr-FR' AS locale, '© 2026 Wrench i18n Démo · Conçu pour les expériences internationales' AS value
  UNION ALL SELECT 'es-ES' AS locale, '© 2026 Wrench i18n Demo · Creado para experiencias internacionales' AS value
  UNION ALL SELECT 'es-MX' AS locale, '© 2026 Wrench i18n Demo · Creado para experiencias internacionales' AS value
  UNION ALL SELECT 'pt-BR' AS locale, '© 2026 Wrench i18n Demo · Feito para experiências internacionais' AS value
  UNION ALL SELECT 'ru-RU' AS locale, '© 2026 Wrench i18n Демо · Создано для международного опыта' AS value
  UNION ALL SELECT 'it-IT' AS locale, '© 2026 Wrench i18n Demo · Realizzato per esperienze internazionali' AS value
  UNION ALL SELECT 'nl-NL' AS locale, '© 2026 Wrench i18n Demo · Gemaakt voor internationale ervaringen' AS value
  UNION ALL SELECT 'pl-PL' AS locale, '© 2026 Wrench i18n Demo · Stworzone dla doświadczeń międzynarodowych' AS value
  UNION ALL SELECT 'tr-TR' AS locale, '© 2026 Wrench i18n Demosu · Uluslararası deneyimler için tasarlandı' AS value
  UNION ALL SELECT 'vi-VN' AS locale, '© 2026 Wrench i18n Demo · Dành cho trải nghiệm quốc tế' AS value
  UNION ALL SELECT 'th-TH' AS locale, '© 2026 Wrench i18n เดโม · สร้างเพื่อประสบการณ์ระดับสากล' AS value
  UNION ALL SELECT 'id-ID' AS locale, '© 2026 Wrench i18n Demo · Dibuat untuk pengalaman internasional' AS value
  UNION ALL SELECT 'ms-MY' AS locale, '© 2026 Wrench i18n Demo · Dibina untuk pengalaman antarabangsa' AS value
  UNION ALL SELECT 'hi-IN' AS locale, '© 2026 Wrench i18n डेमो · अंतरराष्ट्रीय अनुभवों के लिए निर्मित' AS value
  UNION ALL SELECT 'ar-SA' AS locale, '© 2026 Wrench i18n التجريبي · صمم لتجارب عالمية' AS value
  UNION ALL SELECT 'he-IL' AS locale, '© 2026 Wrench i18n הדגמה · נבנה לחוויות בינלאומיות' AS value
  UNION ALL SELECT 'fa-IR' AS locale, '© 2026 Wrench i18n دمو · ساخته‌شده برای تجربه‌های بین‌المللی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, '© 2026 Wrench i18n Демо · Створено для міжнародного досвіду' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, '© 2026 Wrench i18n Ukázka · Vytvořeno pro mezinárodní zážitky' AS value
  UNION ALL SELECT 'sv-SE' AS locale, '© 2026 Wrench i18n Demo · Skapat för internationella upplevelser' AS value
  UNION ALL SELECT 'da-DK' AS locale, '© 2026 Wrench i18n Demo · Skabt til internationale oplevelser' AS value
  UNION ALL SELECT 'fi-FI' AS locale, '© 2026 Wrench i18n Demo · Tehty kansainvälisiä kokemuksia varten' AS value
  UNION ALL SELECT 'nb-NO' AS locale, '© 2026 Wrench i18n Demo · Laget for internasjonale opplevelser' AS value
  UNION ALL SELECT 'el-GR' AS locale, '© 2026 Wrench i18n Επίδειξη · Φτιαγμένο για διεθνείς εμπειρίες' AS value
  UNION ALL SELECT 'hu-HU' AS locale, '© 2026 Wrench i18n Demó · Nemzetközi élményekhez készült' AS value
  UNION ALL SELECT 'ro-RO' AS locale, '© 2026 Wrench i18n Demo · Creat pentru experiențe internaționale' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.footer'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '探索核心服务' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '探索核心服務' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '探索核心服務' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Explore Our Services' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Explore Our Services' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'サービスを見る' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '서비스 살펴보기' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Unsere Services entdecken' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Découvrir nos services' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Descubra nuestros servicios' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Descubre nuestros servicios' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Conheça nossos serviços' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Посмотреть услуги' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Scopri i nostri servizi' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Ontdek onze diensten' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Poznaj nasze usługi' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Hizmetlerimizi Keşfedin' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Khám phá dịch vụ của chúng tôi' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'สำรวจบริการของเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Jelajahi Layanan Kami' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Terokai Perkhidmatan Kami' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारी सेवाएँ देखें' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'استكشف خدماتنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'גלו את השירותים שלנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'خدمات ما را کشف کنید' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Переглянути наші послуги' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Prozkoumat naše služby' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Utforska våra tjänster' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Udforsk vores tjenester' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tutustu palveluihimme' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Utforsk tjenestene våre' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Εξερευνήστε τις υπηρεσίες μας' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Fedezze fel szolgáltatásainkat' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Descoperă serviciile noastre' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.hero_cta'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '企业级国际化' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '企業級國際化' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '企業級國際化' AS value
  UNION ALL SELECT 'en-US' AS locale, 'ENTERPRISE INTERNATIONALIZATION' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'ENTERPRISE INTERNATIONALISATION' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'エンタープライズ・インターナショナライゼーション' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '엔터프라이즈 국제화' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'UNTERNEHMENSINTERNATIONALISIERUNG' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'INTERNATIONALISATION D''ENTREPRISE' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'INTERNACIONALIZACIÓN EMPRESARIAL' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'INTERNACIONALIZACIÓN EMPRESARIAL' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'INTERNACIONALIZAÇÃO EMPRESARIAL' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'ИНТЕРНАЦИОНАЛИЗАЦИЯ ДЛЯ БИЗНЕСА' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'INTERNAZIONALIZZAZIONE AZIENDALE' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'BEDRIJFSINTERNATIONALISATIE' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'INTERNACJONALIZACJA PRZEDSIĘBIORSTWA' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'KURUMSAL YERELLEŞTİRME' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'QUỐC TẾ HÓA DOANH NGHIỆP' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การทำให้เป็นสากลระดับองค์กร' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'INTERNASIONALISASI PERUSAHAAN' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'PENGANTARABANGSAAN PERUSAHAAN' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'एंटरप्राइज़ इंटरनेशनलाइज़ेशन' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'عالمية المؤسسات' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'בינלאומיות ארגונית' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'بین‌المللی‌سازی سازمانی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'ІНТЕРНАЦІОНАЛІЗАЦІЯ ДЛЯ БІЗНЕСУ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'FIREMNÍ INTERNACIONALIZACE' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'FÖRETAGSINTERNATIONALISERING' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VIRKSOMHEDSINTERNATIONALISERING' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'YRITYKSEN KANSAINVÄLISTYMINEN' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'BEDRIFTSINTERNASJONALISERING' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΕΤΑΙΡΙΚΗ ΔΙΕΘΝΟΠΟΙΗΣΗ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'VÁLLALATI NEMZETKÖZIESÍTÉS' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'INTERNAȚIONALIZARE PENTRU COMPANII' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.hero_kicker'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '面向全球的产品与服务，为每一位客户提供快速、可靠的多语言体验。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '面向全球的產品與服務，為每一位客戶提供快速、可靠的多語言體驗。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '面向全球的產品與服務，為每一位客戶提供快速、可靠的多語言體驗。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Global-ready products and services, delivered with fast, reliable multilingual experiences for every customer.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Global-ready products and services, delivered with fast, reliable multilingual experiences for every customer.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'グローバル対応の製品とサービスで、すべてのお客様に迅速で信頼性の高い多言語体験をお届けします。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '글로벌 대응 제품과 서비스로 모든 고객에게 빠르고 안정적인 다국어 경험을 제공합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Weltweit einsatzbereite Produkte und Services mit schnellen, zuverlässigen mehrsprachigen Erlebnissen für jeden Kunden.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Des produits et services prêts pour l''international, offrant à chaque client une expérience multilingue rapide et fiable.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Productos y servicios listos para el mercado global, con experiencias multilingües rápidas y fiables para cada cliente.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Productos y servicios listos para el mercado global, con experiencias multilingües rápidas y fiables para cada cliente.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Produtos e serviços prontos para o mercado global, com experiências multilíngues rápidas e confiáveis para cada cliente.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Продукты и услуги, готовые к работе на мировых рынках, с быстрым и надёжным мультиязычным опытом для каждого клиента.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Prodotti e servizi pronti per il mercato globale, con esperienze multilingue veloci e affidabili per ogni cliente.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Wereldwijde producten en diensten, met snelle, betrouwbare meertalige ervaringen voor elke klant.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Produkty i usługi gotowe na rynek globalny, dostarczające każdemu klientowi szybkie i niezawodne doświadczenia wielojęzyczne.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Küresel pazara hazır ürün ve hizmetler, her müşteri için hızlı ve güvenilir çok dilli deneyimler sunar.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Sản phẩm và dịch vụ sẵn sàng cho thị trường toàn cầu, mang đến trải nghiệm đa ngôn ngữ nhanh chóng, đáng tin cậy cho mọi khách hàng.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ผลิตภัณฑ์และบริการที่พร้อมสำหรับตลาดโลก มอบประสบการณ์หลายภาษาที่รวดเร็วและเชื่อถือได้ให้กับลูกค้าทุกท่าน' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Produk dan layanan siap global, menghadirkan pengalaman multibahasa yang cepat dan andal untuk setiap pelanggan.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Produk dan perkhidmatan sedia global, memberikan pengalaman berbilang bahasa yang pantas dan boleh dipercayai kepada setiap pelanggan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'वैश्विक स्तर पर तैयार उत्पाद और सेवाएँ, हर ग्राहक को तेज़ और भरोसेमंद बहुभाषी अनुभव प्रदान करती हैं।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'منتجات وخدمات جاهزة للأسواق العالمية، تقدم تجارب متعددة اللغات سريعة وموثوقة لكل عميل.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מוצרים ושירותים מוכנים לעולם הגלובלי, עם חוויות רב-לשוניות מהירות ואמינות לכל לקוח.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'محصولات و خدمات آماده برای بازارهای جهانی، با تجربه‌های چندزبانه سریع و قابل اعتماد برای هر مشتری.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Продукти та послуги, готові до роботи на світових ринках, зі швидким і надійним мультимовним досвідом для кожного клієнта.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Produkty a služby připravené pro globální trh, které každému zákazníkovi nabízejí rychlý a spolehlivý vícejazyčný zážitek.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Globalt redo produkter och tjänster med snabba och pålitliga flerspråkiga upplevelser för varje kund.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Globalt klare produkter og tjenester med hurtige og pålidelige flersproglige oplevelser til enhver kunde.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Maailmanlaajuisesti valmiit tuotteet ja palvelut tarjoavat jokaiselle asiakkaalle nopean ja luotettavan monikielisen kokemuksen.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Globalt klare produkter og tjenester med raske og pålitelige flerspråklige opplevelser for hver kunde.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Προϊόντα και υπηρεσίες έτοιμα για παγκόσμιες αγορές, με γρήγορες και αξιόπιστες πολυγλωσσικές εμπειρίες για κάθε πελάτη.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Globális piacra kész termékek és szolgáltatások, gyors és megbízható többnyelvű élménnyel minden ügyfél számára.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Produse și servicii pregătite pentru piața globală, cu experiențe multilingve rapide și fiabile pentru fiecare client.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.hero_subtitle'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '助力您的业务成功' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '助力您的業務成功' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '助力您的業務成功' AS value
  UNION ALL SELECT 'en-US' AS locale, 'WE ARE HERE FOR YOUR BUSINESS SUCCESS' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'WE ARE HERE FOR YOUR BUSINESS SUCCESS' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'お客様のビジネスの成功のために' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '귀사의 비즈니스 성공을 위해 함께합니다' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'WIR SIND FÜR IHREN GESCHÄFTSERFOLG DA' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'NOUS SOMMES LÀ POUR LA RÉUSSITE DE VOTRE ENTREPRISE' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'ESTAMOS AQUÍ PARA EL ÉXITO DE SU NEGOCIO' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'ESTAMOS AQUÍ PARA EL ÉXITO DE TU NEGOCIO' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'ESTAMOS AQUI PARA O SUCESSO DO SEU NEGÓCIO' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'МЫ ПОМОГАЕМ ВАШЕМУ БИЗНЕСУ ДОБИТЬСЯ УСПЕХА' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'SIAMO QUI PER IL SUCCESSO DELLA TUA AZIENDA' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'WIJ STAAN KLAAR VOOR UW ZAKELIJK SUCCES' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'JESTEŚMY PO TO, BY TWÓJ BIZNES ODNIÓSŁ SUKCES' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'İŞİNİZİN BAŞARISI İÇİN BURADAYIZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'CHÚNG TÔI ĐỒNG HÀNH CÙNG THÀNH CÔNG CỦA DOANH NGHIỆP BẠN' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เราพร้อมเคียงข้างความสำเร็จทางธุรกิจของคุณ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'KAMI HADIR UNTUK KESUKSESAN BISNIS ANDA' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'KAMI DI SINI UNTUK KEJAYAAN PERNIAGAAN ANDA' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हम आपके व्यवसाय की सफलता के लिए यहाँ हैं' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'نحن هنا لنجاح أعمالك' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אנחנו כאן להצלחת העסק שלך' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ما برای موفقیت کسب‌وکار شما اینجاییم' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'МИ ПОРУЧ ІЗ ВАШИМ БІЗНЕСОМ ЗАРАДИ УСПІХУ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'JSME ZDE PRO ÚSPĚCH VAŠEHO PODNIKÁNÍ' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VI FINNS HÄR FÖR DIN VERKSAMHETS FRAMGÅNG' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VI ER HER FOR DIN FORRETNINGSMÆSSIGE SUCCES' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'OLEMME TÄÄLLÄ LIIKETOIMINTASI MENESTYKSEKSI' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'VI ER HER FOR DIN FORRETNINGSMESSIGE SUKSESS' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΕΙΜΑΣΤΕ ΕΔΩ ΓΙΑ ΤΗΝ ΕΠΙΤΥΧΙΑ ΤΗΣ ΕΠΙΧΕΙΡΗΣΗΣ ΣΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'AZÖN ÜZLETI SIKERÉÉRT VAGYUNK ITT' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'SUNTEM AICI PENTRU SUCCESUL AFACERII TALE' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.hero_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '让每一款产品都能被每一种语言理解，基础设施可从单个页面扩展至全球平台。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '讓每一款產品都能被每一種語言理解，基礎設施可從單一頁面擴展至全球平台。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '讓每一款產品都能被每一種語言理解，基礎設施可從單一頁面擴展至全球平台。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Make every product understandable in every language, with infrastructure that scales from a single page to a global platform.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Make every product understandable in every language, with infrastructure that scales from a single page to a global platform.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '単一ページからグローバルプラットフォームまで拡張できる基盤で、あらゆる製品をあらゆる言語で理解できるようにします。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '단일 페이지에서 글로벌 플랫폼까지 확장되는 인프라로 모든 제품이 모든 언어로 이해될 수 있게 합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Jedes Produkt in jeder Sprache verständlich machen – mit Infrastruktur, die von einer einzelnen Seite bis zur globalen Plattform skaliert.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Rendre chaque produit compréhensible dans toutes les langues, avec une infrastructure qui évolue d''une simple page à une plateforme mondiale.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Hacer que cada producto se entienda en todos los idiomas, con infraestructura que escala de una sola página a una plataforma global.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Hacer que cada producto se entienda en todos los idiomas, con infraestructura que escala de una sola página a una plataforma global.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Tornar cada produto compreensível em todos os idiomas, com infraestrutura que escala de uma única página a uma plataforma global.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Сделать каждый продукт понятным на любом языке — с инфраструктурой, масштабируемой от одной страницы до глобальной платформы.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Rendere ogni prodotto comprensibile in ogni lingua, con un''infrastruttura che scala da una singola pagina a una piattaforma globale.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Elk product begrijpelijk maken in elke taal, met infrastructuur die schaalt van één pagina tot een wereldwijd platform.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Sprawić, by każdy produkt był zrozumiały w każdym języku, dzięki infrastrukturze skalującej się od jednej strony po globalną platformę.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Tek bir sayfadan küresel platforma ölçeklenebilen altyapıyla her ürünü her dilde anlaşılır kılmak.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Làm cho mọi sản phẩm đều dễ hiểu bằng mọi ngôn ngữ, với hạ tầng mở rộng từ một trang đơn lẻ đến nền tảng toàn cầu.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ทำให้ทุกผลิตภัณฑ์เข้าใจได้ในทุกภาษา ด้วยโครงสร้างพื้นฐานที่ขยายจากหน้าเดียวสู่แพลตฟอร์มระดับโลก' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Membuat setiap produk dapat dipahami dalam semua bahasa, dengan infrastruktur yang berskala dari satu halaman hingga platform global.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Menjadikan setiap produk mudah difahami dalam semua bahasa, dengan infrastruktur yang berskala daripada satu halaman kepada platform global.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हर उत्पाद को हर भाषा में समझने योग्य बनाना, ऐसे अवसंरचना के साथ जो एक पेज से वैश्विक प्लेटफ़ॉर्म तक बढ़ती है।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'جعل كل منتج مفهومًا بكل لغة، ببنية تحتية تتوسع من صفحة واحدة إلى منصة عالمية.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'להפוך כל מוצר למובן בכל שפה, עם תשתית שמתרחבת מדף בודד לפלטפורמה גלובלית.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'هر محصول را به همه زبان‌ها قابل فهم کنیم، با زیرساختی که از یک صفحه تا یک پلتفرم جهانی مقیاس می‌گیرد.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Зробити кожен продукт зрозумілим будь-якою мовою — з інфраструктурою, що масштабується від однієї сторінки до глобальної платформи.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Udělat každý produkt srozumitelným v každém jazyce, s infrastrukturou, která škáluje od jedné stránky po globální platformu.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Göra varje produkt förståelig på alla språk, med infrastruktur som skalar från en sida till en global plattform.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Gøre hvert produkt forståeligt på alle sprog, med infrastruktur der skalerer fra én side til en global platform.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tehdä jokaisesta tuotteesta ymmärrettävä kaikilla kielillä – infrastruktuurilla, joka skaalautuu yksittäisestä sivusta maailmanlaajuiseksi alustaksi.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Gjøre hvert produkt forståelig på alle språk, med infrastruktur som skalerer fra én side til en global plattform.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Να γίνεται κάθε προϊόν κατανοητό σε κάθε γλώσσα, με υποδομή που κλιμακώνεται από μία σελίδα έως μια παγκόσμια πλατφόρμα.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Minden terméket minden nyelven érthetővé tenni, olyan infrastruktúrával, amely egyetlen oldaltól a globális platformig skálázódik.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Să facem fiecare produs înțeles în orice limbă, cu o infrastructură care scalează de la o singură pagină la o platformă globală.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.mission_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '我们的使命' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '我們的使命' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '我們的使命' AS value
  UNION ALL SELECT 'en-US' AS locale, 'OUR MISSION' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'OUR MISSION' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちの使命' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '우리의 사명' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'UNSERE MISSION' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'NOTRE MISSION' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'NUESTRA MISIÓN' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'NUESTRA MISIÓN' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'NOSSA MISSÃO' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'НАША МИССИЯ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'LA NOSTRA MISSIONE' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'ONZE MISSIE' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'NASZA MISJA' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'MİSYONUMUZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'SỨ MỆNH CỦA CHÚNG TÔI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'พันธกิจของเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'MISI KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'MISI KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारा मिशन' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'مهمتنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'המשימה שלנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'مأموریت ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'НАША МІСІЯ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'NAŠE POSLÁNÍ' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VÅRT UPPDRAG' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VORES MISSION' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'TEHTÄVÄMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'VÅRT OPPDRAG' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Η ΑΠΟΣΤΟΛΗ ΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'KÜLDETÉSÜNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'MISIUNEA NOASTRĂ' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.mission_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '我们的使命' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '我們的使命' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '我們的使命' AS value
  UNION ALL SELECT 'en-US' AS locale, 'OUR MISSION' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'OUR MISSION' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちの使命' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '우리의 사명' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'UNSERE MISSION' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'NOTRE MISSION' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'NUESTRA MISIÓN' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'NUESTRA MISIÓN' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'NOSSA MISSÃO' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'НАША МИССИЯ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'LA NOSTRA MISSIONE' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'ONZE MISSIE' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'NASZA MISJA' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'MİSYONUMUZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'SỨ MỆNH CỦA CHÚNG TÔI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'พันธกิจของเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'MISI KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'MISI KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारा मिशन' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'مهمتنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'המשימה שלנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'مأموریت ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'НАША МІСІЯ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'NAŠE POSLÁNÍ' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VÅRT UPPDRAG' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VORES MISSION' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'TEHTÄVÄMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'VÅRT OPPDRAG' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Η ΑΠΟΣΤΟΛΗ ΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'KÜLDETÉSÜNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'MISIUNEA NOASTRĂ' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.mission_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '关于我们' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '關於我們' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '關於我們' AS value
  UNION ALL SELECT 'en-US' AS locale, 'About Us' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'About Us' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちについて' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '회사 소개' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Über uns' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'À propos' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Sobre nosotros' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Sobre nosotros' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Sobre nós' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'О нас' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Chi siamo' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Over ons' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'O nas' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Hakkımızda' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Về chúng tôi' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เกี่ยวกับเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Tentang Kami' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Tentang Kami' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारे बारे में' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من نحن' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אודותינו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'درباره ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Про нас' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'O nás' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Om oss' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Om os' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tietoa meistä' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Om oss' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Σχετικά με εμάς' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Rólunk' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Despre noi' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.nav_about'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '联系我们' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '聯絡我們' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '聯絡我們' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Contact Us' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Contact Us' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'お問い合わせ' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '문의하기' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Kontakt' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Contactez-nous' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Contáctenos' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Contáctanos' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Fale conosco' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Свяжитесь с нами' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Contattaci' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Contact' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Kontakt' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'İletişim' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Liên hệ' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ติดต่อเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Hubungi Kami' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Hubungi Kami' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'संपर्क करें' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'اتصل بنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'צרו קשר' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تماس با ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Зв''яжіться з нами' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Kontaktujte nás' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Kontakta oss' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Kontakt os' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Ota yhteyttä' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Kontakt oss' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Επικοινωνία' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Kapcsolat' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Contactați-ne' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.nav_contact'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '新闻动态' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '新聞動態' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '新聞動態' AS value
  UNION ALL SELECT 'en-US' AS locale, 'News' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'News' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ニュース' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '뉴스' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'News' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Actualités' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Noticias' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Noticias' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Notícias' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Новости' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Notizie' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Nieuws' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Aktualności' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Haberler' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Tin tức' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ข่าวสาร' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Berita' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Berita' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'समाचार' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'الأخبار' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'חדשות' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'اخبار' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Новини' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Novinky' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Nyheter' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Nyheder' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Uutiset' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Nyheter' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Νέα' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Hírek' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Știri' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.nav_news'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '订单详情演示 →' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '訂單詳情示範 →' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '訂單詳情示範 →' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Order Detail Demo →' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Order Detail Demo →' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '注文詳細デモ →' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '주문 상세 데모 →' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Bestelldetails-Demo →' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Démo détails de commande →' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Demo de detalles del pedido →' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Demo de detalles del pedido →' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Demonstração de detalhes do pedido →' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Демо деталей заказа →' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Demo dettagli ordine →' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Bestelldetails-demo →' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Demo szczegółów zamówienia →' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Sipariş Ayrıntıları Demosu →' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Demo chi tiết đơn hàng →' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เดโมรายละเอียดคำสั่งซื้อ →' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Demo Detail Pesanan →' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Demo Butiran Pesanan →' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'ऑर्डर विवरण डेमो →' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'عرض تفاصيل الطلب التوضيحي →' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'הדגמת פרטי הזמנה →' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'دمو جزئیات سفارش →' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Демо деталей замовлення →' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Ukázka detailů objednávky →' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Demo av orderdetaljer →' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Demo af ordredetaljer →' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tilauksen tietojen demo →' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Demo av ordredetaljer →' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Επίδειξη λεπτομερειών παραγγελίας →' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Rendelésrészletek demó →' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Demo detalii comandă →' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.nav_order_cta'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '核心服务' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '核心服務' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '核心服務' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Core Services' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Core Services' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '主なサービス' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '핵심 서비스' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Kernleistungen' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Services principaux' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Servicios principales' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Servicios principales' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Serviços principais' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Основные услуги' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Servizi principali' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Kernservices' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Główne usługi' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Temel Hizmetler' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Dịch vụ cốt lõi' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'บริการหลัก' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Layanan Utama' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Perkhidmatan Utama' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'मुख्य सेवाएँ' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'الخدمات الأساسية' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'שירותי הליבה' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'خدمات اصلی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Основні послуги' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Hlavní služby' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Kärntjänster' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Kerneydelser' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Keskeiset palvelut' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Kjernejenester' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Βασικές υπηρεσίες' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Alapszolgáltatások' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Servicii principale' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.nav_services'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '团队' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '團隊' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '團隊' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Team' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Team' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'チーム' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '팀' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Team' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Équipe' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Equipo' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Equipo' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Equipe' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Команда' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Team' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Team' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Zespół' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Ekip' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Đội ngũ' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ทีมงาน' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Tim' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Pasukan' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'टीम' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'الفريق' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'הצוות' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تیم' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Команда' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Tým' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Team' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Team' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tiimi' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Team' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Ομάδα' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Csapat' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Echipă' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.nav_team'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '在网关层完成 JSON 响应与页面内容的翻译，无需改动业务代码。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '在閘道層完成 JSON 回應與頁面內容的翻譯，無需改動業務程式碼。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '在閘道層完成 JSON 回應與頁面內容的翻譯，無需改動業務程式碼。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Gateway-level translation for JSON responses and page content without touching business code.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Gateway-level translation for JSON responses and page content without touching business code.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ビジネスコードに手を入れずに、JSON レスポンスとページ内容をゲートウェイ層で翻訳します。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '비즈니스 코드를 건드리지 않고 게이트웨이 계층에서 JSON 응답과 페이지 콘텐츠를 번역합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Übersetzung von JSON-Antworten und Seiteninhalten auf Gateway-Ebene, ohne Geschäftscode zu ändern.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Traduction au niveau de la passerelle des réponses JSON et du contenu des pages, sans toucher au code métier.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Traducción en la pasarela de respuestas JSON y contenido de páginas sin tocar el código de negocio.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Traducción en la pasarela de respuestas JSON y contenido de páginas sin tocar el código de negocio.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Tradução no gateway de respostas JSON e conteúdo de páginas sem alterar o código de negócio.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Перевод JSON-ответов и содержимого страниц на уровне шлюза без изменения бизнес-кода.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Traduzione a livello di gateway di risposte JSON e contenuti delle pagine senza toccare il codice applicativo.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Vertaling op gatewayniveau van JSON-antwoorden en paginacontent zonder bedrijfscode aan te raken.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Tłumaczenie odpowiedzi JSON i treści stron na poziomie bramy bez ingerencji w kod biznesowy.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'İş koduna dokunmadan JSON yanıtlarını ve sayfa içeriğini ağ geçidi düzeyinde çevirir.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Dịch phản hồi JSON và nội dung trang ở tầng cổng mà không đụng đến mã nghiệp vụ.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'แปลผลลัพธ์ JSON และเนื้อหาหน้าเว็บที่ระดับเกตเวย์โดยไม่ต้องแตะโค้ดธุรกิจ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Menerjemahkan respons JSON dan konten halaman di tingkat gateway tanpa menyentuh kode bisnis.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Menterjemah respons JSON dan kandungan halaman di peringkat pintu masuk tanpa menyentuh kod perniagaan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'व्यावसायिक कोड को छुए बिना गेटवे स्तर पर JSON प्रतिक्रियाओं और पेज सामग्री का अनुवाद।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'ترجمة استجابات JSON ومحتوى الصفحات على مستوى البوابة دون المساس بكود العمل.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'תרגום תגובות JSON ותוכן דפים בשכבת השער בלי לגעת בקוד העסקי.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ترجمه پاسخ‌های JSON و محتوای صفحه در سطح درگاه بدون دست زدن به کد تجاری.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Переклад JSON-відповідей і вмісту сторінок на рівні шлюзу без зміни бізнес-коду.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Překlad odpovědí JSON a obsahu stránek na úrovni brány bez zásahu do obchodního kódu.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Översättning av JSON-svar och sidinnehåll på gatewaynivå utan att röra affärskoden.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Oversættelse af JSON-svar og sideindhold på gateway-niveau uden at ændre forretningskode.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'JSON-vastausten ja sivusisällön kääntäminen yhdyskäytävätasolla liiketoimintakoodiin koskematta.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Oversettelse av JSON-svar og sideinnhold på gateway-nivå uten å endre forretningskode.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Μετάφραση αποκρίσεων JSON και περιεχομένου σελίδων σε επίπεδο πύλης χωρίς αλλαγή επιχειρηματικού κώδικα.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'JSON-válaszok és oldaltartalom fordítása átjárószinten, az üzleti kód módosítása nélkül.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Traducerea răspunsurilor JSON și a conținutului paginilor la nivel de gateway fără a modifica codul de business.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service1_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, 'Web 与 API 本地化' AS value
  UNION ALL SELECT 'zh-TW' AS locale, 'Web 與 API 在地化' AS value
  UNION ALL SELECT 'zh-HK' AS locale, 'Web 與 API 在地化' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Web & API Localization' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Web & API Localisation' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'Web と API のローカライズ' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '웹 및 API 현지화' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Web- und API-Lokalisierung' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Localisation Web et API' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Localización de web y API' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Localización de web y API' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Localização de web e API' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Локализация веб-сайтов и API' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Localizzazione Web e API' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Lokalisatie van web en API' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Lokalizacja stron i API' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Web ve API Yerelleştirme' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Bản địa hóa Web & API' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การแปลเว็บและ API' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Pelokalan Web & API' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Penyetempatan Web & API' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'वेब और API स्थानीयकरण' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'ترجمة الويب وواجهات API' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'לוקליזציה של אתרים ו-API' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'بومی‌سازی وب و API' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Локалізація веб-сайтів і API' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Lokalizace webu a API' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Lokalisering av webb och API' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Lokalisering af web og API' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Verkkosivujen ja API:ien lokalisointi' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Lokalisering av nett og API' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Εντοπισμός ιστού και API' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Web és API lokalizáció' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Localizare web și API' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service1_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '一个平台管理词条、译文、审校流程与发布快照。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '一個平台管理詞條、譯文、審校流程與發布快照。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '一個平台管理詞條、譯文、審校流程與發布快照。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'One catalog for keys, translations, review flow and release snapshots.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'One catalogue for keys, translations, review flow and release snapshots.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'キー、翻訳、レビューフロー、リリーススナップショットを一つのカタログで管理します。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '키, 번역, 검토 흐름, 릴리스 스냅샷을 하나의 카탈로그에서 관리합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Ein Katalog für Schlüssel, Übersetzungen, Review-Workflows und Release-Snapshots.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Un seul catalogue pour les clés, les traductions, le flux de relecture et les instantanés de publication.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Un único catálogo para claves, traducciones, flujo de revisión e instantáneas de publicación.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Un único catálogo para claves, traducciones, flujo de revisión e instantáneas de publicación.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Um único catálogo para chaves, traduções, fluxo de revisão e snapshots de publicação.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Единый каталог для ключей, переводов, процесса проверки и снимков релизов.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Un unico catalogo per chiavi, traduzioni, flusso di revisione e snapshot di rilascio.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Eén catalogus voor sleutels, vertalingen, beoordelingsproces en releasesnapshots.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Jeden katalog na klucze, tłumaczenia, proces recenzji i migawki wydań.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Anahtarlar, çeviriler, inceleme akışı ve sürüm anlık görüntüleri için tek katalog.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Một danh mục duy nhất cho khóa, bản dịch, quy trình duyệt và bản chụp phát hành.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'แคตตาล็อกเดียวสำหรับคีย์ คำแปล กระบวนการตรวจทาน และสแนปช็อตการเผยแพร่' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Satu katalog untuk kunci, terjemahan, alur tinjauan, dan snapshot rilis.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Satu katalog untuk kunci, terjemahan, aliran semakan dan snapshot pelepasan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'कुंजियों, अनुवादों, समीक्षा प्रवाह और रिलीज़ स्नैपशॉट के लिए एक ही सूची।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'فهرس واحد للمفاتيح والترجمات ودورة المراجعة ولقطات الإصدارات.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'קטלוג אחד למפתחות, תרגומים, תהליך סקירה ותמונות מצב של גרסאות.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'یک فهرست برای کلیدها، ترجمه‌ها، جریان بازبینی و نماهای لحظه‌ای انتشار.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Єдиний каталог для ключів, перекладів, процесу перевірки та знімків релізів.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Jeden katalog pro klíče, překlady, průběh recenze a snímky vydání.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'En katalog för nycklar, översättningar, granskningsflöde och release-ögonblicksbilder.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Én katalog til nøgler, oversættelser, gennemgangsflow og release-snapshots.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Yksi luettelo avaimille, käännöksille, arviointiprosessille ja julkaisutilannekuville.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Én katalog for nøkler, oversettelser, gjennomgangsflyt og utgivelsesøyeblikksbilder.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Ένας κατάλογος για κλειδιά, μεταφράσεις, ροή ελέγχου και στιγμιότυπα εκδόσεων.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Egyetlen katalógus a kulcsokhoz, fordításokhoz, ellenőrzési folyamathoz és kiadási pillanatképekhez.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Un singur catalog pentru chei, traduceri, fluxul de recenzie și instantaneele de lansare.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service2_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '内容运营' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '內容營運' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '內容營運' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Content Operations' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Content Operations' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'コンテンツ運営' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '콘텐츠 운영' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Content-Betrieb' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Opérations de contenu' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Operaciones de contenido' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Operaciones de contenido' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Operações de conteúdo' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Управление контентом' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Operazioni sui contenuti' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Contentbeheer' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Zarządzanie treścią' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'İçerik Operasyonları' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Vận hành nội dung' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การดำเนินงานเนื้อหา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Operasi Konten' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Operasi Kandungan' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'कंटेंट संचालन' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'عمليات المحتوى' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'תפעול תוכן' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'عملیات محتوا' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Управління контентом' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Provoz obsahu' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Innehållsdrift' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Indholdsdrift' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Sisältötoiminnot' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Innholdsdrift' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Διαχείριση περιεχομένου' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Tartalomüzemeltetés' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Operațiuni de conținut' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service2_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '语言注册、回退链与别名规则，几分钟即可配置完成。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '語言註冊、回退鏈與別名規則，幾分鐘即可設定完成。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '語言註冊、回退鏈與別名規則，幾分鐘即可設定完成。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Locale registry, fallback chains and alias rules ready to configure in minutes.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Locale registry, fallback chains and alias rules ready to configure in minutes.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ロケール登録、フォールバックチェーン、エイリアスルールを数分で設定できます。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '로케일 등록, 폴백 체인, 별칭 규칙을 몇 분 만에 설정할 수 있습니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Locale-Registrierung, Fallback-Ketten und Alias-Regeln in wenigen Minuten konfiguriert.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Registre des locales, chaînes de repli et règles d''alias prêts à configurer en quelques minutes.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Registro de locales, cadenas de respaldo y reglas de alias listos para configurar en minutos.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Registro de locales, cadenas de respaldo y reglas de alias listos para configurar en minutos.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Registro de locales, cadeias de fallback e regras de alias prontos para configurar em minutos.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Реестр локалей, цепочки резервов и правила псевдонимов настраиваются за считанные минуты.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Registro delle localizzazioni, catene di fallback e regole di alias pronti da configurare in pochi minuti.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Localeregister, fallbackketens en aliasregels zijn binnen enkele minuten te configureren.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Rejestr ustawień regionalnych, łańcuchy zastępcze i reguły aliasów gotowe do skonfigurowania w kilka minut.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Yerel ayar kaydı, yedekleme zincirleri ve takma ad kuralları dakikalar içinde yapılandırılabilir.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Đăng ký ngôn ngữ, chuỗi dự phòng và quy tắc bí danh sẵn sàng cấu hình trong vài phút.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การลงทะเบียนภาษา ห่วงโซ่การสำรอง และกฎนามแฝงพร้อมตั้งค่าได้ภายในไม่กี่นาที' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Registrasi lokal, rantai fallback, dan aturan alias siap dikonfigurasi dalam hitungan menit.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Pendaftaran tempatan, rantaian sandaran dan peraturan alias sedia dikonfigurasi dalam beberapa minit.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'लोकेल पंजीकरण, फ़ॉलबैक श्रृंखलाएँ और उपनाम नियम कुछ ही मिनटों में कॉन्फ़िगर करने के लिए तैयार।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'سجل اللغات وسلاسل الاحتياط وقواعد الأسماء المستعارة جاهزة للتهيئة في دقائق.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'רישום לוקליזציות, שרשראות גיבוי וכללי כינויים מוכנים להגדרה תוך דקות.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ثبت زبان، زنجیره‌های جایگزین و قوانین نام مستعار آماده پیکربندی در چند دقیقه.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Реєстр локалей, ланцюжки резервів і правила псевдонімів готові до налаштування за кілька хвилин.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Registr lokalizací, záložní řetězce a pravidla aliasů připravené k nastavení během několika minut.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Lokalregistrering, fallback-kedjor och aliasregler klara att konfigurera på några minuter.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Lokaleregistrering, fallback-kæder og aliasregler klar til konfiguration på få minutter.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Kielirekisteri, varaketjut ja aliassäännöt valmiina määritettäviksi minuuteissa.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Lokaleregistrering, fallback-kjeder og aliasregler klare til å konfigurere på minutter.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Μητρώο τοπικών ρυθμίσεων, αλυσίδες εφεδρικών και κανόνες ψευδωνύμων έτοιμα για ρύθμιση σε λίγα λεπτά.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Területi beállítások nyilvántartása, tartalék láncok és alias szabályok percek alatt konfigurálhatók.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Registrul localizărilor, lanțurile de rezervă și regulile de alias gata de configurat în câteva minute.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service3_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '语言策略' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '語言策略' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '語言策略' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Locale Strategy' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Locale Strategy' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ロケール戦略' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '로케일 전략' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Locale-Strategie' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Stratégie linguistique' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Estrategia de idiomas' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Estrategia de idiomas' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Estratégia de idiomas' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Языковая стратегия' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Strategia linguistica' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Taalstrategie' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Strategia językowa' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Yerel Ayar Stratejisi' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Chiến lược ngôn ngữ' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'กลยุทธ์ภาษา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Strategi Lokal' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Strategi Tempatan' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'लोकेल रणनीति' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'استراتيجية اللغات' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אסטרטגיית לוקליזציה' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'راهبرد زبان' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Мовна стратегія' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Jazyková strategie' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Språkstrategi' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Sprogstrategi' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Kielistrategia' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Språkstrategi' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Στρατηγική τοπικών ρυθμίσεων' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Nyelvi stratégia' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Strategie lingvistică' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service3_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '侧车快照、本地缓存与面向各运行时的实时分发。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '側車快照、本地快取與面向各執行時的即時分發。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '側車快照、本地快取與面向各執行時的即時分發。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Sidecar snapshots, local cache and real-time distribution to every runtime.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Sidecar snapshots, local cache and real-time distribution to every runtime.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'サイドカースナップショット、ローカルキャッシュ、各ランタイムへのリアルタイム配信。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '사이드카 스냅샷, 로컬 캐시 및 모든 런타임에 대한 실시간 배포.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Sidecar-Snapshots, lokaler Cache und Echtzeit-Auslieferung an jede Laufzeitumgebung.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Instantanés sidecar, cache local et diffusion en temps réel vers chaque environnement d''exécution.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Instantáneas sidecar, caché local y distribución en tiempo real a cada entorno de ejecución.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Instantáneas sidecar, caché local y distribución en tiempo real a cada entorno de ejecución.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Snapshots do sidecar, cache local e distribuição em tempo real para cada ambiente de execução.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Снимки сайдкара, локальный кэш и доставка в реальном времени в каждую среду выполнения.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Istantanee sidecar, cache locale e distribuzione in tempo reale a ogni runtime.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Sidecar-snapshots, lokale cache en realtime levering aan elke runtime.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Migawki sidecara, lokalny cache i dystrybucja w czasie rzeczywistym do każdego środowiska uruchomieniowego.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Sidecar anlık görüntüleri, yerel önbellek ve her çalışma zamanına gerçek zamanlı dağıtım.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Bản chụp sidecar, bộ nhớ đệm cục bộ và phân phối thời gian thực đến mọi môi trường chạy.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'สแนปช็อตไซด์คาร์ แคชในเครื่อง และการกระจายแบบเรียลไทม์ไปยังทุกสภาพแวดล้อมรันไทม์' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Snapshot sidecar, cache lokal, dan distribusi real-time ke setiap runtime.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Snapshot sidecar, cache tempatan dan pengedaran masa nyata ke setiap masa jalan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'साइडकार स्नैपशॉट, स्थानीय कैश और हर रनटाइम तक रीयल-टाइम वितरण।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'لقطات Sidecar والتخزين المؤقت المحلي والتوزيع الفوري إلى كل بيئة تشغيل.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'תמונות מצב של Sidecar, מטמון מקומי והפצה בזמן אמת לכל סביבת ריצה.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'نماهای لحظه‌ای Sidecar، کش محلی و توزیع در زمان واقعی به هر محیط اجرا.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Знімки сайдкара, локальний кеш і розповсюдження в реальному часі до кожного середовища виконання.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Snímky sidecaru, místní mezipaměť a distribuce v reálném čase do každého běhového prostředí.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Sidecar-ögonblicksbilder, lokal cache och realtidsdistribution till varje körmiljö.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Sidecar-snapshots, lokal cache og realtidsdistribution til enhver runtime.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Sidecar-tilannekuvat, paikallinen välimuisti ja reaaliaikainen jakelu jokaiseen ajonaikaiseen ympäristöön.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Sidecar-øyeblikksbilder, lokal hurtigbuffer og sanntidsdistribusjon til hvert kjøretidsmiljø.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Στιγμιότυπα sidecar, τοπική προσωρινή μνήμη και διανομή σε πραγματικό χρόνο σε κάθε περιβάλλον εκτέλεσης.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Sidecar-pillanatképek, helyi gyorsítótár és valós idejű terjesztés minden futtatókörnyezetbe.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Instantanee sidecar, cache local și distribuție în timp real către fiecare runtime.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service4_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '运行时分发' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '執行時分發' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '執行時分發' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Runtime Delivery' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Runtime Delivery' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ランタイム配信' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '런타임 배포' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Laufzeit-Auslieferung' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Diffusion à l''exécution' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Entrega en tiempo de ejecución' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Entrega en tiempo de ejecución' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Entrega em tempo de execução' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Доставка во время выполнения' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Consegna a runtime' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Levering tijdens runtime' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Dostarczanie w czasie działania' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Çalışma Zamanı Teslimi' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Phân phối thời gian chạy' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การส่งมอบขณะรันไทม์' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Pengiriman Runtime' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Penghantaran Masa Jalan' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'रनटाइम वितरण' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'التسليم أثناء التشغيل' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אספקה בזמן ריצה' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'توزیع در زمان اجرا' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Доставка під час виконання' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Doručení za běhu' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Leverans i drift' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Levering under kørsel' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Jakelu ajonaikaisesti' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Levering under kjøring' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Παράδοση κατά την εκτέλεση' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Futásidejű kézbesítés' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Livrare la runtime' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.service4_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '从词条管理到运行时分发，提供全球化产品说好每一种语言所需的一切。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '從詞條管理到執行時分發，提供全球化產品說好每一種語言所需的一切。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '從詞條管理到執行時分發，提供全球化產品說好每一種語言所需的一切。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'From message management to runtime delivery, everything a global product needs to speak every language.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'From message management to runtime delivery, everything a global product needs to speak every language.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'メッセージ管理からランタイム配信まで、グローバル製品がすべての言語を話すために必要なものをすべて提供します。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '메시지 관리부터 런타임 배포까지, 글로벌 제품이 모든 언어를 구사하는 데 필요한 모든 것을 제공합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Von der Nachrichtenverwaltung bis zur Auslieferung zur Laufzeit – alles, was ein globales Produkt braucht, um jede Sprache zu sprechen.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'De la gestion des messages à la diffusion à l''exécution, tout ce dont un produit mondial a besoin pour parler toutes les langues.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Desde la gestión de mensajes hasta la entrega en tiempo de ejecución, todo lo que un producto global necesita para hablar todos los idiomas.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Desde la gestión de mensajes hasta la entrega en tiempo de ejecución, todo lo que un producto global necesita para hablar todos los idiomas.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Do gerenciamento de mensagens à entrega em tempo de execução, tudo o que um produto global precisa para falar todos os idiomas.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'От управления сообщениями до доставки во время выполнения — всё необходимое глобальному продукту, чтобы говорить на всех языках.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Dalla gestione dei messaggi alla distribuzione a runtime, tutto ciò che serve a un prodotto globale per parlare ogni lingua.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Van berichtbeheer tot levering tijdens runtime: alles wat een wereldwijd product nodig heeft om elke taal te spreken.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Od zarządzania komunikatami po dostarczanie w czasie działania — wszystko, czego globalny produkt potrzebuje, by mówić w każdym języku.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Mesaj yönetiminden çalışma zamanı dağıtımına kadar, küresel bir ürünün her dili konuşması için ihtiyaç duyduğu her şey.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Từ quản lý thông điệp đến phân phối thời gian chạy, mọi thứ một sản phẩm toàn cầu cần để nói mọi ngôn ngữ.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ตั้งแต่การจัดการข้อความไปจนถึงการส่งมอบขณะรันไทม์ ทุกสิ่งที่ผลิตภัณฑ์ระดับโลกต้องการเพื่อพูดได้ทุกภาษา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Dari pengelolaan pesan hingga pengiriman saat runtime, semua yang dibutuhkan produk global untuk berbicara dalam semua bahasa.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Daripada pengurusan mesej hingga penghantaran semasa masa jalan, semua yang diperlukan produk global untuk bercakap semua bahasa.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'संदेश प्रबंधन से लेकर रनटाइम वितरण तक, एक वैश्विक उत्पाद को हर भाषा बोलने के लिए जो कुछ चाहिए, वह सब।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من إدارة الرسائل إلى التسليم أثناء التشغيل، كل ما يحتاجه المنتج العالمي ليتحدث بكل اللغات.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מניהול הודעות ועד אספקה בזמן ריצה — כל מה שמוצר גלובלי צריך כדי לדבר בכל שפה.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'از مدیریت پیام‌ها تا توزیع در زمان اجرا، هر چیزی که یک محصول جهانی برای صحبت به همه زبان‌ها نیاز دارد.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Від управління повідомленнями до доставки під час виконання — усе, що потрібно глобальному продукту, щоб говорити всіма мовами.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Od správy zpráv po doručení za běhu – vše, co globální produkt potřebuje, aby mluvil všemi jazyky.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Från meddelandehantering till leverans i drift – allt en global produkt behöver för att tala alla språk.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Fra meddelelsesstyring til levering under kørsel – alt hvad et globalt produkt behøver for at tale alle sprog.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Viestienhallinnasta ajonaikaiseen jakeluun – kaikki mitä maailmanlaajuinen tuote tarvitsee puhuakseen jokaista kieltä.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Fra meldingsadministrasjon til levering under kjøring – alt et globalt produkt trenger for å snakke alle språk.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Από τη διαχείριση μηνυμάτων έως την παράδοση κατά την εκτέλεση, όλα όσα χρειάζεται ένα παγκόσμιο προϊόν για να μιλά κάθε γλώσσα.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Az üzenetkezeléstől a futásidejű kézbesítésig minden, amire egy globális terméknek szüksége van, hogy minden nyelvet beszéljen.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'De la gestionarea mesajelor până la livrarea la runtime, tot ce are nevoie un produs global pentru a vorbi toate limbile.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.services_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '核心服务' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '核心服務' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '核心服務' AS value
  UNION ALL SELECT 'en-US' AS locale, 'OUR SERVICES' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'OUR SERVICES' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '主なサービス' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '핵심 서비스' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'UNSERE LEISTUNGEN' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'NOS SERVICES' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'NUESTROS SERVICIOS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'NUESTROS SERVICIOS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'NOSSOS SERVIÇOS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'НАШИ УСЛУГИ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'I NOSTRI SERVIZI' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'ONZE DIENSTEN' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'NASZE USŁUGI' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'HİZMETLERİMİZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'DỊCH VỤ CỦA CHÚNG TÔI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'บริการของเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'LAYANAN KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'PERKHIDMATAN KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारी सेवाएँ' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'خدماتنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'השירותים שלנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'خدمات ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'НАШІ ПОСЛУГИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'NAŠE SLUŽBY' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VÅRA TJÄNSTER' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VORES TJENESTER' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'PALVELUMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'VÅRE TJENESTER' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΟΙ ΥΠΗΡΕΣΙΕΣ ΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'SZOLGÁLTATÁSAINK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'SERVICIILE NOASTRE' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.services_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '核心服务' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '核心服務' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '核心服務' AS value
  UNION ALL SELECT 'en-US' AS locale, 'OUR SERVICES' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'OUR SERVICES' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '主なサービス' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '핵심 서비스' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'UNSERE LEISTUNGEN' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'NOS SERVICES' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'NUESTROS SERVICIOS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'NUESTROS SERVICIOS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'NOSSOS SERVIÇOS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'НАШИ УСЛУГИ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'I NOSTRI SERVIZI' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'ONZE DIENSTEN' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'NASZE USŁUGI' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'HİZMETLERİMİZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'DỊCH VỤ CỦA CHÚNG TÔI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'บริการของเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'LAYANAN KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'PERKHIDMATAN KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारी सेवाएँ' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'خدماتنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'השירותים שלנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'خدمات ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'НАШІ ПОСЛУГИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'NAŠE SLUŽBY' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VÅRA TJÄNSTER' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VORES TJENESTER' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'PALVELUMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'VÅRE TJENESTER' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΟΙ ΥΠΗΡΕΣΙΕΣ ΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'SZOLGÁLTATÁSAINK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'SERVICIILE NOASTRE' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.services_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '支持语言' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '支援語言' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '支援語言' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Languages Supported' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Languages Supported' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '対応言語' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '지원 언어' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Unterstützte Sprachen' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Langues prises en charge' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Idiomas compatibles' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Idiomas compatibles' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Idiomas suportados' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Поддерживаемые языки' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Lingue supportate' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Ondersteunde talen' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Obsługiwane języki' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Desteklenen Diller' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Ngôn ngữ hỗ trợ' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ภาษาที่รองรับ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Bahasa yang Didukung' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Bahasa Disokong' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'समर्थित भाषाएँ' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'اللغات المدعومة' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'שפות נתמכות' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'زبان‌های پشتیبانی‌شده' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Підтримувані мови' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Podporované jazyky' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Språk som stöds' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Understøttede sprog' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tuetut kielet' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Støttede språk' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Υποστηριζόμενες γλώσσες' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Támogatott nyelvek' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Limbi acceptate' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.stats1_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '交付项目' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '交付專案' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '交付專案' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Projects Delivered' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Projects Delivered' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '導入実績' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '프로젝트 납품' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Gelieferte Projekte' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Projets livrés' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Proyectos entregados' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Proyectos entregados' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Projetos entregues' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Реализованные проекты' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Progetti consegnati' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Geleverde projecten' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Zrealizowane projekty' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Teslim Edilen Projeler' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Dự án đã bàn giao' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'โครงการที่ส่งมอบแล้ว' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Proyek Terselesaikan' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Projek Diserahkan' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'पूर्ण किए गए प्रोजेक्ट' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'المشاريع المنجزة' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'פרויקטים שנמסרו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'پروژه‌های تحویل‌شده' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Реалізовані проєкти' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Dodané projekty' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Levererade projekt' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Leverede projekter' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Toimitetut projektit' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Leverte prosjekter' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Παραδοθέντα έργα' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Leszállított projektek' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Proiecte livrate' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.stats2_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '全球伙伴' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '全球夥伴' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '全球夥伴' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Global Partners' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Global Partners' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'グローバルパートナー' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '글로벌 파트너' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Globale Partner' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Partenaires mondiaux' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Socios globales' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Socios globales' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Parceiros globais' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Глобальные партнёры' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Partner globali' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Wereldwijde partners' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Globalni partnerzy' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Küresel Ortaklar' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Đối tác toàn cầu' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'พันธมิตรทั่วโลก' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Mitra Global' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Rakan Global' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'वैश्विक साझेदार' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'شركاء عالميون' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'שותפים גלובליים' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'شرکای جهانی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Глобальні партнери' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Globální partneři' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Globala partner' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Globale partnere' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Globaalit kumppanit' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Globale partnere' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Παγκόσμιοι συνεργάτες' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Globális partnerek' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Parteneri globali' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.stats3_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '首席执行官' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '執行長' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '行政總裁' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Chief Executive Officer' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Chief Executive Officer' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '最高経営責任者' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '최고경영자' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Chief Executive Officer' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Directeur général' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Director ejecutivo' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Director ejecutivo' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Diretor-executivo' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Генеральный директор' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Amministratore delegato' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Chief Executive Officer' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Prezes zarządu' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'İcra Kurulu Başkanı' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Tổng giám đốc điều hành' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ประธานเจ้าหน้าที่บริหาร' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Chief Executive Officer' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Ketua Pegawai Eksekutif' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'मुख्य कार्यकारी अधिकारी' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'الرئيس التنفيذي' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מנכ״ל' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'مدیرعامل' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Головний виконавчий директор' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Výkonný ředitel' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Verkställande direktör' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Administrerende direktør' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Toimitusjohtaja' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Administrerende direktør' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Διευθύνων σύμβουλος' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Vezérigazgató' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Director general executiv' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.team1_role'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '本地化负责人' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '在地化負責人' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '本地化主管' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Head of Localization' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Head of Localisation' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ローカライズ責任者' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '현지화 책임자' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Leiter Lokalisierung' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Responsable de la localisation' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Responsable de localización' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Responsable de localización' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Chefe de localização' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Руководитель локализации' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Responsabile della localizzazione' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Hoofd lokalisatie' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Kierownik ds. lokalizacji' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Yerelleştirme Müdürü' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Trưởng bộ phận bản địa hóa' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'หัวหน้าฝ่ายแปลภาษา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Kepala Pelokalan' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Ketua Penyetempatan' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'स्थानीयकरण प्रमुख' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'رئيس الترجمة والتعريب' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'ראש תחום לוקליזציה' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'مدیر بومی‌سازی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Керівник локалізації' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Vedoucí lokalizace' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Chef för lokalisering' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Leder af lokalisering' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Lokalisoinnin johtaja' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Leder for lokalisering' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Επικεφαλής εντοπισμού' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Lokalizációs vezető' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Șef localizare' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.team2_role'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '平台首席工程师' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '平台首席工程師' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '平台首席工程師' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Lead Platform Engineer' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Lead Platform Engineer' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'プラットフォーム主任エンジニア' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '플랫폼 수석 엔지니어' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Leiter Plattformentwicklung' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Ingénieur principal plateforme' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Ingeniero principal de plataforma' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Ingeniero principal de plataforma' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Engenheiro principal de plataforma' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Ведущий инженер платформы' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Ingegnere principale di piattaforma' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Hoofd platformengineering' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Główny inżynier platformy' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Kıdemli Platform Mühendisi' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Kỹ sư trưởng nền tảng' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'วิศวกรแพลตฟอร์มอาวุโส' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Lead Platform Engineer' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Jurutera Platform Utama' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'प्रमुख प्लेटफ़ॉर्म इंजीनियर' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'مهندس المنصة الرئيسي' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מהנדס פלטפורמה ראשי' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'مهندس ارشد پلتفرم' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Провідний інженер платформи' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Hlavní inženýr platformy' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Ledande plattformsingenjör' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Ledende platformingeniør' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Johtava alustainsinööri' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Ledende plattformingeniør' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Επικεφαλής μηχανικός πλατφόρμας' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Vezető platformmérnök' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Inginer principal platformă' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.team3_role'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '客户成功经理' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '客戶成功經理' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '客戶成功經理' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Customer Success Manager' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Customer Success Manager' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'カスタマーサクセスマネージャー' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '고객 성공 매니저' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Customer-Success-Manager' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Responsable de la réussite client' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Gerente de éxito del cliente' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Gerente de éxito del cliente' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Gerente de sucesso do cliente' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Менеджер по успеху клиентов' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Customer Success Manager' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Customer Success Manager' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Menedżer ds. sukcesu klienta' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Müşteri Başarı Yöneticisi' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Giám đốc thành công khách hàng' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ผู้จัดการความสำเร็จลูกค้า' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Manajer Keberhasilan Pelanggan' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Pengurus Kejayaan Pelanggan' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'ग्राहक सफलता प्रबंधक' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'مدير نجاح العملاء' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מנהל הצלחת לקוחות' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'مدیر موفقیت مشتری' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Менеджер із успіху клієнтів' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Manažer úspěchu zákazníka' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Customer Success Manager' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Customer Success Manager' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Asiakasmenestyspäällikkö' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Customer Success Manager' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Διευθυντής επιτυχίας πελατών' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Ügyfélsiker-menedzser' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Manager succes client' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.team4_role'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '我们的团队' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '我們的團隊' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '我們的團隊' AS value
  UNION ALL SELECT 'en-US' AS locale, 'OUR TEAM' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'OUR TEAM' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちのチーム' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '우리 팀' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'UNSER TEAM' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'NOTRE ÉQUIPE' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'NUESTRO EQUIPO' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'NUESTRO EQUIPO' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'NOSSA EQUIPE' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'НАША КОМАНДА' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'IL NOSTRO TEAM' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'ONS TEAM' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'NASZ ZESPÓŁ' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'EKİBİMİZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'ĐỘI NGŨ CỦA CHÚNG TÔI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ทีมงานของเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'TIM KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'PASUKAN KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारी टीम' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'فريقنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'הצוות שלנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تیم ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'НАША КОМАНДА' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'NÁŠ TÝM' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VÅRT TEAM' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VORES TEAM' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'TIIMIMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'VÅRT TEAM' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Η ΟΜΑΔΑ ΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'CSAPATUNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'ECHIPA NOASTRĂ' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.team_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '我们的团队' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '我們的團隊' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '我們的團隊' AS value
  UNION ALL SELECT 'en-US' AS locale, 'OUR TEAM' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'OUR TEAM' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちのチーム' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '우리 팀' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'UNSER TEAM' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'NOTRE ÉQUIPE' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'NUESTRO EQUIPO' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'NUESTRO EQUIPO' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'NOSSA EQUIPE' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'НАША КОМАНДА' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'IL NOSTRO TEAM' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'ONS TEAM' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'NASZ ZESPÓŁ' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'EKİBİMİZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'ĐỘI NGŨ CỦA CHÚNG TÔI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ทีมงานของเรา' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'TIM KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'PASUKAN KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हमारी टीम' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'فريقنا' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'הצוות שלנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تیم ما' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'НАША КОМАНДА' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'NÁŠ TÝM' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VÅRT TEAM' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'VORES TEAM' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'TIIMIMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'VÅRT TEAM' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Η ΟΜΑΔΑ ΜΑΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'CSAPATUNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'ECHIPA NOASTRĂ' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.team_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '网关钩子一个下午就接入了我们的系统，新语言上线无需重新部署服务。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '閘道鉤子一個下午就接入了我們的系統，新語言上線無需重新部署服務。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '閘道鉤子一個下午就接入了我們的系統，新語言上線無需重新部署服務。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'The gateway hook fit into our stack in an afternoon, and new locales go live without redeploying services.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'The gateway hook fit into our stack in an afternoon, and new locales go live without redeploying services.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'ゲートウェイフックは半日で既存システムに組み込め、新しいロケールもサービスを再デプロイせずに公開できます。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '게이트웨이 훅은 반나절 만에 시스템에 통합되었고, 새로운 로케일도 서비스를 재배포하지 않고 바로 적용됩니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Der Gateway-Hook war in einem Nachmittag in unseren Stack integriert, und neue Locales gehen ohne erneutes Deployment der Dienste live.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Le crochet de passerelle s''est intégré à notre architecture en un après-midi, et les nouvelles langues sont mises en ligne sans redéployer les services.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'El enganche de pasarela se integró en nuestra arquitectura en una tarde y los nuevos idiomas entran en producción sin volver a desplegar servicios.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'El enganche de pasarela se integró en nuestra arquitectura en una tarde y los nuevos idiomas entran en producción sin volver a desplegar servicios.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'O gancho de gateway se encaixou na nossa arquitetura em uma tarde, e novos idiomas entram no ar sem reimplantar serviços.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Шлюзовый хук встроился в наш стек за один вечер, а новые языки запускаются без повторного развёртывания сервисов.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'L''hook del gateway si è integrato nel nostro stack in un pomeriggio e le nuove localizzazioni vanno online senza ridistribuire i servizi.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'De gateway-hook paste binnen één middag in onze stack, en nieuwe talen gaan live zonder diensten opnieuw te implementeren.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Hook bramy wdrożyliśmy w naszym środowisku w jedno popołudnie, a nowe języki startują bez ponownego wdrażania usług.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Ağ geçidi kancası bir öğleden sonra içinde altyapımıza uyum sağladı ve yeni diller hizmetleri yeniden dağıtmadan yayına alınıyor.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Móc cổng đã tích hợp vào hệ thống của chúng tôi chỉ trong một buổi chiều, và ngôn ngữ mới được đưa lên mà không cần triển khai lại dịch vụ.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ฮุกเกตเวย์เข้ากับระบบของเราได้ในเวลาเพียงบ่ายเดียว และภาษาใหม่ก็ใช้งานได้โดยไม่ต้องติดตั้งบริการใหม่' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Kait gateway terpasang di sistem kami dalam satu sore, dan lokal baru langsung aktif tanpa menerapkan ulang layanan.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Cangkuk pintu masuk dapat dipadankan dengan sistem kami dalam masa satu petang, dan tempatan baharu boleh digunakan tanpa menghantar semula perkhidmatan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'गेटवे हुक एक दोपहर में हमारे सिस्टम में शामिल हो गया, और नई भाषाएँ सेवाओं को दोबारा तैनात किए बिना लाइव हो जाती हैं।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'اندمج خطاف البوابة في بنيتنا خلال فترة ما بعد الظهر، وأصبحت اللغات الجديدة متاحة دون إعادة نشر الخدمات.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'וו השער השתלב במערכת שלנו בתוך אחר צהריים אחד, ושפות חדשות עולות לאוויר בלי לפרוס מחדש את השירותים.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'قلاب درگاه در یک بعدازظهر در پشته ما جای گرفت و زبان‌های جدید بدون استقرار مجدد سرویس‌ها منتشر می‌شوند.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Шлюзовий хук вбудувався в наш стек за один день, а нові мови запускаються без повторного розгортання сервісів.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Hook brány jsme do našeho prostředí zapojili během odpoledne a nové jazyky startují bez opětovného nasazení služeb.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Gateway-hooken passade in i vår stack på en eftermiddag och nya språk går live utan att tjänsterna driftsätts igen.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Gateway-hooket passede ind i vores stack på en eftermiddag, og nye sprog går live uden at genimplementere tjenester.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Yhdyskäytäväkoukku sopi järjestelmäämme yhdessä iltapäivässä, ja uudet kielet tulevat käyttöön ilman palveluiden uudelleenjulkaisua.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Gateway-kroken passet inn i systemet vårt på en ettermiddag, og nye språk går live uten å distribuere tjenestene på nytt.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Το άγκιστρο πύλης ενσωματώθηκε στη στοίβα μας μέσα σε ένα απόγευμα, και νέες γλώσσες ενεργοποιούνται χωρίς επαναφορά των υπηρεσιών.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Az átjáró-hook egy délután alatt beilleszkedett a rendszerünkbe, és az új nyelvek a szolgáltatások újbóli telepítése nélkül élesednek.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Cârligul gateway s-a integrat în stiva noastră într-o după-amiază, iar limbile noi intră în producție fără a redesfășura serviciile.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.testimonial1'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '接口响应与页面译文保持一致，各区域团队终于共用一份数据源。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '介面回應與頁面譯文保持一致，各區域團隊終於共用一份資料來源。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '介面回應與頁面譯文保持一致，各區域團隊終於共用一份資料來源。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Translations stay consistent across API responses and pages. Our regional teams finally work from one source.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Translations stay consistent across API responses and pages. Our regional teams finally work from one source.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'API レスポンスとページの翻訳が一貫し、各地域のチームがようやく一つのデータソースで作業できるようになりました。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, 'API 응답과 페이지의 번역이 일관되며, 각 지역 팀이 마침내 하나의 소스를 기준으로 작업합니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Übersetzungen bleiben über API-Antworten und Seiten hinweg konsistent. Unsere regionalen Teams arbeiten endlich aus einer Quelle.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Les traductions restent cohérentes entre les réponses API et les pages. Nos équipes régionales travaillent enfin depuis une source unique.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Las traducciones son coherentes entre las respuestas de la API y las páginas. Nuestros equipos regionales por fin trabajan desde una única fuente.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Las traducciones son coherentes entre las respuestas de la API y las páginas. Nuestros equipos regionales por fin trabajan desde una única fuente.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'As traduções permanecem consistentes nas respostas da API e nas páginas. Nossas equipes regionais finalmente trabalham de uma única fonte.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Переводы остаются согласованными в ответах API и на страницах. Наши региональные команды наконец работают из одного источника.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Le traduzioni restano coerenti tra risposte API e pagine. I nostri team regionali lavorano finalmente da un''unica fonte.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Vertalingen blijven consistent in API-antwoorden en pagina''s. Onze regionale teams werken eindelijk vanuit één bron.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Tłumaczenia pozostają spójne w odpowiedziach API i na stronach. Nasze zespoły regionalne wreszcie pracują z jednego źródła.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Çeviriler API yanıtları ve sayfalar arasında tutarlı kalıyor. Bölgesel ekiplerimiz sonunda tek bir kaynaktan çalışıyor.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Bản dịch luôn nhất quán giữa phản hồi API và các trang. Các đội khu vực của chúng tôi cuối cùng đã làm việc từ một nguồn duy nhất.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'คำแปลมีความสอดคล้องกันทั้งในการตอบกลับ API และหน้าเว็บ ทีมในแต่ละภูมิภาคของเราทำงานจากแหล่งเดียวได้ในที่สุด' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Terjemahan tetap konsisten di respons API dan halaman. Tim regional kami akhirnya bekerja dari satu sumber.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Terjemahan kekal konsisten merentas respons API dan halaman. Pasukan serantau kami akhirnya bekerja daripada satu sumber.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'अनुवाद API प्रतिक्रियाओं और पेजों में एक जैसे रहते हैं। हमारी क्षेत्रीय टीमें आखिरकार एक ही स्रोत से काम करती हैं।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'تبقى الترجمات متسقة عبر استجابات API والصفحات. فرقنا الإقليمية تعمل أخيرًا من مصدر واحد.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'התרגומים נשארים עקביים בתגובות API ובדפים. הצוותים האזוריים שלנו סוף סוף עובדים ממקור אחד.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ترجمه‌ها در پاسخ‌های API و صفحات یکدست می‌مانند. تیم‌های منطقه‌ای ما سرانجام از یک منبع کار می‌کنند.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Переклади залишаються узгодженими у відповідях API та на сторінках. Наші регіональні команди нарешті працюють з одного джерела.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Překlady zůstávají konzistentní v odpovědích API i na stránkách. Naše regionální týmy konečně pracují z jednoho zdroje.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Översättningar förblir konsekventa i API-svar och på sidor. Våra regionala team arbetar äntligen från en enda källa.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Oversættelser forbliver konsistente på tværs af API-svar og sider. Vores regionale teams arbejder endelig ud fra én kilde.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Käännökset pysyvät yhtenäisinä API-vastauksissa ja sivuilla. Alueelliset tiimimme työskentelevät viimein yhdestä lähteestä.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Oversettelser forblir konsistente i API-svar og på sider. De regionale teamene våre jobber endelig fra én kilde.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Οι μεταφράσεις παραμένουν συνεπείς στις απαντήσεις API και στις σελίδες. Οι περιφερειακές μας ομάδες εργάζονται επιτέλους από μία πηγή.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'A fordítások egységesek maradnak az API-válaszokban és az oldalakon. Regionális csapataink végre egyetlen forrásból dolgoznak.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Traducerile rămân consecvente în răspunsurile API și pe pagini. Echipele noastre regionale lucrează în sfârșit dintr-o singură sursă.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.testimonial2'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '快速、可观测、易运维——正是我们海外上线所需要的。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '快速、可觀測、易維運——正是我們海外上線所需要的。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '快速、可觀測、易維運——正是我們海外上線所需要的。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Fast, observable and easy to operate—exactly what we needed for our overseas launch.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Fast, observable and easy to operate—exactly what we needed for our overseas launch.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '高速で可観測性が高く運用も簡単——海外展開のローンチにまさに必要なものでした。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '빠르고 관측 가능하며 운영하기 쉬워 해외 출시에 꼭 필요했던 요소입니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Schnell, beobachtbar und einfach zu betreiben – genau das, was wir für unseren Markteintritt im Ausland brauchten.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Rapide, observable et facile à exploiter — exactement ce dont nous avions besoin pour notre lancement à l''international.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Rápido, observable y fácil de operar: exactamente lo que necesitábamos para nuestro lanzamiento internacional.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Rápido, observable y fácil de operar: exactamente lo que necesitábamos para nuestro lanzamiento internacional.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Rápido, observável e fácil de operar — exatamente o que precisávamos para o nosso lançamento internacional.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Быстро, наблюдаемо и просто в эксплуатации — именно то, что было нужно для выхода на зарубежные рынки.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Veloce, osservabile e facile da gestire: esattamente ciò di cui avevamo bisogno per il lancio internazionale.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Snel, observeerbaar en eenvoudig te beheren — precies wat we nodig hadden voor onze internationale lancering.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Szybkie, obserwowalne i łatwe w obsłudze — dokładnie tego potrzebowaliśmy przy wejściu na rynki zagraniczne.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Hızlı, gözlemlenebilir ve yönetimi kolay — yurt dışı lansmanımız için tam da ihtiyacımız olan şey.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Nhanh chóng, dễ quan sát và dễ vận hành — đúng những gì chúng tôi cần cho đợt ra mắt ở nước ngoài.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'รวดเร็ว สังเกตได้ และดูแลง่าย — ตรงกับสิ่งที่เราต้องการสำหรับการเปิดตัวในต่างประเทศ' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Cepat, dapat diamati, dan mudah dioperasikan—persis yang kami butuhkan untuk peluncuran internasional.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Pantas, boleh diperhatikan dan mudah dikendalikan—tepat seperti yang kami perlukan untuk pelancaran luar negara.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'तेज़, अवलोकन योग्य और संचालन में आसान—ठीक वही जो हमें विदेशी लॉन्च के लिए चाहिए था।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'سريع وقابل للمراقبة وسهل التشغيل—وهذا بالضبط ما احتجناه لإطلاقنا الدولي.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מהיר, ניתן לניטור וקל לתפעול — בדיוק מה שהיינו צריכים להשקה הבינלאומית שלנו.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'سریع، قابل مشاهده و آسان برای بهره‌برداری — دقیقاً همان چیزی که برای عرضه بین‌المللی خود نیاز داشتیم.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Швидко, спостережно й просто в експлуатації — саме те, що було потрібно для виходу на закордонні ринки.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Rychlé, sledovatelné a snadno ovladatelné – přesně to, co jsme potřebovali pro zahraniční spuštění.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Snabbt, observerbart och lätt att drifta – precis vad vi behövde för vår internationella lansering.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Hurtigt, observerbart og nemt at drive – præcis hvad vi havde brug for til vores internationale lancering.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Nopea, havaittava ja helppo ylläpitää – juuri sitä, mitä tarvitsimme kansainväliseen lanseeraukseen.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Raskt, observerbart og enkelt å drifte – akkurat det vi trengte for vår internasjonale lansering.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Γρήγορο, παρατηρήσιμο και εύκολο στη λειτουργία — ακριβώς αυτό που χρειαζόμασταν για τη διεθνή μας κυκλοφορία.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Gyors, megfigyelhető és könnyen üzemeltethető — pontosan erre volt szükségünk a nemzetközi bevezetéshez.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Rapid, observabil și ușor de operat — exact ce ne trebuia pentru lansarea internațională.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.testimonial3'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '客户评价' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '客戶評價' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '客戶評價' AS value
  UNION ALL SELECT 'en-US' AS locale, 'TESTIMONIALS' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'TESTIMONIALS' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'お客様の声' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '고객 후기' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'KUNDENSTIMMEN' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'TÉMOIGNAGES' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'TESTIMONIOS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'TESTIMONIOS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'DEPOIMENTOS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'ОТЗЫВЫ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'TESTIMONIANZE' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'KLANTVERHALEN' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'OPINIE KLIENTÓW' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'MÜŞTERİ YORUMLARI' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'ĐÁNH GIÁ CỦA KHÁCH HÀNG' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ความคิดเห็นจากลูกค้า' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'TESTIMONI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'TESTIMONI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'ग्राहकों के अनुभव' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'آراء العملاء' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'המלצות' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'نظرات مشتریان' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'ВІДГУКИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'REFERENCE' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'OMDÖMEN' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'ANMELDELSER' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'ASIAKASTARINAT' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'OMDØMMER' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΜΑΡΤΥΡΙΕΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'VÉLEMÉNYEK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'TESTIMONIALE' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.testimonials_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '客户评价' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '客戶評價' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '客戶評價' AS value
  UNION ALL SELECT 'en-US' AS locale, 'TESTIMONIALS' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'TESTIMONIALS' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'お客様の声' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '고객 후기' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'KUNDENSTIMMEN' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'TÉMOIGNAGES' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'TESTIMONIOS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'TESTIMONIOS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'DEPOIMENTOS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'ОТЗЫВЫ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'TESTIMONIANZE' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'KLANTVERHALEN' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'OPINIE KLIENTÓW' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'MÜŞTERİ YORUMLARI' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'ĐÁNH GIÁ CỦA KHÁCH HÀNG' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ความคิดเห็นจากลูกค้า' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'TESTIMONI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'TESTIMONI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'ग्राहकों के अनुभव' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'آراء العملاء' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'המלצות' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'نظرات مشتریان' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'ВІДГУКИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'REFERENCE' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'OMDÖMEN' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'ANMELDELSER' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'ASIAKASTARINAT' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'OMDØMMER' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΜΑΡΤΥΡΙΕΣ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'VÉLEMÉNYEK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'TESTIMONIALE' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.testimonials_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '一支专注于实用国际化基础设施的产品与工程团队——从文案词库、语言回退到运行时分发。' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '一支專注於實用國際化基礎設施的產品與工程團隊——從文案詞庫、語言回退到執行時分發。' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '一支專注於實用國際化基礎設施的產品與工程團隊——從文案詞庫、語言回退到執行時分發。' AS value
  UNION ALL SELECT 'en-US' AS locale, 'A product and engineering team focused on practical internationalization infrastructure—from message catalogs and locale fallback to runtime delivery.' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'A product and engineering team focused on practical internationalisation infrastructure—from message catalogues and locale fallback to runtime delivery.' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'メッセージカタログやロケールフォールバックからランタイム配信まで、実用的な国際化基盤に特化したプロダクト・エンジニアリングチームです。' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '메시지 카탈로그와 로케일 폴백부터 런타임 배포까지, 실용적인 국제화 인프라에 집중하는 제품·엔지니어링 팀입니다.' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Ein Produkt- und Engineering-Team mit Fokus auf praxisnahe Internationalisierungsinfrastruktur – von Nachrichtenkatalogen und Locale-Fallback bis zur Auslieferung zur Laufzeit.' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Une équipe produit et ingénierie dédiée à une infrastructure d''internationalisation concrète — des catalogues de messages et du repli linguistique jusqu''à la diffusion à l''exécution.' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Un equipo de producto e ingeniería centrado en infraestructura práctica de internacionalización: desde catálogos de mensajes y respaldo de idioma hasta la entrega en tiempo de ejecución.' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Un equipo de producto e ingeniería centrado en infraestructura práctica de internacionalización: desde catálogos de mensajes y respaldo de idioma hasta la entrega en tiempo de ejecución.' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Uma equipe de produto e engenharia focada em infraestrutura prática de internacionalização — de catálogos de mensagens e fallback de idioma até a entrega em tempo de execução.' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Продуктовая и инженерная команда, специализирующаяся на практичной инфраструктуре интернационализации — от каталогов сообщений и языковых резервов до доставки во время выполнения.' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Un team prodotto e ingegneria concentrato su un''infrastruttura pratica di internazionalizzazione: da cataloghi di messaggi e fallback della lingua fino alla distribuzione a runtime.' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Een product- en engineeringteam gericht op praktische internationaliseringsinfrastructuur — van berichtcatalogi en taalfallback tot levering tijdens runtime.' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Zespół produktowy i inżynierski skupiony na praktycznej infrastrukturze internacjonalizacji — od katalogów komunikatów i mechanizmów zastępczych języka po dostarczanie w czasie działania.' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Mesaj katalogları ve yerel ayar yedeklemesinden çalışma zamanı dağıtımına kadar pratik uluslararasılaştırma altyapısına odaklanan bir ürün ve mühendislik ekibi.' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Đội ngũ sản phẩm và kỹ thuật tập trung vào hạ tầng quốc tế hóa thực tiễn — từ danh mục thông điệp, dự phòng ngôn ngữ đến phân phối thời gian chạy.' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'ทีมผลิตภัณฑ์และวิศวกรรมที่มุ่งเน้นโครงสร้างพื้นฐานด้านการทำให้เป็นสากลในทางปฏิบัติ ตั้งแต่แคตตาล็อกข้อความ การสำรองภาษา ไปจนถึงการส่งมอบขณะรันไทม์' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Tim produk dan rekayasa yang berfokus pada infrastruktur internasionalisasi praktis—dari katalog pesan dan fallback bahasa hingga pengiriman saat runtime.' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Pasukan produk dan kejuruteraan yang memfokuskan infrastruktur pengantarabangsaan praktikal—daripada katalog mesej dan sandaran bahasa hingga penghantaran semasa masa jalan.' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'एक उत्पाद और इंजीनियरिंग टीम जो व्यावहारिक अंतर्राष्ट्रीयकरण अवसंरचना पर केंद्रित है—संदेश सूची और भाषा फ़ॉलबैक से लेकर रनटाइम वितरण तक।' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'فريق منتجات وهندسة يركز على بنية تحتية عملية للعولمة—من فهارس الرسائل والاحتياط اللغوي إلى التسليم أثناء التشغيل.' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'צוות מוצר והנדסה המתמקד בתשתיות בינלאומיות מעשיות — מקטלוגי הודעות וגיבוי שפה ועד אספקה בזמן ריצה.' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تیمی از محصول و مهندسی با تمرکز بر زیرساخت عملی بین‌المللی‌سازی — از فهرست پیام‌ها و جایگزین زبان تا توزیع در زمان اجرا.' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Продуктова та інженерна команда, зосереджена на практичній інфраструктурі інтернаціоналізації — від каталогів повідомлень і мовного резерву до доставки під час виконання.' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Produktový a inženýrský tým zaměřený na praktickou infrastrukturu internacionalizace – od katalogů zpráv a jazykového záskoku po doručení za běhu.' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Ett produkt- och teknikteam fokuserat på praktisk internationaliseringsinfrastruktur – från meddelandekataloger och språkfallback till leverans i drift.' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Et produkt- og ingeniørteam med fokus på praktisk internationaliseringsinfrastruktur – fra meddelelseskataloger og sprogfallback til levering under kørsel.' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tuote- ja insinööritiimi, joka keskittyy käytännölliseen kansainvälistymisinfrastruktuuriin – viestiluetteloista ja kielivaravaihdosta ajonaikaiseen jakeluun.' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Et produkt- og ingeniørteam med fokus på praktisk internasjonaliseringsinfrastruktur – fra meldingskataloger og språkfallback til levering under kjøring.' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Μια ομάδα προϊόντος και μηχανικής με έμφαση σε πρακτική υποδομή διεθνοποίησης—από καταλόγους μηνυμάτων και εφεδρική γλώσσα έως παράδοση κατά την εκτέλεση.' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Termék- és mérnöki csapat, amely gyakorlati nemzetköziesítési infrastruktúrára összpontosít – üzenetkatalógusoktól és nyelvi tartalékmechanizmustól a futásidejű kézbesítésig.' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'O echipă de produs și inginerie concentrată pe infrastructură practică de internaționalizare — de la cataloage de mesaje și fallback lingvistic până la livrarea la runtime.' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.who_desc'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '我们是谁' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '我們是誰' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '我們是誰' AS value
  UNION ALL SELECT 'en-US' AS locale, 'WHO WE ARE' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'WHO WE ARE' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちについて' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '우리는 누구인가' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'WER WIR SIND' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'QUI SOMMES-NOUS' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'QUIÉNES SOMOS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'QUIÉNES SOMOS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'QUEM SOMOS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'КТО МЫ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'CHI SIAMO' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'WIE WE ZIJN' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'KIM JESTEŚMY' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'BİZ KİMİZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'CHÚNG TÔI LÀ AI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เราคือใคร' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'SIAPA KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'SIAPA KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हम कौन हैं' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من نحن' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מי אנחנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ما کی هستیم' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'ХТО МИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'KDO JSME' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VILKA VI ÄR' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'HVEM VI ER' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'KETÄ OLEMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'HVEM VI ER' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΠΟΙΟΙ ΕΙΜΑΣΤΕ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'KIK VAGYUNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'CINE SUNTEM' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.who_label'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '开箱即用的文案词库与语言回退' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '開箱即用的文案詞庫與語言回退' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '開箱即用的文案詞庫與語言回退' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Message catalogs and locale fallback out of the box' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Message catalogues and locale fallback out of the box' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'すぐに使えるメッセージカタログとロケールフォールバック' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '바로 사용할 수 있는 메시지 카탈로그와 로케일 폴백' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Nachrichtenkataloge und Locale-Fallback sofort einsatzbereit' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Catalogues de messages et repli linguistique prêts à l''emploi' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Catálogos de mensajes y respaldo de idioma listos para usar' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Catálogos de mensajes y respaldo de idioma listos para usar' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Catálogos de mensagens e fallback de idioma prontos para usar' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Готовые каталоги сообщений и языковой резерв из коробки' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Cataloghi di messaggi e fallback della lingua pronti all''uso' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Berichtcatalogi en taalfallback direct uit de doos' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Gotowe katalogi komunikatów i mechanizm zastępczy języka' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Kutudan çıktığı haliyle mesaj katalogları ve yerel ayar yedeklemesi' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Danh mục thông điệp và dự phòng ngôn ngữ sẵn dùng ngay' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'แคตตาล็อกข้อความและการสำรองภาษาใช้งานได้ทันที' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Katalog pesan dan fallback bahasa siap pakai' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Katalog mesej dan sandaran bahasa sedia guna' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'तैयार संदेश सूची और भाषा फ़ॉलबैक' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'فهارس الرسائل والاحتياط اللغوي جاهزة للاستخدام' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'קטלוגי הודעות וגיבוי שפה מוכנים לשימוש' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'فهرست پیام‌ها و جایگزین زبان آماده استفاده' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Готові каталоги повідомлень і мовний резерв із коробки' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Katalogy zpráv a jazykový záskok ihned k dispozici' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Meddelandekataloger och språkfallback direkt ur lådan' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Meddelelseskataloger og sprogfallback klar til brug' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Viestiluettelot ja kielivaravaihto heti käyttövalmiina' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Meldingskataloger og språkfallback klart til bruk' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Κατάλογοι μηνυμάτων και εφεδρική γλώσσα έτοιμα για χρήση' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Üzenetkatalógusok és nyelvi tartalékmechanizmus azonnal használhatóan' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Cataloage de mesaje și fallback lingvistic gata de utilizare' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.who_point1'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '快照实时分发至运行时' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '快照即時分發至執行時' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '快照即時分發至執行時' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Snapshot delivery to the runtime in real time' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Snapshot delivery to the runtime in real time' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'スナップショットをランタイムへリアルタイム配信' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '스냅샷을 런타임에 실시간 전달' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Snapshots werden in Echtzeit an die Laufzeit ausgeliefert' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Diffusion des instantanés vers l''exécution en temps réel' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Entrega de instantáneas al entorno de ejecución en tiempo real' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Entrega de instantáneas al entorno de ejecución en tiempo real' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Entrega de snapshots ao ambiente de execução em tempo real' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Доставка снимков в среду выполнения в реальном времени' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Consegna degli snapshot al runtime in tempo reale' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Snapshots worden in realtime aan de runtime geleverd' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Dostarczanie migawek do środowiska uruchomieniowego w czasie rzeczywistym' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Anlık görüntülerin çalışma zamanına gerçek zamanlı teslimi' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Phân phối bản chụp đến môi trường chạy trong thời gian thực' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'การส่งมอบสแนปช็อตไปยังรันไทม์แบบเรียลไทม์' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Pengiriman snapshot ke runtime secara real-time' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Penghantaran snapshot ke masa jalan secara masa nyata' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'रनटाइम तक स्नैपशॉट का रीयल-टाइम वितरण' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'تسليم اللقطات إلى بيئة التشغيل في الوقت الفعلي' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'אספקת תמונות מצב לסביבת הריצה בזמן אמת' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'تحویل نماهای لحظه‌ای به محیط اجرا در زمان واقعی' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Доставка знімків у середовище виконання в реальному часі' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Doručování snímků do běhového prostředí v reálném čase' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Leverans av ögonblicksbilder till körmiljön i realtid' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Levering af snapshots til runtime i realtid' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Tilannekuvien toimittaminen ajonaikaiseen ympäristöön reaaliajassa' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Levering av øyeblikksbilder til kjøretidsmiljøet i sanntid' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Παράδοση στιγμιότυπων στο περιβάλλον εκτέλεσης σε πραγματικό χρόνο' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Pillanatképek valós idejű kézbesítése a futtatókörnyezetbe' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Livrarea instantaneelor către runtime în timp real' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.who_point2'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '适配各类架构的网关钩子与代理模式' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '適配各類架構的閘道鉤子與代理模式' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '適配各類架構的閘道鉤子與代理模式' AS value
  UNION ALL SELECT 'en-US' AS locale, 'Gateway hook and proxy modes for any architecture' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'Gateway hook and proxy modes for any architecture' AS value
  UNION ALL SELECT 'ja-JP' AS locale, 'あらゆるアーキテクチャに対応するゲートウェイフックとプロキシモード' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '다양한 아키텍처를 위한 게이트웨이 훅과 프록시 모드' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'Gateway-Hook- und Proxy-Modi für jede Architektur' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'Modes crochet de passerelle et proxy pour toute architecture' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'Modos de enganche de pasarela y proxy para cualquier arquitectura' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'Modos de enganche de pasarela y proxy para cualquier arquitectura' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'Modos de gancho de gateway e proxy para qualquer arquitetura' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'Режимы шлюзового хука и проксирования для любой архитектуры' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'Modalità hook gateway e proxy per qualsiasi architettura' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'Gateway-hook- en proxymodi voor elke architectuur' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'Tryby hooka bramy i proxy dla każdej architektury' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'Her mimari için ağ geçidi kancası ve proxy modları' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'Chế độ móc cổng và proxy cho mọi kiến trúc' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'โหมดฮุกเกตเวย์และพร็อกซีสำหรับทุกสถาปัตยกรรม' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'Mode kait gateway dan proxy untuk arsitektur apa pun' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'Mod cangkuk pintu masuk dan proksi untuk sebarang seni bina' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'किसी भी आर्किटेक्चर के लिए गेटवे हुक और प्रॉक्सी मोड' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'أوضاع خطاف البوابة والوكيل لأي بنية' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מצבי וו שער ופרוקסי לכל ארכיטקטורה' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'حالت‌های قلاب درگاه و پروکسی برای هر معماری' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'Режими шлюзового хука та проксі для будь-якої архітектури' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'Režimy hooku brány a proxy pro jakoukoli architekturu' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'Gateway-hook- och proxylägen för vilken arkitektur som helst' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'Gateway-hook- og proxytilstande til enhver arkitektur' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'Yhdyskäytävän koukkutilat ja välityspalvelutilat mihin tahansa arkkitehtuuriin' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'Gateway-krok- og proxy-moduser for enhver arkitektur' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'Λειτουργίες άγκιστρου πύλης και διαμεσολαβητή για οποιαδήποτε αρχιτεκτονική' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'Átjáró-hook és proxy módok bármely architektúrához' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'Moduri de cârlig gateway și proxy pentru orice arhitectură' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.who_point3'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

INSERT INTO `i18n_translation`
  (`key_id`, `locale`, `channel`, `tenant`, `value`, `format`, `status`, `source`, `updated_by`)
SELECT k.id, v.locale, '', '', v.value, 'PLAIN', 'REVIEWED', 'HUMAN', 'admin'
FROM `i18n_key` k
JOIN (
  SELECT 'zh-CN' AS locale, '我们是谁' AS value
  UNION ALL SELECT 'zh-TW' AS locale, '我們是誰' AS value
  UNION ALL SELECT 'zh-HK' AS locale, '我們是誰' AS value
  UNION ALL SELECT 'en-US' AS locale, 'WHO WE ARE' AS value
  UNION ALL SELECT 'en-GB' AS locale, 'WHO WE ARE' AS value
  UNION ALL SELECT 'ja-JP' AS locale, '私たちについて' AS value
  UNION ALL SELECT 'ko-KR' AS locale, '우리는 누구인가' AS value
  UNION ALL SELECT 'de-DE' AS locale, 'WER WIR SIND' AS value
  UNION ALL SELECT 'fr-FR' AS locale, 'QUI SOMMES-NOUS' AS value
  UNION ALL SELECT 'es-ES' AS locale, 'QUIÉNES SOMOS' AS value
  UNION ALL SELECT 'es-MX' AS locale, 'QUIÉNES SOMOS' AS value
  UNION ALL SELECT 'pt-BR' AS locale, 'QUEM SOMOS' AS value
  UNION ALL SELECT 'ru-RU' AS locale, 'КТО МЫ' AS value
  UNION ALL SELECT 'it-IT' AS locale, 'CHI SIAMO' AS value
  UNION ALL SELECT 'nl-NL' AS locale, 'WIE WE ZIJN' AS value
  UNION ALL SELECT 'pl-PL' AS locale, 'KIM JESTEŚMY' AS value
  UNION ALL SELECT 'tr-TR' AS locale, 'BİZ KİMİZ' AS value
  UNION ALL SELECT 'vi-VN' AS locale, 'CHÚNG TÔI LÀ AI' AS value
  UNION ALL SELECT 'th-TH' AS locale, 'เราคือใคร' AS value
  UNION ALL SELECT 'id-ID' AS locale, 'SIAPA KAMI' AS value
  UNION ALL SELECT 'ms-MY' AS locale, 'SIAPA KAMI' AS value
  UNION ALL SELECT 'hi-IN' AS locale, 'हम कौन हैं' AS value
  UNION ALL SELECT 'ar-SA' AS locale, 'من نحن' AS value
  UNION ALL SELECT 'he-IL' AS locale, 'מי אנחנו' AS value
  UNION ALL SELECT 'fa-IR' AS locale, 'ما کی هستیم' AS value
  UNION ALL SELECT 'uk-UA' AS locale, 'ХТО МИ' AS value
  UNION ALL SELECT 'cs-CZ' AS locale, 'KDO JSME' AS value
  UNION ALL SELECT 'sv-SE' AS locale, 'VILKA VI ÄR' AS value
  UNION ALL SELECT 'da-DK' AS locale, 'HVEM VI ER' AS value
  UNION ALL SELECT 'fi-FI' AS locale, 'KETÄ OLEMME' AS value
  UNION ALL SELECT 'nb-NO' AS locale, 'HVEM VI ER' AS value
  UNION ALL SELECT 'el-GR' AS locale, 'ΠΟΙΟΙ ΕΙΜΑΣΤΕ' AS value
  UNION ALL SELECT 'hu-HU' AS locale, 'KIK VAGYUNK' AS value
  UNION ALL SELECT 'ro-RO' AS locale, 'CINE SUNTEM' AS value
) v ON 1 = 1
WHERE k.full_key = 'home.config.who_title'
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`), `format` = 'PLAIN', `status` = 'REVIEWED', `source` = 'HUMAN', `updated_by` = 'admin';

-- 订单状态字段映射集：order-status（34 种语言）
INSERT INTO `i18n_mapping_set`
  (`id`, `namespace`, `match_whole_value`, `enabled`, `description`, `row_version`, `updated_by`)
VALUES ('order-status', 'order', 0, 1, '订单状态字段映射（34 种语言）', 0, 'admin')
ON DUPLICATE KEY UPDATE `namespace` = 'order', `match_whole_value` = 0, `enabled` = 1, `description` = '订单状态字段映射（34 种语言）', `updated_by` = 'admin';

INSERT INTO `i18n_mapping_entry` (`set_id`, `source_value`, `locale`, `target_value`)
SELECT 'order-status', 'PAID', v.locale, v.value
FROM (
  SELECT 'zh-CN' AS locale, '已支付' AS value UNION ALL
  SELECT 'en-US', 'Paid' UNION ALL
  SELECT 'zh-TW', '已付款' UNION ALL
  SELECT 'zh-HK', '已付款' UNION ALL
  SELECT 'en-GB', 'Paid' UNION ALL
  SELECT 'ja-JP', '支払い済み' UNION ALL
  SELECT 'ko-KR', '결제 완료' UNION ALL
  SELECT 'de-DE', 'Bezahlt' UNION ALL
  SELECT 'fr-FR', 'Payé' UNION ALL
  SELECT 'es-ES', 'Pagado' UNION ALL
  SELECT 'es-MX', 'Pagado' UNION ALL
  SELECT 'pt-BR', 'Pago' UNION ALL
  SELECT 'ru-RU', 'Оплачено' UNION ALL
  SELECT 'it-IT', 'Pagato' UNION ALL
  SELECT 'nl-NL', 'Betaald' UNION ALL
  SELECT 'pl-PL', 'Opłacone' UNION ALL
  SELECT 'tr-TR', 'Ödendi' UNION ALL
  SELECT 'vi-VN', 'Đã thanh toán' UNION ALL
  SELECT 'th-TH', 'ชำระเงินแล้ว' UNION ALL
  SELECT 'id-ID', 'Lunas' UNION ALL
  SELECT 'ms-MY', 'Dibayar' UNION ALL
  SELECT 'hi-IN', 'भुगतान हो गया' UNION ALL
  SELECT 'ar-SA', 'تم الدفع' UNION ALL
  SELECT 'he-IL', 'שולם' UNION ALL
  SELECT 'fa-IR', 'پرداخت‌شده' UNION ALL
  SELECT 'uk-UA', 'Сплачено' UNION ALL
  SELECT 'cs-CZ', 'Zaplaceno' UNION ALL
  SELECT 'sv-SE', 'Betald' UNION ALL
  SELECT 'da-DK', 'Betalt' UNION ALL
  SELECT 'fi-FI', 'Maksettu' UNION ALL
  SELECT 'nb-NO', 'Betalt' UNION ALL
  SELECT 'el-GR', 'Πληρωμένο' UNION ALL
  SELECT 'hu-HU', 'Fizetve' UNION ALL
  SELECT 'ro-RO', 'Plătit'
) v
ON DUPLICATE KEY UPDATE `target_value` = VALUES(`target_value`);

-- 5. 转换规则：订单详情 order + order_error；首页配置 home + home_error
DELETE FROM `i18n_rule` WHERE `scope` = 'default' AND `name` IN ('order-api', 'home-api');
INSERT INTO `i18n_rule` (`scope`, `priority`, `enabled`, `name`, `condition_json`, `action_json`, `remark`, `row_version`, `updated_by`)
VALUES ('default', 10, 1, 'order-api',
  '{"routePatterns":["/api/order/**"],"contentTypes":["application/json"]}',
  '{"mode":"TRANSLATE","namespaces":["order","order_error"],"mappingSetIds":["order-status"],"fieldMappings":[{"selector":"data.status","mappingSetId":"order-status"}],"fieldFormats":[{"selector":"data.createdAt","formatKey":"date.medium"}]}',
  '演示案例：订单详情接口翻译 + 状态映射 + 日期格式化（order 与 order_error）', 0, 'admin');
INSERT INTO `i18n_rule` (`scope`, `priority`, `enabled`, `name`, `condition_json`, `action_json`, `remark`, `row_version`, `updated_by`)
VALUES ('default', 20, 1, 'home-api',
  '{"routePatterns":["/api/home/**"],"contentTypes":["application/json"]}',
  '{"mode":"TRANSLATE","namespaces":["home","home_error"],"mappingSetIds":[],"fieldMappings":[],"fieldFormats":[{"selector":"data.updatedAt","formatKey":"date.medium"}]}',
  '演示案例：首页配置接口翻译 + 更新时间格式化（home 与 home_error）', 0, 'admin');

-- 6. 转换模拟器样例
DELETE FROM `i18n_simulate_sample` WHERE `name` IN ('订单详情-全语言演示', '首页配置-全语言演示', '订单错误-错误命名空间演示');
INSERT INTO `i18n_simulate_sample` (`name`, `route`, `content_type`, `locale`, `accept_language`, `user_locale`, `cookie_locale`, `route_default_locale`, `opt_out`, `body`, `created_by`)
VALUES
('订单详情-全语言演示', '/api/order/detail', 'application/json', NULL, 'ja-JP,en;q=0.8', NULL, NULL, NULL, 0,
 '{"code":0,"data":{"orderId":"SO20261222001","status":"PAID","summary":"$i18n{order.items.summary; n=3}","createdAt":"2026-12-22T09:30:00+08:00","buttons":["$i18n{order.action.cancel}","$i18n{order.action.detail}"]}}', 'admin'),
('首页配置-全语言演示', '/api/home/config', 'application/json', NULL, 'de-DE,en;q=0.8', NULL, NULL, NULL, 0,
 '{"code":0,"data":{"hero":{"title":"$i18n{home.config.hero_title}","subtitle":"$i18n{home.config.hero_subtitle}"},"footer":"$i18n{home.config.footer}"}}', 'admin'),
('订单错误-错误命名空间演示', '/api/order/detail', 'application/json', NULL, 'en-US,zh;q=0.5', NULL, NULL, NULL, 0,
 '{"code":404,"message":"$i18n{order_error.order.not_found}"}', 'admin');
