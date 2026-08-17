# CampusHub

## 项目简介

CampusHub 是一个面向高校学生的校园互助服务平台，覆盖用户认证、需求发布与接单、订单状态流转、评价与信用、站内通知等核心闭环。它用于解决校园互助信息分散、匹配效率低和履约过程不可追踪的问题。

## 个人提交声明

- 唯一提交者与维护者：白雅洁（学号 241880658）。
- 本仓库是个人期末项目，不存在团队共同提交者；最终规格、计划、代码整合、测试、交付文档与版本发布由本人负责。
- 本次评测以根目录的 `SPEC.md`、`PLAN.md`、`SPEC_PROCESS.md`、`AGENT_LOG.md`、`REFLECTION.md`、源代码和 CI/分发配置为准。

## 功能模块

- 用户认证：手机号/学号注册登录、BCrypt 密码哈希、JWT 会话和个人资料。
- 需求与订单：需求发布、分页查询、接单、完成、取消和状态校验，使用事务保证状态一致性。
- 信用与通知：完成订单后评价并更新信用分；订单状态变化生成站内通知并支持标记已读。
- 前端工作台：基于 Vue 3 和 Element Plus 的登录、需求、订单、通知和个人资料页面。

## 技术栈

- 后端：Java 17、Spring Boot、MyBatis、MySQL 8、Maven。
- 前端：Vue 3、Vite、Element Plus、Pinia、Axios。
- 测试与交付：JUnit、Mockito、H2、JaCoCo、Docker、GitHub Actions、GitLab CI。

## 目录结构

```text
CampusHub/
├── backend/                 Spring Boot API、数据库脚本和自动化测试
├── frontend/                Vue 3 WebUI
├── .github/workflows/       GitHub Actions 持续集成
├── Dockerfile               前后端一体化容器镜像构建
├── compose.yaml             应用与 MySQL 的本地容器编排
├── .gitlab-ci.yml           课程要求的 GitLab CI 配置
├── SPEC.md                  个人项目规格
├── PLAN.md                  实施计划
├── SPEC_PROCESS.md          规格与计划形成过程
├── AGENT_LOG.md             AI 辅助开发过程记录
└── REFLECTION.md            个人反思报告
```

## 安装

推荐使用 Docker 方式，前提是已安装 Docker Desktop 或 Docker Engine（含 Compose v2）。获取源码后进入仓库根目录：

```bash
git clone https://github.com/Jie361/CampusHub.git
cd CampusHub
```

不使用容器时，需要安装 JDK 17、Maven 3.9+、Node.js 20+ 和 MySQL 8+。先创建 `campushub` 数据库并执行 `backend/src/main/resources/sql/init.sql`，再按“本地开发运行”一节启动前后端。

## 运行

### Docker 分发运行（推荐）

容器镜像把 Vue WebUI 构建进 Spring Boot 可执行 Jar，`compose.yaml` 同时启动应用和 MySQL。先在当前终端注入凭据，值只存在于本机环境，不写入仓库。

PowerShell：

```powershell
$env:DB_PASSWORD = "请替换为随机数据库密码"
$env:MYSQL_ROOT_PASSWORD = "请替换为另一个随机密码"
$env:JWT_SECRET = "请替换为至少32字节的随机字符串"
docker compose up --build
```

Bash：

```bash
export DB_PASSWORD='replace-with-a-random-database-password'
export MYSQL_ROOT_PASSWORD='replace-with-another-random-password'
export JWT_SECRET='replace-with-at-least-32-random-bytes'
docker compose up --build
```

容器健康启动后访问 `http://localhost:8080`。停止服务使用 `docker compose down`；如需同时清除本地演示数据，明确确认后再执行 `docker compose down --volumes`。

### 本地开发运行

1. 创建数据库：`CREATE DATABASE campushub CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`，再执行 `backend/src/main/resources/sql/init.sql`。
2. 设置 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD` 和至少 32 字节的随机 `JWT_SECRET`，不要把真实值写进 Git、配置文件或日志。
3. 在 `backend/` 执行 `mvn spring-boot:run`，API 默认监听 `http://localhost:8080`。
4. 在 `frontend/` 执行 `npm ci` 和 `npm run dev`，WebUI 默认监听 `http://localhost:5173`。

## 分发与构建

从源码构建版本化镜像：

```bash
docker build --tag campushub:1.0.0 .
```

连接外部 MySQL 时也可直接运行镜像（把示例变量替换为本机安全值）：

```bash
docker run --rm --name campushub -p 8080:8080 \
  -e DB_URL='jdbc:mysql://host.docker.internal:3306/campushub?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false' \
  -e DB_USERNAME='campushub' \
  -e DB_PASSWORD='replace-with-the-database-password' \
  -e JWT_SECRET='replace-with-at-least-32-random-bytes' \
  campushub:1.0.0
```

根目录 `Dockerfile` 采用多阶段构建：Node 阶段生成前端静态文件，Maven 阶段生成包含 WebUI 的可执行 Jar，最终镜像只保留 Java 17 JRE 并使用非 root 用户运行。发布版本见 [GitHub Releases](https://github.com/Jie361/CampusHub/releases)。

## 测试与 CI/CD

本地等价验证命令：

```bash
cd backend
mvn verify
```

```bash
cd frontend
npm ci
npm run lint:check
npm run build
```

`.github/workflows/ci.yml` 会在 GitHub 的每次 push 和 pull request 上运行名为 `unit-test` 的后端测试、前端 lint/build，并实际构建 Docker 分发镜像。课程要求的 `.gitlab-ci.yml` 同样包含名为 `unit-test` 的 job、前端检查和容器构建。测试使用 H2，不需要真实数据库凭据。执行结果可在仓库的 Actions 页面查看。

## 安全边界

密码只保存为 BCrypt 哈希；JWT 密钥和数据库凭据通过环境变量注入。`.env`、日志和构建产物均由 `.gitignore` 排除，容器内应用使用非 root 用户运行。生产环境应使用密钥管理服务、HTTPS、独立的最小权限数据库账号和随机 JWT 密钥。本项目不包含短信、支付或真实校园身份校验接口，也不要将演示账号用于真实业务。

## 第三方依赖与许可

项目依赖均通过 Maven Central 或 npm 锁文件获取，不复制第三方项目源码。主要依赖包括 Spring Boot、MyBatis（Apache License 2.0）以及 Vue、Vite、Element Plus、Pinia、Axios（MIT License）；完整版本以 `backend/pom.xml` 和 `frontend/package-lock.json` 为准。基础镜像来自 Docker 官方镜像库，分别为 Node、Maven、Eclipse Temurin 和 MySQL，使用时应同时遵守各镜像及其所含软件的许可证。

## 已知限制

- 当前为单体应用，通知仅为站内通知，没有短信、邮件或消息队列。
- 首次启动依赖 MySQL 初始化，旧的数据卷不会自动重放初始化脚本。
- 容器分发适用于本机演示；GitHub Release 是可下载交付物，不是持续在线的云部署。
- 项目没有接入真实支付和校园统一身份认证，不能直接作为生产系统使用。

## 提交物索引

最终交付文档位于仓库根目录：`SPEC.md`、`PLAN.md`、`SPEC_PROCESS.md`、`AGENT_LOG.md`、`REFLECTION.md`。自动化验证证据由 GitHub Actions 保留，发布交付物由 GitHub Releases 提供。
