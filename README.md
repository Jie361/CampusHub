# CampusHub

CampusHub 是一个面向高校学生的校园互助服务平台，覆盖需求发布与接单、订单状态流转、评价与信用、通知和用户认证等核心闭环。它解决校园互助信息分散、匹配效率低和交易过程不可追踪的问题。

本仓库是本人的个人项目提交版本。我独立负责需求取舍、架构设计、前后端实现、测试、文档和发布；历史课程文档保留为设计与迭代证据，其中原有团队协作记录仅表示项目早期背景，不代表本次提交存在团队成员。

## 功能模块

- 用户认证：手机号/学号注册登录、密码哈希、JWT 会话和个人资料。
- 需求与订单：发布、查询、接单、完成、取消和状态校验，使用事务保证状态一致性。
- 信用与通知：评价后更新信用分，订单状态变化生成站内通知，支持通知已读。
- 前端工作台：Vue 3 + Element Plus 的登录、需求、订单、通知和资料页面。

## 技术栈与目录

后端使用 Java 17、Spring Boot、MyBatis、MySQL；前端使用 Vue 3、Vite、Element Plus、Pinia。`backend/src/main/resources/sql/init.sql` 是数据库初始化脚本，`backend/src/test` 包含服务单元测试和认证/订单集成测试。

## 本地运行

前提：JDK 17、Maven 3.9+、Node.js 20+、MySQL 8+。

1. 创建数据库：`CREATE DATABASE campushub CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`，再执行 `backend/src/main/resources/sql/init.sql`。
2. 在启动进程环境中设置 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 和至少 32 字节的随机 `JWT_SECRET`。不要把真实值写进 Git、配置文件或日志；Windows 可用系统环境变量或 IDE 的 Run Configuration 注入。
3. 启动后端：`cd backend && mvn spring-boot:run`（默认 `http://localhost:8080`）。
4. 启动前端：`cd frontend && npm ci && npm run dev`（默认 `http://localhost:5173`）。前端 API 地址由 `frontend/src/utils/request.js` 配置。

## 测试与 CI

- 后端一键验证：`cd backend && mvn verify`。
- 前端验证：`cd frontend && npm ci && npm run lint:check && npm run build`。
- GitLab CI 配置在 `.gitlab-ci.yml`，包含名称为 `unit-test` 的后端测试 job，以及前端 lint/build job。CI 不需要真实数据库密码，测试使用 H2 配置。

## 安全边界

密码只保存为 BCrypt 哈希；JWT 密钥和数据库凭据通过环境变量注入。`.env`、日志、构建产物均被 `.gitignore` 排除。生产环境应使用密钥管理服务、HTTPS、独立数据库账号和随机 JWT 密钥；本项目不包含短信、支付或真实校园身份接口。

## 提交物索引

课程要求的设计和过程文档见根目录：`SPEC.md`、`PLAN.md`、`SPEC_PROCESS.md`、`AGENT_LOG.md`、`REFLECTION.md`。历史阶段材料位于 `docs/`，用于展示需求、架构、实现、测试和 CI/CD 证据。

## 已知限制

当前版本是单体应用，通知为站内通知；MySQL 需要手动初始化，未提供线上部署 URL。提交时应提供个人 Git 仓库链接和最后一次 CI 通过记录。
