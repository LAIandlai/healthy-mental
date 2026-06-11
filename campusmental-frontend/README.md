# 校园心理社区前端

基于 Vue 3 + Vite + Element Plus + TypeScript 的单页应用，已对接题述后端已实现接口，并对后端未提供的接口使用本地 Mock 数据演示。

## 安装与启动

```bash
npm install
npm run dev
```

默认开发地址：`http://localhost:5173`

## 环境变量

开发环境配置文件：`.env.development`

```env
VITE_API_BASE=http://localhost:8081
```

## 登录与 WebSocket 测试步骤

1. 启动后端服务（`http://localhost:8081`）。
2. 进入 `/login` 输入学号，调用 `POST /api/login` 获取 JWT。
3. 登录成功后自动连接：`ws://localhost:8081/ws?token=<JWT>`
4. 在个人中心点击“发送 WS 测试消息”，调用 `POST /api/websocket/test`。
5. 收到消息时页面右上角会显示 Element Plus Notification。

## 已对接接口

- 登录：`POST /api/login`
- 倾诉帖：`POST /api/post/create`、`GET /api/post/list`、`GET /api/post/{postId}`
- 点赞：`POST /api/like/post/{postId}`、`GET /api/like/post/{postId}/status`
- 评论：`POST /api/comment/create`、`GET /api/comment/list/{postId}`
- 心理测评：`POST /api/assessment/submit`、`GET /api/assessment/history`
- 排行榜：`GET /api/rank/week`
- 预约：`POST /api/appointment/reserve`、`PUT /api/appointment/status`
- WebSocket 调试：`POST /api/websocket/test`

## Mock 说明

`/api/counselor/list`、`/api/counselor/slot/list`、`/api/appointment/my` 当前使用 `src/mock/counselor.ts` 模拟，并在代码中保留 TODO 标注待后端补齐后切换。
