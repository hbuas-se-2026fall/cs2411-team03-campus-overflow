# D3 敏捷证据包

本目录是答辩材料 D3 要求的「敏捷过程证据」，全部来自仓库内实际维护的文档，按规范重排，不重新编写。

| 文件 | 内容 | 源文件 |
| --- | --- | --- |
| [product-backlog.md](product-backlog.md) | 产品待办列表（PBI 编号、优先级、估算、验收标准入口） | `docs/backlog/product-backlog.md` |
| [story-map.md](story-map.md) | 用户故事地图（按角色与活动分层） | `docs/backlog/story-map.md` |
| [story-map.png](story-map.png) | 故事地图图片版 | `docs/backlog/story-map.png` |
| [sprint-1.md](sprint-1.md) | Sprint 1 目标、承诺、完成情况、回顾结论 | `docs/scrum/sprint-1.md` |
| [sprint-2.md](sprint-2.md) | Sprint 2 同上 | `docs/scrum/sprint-2.md` |
| [sprint-3.md](sprint-3.md) | Sprint 3 同上 | `docs/scrum/sprint-3.md` |
| [sprint-4.md](sprint-4.md) | Sprint 4 同上 | `docs/scrum/sprint-4.md` |
| [burndown/burndown.md](burndown/burndown.md) | 燃尽图说明与数据口径 | `docs/scrum/burndown.md` |
| [burndown/burndown.png](burndown/burndown.png) | 燃尽图 | `docs/scrum/burndown.png` |

## 配套材料（不重复复制，按原路径引用）

| 材料 | 路径 |
| --- | --- |
| 验收标准（GWT 全量） | `docs/backlog/acceptance-criteria.md` |
| 看板数据（CSV，可直接导入表格） | `docs/backlog/backlog.csv` |
| Sprint 0 启动记录 | `docs/scrum/sprint-0.md` |
| Sprint 1 看板跟踪 | `docs/team/sprint1-board-tracking.md` |
| Issue / PR / 里程碑在线证据 | `https://github.com/hbuas-se-2026fall/cs2411-team03-campus-overflow` |

## 证据链说明

1. **计划 → 承诺**：`product-backlog.md` 的 PBI 进入 Sprint 前，在 `sprint-N.md` 里登记承诺条目与估算。
2. **执行 → 可见**：看板状态变化对应 GitHub Issue 的 `open/closed` 与 Project 看板列，Issue 编号在 sprint 记录里逐条列出。
3. **结果 → 可核**：每个 Sprint 结束时 `sprint-N.md` 记录「完成 / 未完成 / 顺延」，与里程碑 `Sprint N` 的 closed 数一致（Sprint 0–4 分别为 5/15/15/9/8，共 68 个 Issue 全部关闭）。
4. **改进 → 落地**：每个 Sprint 的回顾结论都对应一条可验证的改动（PR 模板加验收标准、compose 提到根目录等），在 `D5-Git协作报告.md` 第 6 节有对应记录。
