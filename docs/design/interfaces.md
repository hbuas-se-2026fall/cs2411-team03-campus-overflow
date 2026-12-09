# 接口文档

> 本文件由 `docs/defense/tools/export-openapi.ps1` 从运行中的 `/v3/api-docs` 自动导出，共 **43** 个操作。
> 交互式文档：后端启动后访问 `http://localhost:8080/swagger-ui.html`；Postman 集合见 `docs/api/campus-overflow.postman_collection.json`。

## 全局约定

- 所有接口前缀 `/api/v1`，返回 JSON；错误体为 RFC 9457 Problem Details（`type`/`title`/`status`/`detail`/`instance`）。
- 写操作必须带 `X-XSRF-TOKEN`，值取自登录后 Cookie `XSRF-TOKEN`（双提交）。
- 认证用 HttpOnly `SESSION` Cookie，不返回 token；登出即使会话失效。
- 分页参数 `page` 从 1 开始，`size` 默认 20；返回 `{items,total,page,size}`。
- 统一错误码见 `docs/错误码.md`；权限不足返回 403，未登录返回 401，乐观锁冲突返回 409。

## 标签 Tag

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/tags/popular` | 热门标签 |

## 发现 Discovery

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/questions/{questionId}/related` | 相关问题（标签 Jaccard 相似度） |
| `GET` | `/api/v1/search/questions` | 搜索与筛选问题（全文检索支持中文；sort: relevance/newest/active/hot） |

## 管理 Admin

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/admin/reputation/reconciliation` | 立即执行声誉对账（FF-8，仅管理员） |
| `GET` | `/api/v1/admin/users` | 按认证状态列出用户 |
| `POST` | `/api/v1/admin/users` | 创建教职工账号 |
| `POST` | `/api/v1/admin/users/{userId}/disable` | 禁用账号并立即下线 |
| `PUT` | `/api/v1/admin/users/{userId}/role` | 调整全局角色 |
| `POST` | `/api/v1/admin/users/{userId}/verify` | 完成校园身份认证 |
| `GET` | `/api/v1/admin/users/all` | 列出全部用户（含已禁用，供账号管理页使用） |

## 回答 Answer

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `PUT` | `/api/v1/answers/{answerId}` | 编辑回答 |
| `DELETE` | `/api/v1/answers/{answerId}` | 删除回答（软删除） |
| `POST` | `/api/v1/answers/{answerId}/endorsement` | 教师认证回答 |
| `PUT` | `/api/v1/questions/{questionId}/accepted-answer` | 采纳最佳答案（提问者或课程教师/助教） |
| `POST` | `/api/v1/questions/{questionId}/answers` | 提交回答 |

## 课程 Course

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/courses` | 课程列表（登录时附带我的课程角色） |
| `POST` | `/api/v1/courses` | 创建课程（教师/管理员） |
| `POST` | `/api/v1/courses/{courseId}/join` | 加入课程 |
| `GET` | `/api/v1/courses/{courseId}/members` | 课程成员 |
| `PUT` | `/api/v1/courses/{courseId}/members/{userId}` | 调整成员角色（如任命助教） |
| `GET` | `/api/v1/courses/mine` | 我加入的课程 |

## 排行榜 Leaderboard

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/leaderboard` | 排行榜（period: week / month / term / all） |

## 评论 Comment

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `POST` | `/api/v1/comments` | 发表评论或二级回复（支持 @昵称 提醒） |

## 认证 Auth

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/auth/csrf` | 获取 CSRF Token（同时写入 XSRF-TOKEN Cookie） |
| `POST` | `/api/v1/auth/login` | 登录（学号/工号 + 密码） |
| `GET` | `/api/v1/auth/me` | 当前登录用户 |
| `PATCH` | `/api/v1/auth/me` | 修改本人资料（昵称、邮箱、学院、班级） |
| `POST` | `/api/v1/auth/register` | 学生注册 |

## 声誉 Reputation

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/users/{userId}/reputation` | 声誉档案（声誉值、徽章；本人可见积分） |
| `GET` | `/api/v1/users/{userId}/reputation/ledger` | 声誉流水（仅本人或管理员） |

## 通知 Notification

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/notifications` | 我的通知 |
| `POST` | `/api/v1/notifications/{id}/read` | 标记已读 |
| `POST` | `/api/v1/notifications/read-all` | 全部标记已读 |
| `GET` | `/api/v1/notifications/stream` | 通知实时流（SSE）：有新通知时推送未读数 |
| `GET` | `/api/v1/notifications/unread-count` | 未读数量 |

## 投票 Vote

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `PUT` | `/api/v1/votes` | 投票（value: 1 赞成，-1 反对，0 撤销）——幂等 PUT |

## 问题 Question

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/questions` | 问题列表（最新优先，可按课程过滤） |
| `POST` | `/api/v1/questions` | 发布问题 |
| `GET` | `/api/v1/questions/{questionId}` | 问题详情（含回答、评论、我的投票与可执行操作） |
| `PUT` | `/api/v1/questions/{questionId}` | 编辑问题 |
| `DELETE` | `/api/v1/questions/{questionId}` | 删除问题（软删除） |

## 悬赏 Bounty

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/v1/questions/{questionId}/bounty` | 问题的最近一次悬赏（无悬赏返回 204） |
| `POST` | `/api/v1/questions/{questionId}/bounty` | 发起悬赏（课程教师/助教/管理员，冻结积分） |

