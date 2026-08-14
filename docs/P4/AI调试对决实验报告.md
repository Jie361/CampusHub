# AI 调试对决实验报告

项目：sec-ii-2026 校园互助平台  
阶段：P4 编码开发与模块集成  
日期：2026 年 6 月 6 日

## 1. 实验目标

本实验选取 P4 前后端联调和测试集成过程中出现的 3 个代表性 Bug，对比“纯人工调试”和“AI 辅助调试”的定位效率、定位准确度、修复方案质量和最终采纳情况。实验重点不是证明 AI 能独立修复问题，而是观察 AI 在真实项目调试中的价值边界。

## 2. 实验方法

每个 Bug 按以下流程处理：

1. 团队成员先根据报错信息、复现步骤和相关代码进行纯人工定位，记录从开始分析到确认根因的耗时。
2. 将问题现象、复现步骤、关键代码片段、报错信息和项目技术栈提供给 AI，记录 AI 给出有效定位建议的耗时。
3. 人工判断 AI 的根因定位是否准确，修复方案是否可直接采用。
4. 最终以人工审查后的方案合入项目，并通过构建、测试或静态检查验证。

评价口径：

- “AI 定位准确”指 AI 能指出根因所在模块、触发条件和主要修复方向。
- “AI 修复方案可用”指方案经人工审查后不会破坏已有业务规则，并能通过对应验证。
- 耗时为联调复盘记录中的近似值，用于比较调试效率。

## 3. 项目与验证环境

- 后端：Java 17、Spring Boot 4.0.5、Spring Web MVC、MyBatis、JWT、MySQL/H2 测试库。
- 前端：Vue 3、Vite、Vue Router、Pinia、Axios、Element Plus。
- CI/CD：`.gitlab-ci.yml` 配置后端 Maven 编译/测试与前端 npm 构建。
- 主要依据文件：
  - `docs/P4/Bug修复日志.md`
  - `backend/src/main/java/org/example/backend/security/AuthInterceptor.java`
  - `frontend/src/api/request.js`
  - `backend/pom.xml`
  - `backend/src/test/java/org/example/backend/integration/AuthTaskOrderReviewIntegrationTest.java`

## 4. 实验记录总表

| Bug # | Bug 描述 | 纯人工定位耗时 | AI 辅助定位耗时 | AI 定位是否准确 | AI 修复方案是否可用 | 最终方案来源 |
|-------|---------|---------------|----------------|----------------|---------------------|-------------|
| 1 | 任务详情公开访问与修改鉴权冲突：`GET /tasks/{id}` 应公开，但修改、删除、接单仍需登录 | 18 分钟 | 4 分钟 | 是 | 是，但需人工限定公开接口范围 | AI 建议 + 人工收敛 |
| 2 | token 失效后前端未清理登录态：后端返回统一 `code=401`，页面仍保留旧 token | 12 分钟 | 3 分钟 | 是 | 是 | AI 建议 + 人工验证 |
| 3 | 后端集成测试编译失败：`AutoConfigureMockMvc` 包路径不匹配，测试依赖与 `ObjectMapper` Bean 缺失 | 35 分钟 | 8 分钟 | 部分准确 | 部分可用，需二次补充 | 人工主导 + AI 辅助排查 |

## 5. Bug 1：任务详情公开访问与修改鉴权冲突

### 5.1 问题现象

联调任务详情页时，希望未登录用户可以访问任务列表和任务详情：

- `GET /tasks`
- `GET /tasks/{id}`

但同一路径族下的修改、删除、接单接口必须要求登录，例如：

- `POST /tasks`
- `POST /tasks/{id}/accept`
- `PUT /tasks/{id}`
- `DELETE /tasks/{id}`

初始思路如果只在 Spring MVC 拦截器配置中排除 `/tasks/**`，会导致接单、修改等写操作也被放行；如果不排除 `/tasks/**`，又会导致未登录用户无法查看任务详情。

### 5.2 纯人工调试过程

人工先从接口联调说明和前端页面行为入手，确认 `/tasks/{id}` 在 P4 接口约定中属于公开详情接口。随后检查 `WebMvcConfig` 的路径拦截配置，发现 Spring 拦截器的 exclude path 只能按路径匹配，不能直接按 HTTP Method 区分同一路径下的读写操作。

人工定位结论：问题根因不是 Controller 权限遗漏，而是路径级放行粒度过粗，无法表达“GET 公开、POST/PUT/DELETE 受保护”的业务约束。

纯人工定位耗时约 18 分钟。

### 5.3 AI 辅助调试输入

Prompt 摘要：

```text
Spring Boot 4 项目中有 JWT AuthInterceptor。
业务要求：GET /tasks 和 GET /tasks/{id} 允许未登录访问；
POST /tasks、POST /tasks/{id}/accept、PUT/DELETE /tasks/{id} 必须带 token。
如果在 WebMvcConfig 中 exclude /tasks/**，写操作也被放行；如果不 exclude，任务详情无法公开。
请分析根因并给出修复方案。
```

AI 主要建议：

- 不要只依赖路径级 `excludePathPatterns` 表达权限规则。
- 在 `AuthInterceptor.preHandle` 内读取 `request.getMethod()` 和 `request.getRequestURI()`。
- 将公开接口判断收敛到一个 `isPublicEndpoint(request)` 方法中，只放行指定 method + path。
- 保留 `OPTIONS` 预检请求放行。

AI 给出有效定位建议耗时约 4 分钟。

### 5.4 最终修复方案

最终在 `AuthInterceptor` 中实现 method + URI 级别的公开接口判断：

- `POST /auth/register`、`POST /auth/login` 放行。
- `GET /tasks`、`GET /tasks/{id}` 放行。
- `/api` 兼容接口中对应的注册、登录、任务列表和任务详情放行。
- 其他接口统一要求 `Authorization: Bearer <token>`。

修复位置：

- `backend/src/main/java/org/example/backend/security/AuthInterceptor.java`

### 5.5 验证结果

- `GET /tasks/{id}` 可在未登录状态下访问。
- `POST /tasks/{id}/accept` 未带 token 时返回统一未授权结果。
- 集成测试中保留 `protectedEndpointRequiresToken`，验证受保护接口未登录时返回 `code=401`。

### 5.6 对比结论

AI 对这个 Bug 表现较好。原因是问题具有典型模式：路径匹配粒度不足，需要结合 HTTP Method 做鉴权判断。但 AI 的原始建议仍需人工收敛，否则容易把 `/tasks/**` 下过多 GET 接口默认公开，造成潜在越权。

## 6. Bug 2：token 失效后前端未清理登录态

### 6.1 问题现象

用户登录后，前端会把 token 和用户信息保存到 localStorage。后端 token 失效或校验失败时，会按统一响应格式返回：

```json
{"code":401,"message":"未登录或登录已过期","data":null}
```

但页面只弹出错误提示，仍保留旧 token 和旧用户信息。用户继续访问页面时，会反复触发失败请求，表现为“看起来仍处于登录状态，但所有受保护接口都不可用”。

### 6.2 纯人工调试过程

人工先从浏览器 localStorage 和 Network 面板观察请求，确认请求头中仍携带旧的 `Authorization: Bearer <token>`。随后检查后端返回，发现 HTTP 状态码仍为 200，业务错误码在响应体的 `code` 字段中。

进一步检查 `frontend/src/api/request.js`，发现 Axios 响应拦截器只统一弹出错误信息，没有对业务码 `401` 做专门处理。

纯人工定位耗时约 12 分钟。

### 6.3 AI 辅助调试输入

Prompt 摘要：

```text
Vue 3 + Axios 项目，后端所有接口都返回 {code, message, data}。
token 失效时 HTTP 状态仍是 200，但 body.code=401。
当前现象：页面仍保留 campushub_token 和 campushub_user，只弹出错误提示，不跳转登录页。
请分析前端应如何处理。
```

AI 主要建议：

- 在 Axios response interceptor 中先读取 `response.data`。
- 如果 `body.code !== 200`，进入统一业务错误处理。
- 如果 `body.code === 401`，删除 `campushub_token` 和 `campushub_user`。
- 当前路径不是 `/login` 时跳转到登录页。
- 再返回 `Promise.reject(body)`，避免调用方继续当作成功数据处理。

AI 给出有效定位建议耗时约 3 分钟。

### 6.4 最终修复方案

最终在 `frontend/src/api/request.js` 的响应拦截器中增加：

- 检测 `body.code === 401`。
- 清理 `localStorage` 中的 `campushub_token` 和 `campushub_user`。
- 跳转 `/login`。
- 保留原有错误提示和 Promise reject 行为。

修复位置：

- `frontend/src/api/request.js`

### 6.5 验证结果

- token 失效后，前端会清理旧登录态。
- 再次访问受保护页面会回到登录页。
- `npm run build` 通过。
- 请求拦截器仍会在 token 存在时自动携带 `Authorization: Bearer <token>`。

### 6.6 对比结论

AI 在该问题上表现很好。该 Bug 的根因集中在统一响应结构和前端全局拦截器，AI 能快速给出标准处理方式。人工的主要价值在于确认项目约定：后端未授权不是 HTTP 401，而是 HTTP 200 + body.code 401。

## 7. Bug 3：后端集成测试编译失败

### 7.1 问题现象

运行后端集成测试编译时，`AuthTaskOrderReviewIntegrationTest` 报错：

```text
org.springframework.boot.test.autoconfigure.web.servlet 包不存在
AutoConfigureMockMvc 类无法解析
```

修复一部分 import 后，测试上下文启动又暴露出 `AuthInterceptor` 构造函数需要 `ObjectMapper` Bean，但当前测试上下文无法注入的问题。

### 7.2 纯人工调试过程

人工首先检查 `pom.xml`，发现测试相关依赖不完整。随后根据项目使用的 Spring Boot 版本 4.0.5 检查测试注解包路径，发现 `AutoConfigureMockMvc` 的包路径与 Spring Boot 3 常见写法不同。

补充依赖和 import 后，测试上下文继续启动失败。人工再回到 `AuthInterceptor` 构造函数，发现其依赖 `JwtUtil` 和 `ObjectMapper`。虽然 Jackson 可直接 new，但 Spring 容器中仍需要一个可注入 Bean，因此补充 `JacksonConfig`。

纯人工定位耗时约 35 分钟。

### 7.3 AI 辅助调试输入

Prompt 摘要：

```text
Spring Boot 4.0.5 + Maven 项目，集成测试 AuthTaskOrderReviewIntegrationTest 编译失败：
org.springframework.boot.test.autoconfigure.web.servlet 包不存在，
AutoConfigureMockMvc 无法解析。
pom.xml 中已有 spring-boot-starter-webmvc，但测试依赖不确定。
修复 import 后，AuthInterceptor 构造函数中的 ObjectMapper 也无法注入。
请分析需要修改哪些文件。
```

AI 第一轮建议：

- 增加 Spring Boot 测试依赖。
- 检查 `AutoConfigureMockMvc` import 是否与 Spring Boot 版本匹配。
- 若测试上下文缺少 `ObjectMapper`，补充配置类或使用 Spring Boot 自动配置提供 Bean。

AI 第二轮在明确 Spring Boot 4.0.5 后，指出 `AutoConfigureMockMvc` 应从 Spring Boot 4 对应包路径导入：

```java
org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
```

AI 给出有效定位建议耗时约 8 分钟。

### 7.4 最终修复方案

最终修改包括：

1. 在 `backend/pom.xml` 中增加测试依赖：
   - `spring-boot-starter-webmvc-test`
   - `spring-boot-starter-test`
   - `mybatis-spring-boot-starter-test`
   - `h2`
2. 调整 `AuthTaskOrderReviewIntegrationTest` 中 `AutoConfigureMockMvc` 的 import。
3. 增加 `JacksonConfig`，提供 `ObjectMapper` Bean，满足 `AuthInterceptor` 构造注入。
4. 使用 H2 测试库和 `schema.sql` 支撑集成测试。

修复位置：

- `backend/pom.xml`
- `backend/src/test/java/org/example/backend/integration/AuthTaskOrderReviewIntegrationTest.java`
- `backend/src/main/java/org/example/backend/config/JacksonConfig.java`
- `backend/src/test/resources/application-test.yml`
- `backend/src/test/resources/schema.sql`

### 7.5 验证结果

- `mvn clean test-compile` 通过。
- `mvn clean test` 通过。
- 后端 12 个测试全部成功。
- 集成测试覆盖了注册、登录、发布任务、禁止接自己任务、接单、申请完成、确认完成、双方评价、信用分查询和通知查询。

### 7.6 对比结论

AI 对该 Bug 的表现为“部分准确”。它能快速联想到测试依赖和 import 路径问题，但如果没有明确 Spring Boot 4.0.5 版本，容易给出 Spring Boot 3 的旧包路径。它也可能先关注编译错误表象，遗漏后续测试上下文启动时的 Bean 注入问题。人工在这里的价值是分阶段运行测试，并把新暴露的错误继续纳入根因链条。

## 8. 横向分析

### 8.1 AI 表现较好的 Bug 类型

AI 在以下场景表现较好：

- 报错信息明确、可搜索性强的问题，例如测试依赖缺失、注解包路径错误。
- 框架使用模式明确的问题，例如 Axios 统一响应拦截器处理登录过期。
- 权限规则需要从“路径级”提升到“method + path 级”的典型鉴权设计问题。

这些问题的共同点是：上下文边界清晰，输入包含报错、技术栈、期望行为和相关代码后，AI 能快速匹配常见解决模式。

### 8.2 AI 表现较差的 Bug 类型

AI 在以下场景表现较弱：

- 与具体业务规则强绑定的问题，例如哪些任务接口应公开、哪些必须鉴权。
- 版本差异敏感的问题，例如 Spring Boot 4 的测试包路径。
- 多阶段故障链问题，例如先修复编译错误后又出现 Bean 注入错误。

这类问题需要持续运行、持续观察新错误，并结合项目设计约束判断修复边界，不能只接受 AI 的第一轮建议。

### 8.3 AI 是否出现只修表象、不找根因

出现过类似风险，主要体现在 Bug 3。AI 第一轮容易把问题简化为“修改 `AutoConfigureMockMvc` import”，但实际根因包括：

- 测试 starter 缺失。
- Spring Boot 4 包路径变化。
- `AuthInterceptor` 构造注入需要 `ObjectMapper` Bean。
- 集成测试需要独立测试数据库配置和 schema。

如果只修 import，编译错误可能减少，但测试上下文仍无法启动。因此团队最终采用“每修一步就重新运行测试”的方式，避免只处理表层报错。

### 8.4 哪些上下文能显著改善 AI 调试建议

本实验中，以下上下文最能提升 AI 建议质量：

- 完整报错信息，而不是只描述“运行失败”。
- 精确技术栈版本，例如 Spring Boot 4.0.5、Java 17、Vue 3。
- 相关文件片段，例如 `AuthInterceptor`、`request.js`、`pom.xml`。
- 业务期望和接口约定，例如 `GET /tasks/{id}` 公开但接单必须鉴权。
- 已尝试过的修复方式和新的错误现象。
- 需要 AI 输出“根因 + 最小修改文件 + 验证方式”，而不是只给泛泛建议。

## 9. 实验结论

AI 在 P4 调试中的主要价值是“快速缩小搜索空间”和“补齐框架经验”。对于前端拦截器、测试依赖、常见鉴权粒度问题，AI 能显著缩短首次定位时间。

但 AI 不能替代人工做最终工程判断。尤其在权限边界、业务规则和版本差异问题上，团队必须人工确认：

- 修复是否符合 P3 详细设计和 P4 接口约定。
- 是否扩大了接口暴露面。
- 是否引入新的测试环境或运行时问题。
- 是否真正通过测试验证，而不仅是代码看起来合理。

本阶段最终采用的调试策略是：让 AI 参与定位和提出候选修复方案，由团队成员负责约束业务边界、选择最小修改、运行验证并记录结果。

## 10. 后续改进计划

后续继续使用 AI 调试时，团队将固定使用以下 Prompt 模板：

```text
你是本项目的调试助手。请基于以下信息分析根因并给出最小修复方案：
1. 技术栈与版本：
2. 问题现象：
3. 复现步骤：
4. 完整报错：
5. 相关代码：
6. 期望行为：
7. 已尝试方案：

请输出：
- 最可能根因，按概率排序；
- 需要修改的文件；
- 最小修复方案；
- 可能引入的新风险；
- 修复后的验证命令或测试用例。
```

同时要求 AI 不直接给大范围重构建议，优先输出可验证的小步修复方案。人工合入前必须完成代码审查和至少一次对应测试验证。

