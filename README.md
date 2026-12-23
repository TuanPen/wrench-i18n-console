# Wrench i18n 控制台（独立项目）

独立的国际化管理控制台（前端 + 后端 + 控制台初始化 SQL），通过 Maven 依赖引入 `wrench-i18n` 组件核心库（`wrench-i18n-types/domain/api/case/infrastructure/trigger`），在控制台进程内运行管理 API、发布/回滚与快照分发。组件仓库 `D://IdeaProjects//wrench-i18n` 保持纯组件，不包含本控制台代码。

## 模块

| 模块 | 说明 |
|---|---|
| `wrench-i18n-console-admin` | 启动入口 `vip.changpeng.myi18n.console.WrenchI18nConsoleApplication`，端口 8080，聚合配置 |
| `wrench-i18n-console-framework` | 安全、数据源、缓存、Web 配置（已放开 `/inner/v1/distribution/**`） |
| `wrench-i18n-console-system` | 保留的用户/角色/菜单/日志/配置/部门/岗位服务（页面已按最小壳清理） |
| `wrench-i18n-console-common` | 通用工具与实体 |
| 核心库（外部依赖） | `wrench-i18n-types/domain/api/case/infrastructure/trigger` 提供国际化控制面 |

已移除：定时任务与代码生成模块及对应启动依赖；字典/通知页面与控制器；部门/岗位/参数/公告/监控/工具等管理页面（底层部门/岗位/参数服务保留，供保留的用户/角色/登录流程使用）。

## 运行配置（环境变量）

| 变量 | 默认 | 说明 |
|---|---|---|
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DB` | `localhost` / `3306` / `wrench_i18n_console` | 业务库（控制台表 + 国际化表同库） |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `root` / `root` | 数据库账号 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | `localhost` / `6379` / 空 | 登录令牌与缓存 |
| `I18N_INTERNAL_TOKEN` | 空 | 数据面分发接口 `X-Internal-Token` 校验令牌 |
| `I18N_DISTRIBUTION_TYPE` | `local` | 分发产物存储：`local` 或 `s3`（MinIO/S3 兼容） |
| `I18N_DISTRIBUTION_DIR` | `./data/distribution` | local 模式产物目录 |
| `MINIO_ENDPOINT` / `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_BUCKET` / `MINIO_REGION` | `http://127.0.0.1:9000` / `minioadmin` / `minioadmin` / `wrench-i18n` / `us-east-1` | s3 模式参数 |
| `TOKEN_SECRET` | `abcdefghijklmnopqrstuvwxyz` | JWT 密钥，生产必须替换 |
| `REDIS_*`、`WRENCH_UPLOAD_DIR` | 见 `application.yml` | 上传目录默认 `./data/uploadPath` |

## 初始化数据库

```bash
mysql -uroot -p wrench_i18n_console < sql/console_base.sql        # 控制台基础表与数据
mysql -uroot -p wrench_i18n_console < sql/wrench_i18n_tables.sql  # 国际化 11 张表 + 默认种子
mysql -uroot -p wrench_i18n_console < sql/wrench_i18n_console_menu.sql # 清理旧菜单 + 新增国际化管理菜单
```

如需临时关闭登录验证码（仅测试环境）：`update sys_config set config_value='false' where config_key='sys.account.captchaEnabled';`

默认管理员账号 `admin / admin123`（来自初始化脚本）。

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

组件版本通过根 POM 的 `wrench-i18n.version` 属性管理，生产环境可改为已发布到私服的版本号。

## 接口

- 控制台系统管理接口：`/login`、`/getInfo`、`/getRouters`、`/system/**`、`/monitor/**`（保留用户/角色/菜单/操作日志/登录日志/个人中心）；
- 国际化管理接口（需登录，与控制台共用令牌）：`/api/v1/admin/**`（命名空间、语言、词条译文、规则、映射、发布/回滚/指针/审计），操作人默认取当前登录用户名，也可用 `X-Operator` 指定；
- 数据面分发接口（`X-Internal-Token` 校验，匿名可访问）：`/inner/v1/distribution/pointer|manifests/{version}|blobs/{sha256}`。

## 与数据面的关系

数据面 `wrench-i18n-sidecar-app` 仍位于 `D:/IdeaProjects/wrench-i18n`，只需将其 `wrench.i18n.sidecar.distribution.base-url` 指向本服务（如 `http://127.0.0.1:8080`）并配置相同的 `internal-token`。

前端控制台位于本项目 `wrench-i18n-console-web` 目录，开发代理默认指向 `http://localhost:8080`。
