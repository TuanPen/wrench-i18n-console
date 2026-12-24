# Wrench i18n 控制台（前端）

基于 Vue 3 + Vite + Element Plus 的国际化配置管理台，负责词条、译文、语言、命名空间、规则、映射、发布回滚与审计的在线管理。

## 保留与清理

- 保留：登录、用户、角色、菜单、操作日志、登录日志、个人中心。
- 移除：部门/岗位/字典/参数/通知管理页面、定时任务、代码生成、系统监控、工具页、注册与锁屏页面及其接口与依赖（echarts、quill、js-beautify 等）。

## 目录说明

- `src/views/i18n/`：国际化业务页面（命名空间、语言、词条、规则、映射、发布、审计）。
- `src/api/i18n/index.js`：国际化管理接口。
- `src/utils/requestI18n.js`：国际化接口请求封装（使用 `success` / `code: '0000'` 信封）。
- 系统管理页面继续使用控制台原有 `src/utils/request.js` 与 `/system/*`、`/monitor/*` 接口。

## 启动

```bash
npm install
npm run dev
```

开发环境把 `/dev-api` 代理到 `http://localhost:8080`（整合后的控制面后端）。

登录账号由控制面后端 `sys_user` 表决定，默认管理员为 `admin / admin123`（初始化数据）。

## 构建

```bash
npm run build:prod
```

产物在 `dist/`，由 Nginx 托管并将 `/prod-api` 反向代理到控制面后端。

## 与后端的关系

后端位于本项目根目录的 `wrench-i18n-console-admin` 等模块（控制台底座 + 依赖 wrench-i18n 组件核心库），管理接口：
- 控制台系统接口：`/system/**`、`/monitor/**`、`/login` 等；
- 国际化管理接口：`/api/v1/admin/**`；
- 数据面分发接口：`/inner/v1/distribution/**`。

首次使用无需手工导入 SQL：保证 MySQL 存在 `wrench_i18n_console` 空库后启动控制台后端，Flyway 会自动执行 `wrench-i18n-console-admin/src/main/resources/db/migration` 下的 V1 基线（控制台表 + 国际化表 + 菜单/角色）及后续增量迁移，详见项目根目录 `README.md`。
