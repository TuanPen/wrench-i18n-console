# wrench-i18n-console-web

`wrench-i18n-console-web` 是 `wrench-i18n-console` 的前端，基于 Vue 3、Vite 与 Element Plus，提供登录、系统管理以及国际化的词条、语言、命名空间、规则、映射、发布回滚、审计与翻译协作文档界面。

## 目录说明

- `src/views/i18n/`：国际化业务页面（词条与译文、命名空间、语言注册、转换规则、映射集、发布与回滚、缺失词条、审计、翻译协作、发布作用域、转换模拟器）。
- `src/components/IcuEditor/`：ICU 模板编辑器，支持片段插入、实时语法校验、签名提示与渲染预览。
- `src/utils/icuTemplate.js`：前端 ICU 模板解析、校验与渲染，规则与后端 `MessageTemplateVO` 保持一致。
- `src/api/i18n/index.js`：国际化管理接口。
- `src/utils/requestI18n.js`：国际化接口请求封装，处理 `{success, code:'0000', info, data}` 响应信封。
- `src/views/system/`、`src/views/monitor/`：用户、角色、菜单、个人中心、操作日志与登录日志页面，使用 `src/utils/request.js` 请求控制台系统接口。
- `src/views/index.vue`：控制台首页指标概览。

## 启动

```bash
npm install
npm run dev
```

开发服务默认监听 `80` 端口，`/dev-api` 代理到 `http://localhost:8080`（控制台后端）。

登录账号由后端 `sys_user` 表提供，初始化脚本会创建 `admin`、`i18n_admin`、`i18n_editor`、`i18n_translator` 等账号，初始密码均为 `admin123`；其中 `admin` 首次登录需修改密码。登录验证码默认开启，可在后端配置中关闭。

## 构建

```bash
npm run build:prod
```

产物输出到 `dist/`，由 Nginx 托管并将 `/prod-api` 反向代理到控制台后端。预发布环境可使用 `npm run build:stage`。

## 与后端的关系

后端位于本仓库根目录的 `wrench-i18n-console-admin` 等模块，前端通过 Vite 代理或 Nginx 访问以下接口：

- 控制台系统接口：`/login`、`/getInfo`、`/getRouters`、`/system/**`、`/monitor/**`
- 首页概览接口：`/api/v1/admin/dashboard/overview`
- 国际化管理接口：`/api/v1/admin/**`
- 数据面分发接口：`/inner/v1/distribution/**`（由数据面进程调用）

数据库初始化由后端启动时的 Flyway 自动完成，无需手工导入 SQL。ICU 模板编写规则见 [`../docs/icu-template-guide.md`](../docs/icu-template-guide.md)，后端与启动说明见 [`../README.md`](../README.md)。
