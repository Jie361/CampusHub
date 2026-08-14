# P3 任务1.2

## SOLID 检查清单

| SOLID 原则       | 检查问题                               | AI 设计是否违反 | AI 原始设计中的问题                                                           | 最终修正方案                                                                                      |
| ---------------- | -------------------------------------- | --------------- | ----------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| S - 单一职责原则 | 有没有类承担了过多职责？               | 是              | `User` 类同时负责注册、登录、Token 校验、信用分管理、权限控制等职责           | 增加 `Admin` 类，并使用 `User <-- Admin` 继承关系，将管理员审核职责从普通用户中拆分               |
| O - 开闭原则     | 新增需求类型是否需要修改现有代码？     | 是              | 初始类图缺少统一任务分类设计，后续新增任务类型需要修改业务逻辑                | 增加 `TaskCategory` 枚举类，统一管理任务分类，提高扩展性                                          |
| L - 里氏替换原则 | 子类是否可以替换父类使用？             | 是              | 初始设计没有区分管理员与普通用户，管理员功能直接混入 `User` 类                | 新增 `Admin` 继承 `User`，管理员可作为普通用户使用，同时扩展审核能力                              |
| I - 接口隔离原则 | 有没有接口太“胖”，包含了不需要的方法？ | 是              | `User` 类包含过多系统级方法，例如 `verifyToken()`、`updateCreditScore()`      | 将审核相关操作移入 `Admin` 类，降低 `User` 类接口复杂度                                           |
| D - 依赖倒转原则 | 高层模块是否直接依赖低层模块具体实现？ | 是              | 初始设计中 `Order`、`Review`、`Task` 等模块直接依赖附件与通知实现，关系不清晰 | 使用 UML 中的关联、聚合、组合关系重新设计模块依赖，例如 `Task *-- Attachment`、`Order *-- Review` |

---

## 实验结果

| 项目                                 | 数量 |
| ------------------------------------ | ---- |
| AI 初始设计违反 SOLID 原则的问题数量 | 5    |
| 单一职责原则问题                     | 1    |
| 开闭原则问题                         | 1    |
| 里氏替换原则问题                     | 1    |
| 接口隔离原则问题                     | 1    |
| 依赖倒转原则问题                     | 1    |

---

## 修正内容

| 改进项         | 修正内容                                         |
| -------------- | ------------------------------------------------ |
| 用户权限拆分   | 新增 `Admin` 继承 `User`                         |
| 分类扩展优化   | 新增 `TaskCategory`                              |
| 状态管理规范化 | 增加 `TaskStatus`、`OrderStatus`、`ReportStatus` |
| 通知机制规范化 | 新增 `NotificationType`                          |
| UML 关系规范化 | 明确关联、聚合、组合、继承                       |
| 私聊功能完善   | 新增 `ChatMessage`                               |
| 文件管理统一   | 使用 `Attachment` 统一管理附件资源               |

---

## 详细修正

### 1. 单一职责原则违规

#### AI 原始设计

```java
class User {
    register()
    login()
    verifyToken()
    updateCreditScore()
    handleReport()
}
```

#### 存在问题

`User` 类同时承担：

- 用户信息管理
- 身份认证
- 信用分更新
- 举报处理

职责过多。

违反单一职责原则。

#### 最终修正

新增：

```mermaid
classDiagram
User <|-- Admin
```

并将：

```java
handleReport()
reviewTask()
reviewComment()
```

移动到 `Admin` 类中。

---

### 2. 开闭原则违规

#### AI 原始设计

```java
class Task {
    category: string
}
```

#### 存在问题

任务分类直接使用字符串。

新增分类时容易导致：

- 代码修改
- 分类不统一
- 逻辑判断混乱

违反开闭原则。

#### 最终修正

新增：

```java
class TaskCategory {
    EXPRESS
    TUTORING
    SECOND_HAND
    LOST_FOUND
    CARPOOL
    DINING
}
```

并使用：

```mermaid
classDiagram
Task --> TaskCategory
```

统一分类管理。

---

### 3. 里氏替换原则违规

#### AI 原始设计

```java
class User {
    reviewTask()
    handleReport()
}
```

#### 存在问题

普通用户不应该拥有管理员审核能力。

子类关系不明确。

违反里氏替换原则。

#### 最终修正

新增：

```mermaid
classDiagram
User <|-- Admin
```

管理员继承普通用户能力，同时扩展：

- 举报处理
- 内容审核

满足里氏替换原则。

---

### 4. 接口隔离原则违规

#### AI 原始设计

```java
class User {
    verifyToken()
    updateCreditScore()
    handleReport()
    sendNotification()
}
```

#### 存在问题

普通用户接口包含：

- 系统认证
- 管理员审核
- 通知逻辑

接口过于庞大。

违反接口隔离原则。

#### 最终修正

重新划分类职责：

- `User`：用户基础信息与登录
- `Admin`：审核与举报处理
- `Notification`：通知逻辑
- `Review`：评分逻辑

降低单个类的接口复杂度。

---

### 5. 依赖倒转原则违规

#### AI 原始设计

```java
class Order {
    Attachment upload()
}
```

```java
class Review {
    Attachment upload()
}
```

#### 存在问题

业务模块直接依赖附件实现。

模块关系不明确。

耦合度较高。

违反依赖倒转原则。

#### 最终修正

使用 UML 聚合与组合关系明确依赖：

```mermaid
classDiagram
Task *-- Attachment
Order *-- Attachment
Review o-- Attachment
```

并增加：

```mermaid
classDiagram
Order *-- Review
Order *-- ChatMessage
```

使系统关系更加清晰。

