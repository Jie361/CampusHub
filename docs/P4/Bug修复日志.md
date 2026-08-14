
# P4 Bug 修复日志

## Maven 命令不可用

- 现象：执行 `mvn -q -DskipTests compile` 提示无法识别 `mvn`
- 根因：当前 PowerShell 环境未配置 Maven PATH
- 修复方式：代码继续实现，文档中说明需安装 Maven；CI 使用 Maven 镜像验证
- 验证方式：本地记录环境问题，CI 配置执行 `mvn compile` 和 `mvn test`

## 前端依赖安装超时

- 现象：首次 `npm install` 超时，第二次受限访问 registry
- 根因：沙箱网络/权限限制
- 修复方式：按权限流程授权联网执行 `npm install`
- 验证方式：依赖安装成功，`package-lock.json` 已更新

## 任务详情公开访问与修改鉴权冲突

- 现象：路径级拦截器无法区分 `GET /tasks/{id}` 和 `PUT/DELETE /tasks/{id}`
- 根因：Spring 拦截器排除路径不区分 HTTP Method
- 修复方式：在 `AuthInterceptor` 内按 method + URI 判断公开接口
- 验证方式：`GET /tasks/{id}` 放行，修改/删除/接单仍需 token

## token 失效后前端未清理登录态

- 现象：后端返回 `401` 时，前端只弹出错误信息，页面仍保留旧 token
- 根因：Axios 响应拦截器未对统一响应码 `401` 做登录态清理
- 修复方式：在 `frontend/src/api/request.js` 中检测 `body.code === 401`，清理 `campushub_token` / `campushub_user` 并跳转 `/login`
- 验证方式：`npm run build` 通过，静态检查确认所有请求仍自动携带 `Authorization: Bearer <token>`

## 验收前 Maven Wrapper 检查

- 现象：未发现 `backend/mvnw`、`backend/mvnw.cmd`、`mvnw`、`mvnw.cmd`
- 根因：项目未提交 Maven Wrapper
- 修复方式：文档补充 Maven 安装和 Wrapper 优先级说明；当前不新增 Wrapper，避免引入额外生成文件
- 验证方式：已执行 Wrapper 路径检查；后续本机完成 Maven 安装和 PATH 配置后，`mvn verify` 已通过

## 后端 integration 测试编译失败

- 现象：`AuthTaskOrderReviewIntegrationTest` 编译时报 `org.springframework.boot.test.autoconfigure.web.servlet` 包不存在，`AutoConfigureMockMvc` 类无法解析
- 根因：`spring-boot-starter-test` 测试依赖缺失；同时当前 Spring Boot 4 中 `AutoConfigureMockMvc` 包路径已调整为 `org.springframework.boot.webmvc.test.autoconfigure`
- 修复方式：在 `backend/pom.xml` 增加 `spring-boot-starter-test`，scope 为 `test`；同步调整 integration 测试的 `AutoConfigureMockMvc` import；补充 `ObjectMapper` bean 解决测试上下文启动时 `AuthInterceptor` 注入失败
- 验证方式：`mvn clean test-compile` 通过；补充测试后 `mvn verify` 通过，36 个测试全部成功，JaCoCo 覆盖率检查通过

## 前端 ESLint 扫描构建产物

- 现象：执行 `npm run lint:check` 时扫描 `frontend/dist/assets/*.js`，产生大量压缩产物相关错误
- 根因：ESLint flat config 未显式忽略 `dist`
- 修复方式：在 `frontend/eslint.config.js` 中增加 `ignores: ["dist/**", "node_modules/**"]`
- 验证方式：重新执行 `npm run lint:check`，应只检查源码目录

## P4 测试覆盖率检查配置

- 现象：P4 要求核心业务逻辑具备单元测试覆盖，原项目未配置自动覆盖率检查和报告生成
- 根因：缺少 JaCoCo 插件和覆盖率 check 规则
- 修复方式：在 `backend/pom.xml` 中加入 `jacoco-maven-plugin`，对核心业务包配置覆盖率检查，并生成 HTML 报告
- 验证方式：`mvn verify` 通过，36 个测试全部成功；JaCoCo 报告显示 Total instruction coverage 为 74%，`service.impl` 为 76%，`util` 为 89%

## 后端 CI 日志冗长与耗时偏高

- 现象：GitLab 后端流水线先执行 `mvn checkstyle:check`，输出大量缩进和 Javadoc 风格 `[WARN]`；随后再执行 `mvn verify`，导致 Maven 解析和日志输出偏慢
- 根因：默认 `google_checks.xml` 与当前项目 4 空格缩进、DTO/VO 简化注释风格不完全一致；同时单独执行 Checkstyle 与 `verify` 存在重复 Maven 启动开销
- 修复方式：后端 CI 改为只执行 `mvn verify`，一次完成单元测试、集成测试、打包、JaCoCo 报告和覆盖率校验；前端仍保留 `npm run lint:check` 作为静态检查
- 验证方式：本地 `mvn verify` 通过；后续 GitLab pipeline 的 `backend-test` 应不再输出大段 Checkstyle 风格告警

