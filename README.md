# wrench-i18n-console

`wrench-i18n-console` 是 `wrench-i18n` 的管理控制台与国际化控制面。项目包含控制台后端（系统管理 + 国际化管理）、Vue 3 前端以及 Flyway 数据库迁移脚本，负责维护词条、译文、语言、命名空间、转换规则、映射集和翻译协作数据，生成发布快照并向数据面提供分发接口。

## 模块

| 模块 | 说明 |
|---|---|
| `wrench-i18n-console-common` | 通用注解、常量、异常、基础控制器与工具类 |
| `wrench-i18n-console-system` | 用户、角色、菜单、参数配置、操作日志与登录日志 |
| `wrench-i18n-console-framework` | Spring Security、JWT、Redis、数据源、拦截器与 Web 配置 |
| `wrench-i18n-console-i18n` | 国际化控制面：管理端 DTO、领域模型、用例、DAO/Mapper/仓储、产物存储与分发、机翻适配、HTTP 入口 |
| `wrench-i18n-console-admin` | 应用启动模块、控制台控制器、首页概览、Flyway 迁移脚本、配置文件与 E2E 测试 |
| `wrench-i18n-console-web` | Vue 3 + Vite + Element Plus 前端 |

控制台后端依赖同级的 `wrench-i18n` 组件库（`types`、`protocol`、`core`），`runtime` 仅用于测试。数据面由组件库的 `wrench-i18n-sidecar-app` 独立运行。

## 功能

- **运行概览**：展示系统状态与业务指标，并探测数据面延迟与版本。
- **词条与译文**：按命名空间维护词条，支持多语言译文、审校、废弃、批量审校、批量废弃、跨语言复制、CSV/JSON 导入导出以及 TS/Java/JSON 常量导出；译文格式支持 `PLAIN` 与 `ICU`。
- **ICU 编辑器**：在词条与译文页面提供片段插入、实时语法校验、参数签名检查、渲染预览，保存前统一拦截语法错误、超长和跨语言占位符签名不一致。
- **命名空间与语言注册**：维护命名空间、缺词策略、语言标签、别名、回退关系、文字方向与中文备注。
- **转换规则与映射集**：配置路由、条件、动作、字段映射、字段格式化与精确值映射集，支持规则优先级与冲突校验。
- **发布与回滚**：发布校验、草稿差异、快照构建、发布审批与定时发布、版本列表与版本差异、回滚、应急总闸及到期自动恢复、操作审计。
- **作用域与分发**：支持多发布作用域；发布产物写入本地目录或 S3（MinIO）兼容存储，并向数据面提供 pointer / manifest / blob 分发接口与缺失词条上报接收接口。
- **翻译协作**：术语库、翻译记忆、机翻、审校任务（按词条勾选与进度统计）及站内消息提醒。
- **转换模拟器**：调用数据面 `/inner/v1/simulate`，展示判定结果、命中规则、缺失词条、映射/格式化命中数与最终 body，可保存调试样例。
- **缺失词条统计**：汇总数据面上报的缺失词条与次数。
- **系统管理**：登录、用户、角色、菜单、个人中心、操作日志与登录日志。角色支持按国际化菜单与按钮分配权限。

## 技术栈

- 后端：Java 17、Spring Boot 3.5.16、Spring Security、MyBatis、PageHelper、Druid、Flyway、MySQL 8、Redis、MinIO Java SDK
- 前端：Vue 3、Vite、Element Plus、Axios

## 快速启动

环境要求：JDK 17、Maven 3.9+、Node.js 20+；数据库与缓存可直接用 Docker Compose 启动。

### 1. 安装组件库

```bash
git clone https://github.com/TuanPen/wrench-i18n.git ../wrench-i18n
cd ../wrench-i18n
mvn -B -DskipTests install
```

若同级目录已存在 `wrench-i18n` 仓库，可跳过 `git clone` 直接执行安装。

### 2. 启动依赖

```bash
docker compose up -d
```

Compose 启动 MySQL 8（`3306`）、Redis 7（`6379`）与 MinIO（`9000` API、`9001` 控制台），MySQL 数据目录为 `./data/mysql`。

> 后端配置文件默认连接 `MYSQL_PORT=3306`、`MYSQL_PASSWORD=root`、`REDIS_PORT=16379`。使用上面的 Compose 时，只需通过 `REDIS_PORT=6379` 覆盖 Redis 端口；如果本机已有 MySQL/Redis 实例，则按实际地址调整对应环境变量。

### 3. 启动后端

```bash
mvn -B -DskipTests package

MYSQL_PORT=3306 MYSQL_PASSWORD=root REDIS_PORT=6379 \
I18N_INTERNAL_TOKEN=smoke-token \
java -jar wrench-i18n-console-admin/target/wrench-i18n-console-admin.jar
```

默认端口 `8080`，上下文路径 `/`。首次启动时 Flyway 会自动创建表结构并写入初始数据。

### 4. 启动前端

```bash
cd wrench-i18n-console-web
npm install
npm run dev
```

开发服务监听 `80` 端口，`/dev-api` 代理到 `http://localhost:8080`。访问 `http://localhost` 并使用下方演示账号登录。生产构建使用 `npm run build:prod`，产物位于 `dist/`，由 Nginx 托管并将 `/prod-api` 反向代理到后端；前端说明见 [`wrench-i18n-console-web/README.md`](wrench-i18n-console-web/README.md)。

## 初始化数据与账号

Flyway 自动执行 `wrench-i18n-console-admin/src/main/resources/db/migration` 下的迁移脚本，MySQL 数据库名需为 `wrench_i18n_console`（空库即可）：

| 迁移脚本 | 内容 |
|---|---|
| `V1__baseline.sql` | 控制台基础表、国际化 13 张表、初始菜单与角色 |
| `V2` ~ `V5` | 缺失词条统计与模拟样例、发布审批/应急总闸、首次登录强制改密、翻译协作与多作用域 |
| `V6` ~ `V9` | 移除未使用的代码生成表、部门/岗位/数据权限字段；语言备注；审校任务关联词条 |
| `V10` ~ `V11` | 站内消息表；转换模拟器菜单图标修正 |
| `V12__preset_roles_and_users.sql` | 预设角色与演示账号 |
| `V13__demo_case_seed.sql` | 演示案例：34 种语言、`order` / `order_error` / `home` / `home_error` 命名空间、84 个词条及译文、映射集 `order-status`、规则 `order-api` / `home-api`、3 个模拟样例 |

演示账号（密码均为 `admin123`）：

| 账号 | 角色 | 说明 |
|---|---|---|
| `admin` | 超级管理员 | 初始化账号，首次登录强制修改密码 |
| `i18n_admin` | 国际化管理员 | 国际化全部菜单与按钮权限 |
| `i18n_editor` | 国际化编辑 | 查看全部、维护配置、校验/发布/回滚、提交审批；不含应急总闸、审批与作用域编辑 |
| `i18n_translator` | 国际化译员 | 查看词条/命名空间/语言，维护与审校译文，使用协作与转换模拟器 |

登录验证码由 `sys_config` 的 `sys.account.captchaEnabled` 控制，默认开启；本地调试可在数据库或系统配置中将其设为 `false` 后重启/清缓存。生产环境部署前必须修改默认密码、设置 `TOKEN_SECRET` 与 `I18N_INTERNAL_TOKEN`，否则 `prod` / `production` profile 启动检查会拦截。

## 配置说明

主要配置位于 `wrench-i18n-console-admin/src/main/resources/application.yml` 与 `application-druid.yml`，常用环境变量：

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DB` | `localhost` / `3306` / `wrench_i18n_console` | MySQL 连接 |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `root` / `root` | MySQL 账号 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_DB` / `REDIS_PASSWORD` | `localhost` / `16379` / `1` / 空 | Redis 连接 |
| `TOKEN_SECRET` | 默认弱密钥 | JWT 签名密钥，生产必须覆盖 |
| `I18N_INTERNAL_TOKEN` | 空 | 数据面内部接口与分发接口令牌，需与数据面保持一致 |
| `I18N_DISTRIBUTION_TYPE` | `s3` | 分发产物存储：`s3`（MinIO/S3）或 `local` |
| `I18N_DISTRIBUTION_DIR` | `./data/distribution` | `local` 模式产物目录 |
| `I18N_DISTRIBUTION_STRICT` | `false` | `true` 时 `local` 模式直接拒绝启动 |
| `MINIO_ENDPOINT` / `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` / `MINIO_BUCKET` / `MINIO_REGION` | `http://127.0.0.1:9000` / `minioadmin` / `minioadmin` / `wrench-i18n` / `us-east-1` | S3 兼容存储配置，桶不存在时自动创建 |
| `I18N_SIDECAR_URL` / `I18N_INTERNAL_TOKEN` | `http://127.0.0.1:18080` / 空 | 转换模拟器调用的数据面地址与内部接口令牌 |
| `I18N_SIMULATE_TIMEOUT_MS` 等 | `3000` 等 | 模拟调用超时、连接超时、重试次数与退避 |
| `I18N_MT_PROVIDER` | `http` | 机翻提供方：`http`（通用 HTTP 接口）或 `baidu` |
| `I18N_MT_ENDPOINT` / `I18N_MT_API_KEY` | 空 | `http` 模式的接口地址与 Bearer Token |
| `I18N_MT_APP_ID` / `I18N_MT_SECRET_KEY` | 空 | 百度翻译 APP ID 与密钥，通过环境变量配置 |
| `I18N_MT_TIMEOUT_MS` | `3000` | 机翻请求超时 |
| `I18N_REQUIRE_APPROVAL` | `false` | `true` 时发布必须携带已通过的审批单 |
| `CONSOLE_MAINTENANCE_ENABLED` | `true` | 定时发布与应急到期恢复任务；多实例部署只在一个实例开启 |
| `WRENCH_UPLOAD_DIR` | `./data/uploadPath` | 控制台上传文件目录 |
| `FLYWAY_ENABLED` | `true` | 是否启用 Flyway 迁移 |

发布与分片相关配置位于 `wrench.i18n.control.release`（默认语言 `zh-CN`、单分片最多 5000 词条 / 512 KB、`require-reviewed=true`、保留 5 个版本与 7 天）。`local` 分发模式会输出多实例风险告警；多实例控制台或数据面环境请使用默认的 `s3` 模式。

## 接口概览

- 控制台系统接口：`/login`、`/getInfo`、`/system/**`、`/monitor/**`、`/getRouters` 等，使用控制台原有 `AjaxResult` 响应；权限由 Spring Security 与 `@PreAuthorize` 校验。
- 首页概览：`GET /api/v1/admin/dashboard/overview`。
- 国际化管理接口（`/api/v1/admin/**`，统一返回 `Response<T>`：`success`、`code`、`info`、`data`）：
  - `/namespaces`、`/locales`：命名空间与语言注册
  - `/keys`：词条查询、详情、创建/保存、译文保存与审校、废弃、导入导出、常量导出、批量审校/废弃/复制译文
  - `/rules`、`/mapping-sets`：转换规则与映射集
  - `/releases`：校验、发布、草稿差异、版本列表/详情/差异、回滚；`/releases/approvals` 审批；`/pointer` 指针与应急总闸；`/audits` 审计
  - `/scopes`：发布作用域
  - `/simulate`：转换模拟与调试样例
  - `/missing-keys`：缺失词条统计
  - `/collab`：术语库、翻译记忆、机翻、审校任务、站内消息
- 数据面分发接口（`/inner/v1/distribution/**`，配置 `I18N_INTERNAL_TOKEN` 后需携带 `X-Internal-Token`）：
  - `GET /pointer`、`GET /manifests/{version}`、`GET /blobs/{sha256}`
  - `POST /missing-keys`：接收数据面批量上报的缺失词条

国际化管理接口未显式传 `X-Operator` 时，服务端会用当前登录用户名补齐，审计记录操作人。

## 测试

E2E 测试使用 Testcontainers 启动 MySQL 8 与 Redis 7，并在进程内启动数据面完成从配置、发布、分发到转换、热更新、回滚、应急总闸与协作的完整链路验证；测试会将机翻配置为 `http` 模式且不配置接口地址，以验证未配置机翻时的提示。

```bash
mvn -B -pl wrench-i18n-console-admin -am test -Dtest=ConsoleSidecarE2ETest \
  -DfailIfNoTests=false -Dsurefire.failIfNoSpecifiedTests=false
```

需要本机可用的 Docker；无 Docker 环境会自动跳过。

## 相关仓库

- [`wrench-i18n`](https://github.com/TuanPen/wrench-i18n)：组件库与数据面
- [`wrench-i18n-scg-demo`](https://github.com/TuanPen/wrench-i18n-scg-demo)：Spring Cloud Gateway 薄钩子与示例页面

## 许可证

本项目采用 [MIT License](LICENSE) 开源。
