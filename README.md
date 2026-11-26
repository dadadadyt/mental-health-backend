# 心理健康助手 · 后端

基于 Spring Boot 3 与 Spring AI 的心理健康咨询后端：多轮对话、SSE 流式输出、JWT 鉴权、情绪日记。

前端 Vue 3 工程独立存放（ai-vue）。

## 技术栈

- Java 17、Spring Boot 3.5.15
- Spring AI 1.0.0（OpenAI 兼容协议，模型接入硅基流动 DeepSeek-V3）
- Spring Security + JWT（java-jwt）
- MyBatis-Plus 3.5.7、MySQL 8
- Maven

## 已实现

- 用户注册 / 登录，JWT 签发与过滤器鉴权
- 咨询会话创建，多轮上下文（`MessageWindowChatMemory`，保留最近 30 条）
- 流式对话接口：`Flux<ServerSentEvent>` + `text/event-stream`，`message` 帧推内容、`done` 帧收尾
- 消息落库（用户消息与 AI 回复均持久化）
- 会话列表分页、历史消息查询、删除会话（事务内连带删除消息）
- 情绪日记：提交、多条件分页查询、按情绪聚合统计、管理端分页与删除
- 统一返回结构 `Result`、参数校验、全局异常处理

## 规划中

- 知识库文章、数据看板、文件上传
- AI 自动情绪分析写回 `consultation_session.last_emotion_analysis`（字段已预留）
- 流式链路的 error 事件帧、心跳保活、跨实例的会话记忆

## 目录结构

```
src/main/java/org/example/aispingboot
├── AiService          # 对话服务、提示词、结构化输出模型
├── config             # Spring Security、JWT、ChatClient、MyBatis-Plus 分页
├── controller         # 用户、对话、情绪日记、会话
├── DTO                # command / response
├── entity             # user / consultation_session / consultation_message / emotion_diary
├── mapper             # MyBatis-Plus Mapper
├── service            # 业务层
└── util               # JWT、当前用户、统一响应

src/main/resources
├── application.yml
├── db/                # 建表脚本
└── mapper/            # 自定义 SQL（跨表 join、聚合统计）
```

## 快速开始

1. 建库并执行建表脚本

```sql
CREATE DATABASE mental_health_assistant DEFAULT CHARSET utf8mb4;
```

```bash
mysql -uroot -p mental_health_assistant < src/main/resources/db/emotion_diary.sql
```

2. 配置环境变量（不配则使用 `application.yml` 中的默认值）

```bash
DB_USERNAME=root
DB_PASSWORD=你的数据库密码
SILICONFLOW_API_KEY=你的硅基流动API Key
JWT_SECRET=自定义密钥
```

3. 启动

```bash
mvn spring-boot:run
```

服务端口 `1236`，前端通过 `/api` 代理访问。

## 主要接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/user/add` | 注册 |
| POST | `/api/user/login` | 登录，返回 token |
| GET | `/api/user/current` | 当前用户 |
| POST | `/api/psychological-chat/session/start` | 创建会话 |
| POST | `/api/psychological-chat/stream` | 流式对话（SSE，POST） |
| GET | `/api/psychological-chat/sessions` | 会话分页 |
| GET | `/api/psychological-chat/sessions/{id}/messages` | 历史消息 |
| DELETE | `/api/psychological-chat/sessions/{id}` | 删除会话 |
| GET | `/api/psychological-chat/session/{id}/emotion` | 情绪面板数据 |
| POST | `/api/emotion-diary` | 提交情绪日记 |
| GET | `/api/emotion-diary/page` | 我的日记分页（多条件） |
| GET | `/api/emotion-diary/stat` | 情绪统计 |
| DELETE | `/api/emotion-diary/{id}` | 删除自己的记录 |
| GET | `/api/emotion-diary/admin/page` | 管理端分页 |
| DELETE | `/api/emotion-diary/admin/{id}` | 管理端删除 |

除注册、登录、`/api/test` 外，其余接口都需要请求头 `token`。

管理端接口校验 token 中 `roleType == 2`，普通用户调用返回无权限。
