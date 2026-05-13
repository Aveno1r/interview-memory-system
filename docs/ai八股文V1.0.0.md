# 八股记忆系统 V1（可直接开工版）

## 1. 项目定位

一个面向程序员的「面试知识记忆 + AI 出题 + 间隔复习」系统。

核心目标：解决“看了就忘”的问题。

------

## 2. 总体架构

```
[用户]
   ↓
[Vue 前端]
   ↓
[Nginx]
   ↓
[Spring Boot 后端]
   ├── Card Service（卡片管理）
   ├── Review Service（复习调度）
   ├── AI Service（出题）
   ├── User Service（用户系统）
   └── Log Service（学习记录）

   ↓
[Redis]
   - 今日复习队列
   - 热门卡片缓存

   ↓
[MySQL]
   - 用户数据
   - 卡片数据
   - 复习记录

   ↓
[OpenAI API]
   - 自动生成题目 / 解释
```

------

## 3. 核心模块设计

### 3.1 卡片模块（Card Service）

功能：

- 创建卡片
- 编辑卡片
- 标签分类

字段：

- id
- title
- question
- answer
- tag
- difficulty

------

### 3.2 复习模块（Review Service）

核心逻辑：间隔重复（简化版）

规则：

```
第一次：1天后
第二次：3天后
第三次：7天后
第四次：15天后
第五次：30天后
```

流程：

```
用户打开“今日复习”
   ↓
Redis 查 today_queue
   ↓
没有 → 查 MySQL
   ↓
生成今日任务 → 写入 Redis
   ↓
返回前端
```

------

### 3.3 AI 出题模块（AI Service）

调用 OpenAI：

输入：

```
Java 并发 / Redis / MySQL
```

输出：

- 基础题
- 场景题
- 面试追问

用途：

- 自动生成卡片
- 模拟面试

------

## 4. 数据库设计（ER 核心）

### 通用表字段

- created_by
- created_time
- updated_by
- updated_time
- deleted

### user

- id
- username
- password
- create_time

### card

- id
- title
- question
- answer
- tag
- difficulty

### user_card

（用户学习状态）

- id
- user_id
- card_id
- next_review_time
- interval_day
- ease_factor
- review_count

### review_log

- id
- user_id
- card_id
- result（0不会 / 1会）
- review_time

### ai_question_log

- id
- user_id
- input_topic
- result_json
- create_time

------

## 5. 核心流程（最重要）

### 5.1 复习流程

```
用户点击“开始复习”
   ↓
查 Redis 今日任务
   ↓
有 → 返回
   ↓
没有 → 查 MySQL user_card
   ↓
筛选 next_review_time <= now
   ↓
写入 Redis
   ↓
返回前端
```

------

### 5.2 复习反馈流程

```
用户选择：会 / 不会
   ↓
写 review_log
   ↓
更新 user_card
   ↓
计算下一次复习时间
   ↓
更新 Redis
```

------

## 6. API 设计（最小集）

### 卡片

- POST /card/create
- GET /card/list

### 复习

- GET /review/today
- POST /review/submit

### AI

- POST /ai/generate

### 用户

- POST /login
- POST /register

------

## 7. 技术栈（建议固定）

后端：

- Spring Boot
- MySQL
- Redis

前端：

- Vue3 + Element Plus

部署：

- Docker

------

## 8. MVP 开发顺序（强烈建议照做）

Day 1：项目初始化 + 登录
Day 2：卡片 CRUD
Day 3：复习接口（不带 AI）
Day 4：Redis 今日队列
Day 5：前端页面
Day 6：AI 出题接入
Day 7：Docker 部署

------

## 9. 面试包装点（后期加分）

可以扩展：

- 布隆过滤器防重复题
- Redis 缓存热点卡片
- MQ 异步写日志
- 限流防刷
- Elasticsearch 搜索卡片

------

## 结论

这是一个标准「中小型 SaaS + AI 应用 + 学习系统」项目。

可以直接作为：

- 简历项目
- 面试项目讲解
- 作品集

下一步建议：先把 Card + Review 做出来，不要先碰 AI。