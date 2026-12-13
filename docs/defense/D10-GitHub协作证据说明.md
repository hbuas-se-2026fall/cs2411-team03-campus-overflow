# GitHub 协作证据说明

> **数据来源**：GitHub REST API 实时导出，导出时间 2026-12-13。
> **仓库**：https://github.com/hbuas-se-2026fall/cs2411-team03-campus-overflow（hbuas-se-2026fall/cs2411-team03-campus-overflow，公开）。
> **口径**：提交数为 GitHub Insights 口径（含合并提交）；PR、评审、Issue 以 REST API 返回为准；每个数字均可按附录命令复现。

## 1 仓库基本信息

![仓库基本信息](evidence/fig-repo.png)

| 项目 | 内容 |
| --- | --- |
| 仓库全称 | hbuas-se-2026fall/cs2411-team03-campus-overflow |
| 仓库地址 | https://github.com/hbuas-se-2026fall/cs2411-team03-campus-overflow |
| 可见性 | 公开（public） |
| 默认分支 | main |
| 创建时间 | 2026-10-27 |
| 最近推送 | 2026-12-09 |
| 话题标签 | ddd、docker-compose、event-driven、github-actions、java-21、junit5、mysql、playwright、react、redis、spring-boot、typescript |
| 交付标签 | v1.0.2、v1.0.1、v1.0.0、v1.0-final、v0.9.0、v0.3.0、v0.2.0、v0.1.0 |

## 2 成员与贡献

![各成员提交与 PR 贡献](evidence/fig-contributors.png)

| GitHub 账号 | 学号 | 姓名 | Scrum 角色 | 提交数 | 合并 PR 数 |
| --- | --- | --- | --- | --- | --- |
| zhaojeak | 2024117104 | 赵金爽 | PO 兼 QA | 85 | 20 |
| Arthur20060209 | 2024117165 | 梁增铸 | 开发者 | 14 | 5 |
| Sherpherd-W | 2024117339 | 王乐 | Scrum Master | 12 | 7 |
| Can0401 | 2024117168 | 靳炜博 | 开发者 | 7 | 3 |

说明：提交数受初始骨架、构建配置、文档等集中提交影响，行数不能单独作为个人贡献依据；个人技术贡献以 PR 归属、Issue 认领与 Code Review 记录为准。

## 3 提交活动分布

![提交活动分布](evidence/fig-commit-timeline.png)

项目于 2026-10-27 创建，提交集中在各 Sprint 迭代周期内，按周持续推进，不存在期末集中突击的情况。

## 4 分支模型与保护规则

采用 GitHub Flow：`main` 为发布分支，`develop` 为集成分支，功能修复/文档使用短生命周期分支（`feature/*`、`fix/*`、`docs/*`），一个 Issue 一个分支，改动全部走 PR 合并，禁止向受保护分支直推。

| 分支 | 是否保护 | 最少 Approve | 管理员强制 | 禁止强推 |
| --- | --- | --- | --- | --- |
| develop | 是 | 1 | 是 | 是 |
| main | 是 | 1 | 是 | 是 |

## 5 Pull Request 与 Code Review

![Code Review 评审结论分布](evidence/fig-review.png)

- **PR 总数**：36（已合并 35，待合并 1，未合并 0）。
- **评审记录**：APPROVED 29 条，DISMISSED 3 条；获至少 1 个 Approve 的 PR 共 26 个。
- **合并效率**：平均合并耗时 22.3 小时，最长 142.7 小时。

### 5.1 按作者统计

| GitHub 账号 | 姓名 | 提交 PR 数 | 已合并 PR 数 |
| --- | --- | --- | --- |
| zhaojeak | 赵金爽 | 21 | 20 |
| Arthur20060209 | 梁增铸 | 5 | 5 |
| Sherpherd-W | 王乐 | 7 | 7 |
| Can0401 | 靳炜博 | 3 | 3 |

### 5.2 评审规则执行情况

Sprint 3 起团队执行「每个 PR 至少 1 个 Approve 才能合并」，对应规则落地后的 PR 全部满足。Sprint 0–2 早期的 9 个 PR（#69–#81）在评审规则落地前合并，无评审记录，作为过程改进事实保留，不补造评审时间戳。

### 5.3 PR 全量清单

| # | 作者 | 状态 | Approve | 标题 |
| --- | --- | --- | --- | --- |
| 69 | zhaojeak（赵金爽） | 已合并 | — | docs(s0): 补 T0-05 架构笔记 + T0-08 冒烟脚本 |
| 70 | zhaojeak（赵金爽） | 已合并 | — | docs(s2): ADR-010 初始悬赏积分 + PB-23 徽章 Gherkin |
| 71 | zhaojeak（赵金爽） | 已合并 | — | feat(s2): Reputation 领域规则 + 事件处理 + 对账 |
| 72 | Arthur20060209（梁增铸） | 已合并 | — | Lab3: Reputation 领域层/排行榜服务 + 前端悬赏对话框/声誉主页/排行榜周期 |
| 75 | Can0401（靳炜博） | 已合并 | — | feat(rep): 实现 Bounty 状态机 open/award/close/isDue/ensureOpen (#73) |
| 76 | Can0401（靳炜博） | 已合并 | — | feat(rep): 实现 BountyService 悬赏用例 open/latest/settleOnAccept/expireDue/closeAndRefund (#74) |
| 79 | zhaojeak（赵金爽） | 已合并 | — | feat(s2): Sprint 2 剩余任务（T2-09/11/12/14 + 5 项） |
| 80 | zhaojeak（赵金爽） | 已合并 | — | release(s2): Sprint 2 develop 合并到 main（v0.3.0） |
| 81 | zhaojeak（赵金爽） | 已合并 | — | docs(s0-s2): 补事件清单与 Sprint 0/1/2 记录 |
| 82 | zhaojeak（赵金爽） | 已合并 | ✓ | feat(discovery): 实现 Sprint 3 通知与搜索推荐（T3-01/02/03/06/08） |
| 83 | zhaojeak（赵金爽） | 已合并 | ✓ | docs(s3): Sprint 3 进行中记录与 DIS 错误码 |
| 84 | Sherpherd-W（王乐） | 已合并 | ✓ | feat(discovery): 实现搜索与相关问题查询 + 收紧 S3 质量门禁（T3-05/T3-09/T3-10） |
| 85 | Can0401（靳炜博） | 已合并 | ✓ | feat(discovery): 实现搜索索引投影（T3-04） |
| 86 | Arthur20060209（梁增铸） | 已合并 | ✓ | feat: 通知服务用例与前端通知中心、搜索筛选（T3-07/T3-11） |
| 87 | zhaojeak（赵金爽） | 已合并 | ✓ | feat(demo): 补齐悬赏结算场景并加 demo profile 验收测试（#44） |
| 88 | zhaojeak（赵金爽） | 已合并 | ✓ | feat(deploy): 一键部署门禁与 v1.0.0 发布说明（#52） |
| 89 | Arthur20060209（梁增铸） | 已合并 | ✓ | feat(frontend): Markdown 渲染与代码高亮（#48） |
| 90 | Sherpherd-W（王乐） | 已合并 | ✓ | feat(deploy): Grafana 面板自动 provisioning（#50） |
| 91 | Arthur20060209（梁增铸） | 已合并 | ✓ | feat(frontend): 管理页认证学生与创建教职工（#53） |
| 92 | Arthur20060209（梁增铸） | 已合并 | ✓ | feat(discovery): 通知红点 SSE 实时刷新（#49） |
| 93 | zhaojeak（赵金爽） | 已合并 | ✓ | fix(deploy): 修正后端镜像 jar 路径，使一键部署真正可用 |
| 94 | Sherpherd-W（王乐） | 已合并 | ✓ | docs: ADR-011 与用户手册（T4-07） |
| 95 | Sherpherd-W（王乐） | 已合并 | ✓ | test(perf): 问题列表与详情压测报告（#51） |
| 97 | Sherpherd-W（王乐） | 已合并 | ✓ | docs(perf): Sprint 4 压测实测数据回填（列表 1950 RPS / 详情 P95 99.8ms） |
| 98 | Sherpherd-W（王乐） | 已合并 | ✓ | fix(metrics): 开启 percentile histogram，让详情页 P95 面板真正有数据 |
| 99 | Sherpherd-W（王乐） | 已合并 | ✓ | fix(bootstrap): 播种期暂停发件箱中继，消除启动竞态死锁 |
| 100 | zhaojeak（赵金爽） | 已合并 | ✓ | feat(identity): 个人资料编辑 + 管理员禁用账号（PB-41 #47 / PB-40 #46） |
| 101 | zhaojeak（赵金爽） | 已合并 | ✓ | docs(lab): 补齐 Lab2/Lab3/Lab4 提交物（故事地图图、上下文映射图、聚合清单、Postman 集合） |
| 102 | zhaojeak（赵金爽） | 已合并 | ✓ | docs(final): 补齐 9.4 剩余交付物（领域模型 / Sprint 4 / 燃尽图 / 覆盖率报告 / 答辩文稿） |
| 103 | zhaojeak（赵金爽） | 已合并 | ✓ | chore: 同步 develop 到 main（48 个提交） |
| 104 | zhaojeak（赵金爽） | 已合并 | ✓ | chore: 把 develop 再同步到 main（补 #102 合入后的差异） |
| 105 | zhaojeak（赵金爽） | 已合并 | ✓ | docs: 版本收尾到 v1.0.2（README 与 Sprint 4 版本列表） |
| 106 | zhaojeak（赵金爽） | 已合并 | ✓ | docs(defense): 补齐 D1-D8 答辩材料与 docs/design 设计文档 |
| 107 | zhaojeak（赵金爽） | 已合并 | ✓ | docs(D2): 按模板补封面信息表与 6 列团队成员表 |
| 108 | zhaojeak（赵金爽） | 已合并 | ✓ | docs(D2): 封面指导教师填入胡春阳 |
| 109 | zhaojeak（赵金爽） | 待合并 | — | docs(final): 用最新 14 页演示文稿替换旧版，补交付说明 |

## 6 Issue 与里程碑

![各里程碑已关闭 Issue 数](evidence/fig-milestones.png)

- **Issue 总数**：73，已关闭 73，未关闭 0。
- **里程碑**：5 个 Sprint 里程碑全部关闭。

| 里程碑 | 状态 | 已关闭 Issue |
| --- | --- | --- |
| Sprint 0 | closed | 5 |
| Sprint 1 | closed | 15 |
| Sprint 2 | closed | 15 |
| Sprint 3 | closed | 9 |
| Sprint 4 | closed | 8 |

另有 21 个 Issue 为文档、构建 chore 与问题追踪类，未挂 Sprint 里程碑，已一并关闭。

## 7 持续集成（GitHub Actions）

![GitHub Actions 运行结论](evidence/fig-ci.png)

- **全部流水线**：共 80 次运行，成功 63 次，失败 17 次。
- **正式 CI（workflow: CI）**：70 次，成功 57 次，失败 13 次。失败全部集中在 Sprint 2–3 开发期（2026-11-12 至 2026-11-21），修复后重跑通过；**2026-11-25 起最近 25 次正式 CI 全部成功**（失败 0 次）。
- **临时压测/演示流水线**（PERF-SCRATCH、LOCK-DEMO 等）：10 次，成功 6 次，失败 4 次；这类流水线用于临时压测与锁行为演示，跑完即删分支，不作为交付质量门禁。

## 8 版本标签与发布

![版本标签与发布时间线](evidence/fig-release.png)

| 标签 | 发布日期 | 说明 |
| --- | --- | --- |
| v0.2.0 | 2026-11-05 | v0.2.0 - Sprint 1 验收（问答核心） |
| v0.1.0 | 2026-11-05 | v0.1.0 - Sprint 0 验收（基础设施就绪） |
| v0.3.0 | 2026-11-12 | v0.3.0 - Sprint 2 验收（声誉与激励） |
| v1.0.0 | 2026-11-19 | v1.0.0 · CampusOverflow 校园技术问答社区 |
| v0.9.0 | 2026-11-19 | v0.9.0 — Sprint 3 内容发现与端到端贯通 |
| v1.0.1 | 2026-11-25 | v1.0.1 — 启动期死锁、P95 面板与压测数据修正 |
| v1.0.2 | 2026-11-26 | v1.0.2 收尾版 |
| v1.0-final | 2026-12-09 | v1.0-final · 答辩交付版 |

答辩交付版本对应标签 **v1.0-final**，代码与答辩材料以该标签为准。

## 附录：复现命令

```bash
# 每人提交数（不含合并提交）
git shortlog -sn --all --no-merges

# 已合并 PR 按作者统计
gh pr list --state merged --limit 500 --json author --jq '.[].author.login' | sort | uniq -c

# REST API：PR / 评审 / Issue / 里程碑 / 运行记录
# curl -H "Authorization: Bearer <token>" \
#   https://api.github.com/repos/hbuas-se-2026fall/cs2411-team03-campus-overflow/pulls
```
