# 校园快递代取预约系统后端接口设计

## 1. 技术栈与目录对应

- 移动端用户端：`fontend`（uni-app + Vue 3）
- 管理端：`systemManager`（Vue 3 + Ant Design Vue）
- 后端服务：`backend`（Spring Boot + MyBatis-Plus + MySQL）

建议后端统一前缀：`/api/v1`

## 2. 角色与权限

- `USER`：下单用户
- `RUNNER`：代取人
- `ADMIN`：管理员

鉴权方案：
- 普通用户端、代取人端：JWT（Header: `Authorization: Bearer <token>`）
- 管理端：同样 JWT，单独管理端登录接口

## 3. 订单核心状态流转

- `PENDING`（待接单）
- `ACCEPTED`（已接单）
- `PICKED_UP`（已取件）
- `DELIVERING`（配送中）
- `DELIVERED`（已送达待确认）
- `COMPLETED`（已完成）
- `CANCELLED`（已取消）
- `DISPUTED`（申诉中）

关键约束：
- 仅 `PENDING` 可被接单
- 仅下单人可取消 `PENDING/ACCEPTED`
- 仅接单代取员可更新取件、送达状态
- 用户确认支付后进入 `COMPLETED`

## 4. 统一响应结构

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

分页结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [],
    "total": 100,
    "size": 10,
    "current": 1
  }
}
```

## 5. 鉴权与账号接口

### 5.1 用户/代取员注册

- `POST /api/v1/auth/register`
- 入参：

```json
{
  "phone": "13800138000",
  "password": "123456",
  "role": 0
}
```

说明：
- `role`：`0=USER`, `1=RUNNER`
- 存库密码需 **MD5**（按你的项目要求，原密码示例 `123456` 需加密后入库）

### 5.2 用户/代取员登录

- `POST /api/v1/auth/login`
- 入参：

```json
{
  "phone": "13800138000",
  "password": "123456",
  "role": 0
}
```

- 返回：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "jwt-token",
    "userInfo": {
      "id": 1,
      "phone": "13800138000",
      "role": "USER",
      "nickname": "同学A",
      "verifyStatus": "PENDING"
    }
  }
}
```

### 5.3 退出登录

- `POST /api/v1/auth/logout`

### 5.4 获取当前用户信息

- `GET /api/v1/user/info`

## 6. 身份认证接口（对应 `pages/user/verify.vue`）

### 6.1 提交认证

- `POST /api/v1/verifications`
- `multipart/form-data`
- 字段：
  - `realName`
  - `phone`
  - `authType`：`IDCARD/STUDENT`
  - `idCardFront`（可选，身份证模式必传）
  - `idCardBack`（可选，身份证模式必传）
  - `studentCard`（可选，学生证模式必传）

### 6.2 查询我的认证状态

- `GET /api/v1/verifications/me`

返回示例：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "status": "APPROVED",
    "rejectReason": null,
    "validTo": "2026-12-31"
  }
}
```

## 7. 订单接口（核心）

### 7.1 发布订单（用户端）

- `POST /api/v1/orders`
- 入参：

```json
{
  "pickupCode": "SF123456789",
  "quantity": 2,
  "weightType": "MEDIUM",
  "address": "学生宿舍A栋302",
  "expectedTime": "2026-04-06 18:00:00",
  "reward": 10.0,
  "urgent": true,
  "notes": "放门口即可"
}
```

后端计算：
- `urgentFee = urgent ? 5.0 : 0`
- `totalAmount = reward + urgentFee`

### 7.2 订单大厅（代取员抢单列表）

- `GET /api/v1/orders/hall`
- 查询参数：
  - `keyword`（地址/备注）
  - `urgent`（true/false）
  - `weightType`（LIGHT/MEDIUM/HEAVY）
  - `sort`（reward_desc/create_time_desc）
  - `pageNo/pageSize`

### 7.3 抢单

- `POST /api/v1/orders/{orderId}/accept`

### 7.4 我的订单列表

- `GET /api/v1/orders/my`
- 查询参数：
  - `role=USER|RUNNER`
  - `status`
  - `pageNo/pageSize`

### 7.5 订单详情

- `GET /api/v1/orders/{orderId}`

### 7.6 取消订单

- `POST /api/v1/orders/{orderId}/cancel`
- 入参：

```json
{
  "reason": "临时不需要了"
}
```

### 7.7 代取员更新节点

- `POST /api/v1/orders/{orderId}/pickup`（上传取件凭证图）
- `POST /api/v1/orders/{orderId}/delivering`
- `POST /api/v1/orders/{orderId}/delivered`（上传送达凭证图）

### 7.8 用户确认收货并发起支付

- `POST /api/v1/orders/{orderId}/confirm-receipt`

## 8. 支付接口（对应 `pages/payment/pay.vue`）

### 8.1 创建支付单

- `POST /api/v1/payments`
- 入参：

```json
{
  "orderId": 1001,
  "payMethod": "WECHAT"
}
```

### 8.2 支付回调（模拟/第三方）

- `POST /api/v1/payments/callback`

### 8.3 查询支付状态

- `GET /api/v1/payments/{paymentId}`

支付成功后：
- 订单状态改为 `COMPLETED`
- 生成代取员收益记录

## 9. 评价接口（对应 `pages/user/evaluate.vue`）

### 9.1 提交评价

- `POST /api/v1/reviews`
- 入参：

```json
{
  "orderId": 1001,
  "runnerId": 2001,
  "score": 5,
  "tags": ["送达准时", "服务态度好"],
  "comment": "非常好",
  "anonymous": false
}
```

## 10. 申诉/纠纷接口（对应 `pages/user/appeal.vue` + 管理端纠纷）

### 10.1 发起申诉

- `POST /api/v1/disputes`
- `multipart/form-data`
- 字段：
  - `orderId`
  - `reasonType`（物品损坏/快递错送/超时未送达/其他）
  - `description`
  - `images[]`（最多3张）

### 10.2 我的申诉列表

- `GET /api/v1/disputes/my`

### 10.3 管理端纠纷列表

- `GET /api/v1/admin/disputes`
- 支持按订单号、申请人、状态筛选

### 10.4 管理员仲裁

- `POST /api/v1/admin/disputes/{id}/arbitrate`
- 入参：

```json
{
  "decision": "RUNNER_RESPONSIBLE",
  "reason": "送达超时且证据充分",
  "amount": 10.0
}
```

## 11. 聊天接口（对应 `pages/chat/chat.vue`）

建议使用 WebSocket：
- 连接：`/ws/chat?token=xxx&orderId=1001`
- 消息体：

```json
{
  "type": "TEXT",
  "orderId": 1001,
  "fromUserId": 1,
  "toUserId": 2,
  "content": "您好，我已到楼下"
}
```

HTTP补充：
- `GET /api/v1/chats/{orderId}/history?pageNo=1&pageSize=20`

## 12. 收益接口（对应 `pages/pickup/earnings.vue`）

### 12.1 代取员收益汇总

- `GET /api/v1/earnings/summary`

### 12.2 收益明细

- `GET /api/v1/earnings/records?pageNo=1&pageSize=10`

## 13. 管理端接口（对应 `systemManager`）

### 13.1 管理员登录

- `POST /api/v1/admin/auth/login`

### 13.2 看板统计

- `GET /api/v1/admin/dashboard/overview`
- `GET /api/v1/admin/dashboard/order-trend?days=7`
- `GET /api/v1/admin/dashboard/order-status-distribution`

### 13.3 用户管理

- `GET /api/v1/admin/users`（手机号/状态筛选）
- `GET /api/v1/admin/users/{id}`
- `POST /api/v1/admin/users/{id}/verify`（认证审核通过/驳回）
- `POST /api/v1/admin/users/{id}/status`（启用/禁用）

### 13.4 订单管理

- `GET /api/v1/admin/orders`
- `GET /api/v1/admin/orders/{id}`
- `POST /api/v1/admin/orders/{id}/intervene`（异常干预）

### 13.5 纠纷管理

- `GET /api/v1/admin/disputes`
- `GET /api/v1/admin/disputes/{id}`
- `POST /api/v1/admin/disputes/{id}/arbitrate`

## 14. MyBatis-Plus 建议实体表

- `sys_user`：用户基础信息（含角色、状态、密码、信誉分）
- `user_verification`：认证申请与审核记录
- `express_order`：订单主表
- `order_log`：订单状态流转日志
- `payment_order`：支付单
- `review`：评价
- `dispute`：申诉单
- `dispute_evidence`：申诉附件
- `chat_message`：聊天消息
- `earning_record`：收益记录

关键字段建议：
- 主键：`BIGINT`（雪花ID）
- 逻辑删除：`is_deleted`
- 通用审计字段：`create_time/update_time/create_by/update_by`

## 15. Spring Boot 分层建议

- controller：按模块拆分（Auth/Order/Payment/Dispute/Admin）
- service：业务编排与事务
- mapper：MyBatis-Plus `BaseMapper`
- domain：
  - entity（数据库实体）
  - dto（入参）
  - vo（出参）
- common：
  - `Result<T>`、`PageResult<T>`
  - 全局异常处理
  - JWT拦截器
  - 枚举（订单状态、角色、支付状态）

## 16. 与前端对接的优先实现顺序

1. `auth`（注册/登录/用户信息）
2. `orders`（发布、大厅、抢单、详情、取消）
3. `order status`（取件/配送/送达/确认）
4. `payments`（创建支付、回调）
5. `reviews` + `earnings`
6. `verifications` + `admin users`
7. `disputes` + `admin disputes`
8. `dashboard` + `chat`

---

如果你需要，我可以下一步直接在 `backend` 里给你生成一套 Spring Boot + MyBatis-Plus 的接口骨架代码（Controller/DTO/VO/Entity/Mapper/Service），优先从登录和订单模块开始。
