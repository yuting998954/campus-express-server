# 校园快递代取接口文档（联调版）

## 1. 基础信息

- 基础路径：`/api`
- 数据格式：`application/json`
- 鉴权方式：除登录/注册/订单大厅外，其余接口都需要请求头：`Authorization: Bearer <token>`
- Token 获取：登录或注册成功后，从返回的 `data.token` 获取

## 2. 统一响应结构

所有接口都返回：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

- `code=200`：成功
- `code=400`：参数校验失败
- `code=500`：业务异常或系统异常

---

## 3. 数据模型

### 3.1 LoginResponse

```json
{
  "token": "string",
  "userInfo": {
    "id": 1,
    "phone": "13800000000",
    "role": 0,
    "nickname": "用户0000",
    "verifyStatus": 0
  }
}
```

### 3.2 UserInfoVO

- `id`：用户ID
- `phone`：手机号
- `role`：角色（`0=普通用户`，`1=代取员`）
- `nickname`：昵称
- `verifyStatus`：认证状态

### 3.3 OrderVO

- `id`：订单ID
- `orderNo`：订单号（格式类似 `ORD123`）
- `pickupCode`：取件码
- `quantity`：包裹数量
- `weightLabel`：重量文案（`轻件/中件/重件`）
- `weightValue`：重量值（`light/medium/heavy`）
- `address`：地址
- `expectedTime`：期望送达时间（如 `今天 18:00`）
- `reward`：基础报酬（不含加急费）
- `isUrgent`：是否加急
- `urgentFee`：加急费（加急固定 `5.00`）
- `totalReward`：总报酬（基础报酬 + 加急费）
- `notes`：备注
- `status`：前端状态枚举（见下方）
- `statusLabel`：状态中文
- `createTime`：创建时间（`yyyy-MM-dd HH:mm:ss`）

### 3.4 订单状态枚举（status）

- `pending`：待接单
- `accepted`：待取件
- `shipping`：配送中
- `delivered`：已送达
- `completed`：已完成
- `cancelled`：已取消
- `disputed`：纠纷中

---

## 4. 认证模块

### 4.1 注册

- 方法：`POST`
- 路径：`/api/auth/register`
- 鉴权：否

请求体：

```json
{
  "phone": "13800000000",
  "password": "123456",
  "role": 0
}
```

字段说明：
- `phone`：必填，手机号
- `password`：必填，密码
- `role`：必填，`0=普通用户`，`1=代取员`

成功响应：`Result<LoginResponse>`

---

### 4.2 登录

- 方法：`POST`
- 路径：`/api/auth/login`
- 鉴权：否

请求体：

```json
{
  "phone": "13800000000",
  "password": "123456",
  "role": 0
}
```

成功响应：`Result<LoginResponse>`

---

### 4.3 退出登录

- 方法：`POST`
- 路径：`/api/auth/logout`
- 鉴权：是（可不传，传了会移除对应 token）

请求头：

```http
Authorization: Bearer <token>
```

成功响应：

```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

---

### 4.4 当前登录用户信息

- 方法：`GET`
- 路径：`/api/auth/me`
- 鉴权：是

成功响应：`Result<UserInfoVO>`

---

### 4.5 用户信息（兼容接口）

- 方法：`GET`
- 路径：`/api/v1/user/info`
- 鉴权：是
- 说明：与 `/api/auth/me` 返回结构一致

成功响应：`Result<UserInfoVO>`

---

## 5. 订单模块

### 5.1 创建订单

- 方法：`POST`
- 路径：`/api/orders/createOrder`
- 鉴权：是

请求体：

```json
{
  "pickupCode": "A1234",
  "quantity": 1,
  "weightType": "light",
  "address": "xx大学xx宿舍",
  "expectedTime": "今天 18:00",
  "reward": 6.5,
  "urgent": true,
  "notes": "放宿管处"
}
```

字段说明：
- `pickupCode`：必填，取件码
- `quantity`：必填，最小 `1`
- `weightType`：必填，建议值：`light/medium/heavy`
- `address`：必填，地址
- `expectedTime`：必填，支持：
  - `yyyy-MM-dd HH:mm:ss`
  - `yyyy-MM-ddTHH:mm:ss`
  - `今天 HH:mm` / `明天 HH:mm` / `后天 HH:mm`
- `reward`：必填，必须大于 `0`
- `urgent`：必填，是否加急
- `notes`：选填，备注

成功响应：`Result<OrderVO>`

---

### 5.2 订单大厅（待接单）

- 方法：`GET`
- 路径：`/api/orders/hall`
- 鉴权：否

Query 参数（均选填）：

- `keyword`：关键字（匹配地址/取件地址/备注）
- `urgent`：`true/false`
- `weightType`：`light/medium/heavy`

示例：

```http
GET /api/orders/hall?keyword=宿舍&urgent=true&weightType=light
```

成功响应：`Result<List<OrderVO>>`

---

### 5.3 接单

- 方法：`POST`
- 路径：`/api/orders/{orderId}/accept`
- 鉴权：是

路径参数：
- `orderId`：订单ID

成功响应：`Result<Void>`

---

### 5.4 我的订单

- 方法：`GET`
- 路径：`/api/orders/my`
- 鉴权：是

Query 参数（均选填）：

- `role`：查询视角。传 `RUNNER` 时按代取员视角查询；不传或传其他值按下单用户视角查询
- `status`：订单状态（使用前端状态值）：
  - `pending`
  - `accepted`
  - `shipping`
  - `delivered`
  - `completed`
  - `cancelled`
  - `disputed`

示例：

```http
GET /api/orders/my?role=RUNNER&status=accepted
```

成功响应：`Result<List<OrderVO>>`

---

### 5.5 订单详情

- 方法：`GET`
- 路径：`/api/orders/{orderId}`
- 鉴权：是

路径参数：
- `orderId`：订单ID

成功响应：`Result<OrderVO>`

---

### 5.6 取消订单

- 方法：`POST`
- 路径：`/api/orders/{orderId}/cancel`
- 鉴权：是

路径参数：
- `orderId`：订单ID

成功响应：`Result<Void>`

---

## 6. 常见错误示例

```json
{
  "code": 400,
  "message": "手机号不能为空",
  "data": null
}
```

```json
{
  "code": 500,
  "message": "未登录或token无效",
  "data": null
}
```

```json
{
  "code": 500,
  "message": "当前订单不可接单",
  "data": null
}
```

---

## 7. 扩展接口（小程序端 + 管理端）

> 说明：本章节为联调协议补充，覆盖你提出的新增能力点。  
> 建议前后端先按该协议联调，后端开发按此字段落库与实现。

### 7.1 管理端登录接口

#### 7.1.1 管理员登录

- 方法：`POST`
- 路径：`/api/auth/admin/login`
- 鉴权：否

请求体：

```json
{
  "phone": "13800000000",
  "password": "123456"
}
```

响应：`Result<LoginResponse>`

---

### 7.2 用户认证相关接口

#### 7.2.1 提交身份认证申请

- 方法：`POST`
- 路径：`/api/auth/submit`
- 鉴权：是（普通用户）

请求体：

```json
{
  "realName": "张三",
  "phone": "13800000000",
  "idCardNo": "430xxxxxxxxxxxxx",
  "idCardFrontPath": "/upload/auth/id_front_xxx.jpg",
  "idCardBackPath": "/upload/auth/id_back_xxx.jpg",
  "studentCardPath": "/upload/auth/student_xxx.jpg"
}
```

字段说明：
- `realName`：真实姓名
- `phone`：手机号
- `idCardNo`：证件号码（身份证号）
- `idCardFrontPath`：身份证正面照片路径
- `idCardBackPath`：身份证反面照片路径
- `studentCardPath`：学生证照片路径

响应：`Result<Void>`

#### 7.2.2 管理员审核认证

- 方法：`PUT`
- 路径：`/api/auth/audit`
- 鉴权：是（管理员）

请求体：

```json
{
  "applyId": 1001,
  "auditStatus": 1,
  "auditRemark": "信息完整，审核通过"
}
```

字段说明：
- `applyId`：认证申请ID
- `auditStatus`：审核状态（`1=通过`，`2=驳回`）
- `auditRemark`：审核意见

响应：`Result<Void>`

#### 7.2.3 查询当前用户认证状态

- 方法：`GET`
- 路径：`/api/auth/status`
- 鉴权：是

响应示例：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "applyId": 1001,
    "authStatus": 0,
    "authStatusLabel": "审核中",
    "auditRemark": "",
    "submitTime": "2026-04-13 10:00:00",
    "auditTime": ""
  }
}
```

状态建议：
- `0=审核中`
- `1=已通过`
- `2=已驳回`
- `3=未提交`

#### 7.2.4 获取待审核列表（管理员）

- 方法：`GET`
- 路径：`/api/auth/pending`
- 鉴权：是（管理员）

Query 参数：
- `pageNum`：页码，默认 `1`
- `pageSize`：每页数量，默认 `10`

响应：`Result<Page<AuthApplyVO>>`

---

### 7.3 任务发布与订单承接接口

#### 7.3.1 发布代取任务

- 方法：`POST`
- 路径：`/api/order/publishOrder`
- 鉴权：是（普通用户）

请求体：

```json
{
  "pickupAddress": "菜鸟驿站A点",
  "deliveryAddress": "1号宿舍楼302",
  "packageCount": 2,
  "pickupCode": "A1234",
  "rewardAmount": 8.5,
  "expectedDeliveryTime": "2026-04-13 18:00:00",
  "remark": "到楼下打电话"
}
```

业务说明：
- 发布成功后系统冻结用户余额对应金额
- 创建订单状态为 `pending`

响应：`Result<OrderVO>`

#### 7.3.2 获取待接单列表

- 方法：`GET`
- 路径：`/api/order/pending`
- 鉴权：是（代取员）

Query 参数（选填）：
- `sortBy`：排序字段（`distance/reward`）
- `order`：排序方式（`asc/desc`）
- `pageNum`：页码
- `pageSize`：每页数量

返回字段建议：
- 订单ID
- 发布者信息（昵称/手机号脱敏）
- 取件地址、送达地址
- 报酬金额
- 距离（如后端可计算）

响应：`Result<Page<OrderPendingVO>>`

#### 7.3.3 承接订单

- 方法：`PUT`
- 路径：`/api/order/accept`
- 鉴权：是（代取员）

请求体：

```json
{
  "orderId": 2001,
  "version": 3
}
```

说明：
- `version` 用于乐观锁并发控制
- 成功后绑定代取人，订单状态流转到 `accepted`

响应：`Result<Void>`

#### 7.3.4 取消订单

- 方法：`PUT`
- 路径：`/api/order/cancel`
- 鉴权：是（发布者）

请求体：

```json
{
  "orderId": 2001,
  "cancelReason": "临时不需要了"
}
```

业务说明：
- 仅“取件前”允许撤销
- 成功后解冻余额

响应：`Result<Void>`

#### 7.3.5 获取订单详情

- 方法：`GET`
- 路径：`/api/order/detail`
- 鉴权：是

Query 参数：
- `orderId`：订单ID

响应示例（包含前端按钮权限）：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "orderId": 2001,
    "status": "accepted",
    "actions": {
      "canAccept": false,
      "canCancel": false,
      "canReportPicked": true,
      "canReportDelivering": false,
      "canConfirm": false
    }
  }
}
```

---

### 7.4 进度上报与沟通接口

#### 7.4.1 更新订单进度

- 方法：`PUT`
- 路径：`/api/order/status`
- 鉴权：是（代取员）

请求体：

```json
{
  "orderId": 2001,
  "progressStatus": "picked",
  "proofImagePath": "/upload/order/proof_xxx.jpg"
}
```

状态流转：
- `accepted -> picked -> shipping -> delivered`

`progressStatus` 建议值：
- `picked`：已取件
- `shipping`：配送中
- `delivered`：已送达

响应：`Result<Void>`

#### 7.4.2 发送聊天消息

- 方法：`POST`
- 路径：`/api/chat/send`
- 鉴权：是

请求体：

```json
{
  "orderId": 2001,
  "senderId": 10,
  "receiverId": 20,
  "content": "我已到驿站",
  "msgType": 0,
  "sendTime": "2026-04-13 11:11:11"
}
```

字段说明：
- `msgType`：`0=文字`，`1=图片`，`2=位置`

响应：`Result<ChatMessageVO>`

#### 7.4.3 获取聊天记录

- 方法：`GET`
- 路径：`/api/chat/history`
- 鉴权：是

Query 参数：
- `orderId`：订单ID
- `pageNum`：页码
- `pageSize`：每页数量

响应：`Result<Page<ChatMessageVO>>`

#### 7.4.4 标记消息已读

- 方法：`PUT`
- 路径：`/api/chat/read`
- 鉴权：是

请求体：

```json
{
  "orderId": 2001,
  "userId": 20
}
```

响应：`Result<Void>`

#### 7.4.5 WebSocket 实时消息

- 协议：`WebSocket`
- 路径：`/ws/chat`
- 连接参数：`token`、`orderId`、`userId`

示例：

```text
ws://host/ws/chat?token=xxxx&orderId=2001&userId=20
```

---

### 7.5 纠纷仲裁接口

#### 7.5.1 提交纠纷申诉

- 方法：`POST`
- 路径：`/api/dispute/submit`
- 鉴权：是

请求体：

```json
{
  "orderId": 2001,
  "applicantId": 10,
  "respondentId": 20,
  "disputeType": "reward",
  "reason": "报酬与约定不符",
  "evidenceList": [
    "/upload/dispute/evi_1.jpg",
    "/upload/dispute/evi_2.jpg"
  ]
}
```

字段说明：
- `disputeType`：建议值 `damage/reward/not_received/other`

业务说明：
- 创建待处理纠纷记录
- 订单状态冻结为 `disputed`

响应：`Result<Void>`

#### 7.5.2 获取纠纷列表（管理员）

- 方法：`GET`
- 路径：`/api/dispute/list`
- 鉴权：是（管理员）

Query 参数：
- `status`：纠纷状态（选填）
- `pageNum`
- `pageSize`

响应：`Result<Page<DisputeVO>>`

#### 7.5.3 获取纠纷详情

- 方法：`GET`
- 路径：`/api/dispute/detail`
- 鉴权：是

Query 参数：
- `disputeId`：纠纷ID

响应：`Result<DisputeDetailVO>`（含双方证据、订单快照信息）

#### 7.5.4 提交仲裁结果

- 方法：`PUT`
- 路径：`/api/dispute/arbitrate`
- 鉴权：是（管理员）

请求体：

```json
{
  "disputeId": 9001,
  "liability": 1,
  "result": "被申请人承担主要责任，补偿5元",
  "comment": "证据链完整，按平台规则处理"
}
```

字段说明：
- `liability`：`0=申请人责任`，`1=被申请人责任`，`2=双方责任`
- `result`：处理结果
- `comment`：处理意见

业务说明：
- 按责任执行信誉分扣减/资金补偿

响应：`Result<Void>`

#### 7.5.5 获取个人纠纷记录

- 方法：`GET`
- 路径：`/api/dispute/my`
- 鉴权：是

Query 参数：
- `pageNum`
- `pageSize`

响应：`Result<Page<DisputeVO>>`

---

### 7.6 交易结算与评价接口

#### 7.6.1 确认收货并结算

- 方法：`PUT`
- 路径：`/api/order/confirm`
- 鉴权：是（发布者）

请求体：

```json
{
  "orderId": 2001
}
```

业务说明：
- 事务内完成资金扣转（用户余额扣减并转入代取人账户）
- 订单状态更新为 `to_evaluate`（待评价）

响应：`Result<Void>`

#### 7.6.2 提交评价

- 方法：`POST`
- 路径：`/api/eval/submit`
- 鉴权：是

请求体：

```json
{
  "orderId": 2001,
  "evaluatorId": 10,
  "targetUserId": 20,
  "star": 5,
  "content": "速度很快，态度很好",
  "tags": [
    "准时",
    "沟通顺畅"
  ]
}
```

字段说明：
- `star`：`1-5`

业务说明：
- 写入评价记录
- 同步更新代取人信誉分/评价统计

响应：`Result<Void>`

#### 7.6.3 获取用户评价列表

- 方法：`GET`
- 路径：`/api/eval`
- 鉴权：是

Query 参数：
- `userId`：被评价用户ID（可选，不传默认当前登录用户）
- `pageNum`
- `pageSize`

响应：`Result<Page<EvalVO>>`

#### 7.6.4 获取评价统计

- 方法：`GET`
- 路径：`/api/eval/statistics`
- 鉴权：是

Query 参数：
- `userId`：用户ID（可选，不传默认当前登录用户）

响应示例：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalCount": 120,
    "avgScore": 4.86,
    "positiveRate": 0.97,
    "star5Count": 98,
    "star4Count": 18,
    "star3Count": 3,
    "star2Count": 1,
    "star1Count": 0
  }
}
```


