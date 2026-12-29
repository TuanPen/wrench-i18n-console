# Wrench i18n 控制台（独立项目）

独立的国际化管理控制台（前端 + 后端 + 控制面实现 + Flyway 数据库迁移脚本）。国际化控制面已整体迁入本项目 `wrench-i18n-console-i18n` 单模块（包名沿用 `vip.changpeng.myi18n.{api.dto.admin,domain,cases,infrastructure,trigger}`），在控制台进程内运行管理 API、发布/回滚与快照分发；只从同级组件仓库 `wrench-i18n` 引入契约与共享内核（`wrench-i18n-types/protocol/core`，不依赖 `runtime`）。

## 模块

| 模块 | 说明 |
|---|---|
| `wrench-i18n-console-admin` | 启动入口 `vip.changpeng.myi18n.console.WrenchI18nConsoleApplication`，端口 8080，聚合配置 |
| `wrench-i18n-console-framework` | 安全、数据源、缓存、Web 配置（已放开 `/inner/v1/distribution/**`） |
| `wrench-i18n-console-system` | 保留的用户/角色/菜单/日志/配置服务（页面已按最小壳清理） |
| `wrench-i18n-console-common` | 通用工具与实体 |
| `wrench-i18n-console-i18n` | 国际化控制面（单模块 + 内部包分层）：管理端 DTO、领域、用例、DAO/Mapper/仓储/分发/机翻、管理/分发接口（18 个 mapper XML 位于 `src/main/resources/mybatis/mapper/`） |
| 共享契约（外部依赖） | `wrench-i18n-types` / `wrench-i18n-protocol` / `wrench-i18n-core`；`wrench-i18n-runtime` 仅 test scope（`ConsoleSidecarE2ETest` 内嵌启动数据面） |

已移除：定时任务与代码生成模块及对应启动依赖；字典/通知页面与控制器；部门/岗位/数据权限（组织树、归属部门、岗位、角色数据范围）全部清理，仅保留用户/角色/菜单/日志/参数；部门、岗位及数据权限相关表与列由 Flyway V7 删除，代码生成器遗留表由 V6 删除。

## 运行配置（环境变量）

| 变量 | 默认 | 说明 |
|---|---|---|
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DB` | `localhost` / `3306` / `wrench_i18n_console` | 业务库（控制台表 + 国际化表同库） |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `root` / `root` | 数据库账号 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | `localhost` / `6379` / 空 | 登录令牌与缓存 |
| `I18N_INTERNAL_TOKEN` | 空 | 数据面分发接口 `X-Internal-Token` 校验令牌；控制台转换模拟器调用数据面 `/inner/v1/simulate` 也复用该令牌（数据面配置 internal-token 时必填且一致） |
| `I18N_SIDECAR_URL` | `http://127.0.0.1:18080` | 控制台「转换模拟器」调用的数据面地址（`wrench.i18n.control.simulate.sidecar-url`） |
| `I18N_SIMULATE_TIMEOUT_MS` | `3000` | 转换模拟单次调用数据面超时（毫秒） |
| `I18N_SIMULATE_CONNECT_TIMEOUT_MS` | `1000` | 转换模拟连接数据面超时（毫秒） |
| `I18N_SIMULATE_MAX_RETRIES` | `2` | 转换模拟失败重试次数（总尝试 = 1 + 重试数；仅对超时、连接失败、429/5xx 重试） |
| `I18N_SIMULATE_RETRY_BACKOFF_MS` | `100` | 转换模拟重试退避基数（第 n 次等待 n × backoff） |
| `I18N_MT_PROVIDER` | `http` | 翻译协作机翻提供方（`wrench.i18n.control.collab.mt.provider`）：`http`=通用机翻接口，`baidu`=百度翻译通用文本翻译 |
| `I18N_MT_ENDPOINT` / `I18N_MT_API_KEY` / `I18N_MT_TIMEOUT_MS` | 空 / 空 / `3000` | `provider=http` 时的机翻接口（POST `{sourceLocale,targetLocale,texts}` 返回 `{translations:[]}`）；为空时机翻页提示未配置；`provider=baidu` 时 endpoint 留空走 `https://fanyi-api.baidu.com/api/trans/vip/translate` |
| `I18N_MT_APP_ID` / `I18N_MT_SECRET_KEY` | 空 / 空 | `provider=baidu` 时的百度翻译开放平台 APP ID 与密钥（在 `https://fanyi-api.baidu.com/manage/developer` 申请并开通「通用文本翻译」）；未配置时机翻调用报未配置 |
| `I18N_DISTRIBUTION_TYPE` | `s3` | 分发产物存储：`local` 或 `s3`（MinIO/S3 兼容），默认 `s3` 指向本机 MinIO |
| `I18N_DISTRIBUTION_DIR` | `./data/distribution` | local 模式产物目录 |
| `I18N_DISTRIBUTION_STRICT` | `false` | `true` 时 `local` 模式拒绝启动（多实例部署强制 s3/共享卷）；默认 local 启动会打印单实例警告 |
| `FLYWAY_ENABLED` | `true` | 是否启动时自动执行数据库迁移（`classpath:db/migration`） |
| `I18N_REQUIRE_APPROVAL` | `false` | 发布审批开关：`true` 时发布必须携带已通过的 `approvalId`（`wrench.i18n.control.release.require-approval`） |
| `CONSOLE_MAINTENANCE_ENABLED` | `true` | 控制台维护任务开关（定时发布扫描、应急总闸到期自动恢复）；多实例控制台只应在一个实例开启 |
| `CONSOLE_MAINTENANCE_INTERVAL_MS` | `10000` | 维护任务执行间隔（毫秒） |
| `CONSOLE_MAINTENANCE_INITIAL_DELAY_MS` | `15000` | 维护任务首次延迟（毫秒） |
| `MINIO_ENDPOINT` / `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_BUCKET` / `MINIO_REGION` | `http://127.0.0.1:9000` / `minioadmin` / `minioadmin` / `wrench-i18n` / `us-east-1` | s3 模式参数 |
| `TOKEN_SECRET` | `abcdefghijklmnopqrstuvwxyz` | JWT 密钥，生产必须替换 |
| `REDIS_*`、`WRENCH_UPLOAD_DIR` | 见 `application.yml` | 上传目录默认 `./data/uploadPath` |

## 初始化数据库

数据库结构由 **Flyway** 统一维护，唯一维护源为 `wrench-i18n-console-admin/src/main/resources/db/migration`：

- `V1__baseline.sql`：控制台基础表 + 国际化 13 张表 + 初始菜单/角色（空库首次启动自动执行）；
- `V2__phase1_improvements.sql`：缺失词条统计表、转换模拟样例表、菜单与角色权限更新（可重复执行）；
- `V3__release_approval_and_emergency.sql`：生效指针应急原因/到期时间字段、发布审批与定时发布表 `i18n_release_approval`、发布审批按钮权限（`i18n:release:approve`）；
- `V4__force_password_change.sql`：种子默认密码账号（`admin`/`ry`）清空 `pwd_update_date`，首次登录强制修改密码；
- `V5__collab_multi_scope.sql`：发布作用域表 `i18n_scope`、`i18n_release.scope`、术语库 `i18n_glossary`、审校任务 `i18n_review_task`、菜单 `翻译协作`/`发布作用域` 及按钮权限；
- `V6__drop_unused_gen_tables.sql`：删除遗留的若依代码生成器表 `gen_table`、`gen_table_column`（代码生成模块已移除）；
- `V7__drop_dept_post_data_scope.sql`：删除部门/岗位/数据权限表 `sys_dept`、`sys_role_dept`、`sys_post`、`sys_user_post`，以及 `sys_user.dept_id`、`sys_role.data_scope`/`dept_check_strictly`、`sys_oper_log.dept_name`；
- `V8__locale_remark.sql`：`i18n_locale` 新增 `remark` 列（中文说明），并为已有语言补充中文说明；
- `V9__review_task_key_ids.sql`：审校任务表 `i18n_review_task` 新增 `key_ids` 列（关联待审校词条 ID，逗号分隔），用于勾选具体译文并统计审校进度；
- `V10__user_message.sql`：新增站内消息表 `i18n_user_message`（审校任务分配通知与定时提醒）；
- `V11__simulate_menu_icon.sql`：转换模拟器菜单图标改为内置的 `bug` 图标；
- `V12__preset_roles_and_users.sql`：预设角色（`i18n_admin` / `i18n_editor` / `i18n_translator`）菜单权限，以及对应的演示账号；
- `V13__demo_case_seed.sql`：演示案例数据 —— 34 种语言、命名空间 `order`/`order_error`（订单详情与错误提示）、`home`/`home_error`（首页配置与错误提示）、84 个词条及译文、状态映射集 `order-status`、转换规则 `order-api`/`home-api`、转换模拟器样例；
- 后续表结构变更只需新增 `V{n}__xxx.sql`，不要直接改已发布的迁移。

迁移规则：空库启动自动执行 V1→最新；已有库（无 `flyway_schema_history`）自动 baseline 到 V1 后执行增量，不会重跑 `V1` 中的建表/删表语句。启动前只需保证 MySQL 存在空库 `wrench_i18n_console`：

```sql
CREATE DATABASE IF NOT EXISTS wrench_i18n_console DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

如需临时关闭登录验证码（仅测试环境）：`update sys_config set config_value='false' where config_key='sys.account.captchaEnabled';`

默认账号（密码均为 `admin123`，生产环境请立即修改）：

| 账号 | 角色 | 说明 |
|---|---|---|
| `admin` | 超级管理员 | V1 基线账号，首次登录强制修改初始密码 |
| `i18n_admin` | 国际化管理员（`i18n_admin`） | 全部国际化权限（含应急总闸、发布审批、作用域编辑） |
| `i18n_editor` | 国际化编辑（`i18n_editor`） | 配置维护与发布/回滚，无应急总闸、发布审批与作用域编辑 |
| `i18n_translator` | 国际化译员（`i18n_translator`） | 查看词条/命名空间/语言、维护与审校译文、翻译协作与转换模拟器 |

演示账号由 `V12` 写入，`pwd_update_date` 已置为当前时间，可直接登录；`admin` 保持首次登录强制改密。

### 演示案例初始化数据（V13）

| 模块 | 正常命名空间 | 错误命名空间 | 路由规则 | 说明 |
|---|---|---|---|---|
| 订单详情（接口展示页面） | `order` | `order_error` | `order-api`：`/api/order/**` → `order,order_error` | 字段翻译、状态映射 `data.status → order-status`、日期格式化 `data.createdAt`、ICU 复数 `order.items.summary` |
| 首页配置（首页展示页面） | `home` | `home_error` | `home-api`：`/api/home/**` → `home,home_error` | 首页 66 个配置文案词条 `home.config.*`、更新时间格式化 `data.updatedAt` |

- 34 种语言（`zh-CN`、`en-US`、`zh-TW`、`ja-JP`、`ko-KR`、`de-DE`、`fr-FR`、`es-ES` 等），新词条提供 8 种常用语言译文，其余语言按回退链回退；
- 演示数据共 84 个词条、2440 条译文，状态均为已审校，可由 `i18n_admin` 直接校验并发布；
- 首次初始化后执行一次发布生成快照（`POST /api/v1/admin/releases/publish?scope=default`），侧车即可拉取生效。

## 构建与启动

先准备组件依赖（首次或组件有变更时，在组件仓库 `../wrench-i18n` 执行）：

```bash
mvn -B -DskipTests install
```

再在本项目构建并启动：

```bash
mvn -B -DskipTests package
MYSQL_PORT=3306 MYSQL_USER=root MYSQL_PASSWORD=root REDIS_PORT=6379 I18N_INTERNAL_TOKEN=smoke-token \
  java -jar wrench-i18n-console-admin/target/wrench-i18n-console-admin.jar
```

组件版本通过根 POM 的 `wrench-i18n.version` 属性管理。如果组件已发布到私服，可跳过本地 install，直接使用 `private-repo` profile 拉取（凭据按仓库 id `wrench-releases` / `wrench-snapshots` 配在 `~/.m2/settings.xml`）：

```bash
mvn -B -Pprivate-repo -Dwrench-i18n.version=1.0.0 \
  -Dmaven.repo.release.url=https://nexus.example.com/repository/maven-releases/ \
  -Dmaven.repo.snapshot.url=https://nexus.example.com/repository/maven-snapshots/ \
  clean package
```

详细发布与消费说明见组件仓库 `docs/private-maven-repo.md`。

## 测试

`mvn test` 包含基于 Testcontainers 的端到端集成测试 `ConsoleSidecarE2ETest`（位于 `wrench-i18n-console-admin/src/test/java/.../e2e/`）：启动 MySQL 8 + Redis 7 容器与进程内数据面，覆盖 Flyway 空库迁移、登录与角色权限、词条/映射/规则配置、审校门禁、发布与分发（pointer/manifest/blob）、数据面同步与中英文转换、热更新、版本差异、回滚、应急总闸与审计；需要本机 Docker，未安装 Docker 时自动跳过。

```bash
# 仅运行集成测试（首次会拉取 Testcontainers 依赖）
mvn -B -pl wrench-i18n-console-admin -am test -Dtest=ConsoleSidecarE2ETest \
  -DfailIfNoTests=false -Dsurefire.failIfNoSpecifiedTests=false
```

CI 见 `.github/workflows/ci.yml`（配置私服 Secrets 时自动从私服取组件，否则回退为本地安装组件仓库）；`v*` tag 由 `.github/workflows/release.yml` 构建并推送控制台镜像到 GHCR。

## 接口

- 控制台系统管理接口：`/login`、`/getInfo`、`/getRouters`、`/system/**`、`/monitor/**`（保留用户/角色/菜单/操作日志/登录日志/个人中心）；
- 国际化管理接口（需登录，与控制台共用令牌）：`/api/v1/admin/**`（命名空间、语言、词条译文、规则、映射、发布/回滚/指针/审计、词条导入导出与批量操作、版本差异、缺失词条、转换模拟器 `/simulate` 与 `/simulate/samples`），按 `i18n:*` 权限串鉴权，操作人默认取当前登录用户名，也可用 `X-Operator` 指定；转换模拟由控制台后端调用数据面的 `POST /inner/v1/simulate`（地址 `I18N_SIDECAR_URL`），需数据面配套升级；
- 数据面分发接口（`X-Internal-Token` 校验，匿名可访问）：`/inner/v1/distribution/pointer|manifests/{version}|blobs/{sha256}`，以及缺失词条上报 `POST /inner/v1/distribution/missing-keys`；
- 监控端点（匿名可访问，生产请用内网限制）：`/actuator/health`、`/actuator/info`、`/actuator/prometheus`。

## 权限与角色

`V2`/`V5`/`V12` 预置三个国际化角色及其菜单权限，`V12` 同时写入与角色同名的演示账号（`i18n_admin` / `i18n_editor` / `i18n_translator`，默认密码 `admin123`）：

| 角色 | 账号 | 权限范围 |
|---|---|---|
| 国际化管理员 `i18n_admin` | `i18n_admin` | 全部国际化菜单与操作（含应急总闸、导入导出、发布审批 `i18n:release:approve`、作用域编辑） |
| 国际化编辑 `i18n_editor` | `i18n_editor` | 查看全部、维护词条/译文/命名空间/语言/映射/规则、发布与回滚、提交发布审批（不能审批、不能操作应急总闸、不能编辑作用域） |
| 国际化译员 `i18n_translator` | `i18n_translator` | 查看词条/命名空间/语言，维护译文与审校，翻译协作与转换模拟器，不能改规则/映射/语言/发布 |

所有配置写操作、导入导出、发布/回滚（含原因）、审批/定时发布、应急（含原因/到期/自动恢复）均记录审计日志；控制台默认 `require-reviewed=true`，存在未审校译文时发布校验不通过；操作人默认取当前登录用户名（`ConsoleOperatorFilter` 在安全过滤器后补齐 `X-Operator`）。

生产 profile（`prod`/`production`）启动时会检查：`TOKEN_SECRET` 非默认、`I18N_INTERNAL_TOKEN` 非空、`admin` 密码不是 `admin123`，任一不满足直接拒绝启动。

首次登录强制改密：`getInfo` 返回 `forceChangePwd`（`sys_user.pwd_update_date` 为空），未改密前除 `/getInfo`、`/getRouters`、`/logout`、`/system/user/profile*` 外接口返回 403，前端自动跳到个人中心「修改密码」；管理员在用户管理中重置密码后，用户下次登录同样必须改密。

## 页面能力

- 登录安全：首次登录/被重置密码后强制修改初始密码（后端 403 拦截 + 路由守卫跳转个人中心），改密成功后才可使用其他功能；
- 翻译协作：术语库（增删改查、优选术语发布校验）、翻译记忆（按原文匹配已有译文）、机翻（调用机翻接口并提示需人工审校）、审校任务按「命名空间 + 语言」从草稿译文中勾选具体词条后指派给用户，列表展示关联词条与实时审校进度（已审校/总数），支持完成/取消与统计；分配任务时给负责人发送站内消息，在任务完成/取消前按提醒间隔（`wrench.i18n.control.collab.task-remind.interval-minutes`，默认 30 分钟）持续提醒，完成后停止提醒并标记相关消息已读；
- 发布作用域：多品牌/租户独立发布、回滚、审批、应急与差异对比（发布页选择作用域，独立管理页维护作用域，default 不可停用/删除）；
- 词条页新增「导出常量」：TypeScript / Java / JSON 生成 key 常量，供使用侧 SDK 或 CI 静态校验使用；
- 词条与译文：新增/编辑/废弃、逐条或批量审校、批量废弃、按语言复制译文、CSV/JSON 导出与导入（可勾选覆盖已有）、导出带 BOM 兼容 Excel；
- 发布与回滚：发布校验、发布备注、回滚（必填原因并审计）、版本内容对比、草稿 vs 生效版本对比、发布审批与定时发布（提交申请/通过/驳回/取消、审批人不能与申请人相同、草稿指纹校验）、应急总闸（开启须填写原因、可选到期时间自动恢复）；
- 全局应急横幅：所有页面顶部展示应急原因、到期时间与剩余倒计时（通过 `/pointer/status` 轮询，30s 刷新）；
- 缺失词条：展示数据面定时上报的缺失 key、语言、累计次数与首末出现时间；支持「补录词条」一键跳转词条新增并预填命名空间/模块/词条名；
- 转换模拟器：输入路由、语言、示例 JSON，调用数据面同一转换管线，展示 verdict/生效语言/命中规则/渲染与缺失词条/字段映射与格式化命中数/响应头 Delta/最终 body，并支持保存、加载、删除调试样例（`i18n_simulate_sample` 表）。

## ICU 模板编写规则

译文格式 `format` 支持 `PLAIN`（纯文本，不解析占位符）与 `ICU`（按 ICU MessageFormat 子集解析）。完整规则、示例与常见错误见 [`docs/icu-template-guide.md`](docs/icu-template-guide.md)。词条新增/编辑与译文管理弹窗在格式为 `ICU` 时提供编辑器：支持快捷插入片段、实时语法校验、参数签名提示与渲染预览，语法错误或签名不一致在输入时即提示，保存/审校前前端统一校验并拦截。要点如下：

- **基础占位符**：`{name}` 文本、`{name, number[, integer|percent|currency|<DecimalFormat>]}`、`{name, date[, short|medium|long|full|<DateTimeFormatter>]}`、`{name, time, ...}`；
- **分支**：`{name, plural, ...}`、`{name, selectordinal, ...}`、`{name, select, ...}` 必须包含 `other` 分支，选择器不可重复；`plural`/`selectordinal` 支持 `=0` 等精确值及 `zero/one/two/few/many/other`；分支内 `#` 渲染为当前复数值；
- **转义**：仅使用 `\{`、`\}`、`\\`；单引号不是转义符，其他 `\x` 会输出字符 `x`；
- **命名与限制**：参数名 `[A-Za-z_][A-Za-z0-9_]{0,31}`，同名参数类型必须一致；单条译文 ≤ 1000 字符、参数 ≤ 16 个、分支嵌套 ≤ 4 层；
- **签名校验**：同一 key 各语言译文的参数签名（`参数名:种类`，如 `n:PLURAL`）必须一致，否则保存报 `4105`；ICU 语法错误报 `4102`；`PLAIN` 视为空签名；
- **渲染降级**：运行时缺参、类型不符或格式非法按缺失词条处理并返回可读文案，不暴露 `$i18n{...}` 标记；`plural`/`select`/`selectordinal` 缺参走 `other` 分支。

## 多实例与 MinIO（S3）分发

数据面只通过控制台的 `/inner/v1/distribution/**` 拉取快照，控制台多实例部署时把分发产物从本地目录切换为 S3（MinIO），数据面不需要任何 S3 配置：

```bash
# 启动 MinIO（容器 wrench-i18n-console-minio，S3 API :9000，Web 控制台 :9001）
docker compose up -d minio

# 控制台以 s3 模式启动（多实例时所有实例使用同一组配置）
I18N_DISTRIBUTION_TYPE=s3 \
I18N_DISTRIBUTION_STRICT=true \
MINIO_ENDPOINT=http://127.0.0.1:9000 \
MINIO_ACCESS_KEY=minioadmin MINIO_SECRET_KEY=你的强密码 \
MINIO_BUCKET=wrench-i18n MINIO_REGION=us-east-1 \
I18N_INTERNAL_TOKEN=与数据面一致 \
java -jar wrench-i18n-console-admin/target/wrench-i18n-console-admin.jar
```

- `application.yml` 默认分发类型为 `s3`（指向本机 MinIO）；本地单实例回退目录模式可用 `I18N_DISTRIBUTION_TYPE=local`，`I18N_DISTRIBUTION_STRICT=true` 会拒绝 local 模式启动，防止生产误配；
- 桶 `wrench-i18n` 首次发布时自动创建（`ensureBucket`），生产建议预建桶并只授予 `GetObject/PutObject/ListBucket/HeadBucket`（保留自动建桶再加 `CreateBucket`）；产物布局 `manifests/{version}.json`、`blobs/{sha256}`；
- 切换分发存储后旧的 local 产物不会自动迁移，需要重新发布一次快照（数据面拉不到新 manifest 时会继续使用本地缓存）；
- 多实例控制台共享同一 MySQL/Redis，`TOKEN_SECRET`、`I18N_INTERNAL_TOKEN` 与 S3 配置保持一致；`CONSOLE_MAINTENANCE_ENABLED=true` 只保留一个实例，其余实例设为 `false`，避免定时发布、应急恢复与审校提醒重复执行；
- 数据面多实例无状态，`wrench.i18n.sidecar.distribution.base-url` 指向负载均衡或任一控制台实例即可。

## 与数据面的关系

数据面 `wrench-i18n-sidecar-app` 仍位于同级组件仓库 `wrench-i18n`，只需将其 `wrench.i18n.sidecar.distribution.base-url` 指向本服务（如 `http://127.0.0.1:8080`）并配置相同的 `internal-token`。

前端控制台位于本项目 `wrench-i18n-console-web` 目录，开发代理默认指向 `http://localhost:8080`。

## 许可证

本项目采用 [MIT License](LICENSE) 开源。第三方组件许可见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。
