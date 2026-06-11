# 前后端联调测试清单

## 一、登录与鉴权

- [ ] `POST /api/login`：输入有效学号，返回 `token`（以及可选 `userId`）
- [ ] 登录成功后，浏览器 `localStorage` 中出现 `token`、`studentId`、`userId`（userId 可来自 JWT 或登录响应）
- [ ] 刷新页面后仍保持登录状态（`localStorage` 回填成功）
- [ ] 手动删除/篡改 token 后访问受保护接口，前端能提示 401 并跳转登录页

## 二、跨域与代理

- [ ] 前端通过 `http://localhost:5173` 发起 `/api/*` 请求时，不出现 CORS 报错
- [ ] 请求实际被 Vite 代理到 `http://localhost:8081`
- [ ] 非登录接口自动携带 `Authorization: Bearer <token>`
- [ ] 登录接口 `/api/login` 请求不强制携带旧 token

## 三、预约相关接口

- [ ] `POST /api/appointment/reserve`：请求体中 `userId` 和 `slotId` 正确，能成功预约
- [ ] `PUT /api/appointment/status`：能正确更新预约状态
- [ ] `userId` 缺失时前端有明确提示，避免发起无效预约请求

## 四、帖子/互动相关接口（按业务启用情况验证）

- [ ] 帖子列表接口（如 `GET /api/post/*`）可正常读取
- [ ] 评论接口（如 `/api/comment/*`）可正常读写
- [ ] 点赞接口（如 `/api/like/*`）可正常读写
- [ ] 排行接口（如 `/api/rank/*`）可正常读取并展示

## 五、WebSocket 与消息（如已启用）

- [ ] 登录后自动建立 WebSocket 连接
- [ ] 发送测试消息接口（如 `POST /api/websocket/test`）可成功调用
- [ ] 服务端推送消息可在前端正常收到并展示
