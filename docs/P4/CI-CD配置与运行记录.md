
# P4 CI/CD 配置与运行记录

## 配置文件

CI/CD 配置文件位于项目根目录：

```text
.gitlab-ci.yml
```

该配置适用于 GitLab CI/CD。代码推送到 GitLab 后，GitLab Runner 会自动执行流水线。

## 流水线阶段

当前流水线包含两个阶段：

| 阶段 | Job | 作用 |
| --- | --- | --- |
| test | `backend-test` | 安装后端依赖，运行单元测试与集成测试，生成 JaCoCo 覆盖率报告，校验核心模块覆盖率，并产出后端 jar |
| test | `frontend-check` | 安装前端依赖，执行 ESLint 静态检查 |
| build | `frontend-build` | 前端生产构建，生成 `frontend/dist` |

## 对应 P4 要求

- 自动安装依赖：Maven 自动解析后端依赖，`npm ci` 安装前端依赖。
- 自动运行静态检查或格式检查：前端执行 `npm run lint:check`。
- 自动运行单元测试：`mvn verify` 会运行后端单元测试。
- 自动运行集成测试：`mvn verify` 会运行后端集成测试。
- 自动构建项目：后端 `mvn verify` 会完成 jar 构建并上传 artifact，`frontend-build` 构建前端 dist。
- 覆盖率检查：JaCoCo 在 `mvn verify` 阶段检查核心后端包覆盖率。当前报告中 Total instruction coverage 为 74%，`service.impl` 为 76%，`util` 为 89%，高于课程目标要求。

## 本地等价验证命令

后端：

```bash
cd backend
mvn verify
```

前端：

```bash
cd frontend
npm install
npm run lint:check
npm run build
```

## 本地运行记录

截至 2026-06-04，本地验证结果：

- `mvn verify`：通过，36 个测试，0 失败，0 错误，JaCoCo 覆盖率检查通过；Total instruction coverage 为 74%，`service.impl` 为 76%，`util` 为 89%。
- `npm run build`：通过，Vite 成功生成 `frontend/dist`。
- `npm run lint:check`：通过，ESLint 源码检查无错误。

## GitLab 查看方式

推送后在 GitLab 项目页面查看：

```text
Build -> Pipelines
```

如果流水线全部为绿色，说明测试、静态检查和构建均通过；如果失败，进入对应 Job 查看日志，优先检查依赖安装、测试失败断言、覆盖率不足或构建错误。

