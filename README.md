# interview-memory-system

八股记忆系统：面向程序员面试知识的卡片记忆、AI 出题和间隔复习系统。

当前阶段先实现 MVP 主链路：

- 卡片创建
- 卡片列表
- 今日复习
- 复习反馈

## 技术栈

后端：

- Java 8
- Spring Boot 2.7
- Maven
- MyBatis-Plus
- H2（本地开发默认库，后续可切 MySQL）

前端：

- Vue3
- Vite
- Element Plus

## 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认地址：

```text
http://localhost:8080
```

接口：

- `POST /api/card/create`
- `GET /api/card/list`
- `GET /api/review/today`
- `POST /api/review/submit`

后端当前使用 MyBatis-Plus + H2 内存库，已按 `controller / service / serviceImpl / mapper / model / util / config / exception` 分层。重启后 H2 数据会清空，后续可把 datasource 切到 MySQL，并接入 Redis 今日复习队列。

## 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认地址：

```text
http://localhost:5173
```

前端通过 Vite 代理把 `/api` 请求转发到 `http://localhost:8080`。

## 验证

后端测试：

```bash
cd backend
mvn test
```

前端构建：

```bash
cd frontend
npm run build
```
