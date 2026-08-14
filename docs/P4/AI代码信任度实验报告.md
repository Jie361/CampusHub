# AI 代码信任度实验报告

## 实验功能点：登录校验（支持学号+手机号双模式登录）

## 步骤一：AI 直接生成

### Prompt

> "登录部分目前是只能使用学号, 请修改为既能使用学号又能使用手机号的登录方式"

### AI 原始输出摘要

AI 生成了完整的 `LoginView.vue` 改造方案，主要改动：

1. 新增 tab 切换 UI（"学号登录" / "手机号登录"）
2. 将原 `form.studentId` 统一为 `form.account`
3. 使用 `computed` 动态切换校验规则（学号：8-12位数字；手机号：1[3-9]开头11位）
4. 切换 tab 时清空输入并重置校验状态
5. 登录请求携带 `loginType` 字段区分登录方式

### AI 直出代码（核心逻辑片段）

```javascript
const loginType = ref('studentId')
const form = reactive({ account: '', password: '' })

const studentIdRules = {
  account: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^\d{8,12}$/, message: '学号格式不正确（8-12位数字）', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const phoneRules = {
  account: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
```

### AI 直出结果运行情况

- Vite 开发服务器编译通过，无报错
- 页面正常渲染，tab 切换正常，图标和 placeholder 随 tab 变化
- 校验规则生效：学号模式输入字母会报错，手机号模式输入非法格式会报错

---

## 步骤二：人工检查与修复

### 检查维度

#### 1. 是否符合设计要求

- **符合**：支持学号和手机号两种方式登录，UI 采用 tab 切换，与注册页设计风格一致

#### 2. 是否处理了常见异常或边界情况

发现问题：

| #   | 问题描述                                                                                                                       | 严重程度       |
| --- | ------------------------------------------------------------------------------------------------------------------------------ | -------------- |
| 1   | `handleLogin` 中 `validate()` 失败时没有 try-catch，会抛出未捕获异常（控制台报错但不影响用户体验，Element Plus 内部处理了 UI） | 低             |
| 2   | 切换 tab 后密码字段未清空，用户从学号切换到手机号时密码保留——这是合理行为，非 Bug                                              | —              |
| 3   | `loginType` 字段由前端传给后端，但后端 API 接口可能不识别该字段，需与后端同学确认字段名                                        | 中（联调风险） |

#### 3. 是否存在明显 Bug 或不合理逻辑

- **无明显 Bug**：代码逻辑正确，computed 响应式切换规则、clearValidate 清除旧校验状态均无问题
- **潜在优化**：可以给 `validate()` 加 catch 避免控制台红色报错

### 修复操作

针对问题 1，在 `handleLogin` 中为 `validate()` 添加异常捕获（实际上 Element Plus 的 validate 返回 Promise.reject 时表示校验不通过，加 catch return 即可静默处理）：

```javascript
// 修复前
async function handleLogin() {
  await formRef.value.validate()
  // ...
}

// 修复后
async function handleLogin() {
  try {
    await formRef.value.validate()
  } catch { return }
  // ...
}
```

---

## 步骤三：实验记录

| 指标              | AI 直出                                                     | 人工审查修复后                                |
| ----------------- | ----------------------------------------------------------- | --------------------------------------------- |
| 编译是否通过      | 通过                                                        | 通过                                          |
| 功能是否可运行    | 可运行（前端渲染和交互正常）                                | 可运行                                        |
| 测试是否通过      | N/A（无自动化测试，手动验证UI交互正常）                     | N/A                                           |
| 主要问题/修复说明 | validate 异常未捕获（低优先级）；loginType 字段需与后端确认 | 添加 try-catch 静默校验失败；记录联调字段约定 |

---

## 实验结论

1. **AI 直出可用度较高**：对于前端表单校验和 UI 交互逻辑，AI 生成的代码可以直接运行，无编译错误，交互逻辑正确
2. **人工审查必要性**：主要价值在于发现跨系统约定问题（前后端字段对齐）和防御性编程（异常处理），这类问题 AI 不会主动暴露
3. **AI 适用场景**：明确需求下的 UI 组件改造、表单校验逻辑，AI 生成质量稳定可靠
