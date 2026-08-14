# API 规范文档

# 1. API 基本规范

## 1.1 基础信息

| 项目 | 说明 |
|------|------|
| Base URL | `/api/v1` |
| 数据格式 | `application/json` |
| 接口风格 | RESTful |
| 字符编码 | UTF-8 |
| 日期时间格式 | ISO 8601（如 `2026-05-10T18:00:00Z`） |

---

## 1.2 通用响应结构

### 成功响应

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 失败响应

```json
{
  "code": 400,
  "message": "错误描述",
  "data": null
}
```

---

## 1.3 认证方式

除注册与登录接口外，其余接口均需携带 JWT Token：

```http
Authorization: Bearer <token>
```

未登录或 Token 无效时返回：

```json
{
  "code": 401,
  "message": "未登录或 Token 无效",
  "data": null
}
```

---

# 2. 错误码定义

## 2.1 HTTP 状态码

| 状态码 | 含义 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证/Token无效 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 409 | 状态冲突 |
| 422 | 业务逻辑错误 |
| 500 | 服务器内部错误 |

## 2.2 业务错误码（code 字段）

| 错误码 | 说明 |
|--------|------|
| 1001 | 手机号已注册 |
| 1002 | 学号认证失败 |
| 1003 | 账号或密码错误 |
| 1004 | Token过期 |
| 2001 | 任务不存在 |
| 2002 | 任务已被接单 |
| 2003 | 任务状态不允许此操作 |
| 2004 | 不能接自己发布的任务 |
| 3001 | 信用分不足（<60分） |
| 4001 | 订单不存在 |
| 4002 | 订单状态不允许此操作 |
| 4003 | 无权查看此订单 |
| 5001 | 评价失败 |
| 5002 | 已评价过此订单 |
| 6001 | 文件上传失败 |

---

# 3. 状态枚举定义

## 3.1 任务状态（TaskStatus）

| 状态值 | 说明 |
|--------|------|
| OPEN | 待接单 |
| IN_PROGRESS | 进行中 |
| PENDING_CONFIRM | 待确认 |
| COMPLETED | 已完成 |
| FAILED | 已失败 |

## 3.2 订单状态（OrderStatus）

| 状态值 | 说明 |
|--------|------|
| ACCEPTED | 已接单 |
| IN_PROGRESS | 进行中 |
| WAITING_CONFIRM | 待确认 |
| FINISHED | 已完成 |
| CANCELLED | 已取消 |

## 3.3 任务分类（TaskCategory）

| 分类值 | 说明 |
|--------|------|
| EXPRESS | 快递代取 |
| TUTORING | 学习辅导 |
| SECOND_HAND | 二手交易 |
| LOST_FOUND | 失物招领 |
| CARPOOL | 拼单拼车 |
| DINING | 约饭 |

## 3.4 信用等级（CreditLevel）

| 等级 | 信用分范围 |
|------|-----------|
| S | ≥120 |
| A | 100-119 |
| B | 80-99 |
| C | 60-79 |
| D | <60 |

## 3.5 通知类型（NotificationType）

| 类型值 | 说明 |
|--------|------|
| TASK_ACCEPTED | 任务被接单 |
| STATUS_CHANGED | 状态变更 |
| REVIEW_RECEIVED | 收到评价 |
| REPORT_RESULT | 举报结果 |

---

# 4. 用户模块 API

## 4.1 用户注册

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /auth/register` |
| 描述 | 用户注册，手机号+学号认证 |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| phone | string | 是 | 手机号，11位数字 |
| studentId | string | 是 | 学号，用于校园认证 |
| password | string | 是 | 密码，6-20位 |
| nickname | string | 否 | 昵称，默认生成 |

**请求示例**

```json
{
  "phone": "13812345678",
  "studentId": "20240001",
  "password": "123456",
  "nickname": "小明同学"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "userId": 1,
    "phone": "13812345678",
    "nickname": "小明同学",
    "creditScore": 100,
    "creditLevel": "A"
  }
}
```

**失败响应**

```json
// 手机号已注册
{
  "code": 1001,
  "message": "手机号已注册",
  "data": null
}

// 学号认证失败
{
  "code": 1002,
  "message": "学号认证失败，请确认学号是否正确",
  "data": null
}
```

---

## 4.2 用户登录

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /auth/login` |
| 描述 | 用户登录，支持手机号或学号 |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| account | string | 是 | 手机号或学号 |
| password | string | 是 | 密码 |

**请求示例**

```json
{
  "account": "13812345678",
  "password": "123456"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIs...",
    "expiresIn": 7200,
    "userInfo": {
      "userId": 1,
      "phone": "13812345678",
      "nickname": "小明同学",
      "avatarUrl": "https://xxx.com/avatar.jpg",
      "creditScore": 100,
      "creditLevel": "A"
    }
  }
}
```

**失败响应**

```json
{
  "code": 1003,
  "message": "账号或密码错误",
  "data": null
}
```

---

## 4.3 获取用户信息

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /users/{userId}` |
| 描述 | 获取用户公开信息（含信用分、等级） |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | long | 是 | 用户ID |

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "userId": 1,
    "nickname": "小明同学",
    "avatarUrl": "https://xxx.com/avatar.jpg",
    "creditScore": 100,
    "creditLevel": "A",
    "completedTasks": 25,
    "positiveRate": 96.0
  }
}
```

---

## 4.4 更新个人资料

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `PUT /users/profile` |
| 描述 | 更新个人资料 |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| nickname | string | 否 | 昵称 |
| avatarUrl | string | 否 | 头像URL |
| privacySettings | json | 否 | 隐私设置 |

**请求示例**

```json
{
  "nickname": "小张小张",
  "privacySettings": {
    "showPhone": false,
    "showStudentId": false
  }
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

# 5. 任务模块 API

## 5.1 发布任务

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /tasks` |
| 描述 | 发布互助任务 |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| title | string | 是 | 标题，2-50字 |
| description | string | 是 | 描述，最多500字 |
| category | string | 是 | 分类：EXPRESS/TUTORING/SECOND_HAND/LOST_FOUND/CARPOOL/DINING |
| tags | array | 否 | 标签列表，最多3个 |
| expectedTime | string | 是 | 期望完成时间，ISO格式 |
| reward | string | 否 | 报酬，如"10元"或"请喝奶茶" |
| images | array | 否 | 图片URL列表 |

**请求示例**

```json
{
  "title": "帮忙取快递",
  "description": "快递在菜鸟驿站，2个包裹，需要帮忙送到3号宿舍楼",
  "category": "EXPRESS",
  "tags": ["快递", "急件"],
  "expectedTime": "2026-05-12T18:00:00Z",
  "reward": "10元",
  "images": ["https://xxx.com/express1.jpg"]
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "发布成功",
  "data": {
    "taskId": 1001,
    "status": "OPEN",
    "createTime": "2026-05-10T10:30:00Z"
  }
}
```

**失败响应**

```json
// 信用分不足
{
  "code": 3001,
  "message": "信用分不足60分，暂时无法发布任务",
  "data": null
}
```

---

## 5.2 浏览任务列表（含筛选）

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /tasks` |
| 描述 | 获取任务列表，支持多维度筛选 |

**Query 参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| category | string | 否 | 分类筛选 |
| tag | string | 否 | 标签筛选 |
| status | string | 否 | 状态筛选：OPEN/IN_PROGRESS/PENDING_CONFIRM |
| page | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页数量，默认20，最大50 |
| sortBy | string | 否 | 排序：createTime_desc（默认）/ reward_asc / nearest |

**请求示例**

```
GET /tasks?category=EXPRESS&status=OPEN&page=1&pageSize=10
```

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 50,
    "page": 1,
    "pageSize": 10,
    "list": [
      {
        "taskId": 1001,
        "title": "帮忙取快递",
        "description": "快递在菜鸟驿站...",
        "category": "EXPRESS",
        "tags": ["快递"],
        "reward": "10元",
        "status": "OPEN",
        "publisher": {
          "userId": 1,
          "nickname": "小明同学",
          "avatarUrl": "https://xxx.com/avatar.jpg",
          "creditScore": 100
        },
        "createTime": "2026-05-10T10:30:00Z"
      }
    ]
  }
}
```

---

## 5.3 查看任务详情

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /tasks/{taskId}` |
| 描述 | 获取任务详细信息 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| taskId | long | 是 | 任务ID |

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "taskId": 1001,
    "title": "帮忙取快递",
    "description": "快递在菜鸟驿站，2个包裹",
    "category": "EXPRESS",
    "tags": ["快递"],
    "location": "3号宿舍楼",
    "expectedTime": "2026-05-12T18:00:00Z",
    "reward": "10元",
    "status": "OPEN",
    "images": ["https://xxx.com/express1.jpg"],
    "publisher": {
      "userId": 1,
      "nickname": "小明同学",
      "avatarUrl": "https://xxx.com/avatar.jpg",
      "creditScore": 100
    },
    "acceptor": null,
    "createTime": "2026-05-10T10:30:00Z",
    "updateTime": "2026-05-10T10:30:00Z"
  }
}
```

**失败响应**

```json
{
  "code": 2001,
  "message": "任务不存在",
  "data": null
}
```

---

## 5.4 接单

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /tasks/{taskId}/accept` |
| 描述 | 用户接单，生成订单 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| taskId | long | 是 | 任务ID |

**成功响应**

```json
{
  "code": 200,
  "message": "接单成功",
  "data": {
    "orderId": 5001,
    "taskId": 1001,
    "status": "ACCEPTED",
    "acceptedAt": "2026-05-10T10:35:00Z",
    "confirmDeadline": "2026-05-12T10:35:00Z"
  }
}
```

**失败响应**

```json
// 任务已被接单
{
  "code": 2002,
  "message": "任务已被其他用户接单",
  "data": null
}

// 自己发布的任务不能接单
{
  "code": 2004,
  "message": "不能接自己发布的任务",
  "data": null
}

// 信用分不足
{
  "code": 3001,
  "message": "信用分不足60分，无法接单",
  "data": null
}
```

---

# 6. 订单模块 API

## 6.1 查看订单详情

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /orders/{orderId}` |
| 描述 | 获取订单详细信息 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | long | 是 | 订单ID |

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderId": 5001,
    "task": {
      "taskId": 1001,
      "title": "帮忙取快递",
      "description": "快递在菜鸟驿站",
      "category": "EXPRESS",
      "reward": "10元"
    },
    "publisher": {
      "userId": 1,
      "nickname": "小明同学",
      "phone": "138****5678"
    },
    "acceptor": {
      "userId": 2,
      "nickname": "热心小王",
      "phone": "139****1234"
    },
    "status": "IN_PROGRESS",
    "acceptedAt": "2026-05-10T10:35:00Z",
    "confirmDeadline": "2026-05-12T10:35:00Z",
    "evidences": [],
    "reviews": []
  }
}
```

**失败响应**

```json
{
  "code": 4001,
  "message": "订单不存在",
  "data": null
}

{
  "code": 4003,
  "message": "无权查看此订单",
  "data": null
}
```

---

## 6.2 查看订单历史

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /orders` |
| 描述 | 查看用户的历史订单 |

**Query 参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| role | string | 否 | 角色：publisher（作为需求方）/ acceptor（作为服务方），默认全部 |
| status | string | 否 | 订单状态筛选 |
| page | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页数量，默认20 |

**请求示例**

```
GET /orders?role=acceptor&status=FINISHED&page=1
```

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 15,
    "page": 1,
    "pageSize": 20,
    "list": [
      {
        "orderId": 5001,
        "taskId": 1001,
        "taskTitle": "帮忙取快递",
        "category": "EXPRESS",
        "reward": "10元",
        "status": "FINISHED",
        "counterparty": {
          "userId": 1,
          "nickname": "小明同学",
          "avatarUrl": "https://xxx.com/avatar.jpg"
        },
        "acceptedAt": "2026-05-10T10:35:00Z",
        "completedAt": "2026-05-10T11:00:00Z",
        "myRating": 5,
        "counterpartyRating": 5
      }
    ]
  }
}
```

---

## 6.3 服务方申请完成

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /orders/{orderId}/complete-request` |
| 描述 | 服务方完成任务，申请确认 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | long | 是 | 订单ID |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| evidences | array | 否 | 凭证图片URL列表 |

**请求示例**

```json
{
  "evidences": ["https://xxx.com/evidence1.jpg"]
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "已提交完成申请",
  "data": {
    "orderId": 5001,
    "status": "WAITING_CONFIRM"
  }
}
```

**失败响应**

```json
{
  "code": 4002,
  "message": "当前订单状态不允许申请完成",
  "data": null
}
```

---

## 6.4 需求方确认完成

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /orders/{orderId}/confirm` |
| 描述 | 需求方确认订单完成，同时提交对服务方的评价 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | long | 是 | 订单ID |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| rating | int | 是 | 对服务方的评分，1-5星 |
| comment | string | 否 | 评价内容，最多200字 |

**请求示例**

```json
{
  "rating": 5,
  "comment": "很热心，速度很快！"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "订单已完成",
  "data": {
    "orderId": 5001,
    "status": "FINISHED",
    "completedAt": "2026-05-10T11:00:00Z",
    "creditDelta": 1
  }
}
```

---

## 6.5 自动确认说明

根据需求 FR-8，系统自动确认机制如下：

- 服务方申请完成后，订单进入 `WAITING_CONFIRM` 状态
- 需求方有 **48 小时** 确认时间
- 若 48 小时内未确认且无申诉，系统自动将订单标记为 `FINISHED`
- 系统会根据任务完成质量自动给予双方默认好评

---

# 7. 评价模块 API

## 7.1 提交评价（补评）

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /reviews` |
| 描述 | 订单完成后补充评价（或确认时已评价） |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | int | 是 | 订单ID |
| rating | int | 是 | 1-5星 |
| comment | string | 否 | 评价内容，最多200字 |

**请求示例**

```json
{
  "orderId": 5001,
  "rating": 4,
  "comment": "还不错，稍微慢了一点"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "评价成功",
  "data": {
    "reviewId": 8001,
    "orderId": 5001,
    "rating": 4,
    "comment": "还不错，稍微慢了一点",
    "createTime": "2026-05-10T12:00:00Z"
  }
}
```

**失败响应**

```json
{
  "code": 4002,
  "message": "订单未完成，无法评价",
  "data": null
}

{
  "code": 5002,
  "message": "您已评价过此订单",
  "data": null
}
```

---

## 7.2 查看用户评价列表

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /reviews/user/{userId}` |
| 描述 | 查看用户的评价记录 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | long | 是 | 用户ID |

**Query 参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页数量，默认20 |

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 8,
    "page": 1,
    "pageSize": 20,
    "list": [
      {
        "reviewId": 8001,
        "orderId": 5001,
        "taskTitle": "帮忙取快递",
        "rating": 5,
        "comment": "很热心！",
        "reviewer": {
          "userId": 2,
          "nickname": "热心小王"
        },
        "createTime": "2026-05-10T12:00:00Z"
      }
    ],
    "averageRating": 4.8,
    "ratingDistribution": {
      "5": 6,
      "4": 1,
      "3": 1,
      "2": 0,
      "1": 0
    }
  }
}
```

---

# 8. 私聊模块 API（FR-11）

## 8.1 获取订单私聊记录

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /orders/{orderId}/messages` |
| 描述 | 获取订单内的私聊记录 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | long | 是 | 订单ID |

**Query 参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页数量，默认50 |

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 20,
    "list": [
      {
        "messageId": 7001,
        "senderId": 1,
        "senderNickname": "小明同学",
        "content": "你好，快递大概什么时候能取到？",
        "messageType": "text",
        "sendTime": "2026-05-10T10:40:00Z",
        "isRead": true
      },
      {
        "messageId": 7002,
        "senderId": 2,
        "senderNickname": "热心小王",
        "content": "马上就去，大概15分钟",
        "messageType": "text",
        "sendTime": "2026-05-10T10:41:00Z",
        "isRead": true
      }
    ]
  }
}
```

---

## 8.2 发送私聊消息

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /orders/{orderId}/messages` |
| 描述 | 在订单内发送消息 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | long | 是 | 订单ID |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| content | string | 是 | 消息内容，最多500字 |
| messageType | string | 否 | 消息类型：text/image，默认text |
| images | array | 否 | 图片URL列表（messageType=image时） |

**请求示例**

```json
{
  "content": "好的，我在宿舍楼下等你",
  "messageType": "text"
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "发送成功",
  "data": {
    "messageId": 7003,
    "sendTime": "2026-05-10T10:42:00Z"
  }
}
```

---

# 9. 通知模块 API（FR-12）

## 9.1 获取通知列表

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `GET /notifications` |
| 描述 | 获取站内通知列表 |

**Query 参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| isRead | boolean | 否 | 筛选已读/未读 |
| page | int | 否 | 页码，默认1 |
| pageSize | int | 否 | 每页数量，默认20 |

**成功响应**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 5,
    "unreadCount": 2,
    "list": [
      {
        "notificationId": 6001,
        "type": "TASK_ACCEPTED",
        "title": "任务被接单",
        "content": "你的任务 '帮忙取快递' 已被用户 '热心小王' 接单",
        "relatedId": 1001,
        "isRead": false,
        "createTime": "2026-05-10T10:35:00Z"
      },
      {
        "notificationId": 6002,
        "type": "STATUS_CHANGED",
        "title": "订单状态变更",
        "content": "订单 #5001 状态已变更为 '待确认'",
        "relatedId": 5001,
        "isRead": true,
        "createTime": "2026-05-10T11:00:00Z"
      }
    ]
  }
}
```

---

## 9.2 标记通知为已读

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `PUT /notifications/{notificationId}/read` |
| 描述 | 标记单条通知为已读 |

**路径参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| notificationId | long | 是 | 通知ID |

**成功响应**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

## 9.3 全部标记为已读

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `PUT /notifications/read-all` |
| 描述 | 标记所有通知为已读 |

**成功响应**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

# 10. 举报模块 API（FR-15）

## 10.1 提交举报

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /reports` |
| 描述 | 举报不良行为（虚假任务、辱骂等） |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| targetType | string | 是 | 举报对象类型：TASK / USER / REVIEW |
| targetId | long | 是 | 举报对象ID |
| reason | string | 是 | 举报原因，最多200字 |
| images | array | 否 | 证据图片URL列表 |

**请求示例**

```json
{
  "targetType": "TASK",
  "targetId": 1001,
  "reason": "虚假任务，该快递不存在",
  "images": ["https://xxx.com/evidence.jpg"]
}
```

**成功响应**

```json
{
  "code": 200,
  "message": "举报成功，我们将尽快处理",
  "data": {
    "reportId": 9001
  }
}
```

---

# 11. 文件上传 API

## 11.1 上传图片

**接口信息**

| 项目 | 内容 |
|------|------|
| URL | `POST /upload/image` |
| 描述 | 上传图片（头像、任务凭证、聊天图片） |

**请求参数**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| file | file | 是 | 图片文件，支持jpg/png，最大5MB |

**成功响应**

```json
{
  "code": 200,
  "message": "上传成功",
  "data": {
    "url": "https://oss.example.com/images/2026/05/10/xxx.jpg"
  }
}
```

**失败响应**

```json
{
  "code": 6001,
  "message": "文件上传失败",
  "data": null
}
```

---

# 12. API 汇总表

| 模块 | 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|------|
| 用户 | POST | `/auth/register` | 注册 | 否 |
| 用户 | POST | `/auth/login` | 登录 | 否 |
| 用户 | GET | `/users/{userId}` | 获取用户信息 | 可选 |
| 用户 | PUT | `/users/profile` | 更新个人资料 | 是 |
| 任务 | POST | `/tasks` | 发布任务 | 是 |
| 任务 | GET | `/tasks` | 浏览任务列表 | 可选 |
| 任务 | GET | `/tasks/{taskId}` | 查看任务详情 | 可选 |
| 任务 | POST | `/tasks/{taskId}/accept` | 接单 | 是 |
| 订单 | GET | `/orders` | 查看订单历史 | 是 |
| 订单 | GET | `/orders/{orderId}` | 查看订单详情 | 是 |
| 订单 | POST | `/orders/{orderId}/complete-request` | 申请完成 | 是 |
| 订单 | POST | `/orders/{orderId}/confirm` | 确认完成 | 是 |
| 评价 | POST | `/reviews` | 提交评价 | 是 |
| 评价 | GET | `/reviews/user/{userId}` | 查看用户评价 | 可选 |
| 私聊 | GET | `/orders/{orderId}/messages` | 获取私聊记录 | 是 |
| 私聊 | POST | `/orders/{orderId}/messages` | 发送私聊消息 | 是 |
| 通知 | GET | `/notifications` | 获取通知列表 | 是 |
| 通知 | PUT | `/notifications/{id}/read` | 标记已读 | 是 |
| 通知 | PUT | `/notifications/read-all` | 全部已读 | 是 |
| 举报 | POST | `/reports` | 提交举报 | 是 |
| 文件 | POST | `/upload/image` | 上传图片 | 是 |
