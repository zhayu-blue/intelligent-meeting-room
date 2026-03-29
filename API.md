# 📚 RESTful API 接口文档

## 🌐 基础信息

- **基础URL**: `http://localhost:8080/api`
- **数据格式**: JSON
- **字符编码**: UTF-8
- **认证方式**: JWT Token (除设备连接接口外)

## 📋 通用响应格式

### 成功响应
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    // 具体数据内容
  }
}
```

### 错误响应
```json
{
  "code": 500,
  "message": "错误描述",
  "data": null
}
```

## 🔐 认证相关接口

### 用户登录
```http
POST /api/user/login
```

**请求参数**:
```json
{
  "username": "用户名",
  "password": "密码"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "realName": "管理员",
      "userType": 1,
      "email": "admin@example.com"
    }
  }
}
```

### 用户注册
```http
POST /api/user/register
```

**请求参数**:
```json
{
  "username": "用户名",
  "password": "密码",
  "realName": "真实姓名",
  "email": "邮箱",
  "phone": "手机号"
}
```

### 获取用户信息
```http
GET /api/user/info
```

**请求头**:
```
Authorization: Bearer {token}
```

## 🏢 会议室相关接口

### 获取会议室列表
```http
GET /api/room/list
```

**查询参数**:
- `status` (可选): 会议室状态 (1-启用, 0-禁用)

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "roomName": "会议室A",
      "location": "1楼101室",
      "capacity": 10,
      "equipment": "投影仪,白板",
      "status": 1,
      "createTime": "2025-09-06 15:30:30"
    }
  ]
}
```

### 获取会议室详情
```http
GET /api/room/{id}
```

### 创建会议室 (管理员)
```http
POST /api/room/create
```

**请求参数**:
```json
{
  "roomName": "会议室名称",
  "location": "位置",
  "capacity": 10,
  "equipment": "设备列表",
  "status": 1
}
```

### 更新会议室 (管理员)
```http
PUT /api/room/update
```

### 删除会议室 (管理员)
```http
DELETE /api/room/{id}
```

## 📅 预约相关接口

### 创建预约
```http
POST /api/reservation/create
```

**请求参数**:
```json
{
  "roomId": 1,
  "title": "会议主题",
  "description": "会议描述",
  "startTime": "2025-09-06 14:00:00",
  "endTime": "2025-09-06 16:00:00",
  "attendeeCount": 5
}
```

### 获取我的预约
```http
GET /api/reservation/my?userId={userId}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "roomId": 1,
      "roomName": "会议室A",
      "title": "项目讨论会",
      "description": "讨论项目进展",
      "startTime": "2025-09-06 14:00:00",
      "endTime": "2025-09-06 16:00:00",
      "attendeeCount": 5,
      "status": 0,
      "createTime": "2025-09-06 13:30:00"
    }
  ]
}
```

### 获取预约详情
```http
GET /api/reservation/{id}
```

### 更新预约
```http
PUT /api/reservation/update
```

### 取消预约
```http
POST /api/reservation/cancel
```

**请求参数**:
```json
{
  "id": 1,
  "reason": "取消原因"
}
```

### 审核预约 (管理员)
```http
POST /api/reservation/audit
```

**请求参数**:
```json
{
  "id": 1,
  "status": 1,
  "auditRemark": "审核备注"
}
```

### 获取预约列表 (管理员)
```http
GET /api/reservation/list
```

**查询参数**:
- `page`: 页码 (默认1)
- `size`: 每页大小 (默认10)
- `status`: 预约状态
- `roomId`: 会议室ID
- `userId`: 用户ID

## 📱 签到相关接口

### 生成签到码
```http
POST /api/reservation/generate-qr
```

**请求参数**:
```json
{
  "reservationId": 1
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "生成成功",
  "data": {
    "qrCode": "data:image/png;base64,iVBORw0KGgoAAAANS...",
    "token": "f66c239e71ec4da4bf57a6a8738e84b7",
    "expireTime": "2025-09-06 18:00:00"
  }
}
```

### 验证签到码
```http
POST /api/reservation/verify-qr
```

**请求参数**:
```json
{
  "token": "签到token"
}
```

### 执行签到
```http
POST /api/reservation/sign-in
```

**请求参数**:
```json
{
  "token": "签到token",
  "location": "签到位置",
  "deviceInfo": "设备信息"
}
```

## 🔧 设备相关接口

### 获取设备列表
```http
GET /api/device/list
```

**响应示例**:
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "deviceName": "智能投影仪",
      "deviceType": "projector",
      "roomId": 1,
      "status": 1,
      "location": "会议室A",
      "manufacturer": "品牌",
      "model": "型号",
      "installDate": "2025-09-01"
    }
  ]
}
```

### 获取设备状态
```http
GET /api/device/status/{id}
```

### 控制设备
```http
POST /api/device/control
```

**请求参数**:
```json
{
  "deviceId": 1,
  "command": "power_on",
  "parameters": {
    "brightness": 80
  }
}
```

### 设备连接注册 (无需认证)
```http
POST /api/device/{deviceId}/connect
```

**请求参数**:
```json
{
  "clientInfo": "设备客户端信息",
  "version": "设备固件版本",
  "mac": "设备MAC地址",
  "ip": "设备IP地址"
}
```

### 设备状态上报 (无需认证)
```http
POST /api/device/{deviceId}/status
```

**请求参数**:
```json
{
  "status": "online",
  "temperature": 25.5,
  "humidity": 60.2,
  "power": 150.5,
  "timestamp": "2025-09-06 14:30:00"
}
```

## 🐛 故障相关接口

### 上报故障
```http
POST /api/fault/report
```

**请求参数**:
```json
{
  "deviceId": 1,
  "faultType": "设备故障",
  "description": "故障描述",
  "images": [
    "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQ..."
  ],
  "contact": "联系方式",
  "urgency": 1
}
```

### 获取故障列表
```http
GET /api/fault/list
```

**查询参数**:
- `page`: 页码
- `size`: 每页大小
- `status`: 处理状态
- `deviceId`: 设备ID

### 处理故障
```http
POST /api/fault/handle
```

**请求参数**:
```json
{
  "id": 1,
  "status": 1,
  "handleResult": "处理结果",
  "handleTime": "2025-09-06 15:00:00"
}
```

## 🤖 AI分析相关接口

### 用户行为分析
```http
POST /api/bigmodel/analyze/user-behavior
```

**请求参数**:
```json
{
  "userId": 1,
  "timeRange": "30d",
  "analysisType": "preference"
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "分析成功",
  "data": {
    "preferences": {
      "capacity": "6-10人",
      "location": "1楼",
      "equipment": ["投影仪", "白板"],
      "timeSlot": "14:00-16:00"
    },
    "patterns": {
      "frequency": "每周3-4次",
      "duration": "2小时",
      "dayOfWeek": ["周二", "周四"]
    },
    "suggestions": [
      "建议预约1楼会议室，符合您的位置偏好",
      "推荐容量8-10人的会议室，满足您的常用需求"
    ]
  }
}
```

### 会议室使用分析
```http
POST /api/bigmodel/analyze/room-usage
```

**请求参数**:
```json
{
  "roomId": 1,
  "timeRange": "30d",
  "analysisType": "efficiency"
}
```

### 生成推荐理由
```http
POST /api/bigmodel/generate/recommendation-reason
```

**请求参数**:
```json
{
  "userId": 1,
  "roomId": 1,
  "context": {
    "attendeeCount": 5,
    "meetingType": "项目讨论",
    "timeSlot": "14:00-16:00"
  }
}
```

### 需求预测
```http
POST /api/bigmodel/predict/demand
```

**请求参数**:
```json
{
  "timeRange": "7d",
  "roomIds": [1, 2, 3]
}
```

## 📊 统计相关接口

### 获取使用统计
```http
GET /api/statistics/usage
```

**查询参数**:
- `timeRange`: 时间范围 (7d, 30d, 90d)
- `type`: 统计类型 (room, user, device)

### 获取预约统计
```http
GET /api/statistics/reservation
```

### 获取设备统计
```http
GET /api/statistics/device
```

## 🔍 搜索相关接口

### 智能推荐
```http
POST /api/search/recommend
```

**请求参数**:
```json
{
  "attendeeCount": 5,
  "location": "1楼",
  "equipment": ["投影仪"],
  "timeSlot": "14:00-16:00",
  "userId": 1
}
```

### 手动搜索
```http
POST /api/search/manual
```

**请求参数**:
```json
{
  "attendeeCount": 5,
  "location": "1楼",
  "equipment": ["投影仪"],
  "capacityRange": {
    "min": 5,
    "max": 15
  }
}
```

## 📝 错误代码说明

| 错误代码 | 说明 | 解决方案 |
|---------|------|----------|
| 400 | 请求参数错误 | 检查请求参数格式和内容 |
| 401 | 未授权访问 | 检查Token是否有效 |
| 403 | 权限不足 | 确认用户权限 |
| 404 | 资源不存在 | 检查请求的资源ID |
| 409 | 资源冲突 | 检查时间冲突或重复操作 |
| 422 | 数据验证失败 | 检查数据格式和约束 |
| 500 | 服务器内部错误 | 联系系统管理员 |

## 🔄 版本更新记录

### v1.0.0 (2025-09-06)
- 初始版本发布
- 基础CRUD接口
- 认证和权限管理

### v1.1.0 (2025-09-15)
- 新增AI分析接口
- 智能推荐功能
- 签到系统接口

### v1.2.0 (2025-09-30)
- 设备控制接口优化
- 故障上报功能
- 统计分析接口

## 📞 技术支持

如有API使用问题，请联系：

- 📧 **技术支持**: 2388527437@qq.com
- 🐛 **问题反馈**: 2388527437@qq.com
- 📖 **项目地址**: https://github.com/your-username/intelligent-meeting-room

---

📚 **API文档** - 完整的接口说明和示例！
