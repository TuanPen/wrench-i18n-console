# 第三方组件与许可说明

本项目采用 MIT License 发布（见根目录 `LICENSE`）。以下第三方组件按其各自许可证使用，相关声明随项目一并保留。

## RuoYi（若依）

- 适用范围：控制台前端 `wrench-i18n-console-web` 与后端系统管理模块（用户、角色、菜单、日志等）基于 RuoYi 二次开发。
- 许可证：MIT License
- 版权声明：Copyright (c) 2018 RuoYi
- 许可证全文：见 `wrench-i18n-console-web/LICENSE`

## 其他依赖

- Spring Boot、Spring Cloud、MyBatis、Druid 等第三方依赖：Apache License 2.0
- Element Plus、Vue、Pinia、Axios 等前端依赖：MIT License
- 百度翻译开放平台接口：仅为可选机翻提供方，不随项目分发其代码

完整依赖清单可通过 Maven 与 npm 工具生成（CI 中已集成 Trivy CycloneDX SBOM 输出）。
