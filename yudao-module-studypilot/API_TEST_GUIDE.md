# StudyPilot 接口测试指南

> 测试前准备：确保 MySQL 和 Redis 已启动，在 IDEA 中运行 `YudaoServerApplication`，服务端口 48080

---

## 认证方式

所有接口需要登录 Token。在 Knife4j（http://localhost:48080/doc.html）测试最方便：

1. 打开 Knife4j → **Authorize** → 输入管理员账号登录获取 Token
2. 或者先调用 `/admin-api/system/auth/login` 获取 `accessToken`
3. 后续所有请求 Header 加：`Authorization: Bearer {accessToken}`

---

## 一、学习计划 CRUD（5个接口）

### 1. 创建学习计划
```
POST /admin-api/studypilot/study-plan/create
Content-Type: application/json

{
  "name": "Java学习计划",
  "description": "系统学习Java核心知识",
  "subject": "Java",
  "startTime": "2026-07-07T09:00:00",
  "endTime": "2026-07-21T18:00:00"
}
```
**预期返回：** `{"code":0, "data": 1}` （data是计划ID）

### 2. 更新学习计划
```
PUT /admin-api/studypilot/study-plan/update
Content-Type: application/json

{
  "id": 1,
  "name": "Java学习计划-更新版",
  "description": "系统学习Java核心知识（含Spring）"
}
```
**预期返回：** `{"code":0, "data":true}`

### 3. 删除学习计划
```
DELETE /admin-api/studypilot/study-plan/delete?id=1
```
**预期返回：** `{"code":0, "data":true}`

### 4. 获取单个学习计划
```
GET /admin-api/studypilot/study-plan/get?id=1
```
**预期返回：** 完整的计划对象（id, userId, name, description, subject, startTime, endTime, status, createTime）

### 5. 获取当前用户的学习计划列表
```
GET /admin-api/studypilot/study-plan/list
```
**预期返回：** 当前用户所有计划的数组

---

## 二、学习任务 CRUD（5个接口）

### 6. 创建学习任务
```
POST /admin-api/studypilot/study-task/create
Content-Type: application/json

{
  "planId": 1,
  "name": "Day 1 - Java基础语法",
  "description": "学习变量、数据类型、运算符",
  "plannedDuration": 60,
  "plannedEndTime": "2026-07-08T18:00:00"
}
```
**预期返回：** `{"code":0, "data": 1}` （任务ID）

### 7. 删除学习任务
```
DELETE /admin-api/studypilot/study-task/delete?id=1
```

### 8. 获取计划下的任务列表
```
GET /admin-api/studypilot/study-task/list?planId=1
```

### 9. 获取用户所有任务
```
GET /admin-api/studypilot/study-task/list-by-user
```

### 10. 更新任务状态
```
PUT /admin-api/studypilot/study-task/update-status?id=1&status=2&actualDuration=55
```
**status值：** 0=待完成，1=进行中，2=已完成
**actualDuration：** 可选，实际学习时长（分钟）

---

## 三、学习记录/打卡（3个接口）

### 11. 创建学习记录（打卡）
```
POST /admin-api/studypilot/study-record/create
Content-Type: application/json

{
  "taskId": 1,
  "duration": 55,
  "content": "学习了Java基础语法，掌握了变量和数据类型",
  "satisfaction": 4
}
```
**satisfaction：** 满意度 1-5 分

### 12. 获取学习记录列表
```
GET /admin-api/studypilot/study-record/list
```

### 13. 获取学习统计
```
GET /admin-api/studypilot/study-record/stats
```
**预期返回：** `{todayDuration, todayRecordCount, totalDuration, totalRecordCount}`

---

## 四、学习统计（1个接口）

### 14. 获取学习统计摘要
```
GET /admin-api/studypilot/statistics/summary
```
**预期返回：**
```json
{
  "code": 0,
  "data": {
    "totalPlans": 2,
    "activePlans": 1,
    "totalTasks": 10,
    "completedTasks": 6,
    "inProgressTasks": 2,
    "todayRecordCount": 3,
    "todayDuration": 150,
    "totalDuration": 720,
    "completionRate": "60.0%"
  }
}
```

---

## 五、AI学习助手（4个接口）

> AI接口依赖 yudao-module-ai 的对话服务，确保 AI 模型配置正确（application-local.yaml 中的硅基流动配置）

### 15. AI通用对话
```
POST /admin-api/studypilot/ai/chat?message=你好，帮我推荐一些Java学习资源
```

### 16. AI生成学习计划
```
POST /admin-api/studypilot/ai/generate-plan?subject=Python入门&days=7
```
**预期返回：** `{planName, tasks: [{name, description, duration, dayIndex}]}`

### 17. AI每日学习总结
```
GET /admin-api/studypilot/ai/daily-summary?date=2026-07-07
```
**date可选**，不传默认今天

### 18. AI智能学习建议
```
GET /admin-api/studypilot/ai/advice
```

---

## 测试顺序建议

按数据依赖顺序测试：

```
1. POST  /study-plan/create     → 创建计划，拿到 planId
2. POST  /study-task/create     → 用 planId 创建任务，拿到 taskId
3. POST  /study-record/create   → 用 taskId 打卡，拿到 recordId
4. GET   /study-plan/get?id=    → 验证计划
5. GET   /study-plan/list       → 验证列表
6. GET   /study-task/list?planId= → 验证任务列表
7. GET   /study-task/list-by-user → 验证用户任务
8. PUT   /study-task/update-status → 更新任务状态
9. GET   /study-record/list     → 验证记录
10. GET  /study-record/stats    → 验证统计
11. GET  /statistics/summary    → 验证综合统计
12-15. AI接口测试
16. PUT  /study-plan/update     → 更新
17. DELETE /study-task/delete   → 删除任务
18. DELETE /study-plan/delete   → 删除计划
```

---

## 常见问题排查

| 问题 | 可能原因 |
|------|---------|
| 401 Unauthorized | Token过期或未传，重新登录 |
| 500 Internal Error | 检查IDEA控制台报错，通常是参数格式不对 |
| AI接口返回失败 | 检查硅基流动API Key是否有效，模型是否可用 |
| 数据库报错 | 确认init.sql已执行，表已创建 |
| 计划列表为空 | 确认是当前登录用户创建的（userId隔离） |
