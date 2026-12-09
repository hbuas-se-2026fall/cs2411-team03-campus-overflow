# ER 图与表结构

## 1. 主表关系（Mermaid）

```mermaid
erDiagram
    ID_USER ||--o{ QA_QUESTION : "提问"
    ID_USER ||--o{ QA_ANSWER : "回答"
    ID_USER ||--o| REP_ACCOUNT : "声誉账户"
    ID_USER ||--o{ REP_LEDGER : "积分流水"
    ID_USER ||--o{ REP_BADGE : "获得徽章"
    ID_COURSE ||--o{ QA_QUESTION : "归属课程"
    ID_COURSE ||--o{ ID_COURSE_MEMBER : "课程成员"
    ID_USER ||--o{ ID_COURSE_MEMBER : "参加课程"

    QA_QUESTION ||--o{ QA_ANSWER : "回答"
    QA_QUESTION ||--o{ QA_COMMENT : "评论"
    QA_QUESTION ||--o{ QA_VOTE : "投票"
    QA_QUESTION ||--o{ QA_QUESTION_TAG : "打标签"
    QA_TAG ||--o{ QA_QUESTION_TAG : "被使用"
    QA_ANSWER ||--o{ QA_COMMENT : "评论"
    QA_QUESTION ||--o| REP_BOUNTY : "悬赏"
    REP_BOUNTY ||--o| QA_ANSWER : "赏给"

    QA_QUESTION ||--o| DIS_SEARCH_DOC : "搜索投影"
    ID_USER ||--o{ DIS_NOTIFICATION : "接收通知"
    OUTBOX_EVENT ||--o{ REP_LEDGER : "产生流水"
    OUTBOX_EVENT ||--o{ DIS_NOTIFICATION : "产生通知"

    ID_USER {
        bigint id PK
        varchar username UK
        varchar display_name UK
        varchar email_cipher "AES-256-GCM"
        varchar email_hash UK "查询用哈希"
        varchar password_hash
        varchar role "STUDENT/TEACHER/TA/ADMIN"
        varchar status
        tinyint verified
        bigint version "乐观锁"
    }
    QA_QUESTION {
        bigint id PK
        bigint author_id "逻辑外键 id_user"
        bigint course_id "逻辑外键 id_course"
        varchar title
        mediumtext body
        bigint accepted_answer_id
        int score
        int answer_count
        int view_count
        datetime deleted_at "软删除"
        bigint version
    }
    QA_ANSWER {
        bigint id PK
        bigint question_id
        bigint author_id
        mediumtext body
        int score
        bigint endorsed_by "教师认证人"
        datetime deleted_at
    }
    QA_VOTE {
        bigint id PK
        bigint voter_id
        varchar target_type "QUESTION/ANSWER"
        bigint target_id
        int value "-1/0/1"
    }
    REP_ACCOUNT {
        bigint user_id PK
        int reputation
        int available_points
        int frozen_points
    }
    REP_LEDGER {
        bigint id PK
        bigint user_id
        varchar event_id "幂等键"
        varchar reason
        int delta
    }
    REP_BOUNTY {
        bigint id PK
        bigint question_id
        bigint sponsor_id
        int points
        varchar status "OPEN/AWARDED/EXPIRED"
        bigint winner_id
        bigint answer_id
    }
    DIS_NOTIFICATION {
        bigint id PK
        bigint recipient_id
        varchar type
        varchar source_event_id "幂等键"
        tinyint is_read
    }
    OUTBOX_EVENT {
        bigint id PK
        varchar event_id UK
        varchar event_type
        mediumtext payload
        datetime published_at
        int attempts
        datetime locked_until
    }
```

## 2. 表清单（按上下文分组）

### Identity（`co-identity-infrastructure/db/migration`）

| 表 | 行数（演示库） | 关键约束 |
| --- | --- | --- |
| `id_user` | 6 | `username`、`display_name`、`email_hash` 唯一；`email_cipher` 存密文，`email_hash` 用于等值查询；`version` 乐观锁 |
| `id_course` | 1 | `code` + `term` 建索引；`teacher_id` 逻辑指向 `id_user` |
| `id_course_member` | 5 | `(course_id, user_id)` 唯一，`role` 区分学生/助教 |

### QA（`co-qa-infrastructure/db/migration`）

| 表 | 行数 | 关键约束 |
| --- | --- | --- |
| `qa_question` | 20 | `title` 150 字符；`body` 全文索引（ngram）；`deleted_at` 软删除；`answer_count`/`score` 冗余计数 |
| `qa_answer` | 5 | `question_id` + `author_id` 索引；`endorsed_by` 记录教师认证人 |
| `qa_vote` | 7 | `(target_type, target_id, voter_id)` 唯一，重复投票是「改票」不是新增 |
| `qa_comment` | 2 | 统一 `target_type` + `target_id` 定位，`question_id` 便于按题聚合 |
| `qa_tag` / `qa_question_tag` | 29 / — | `qa_tag.question_count` 由事件维护，热门标签直接读它；关联行数随问题数增长 |

### Reputation（`co-reputation-infrastructure/db/migration`）

| 表 | 行数 | 关键约束 |
| --- | --- | --- |
| `rep_account` | 6 | `user_id` 主键；`available_points` + `frozen_points` 分离，悬赏冻结不动声誉总值 |
| `rep_ledger` | — | `event_id` 幂等：同一事件重复投递不会重复加分；`reason` 枚举；行数随事件增长 |
| `rep_badge` | 6 | `(user_id, badge_code)` 唯一 |
| `rep_bounty` | 1 | `status` 状态机 `OPEN → AWARDED / EXPIRED`；`answer_id` + `winner_id` 记录归属 |

### Discovery（`co-discovery-infrastructure/db/migration`）

| 表 | 行数 | 关键约束 |
| --- | --- | --- |
| `dis_search_doc` | — | 一题一行投影（初始化时 20 行），含 `score`/`answer_count`/`accepted`/`bounty_open`，搜索无需回表 QA |
| `dis_question_tag` | — | 投影侧标签，与 `qa_question_tag` 由事件同步 |
| `dis_notification` | 16 | `source_event_id` 幂等，避免重复通知 |

### Platform / 基础设施（`co-bootstrap/.../db/migration/platform`）

| 表 | 行数 | 关键约束 |
| --- | --- | --- |
| `outbox_event` | — | `event_id` 唯一；`attempts`、`locked_until`、`locked_by` 支持多实例抢占与重试上限 |
| `processed_event` | — | `(event_id, consumer)` 主键，消费端幂等 |
| `audit_log` | — | 管理操作审计，`actor_id` + `action` 索引 |

> 行数取自答辩演示库（`demo` profile，2026-12-09 实跑）。`outbox_event`、`processed_event`、`audit_log` 随运行增长，不列固定值。

## 3. 设计约定

- **不建外键约束**（实测 0 个 FOREIGN KEY）：各上下文独立迁移目录，跨上下文只做逻辑引用，靠应用层校验与事件同步保证一致性；这样单上下文的表可以整体迁移或重建，不会被外键锁死。
- **软删除统一用 `deleted_at`**（ADR-006）：查询投影带 `deleted` 标志，物理清理由定时任务处理。
- **并发写用乐观锁 `version`**（问题、回答、账户、悬赏）：冲突时返回 409，由前端提示重试，不用悲观锁长事务。
- **积分与声誉分离**：`reputation` 只增（历史累计），`available_points` 用于悬赏扣减，避免「发了悬赏等级掉下去」。
- **索引优先于 JOIN**：`dis_search_doc` 把搜索需要的字段全部冗余进来，列表页与搜索页都不跨上下文 JOIN（`dis_search_doc` 6 个索引是全部表里最多的）。
