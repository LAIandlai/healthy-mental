# 校园心理健康社区 🏫

面向高校学生的心理健康社区平台，提供匿名倾诉、咨询预约、心理自评等功能。

## 功能模块

- **倾诉广场** — 匿名/实名发帖，点赞、评论、收藏、关注
- **咨询预约** — 在线查看咨询师时段，一键预约，实时通知
- **心理测评** — SAS 焦虑自评量表 + SDS 抑郁自评量表，自动计分解读
- **排行榜** — 每周心理能量榜（获赞排行）+ 热门帖子榜
- **实时通知** — WebSocket 推送点赞、评论、预约成功消息
- **角色体系** — 学生 / 咨询师 / 管理员三种角色，路由守卫 + 菜单隔离

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端框架 | Vue 3 + TypeScript |
| UI 组件库 | Element Plus |
| 状态管理 | Pinia |
| 后端框架 | Spring Boot 2.7 |
| ORM | MyBatis-Plus |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis + Redisson |
| 消息队列 | RabbitMQ |
| 实时通信 | WebSocket (Spring) |
| 认证 | JWT (jjwt 0.11) |
| 接口文档 | Knife4j |

## 快速启动

### 环境要求

- JDK 8+
- MySQL 8.0
- Redis
- RabbitMQ
- Node.js 18+

### 1. 数据库

执行 `campusmental/mental-community/sql/mental_db.sql` 初始化数据库和示例数据。

### 2. 后端

```bash
cd campusmental/mental-community
# 修改 application.yml 中的 MySQL / Redis / RabbitMQ 连接信息
mvn spring-boot:run
```

后端运行在 `http://localhost:8081`，接口文档 `http://localhost:8081/doc.html`

### 3. 前端

```bash
cd campusmental-frontend
npm install
npm run dev
```

前端运行在 `http://localhost:5173`

## 测试账号

密码统一为 `123456`

| 角色 | 登录 ID |
|------|---------|
| 学生 | 2021001001 |
| 学生 | 2021002002 |
| 咨询师 | counselor001 |
| 咨询师 | counselor002 |

## 项目结构

```
healthy-mental/
├── campusmental-frontend/   # Vue 3 前端
│   └── src/
│       ├── api/             # 接口请求
│       ├── router/          # 路由 + 守卫
│       ├── stores/          # Pinia 状态
│       ├── types/           # TypeScript 类型
│       ├── utils/           # 工具（WebSocket、JWT、请求拦截）
│       └── views/           # 页面组件
└── campusmental/
    └── mental-community/    # Spring Boot 后端
        ├── sql/             # 数据库建表脚本
        └── src/main/java/com/mental/
            ├── config/      # 配置（Redis、RabbitMQ、WebSocket、CORS）
            ├── controller/  # 控制器
            ├── service/     # 业务逻辑
            ├── mapper/      # MyBatis-Plus Mapper
            ├── entity/      # 实体类
            ├── dto/         # 请求体
            ├── vo/          # 响应体
            ├── mq/          # RabbitMQ 生产者 + 消费者
            ├── websocket/   # WebSocket 处理器
            ├── interceptor/ # JWT 拦截器
            ├── context/     # ThreadLocal 用户上下文
            └── task/        # 定时任务
```
