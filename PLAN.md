# 实施计划

| Task | 内容 | 文件/验证 | 状态 |
|---|---|---|---|
| T1 | 需求、用户故事和安全边界 | `SPEC.md`，人工审阅 | 完成 |
| T2 | 分层后端与数据模型 | `backend/src/main`，`mvn test` | 完成 |
| T3 | 认证、需求、订单、评价、通知闭环 | Controller/Service/Mapper，集成测试 | 完成 |
| T4 | Vue 工作台与 API 联调 | `frontend/src`，lint/build | 完成 |
| T5 | 发布文档、CI 和冷启动说明 | README、`.gitlab-ci.yml` | 完成 |

依赖顺序为 T1 -> T2 -> T3 -> T4 -> T5；T2 与前端页面可并行，T5 在测试命令确认后完成。每项完成后由本人进行规格符合性和代码质量检查。
