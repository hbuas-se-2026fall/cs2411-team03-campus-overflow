# 架构说明

## 1. 总体形态

CampusOverflow 采用**模块化单体（Modular Monolith）**：一个 Spring Boot 应用（`co-bootstrap`），按 DDD 限界上下文拆成 Maven 多模块，不引入微服务与消息总线。这样在课程项目的规模下避免了分布式事务与运维成本，同时用模块边界和依赖规则保住「以后要拆能拆」的余地（ADR-001）。

每个上下文固定五层，包名严格隔离，跨上下文只能依赖对方的 `-api` 模块：

```
co-qa/
├── co-qa-api            对外暴露的查询接口（QaQueryApi）
├── co-qa-application    应用服务、事务边界、DTO 编排
├── co-qa-domain         聚合根、实体、值对象、领域事件、不变量
├── co-qa-infrastructure JPA 仓储、Flyway 迁移
└── co-qa-interfaces     REST 控制器、请求/响应模型、错误码翻译
```

## 2. 上下文与模块

| 上下文 | 模块 | 职责 | 独立迁移目录 |
| --- | --- | --- | --- |
| Identity | `co-identity` | 注册/登录、服务端会话、角色、课程成员 | `co-identity-infrastructure/src/main/resources/db/migration` |
| QA | `co-qa` | 问题、回答、投票、采纳、评论、标签 | `co-qa-infrastructure/.../db/migration` |
| Reputation | `co-reputation` | 声誉账本、徽章、悬赏、排行榜 | `co-reputation-infrastructure/.../db/migration` |
| Discovery | `co-discovery` | 搜索投影、相关问题、通知中心 | `co-discovery-infrastructure/.../db/migration` |
| Shared Kernel | `co-shared-kernel` | Actor、错误码、公共基类、时间与分页约定 | 无表 |
| 组装层 | `co-bootstrap` | 启动、安全配置、发件箱中继、demo 种子数据 | `src/main/resources/db/migration/platform` |

```mermaid
flowchart LR
    Browser[浏览器<br/>SESSION Cookie + X-XSRF-TOKEN]
    Nginx[Nginx<br/>静态资源 + /api 反代]

    subgraph App[co-bootstrap 单体应用]
        direction TB
        SEC[Spring Security<br/>会话 + CSRF]
        ID[Identity<br/>用户/角色/课程]
        QA[QA<br/>问题/回答/投票/采纳/评论/标签]
        REP[Reputation<br/>账本/徽章/悬赏/排行]
        DIS[Discovery<br/>搜索/推荐/通知]
        OUT[Outbox Relay<br/>事务性发件箱]
        SK[Shared Kernel<br/>Actor/错误码]
    end

    DB[(MySQL 8<br/>按上下文分表)]
    CACHE[(Redis 7<br/>Session + 视图计数)]
    PROM[Prometheus / Grafana]

    Browser --> Nginx --> SEC
    SEC --> ID
    SEC --> QA
    SEC --> REP
    SEC --> DIS
    ID --> DB
    QA --> DB
    REP --> DB
    DIS --> DB
    QA -.领域事件.-> OUT
    REP -.订阅.-> OUT
    DIS -.订阅.-> OUT
    OUT --> DB
    SEC --> CACHE
    QA --> CACHE
    App --> PROM
```

## 3. 请求链路

```
浏览器
  → Cookie(SESSION) + X-XSRF-TOKEN（双提交，值取自 Cookie 而不是 /auth/csrf 响应体）
  → Spring Security 过滤器链（AuthenticationManager + 登录失败限流）
  → ActorAware（当前用户上下文）
  → Controller（interfaces 层，参数校验 + 权限判定的入口）
  → ApplicationService（事务边界，DTO 编排，调用领域对象）
  → Domain（聚合根不变量、领域事件）
  → Infrastructure（JPA 仓储 / 投影查询）
```

写操作在同一个本地事务里既落业务表、又落 `outbox_event`；`OutboxRelay` 轮询发件箱后投递给 Reputation/Discovery 的 `@EventListener`，失败重试上限 10 次（ADR-002）。这条链路让「采纳回答要加声誉分、发通知」不依赖跨上下文数据库事务，也不怕进程在中间挂掉。

## 4. 关键技术选型

| 关注点 | 选型 | 理由 | 记录 |
| --- | --- | --- | --- |
| 运行时 | Java 21 + Spring Boot 3.4.5 | 虚拟线程可用；课程环境统一 JDK | — |
| 认证 | Spring Session + Redis + HttpOnly Cookie | 服务端可即时失效，不承担 JWT 撤销难题 | ADR-003 |
| 数据一致性 | 事务性发件箱 + 幂等消费（`processed_event`） | 单库内做强一致，跨上下文最终一致 | ADR-002 |
| 持久化 | JPA（`open-in-view=false`）+ Flyway | 事务边界只在 application 层；表结构只由迁移管理 | ADR-008 |
| 全文检索 | MySQL ngram 全文索引 | 不额外引入 ES，课程数据量足够 | ADR-005 |
| 前端 | Vite 5 + React 18 + TypeScript | 构建快；`/api` 同源代理让 Cookie/CSRF 生效 | — |
| 部署 | Docker Compose（MySQL/Redis/后端/Nginx） | 一条命令起全栈，答辩现场可复现 | ADR-011 |
| 可观测 | Actuator + Micrometer + Prometheus + Grafana | P95 面板需要 histogram bucket，已在 ADR-012 固化 | ADR-012 |

## 5. 与初始版本的集成方式（模板 4.2）

初始版本（Sprint 0 行走骨架）只有 Identity 参考实现与两个空监听器。后续四个 Sprint 的集成方式是**只增不改**：

1. 新上下文按同一五层骨架新增模块，父 `pom.xml` 登记依赖，禁止反向依赖；
2. 跨上下文协作只新增 `-api` 查询接口与领域事件，不改动对方 domain；
3. 表结构只通过各自迁移目录增量添加，已发布的迁移脚本不回改；
4. 前端按页面路由增量接入，公共组件（Markdown 渲染、投票框）先抽组件再复用。

这条规则的实际收益：Sprint 3 引入 Reputation 时，QA 模块只增加了 `QuestionAcceptedEvent` 的发布与 `QaQueryApi` 的一个方法，没有改动任何已有聚合。

## 6. 已知边界

- 单体部署，横向扩展只能整体扩容；会话在 Redis，多实例可共享，但发件箱中继需要有单实例语义（当前用 `OutboxRelayGate` 控制）。
- 搜索是数据库全文索引，分词质量受 `ngram_token_size` 限制，不适合做语义检索。
- 通知推送用 SSE 长连接 + 30 秒轮询兜底，断线期间的通知靠轮询补齐，不做离线推送。
