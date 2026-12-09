# D5 Git 协作报告

> 统计口径：组织仓库 `hbuas-se-2026fall/cs2411-team03-campus-overflow`，导出时间 2026-12-09。
> 数据来源：`git log --all`、GitHub REST API（pulls / reviews / issues / milestones）。文中每个数字都可按附录命令复现。

## 1. 分支模型

```
main            受保护，只接受来自 develop 的发布 PR
└── develop     集成分支，功能 PR 合到这里
    └── feature/* 、docs/* 、fix/*    短生命周期分支，按 Issue 编号命名
```

规则：

- 一个 Issue 一个分支，分支名与 Issue 编号对应（如 `feature/s3-demo-dataset`）。
- 功能分支只能合到 `develop`，`develop` 稳定后由 PO 发起 release PR 合到 `main` 并打标签。
- `main` 上禁止直接推送，全部改动走 PR。

## 2. 提交统计

| 成员（GitHub） | 非合并提交 | 新增行 | 删除行 | 首次提交 | 末次提交 |
| --- | --- | --- | --- | --- | --- |
| zhaojeak（赵金爽，PO/QA） | 35 | 18 271 | 345 | 2026-10-22 | 2026-12-09 |
| Arthur20060209（梁增铸） | 13 | 4 871 | 170 | 2026-10-24 | 2026-11-19 |
| Sherpherd-W（王乐） | 12 | 1 565 | 96 | 2026-10-25 | 2026-11-21 |
| Can0401（靳炜博） | 7 | 1 671 | 166 | 2026-10-25 | 2026-11-18 |
| **合计** | **67** | **26 378** | **777** | 2026-10-22 | 2026-12-09 |

全部分支（含合并提交）共 **113** 次提交。改动集中在后端 Java（319 个文件）、文档（82）、构建配置（34）、前端组件（28）。

> 说明：`zhaojeak` 行数偏高，因为初始骨架、Flyway 迁移、CI 配置与答辩材料都在这条线上；判个人贡献时以 PR 与 Issue 归属为准，不能只看行数。

## 3. Pull Request 与评审

| 指标 | 数值 |
| --- | --- |
| PR 总数 | 32 |
| 已合并 | 32（100%） |
| 按作者 | zhaojeak 17、Sherpherd-W 7、Arthur20060209 5、Can0401 3 |
| 评审记录 | 28 条（APPROVED 26、DISMISSED 2） |
| 有 ≥1 个 Approve 的 PR | 23 |
| 平均合并耗时 | 24.3 小时（最快 0 小时，最慢 142.7 小时） |

评审人分布：

| 评审人 | 评审次数 | 其中 APPROVED |
| --- | --- | --- |
| zhaojeak | 12 | 10 |
| Sherpherd-W | 8 | 8 |
| Arthur20060209 | 5 | 5 |
| Can0401 | 3 | 3 |

### 关于 Approve 规则的真实执行情况

Sprint 3 起团队执行**「每个 PR 至少 1 个 Approve 才能合并」**，对应 PR #82 及之后的 23 个 PR，**全部满足**（23/23）。

Sprint 0–2 早期的 9 个 PR（#69、#70、#71、#72、#75、#76、#79、#80、#81）在规则落地前合并，评审记录为空。这部分作为过程改进的事实保留在本报告里，不补造评审时间戳。

## 4. Issue 与里程碑

| 里程碑 | 状态 | Issue 数 | 已关闭 |
| --- | --- | --- | --- |
| Sprint 0 | closed | 5 | 5 |
| Sprint 1 | closed | 15 | 15 |
| Sprint 2 | closed | 15 | 15 |
| Sprint 3 | closed | 9 | 9 |
| Sprint 4 | closed | 8 | 8 |

仓库累计 Issue **68 个，全部关闭**（68/68）。

## 5. 版本标签

| 标签 | 含义 |
| --- | --- |
| v0.1.0 | Sprint 1 行走骨架 |
| v0.2.0 | Sprint 2 问答主链路 |
| v0.3.0 | Sprint 3 Reputation + Discovery |
| v0.9.0 | 功能冻结候选 |
| v1.0.0 | 正式发布 |
| v1.0.1 / v1.0.2 | 发布后修复与文档收尾 |

## 6. 过程改进（两条，来自实际踩坑）

1. **PR 模板缺「验收标准勾选」导致评审空转**（Sprint 1）：评审人只看代码不看验收条件，出现过「CI 绿但接口返回字段缺失」。改进：PR 描述强制引用 Issue 的 GWT，评审时逐条勾选；从 Sprint 2 起 PR 描述统一带「验收标准」小节。
2. **发布 PR 与环境配置冲突**（Sprint 4，PR #95 前后）：`deploy/.env.example` 与本地 `.env` 不一致，导致一键启动时后端连不上库。改进：`docker-compose.yml` 提到仓库根目录、`.env` 由根目录统一读取，并在 ADR-011 固化「一键部署门禁」。

## 7. 附录：复现命令

```powershell
# 提交与作者
git shortlog -sn --all --no-merges
git log --all --no-merges --author=<login> --numstat --format=""

# PR / 评审 / Issue / 里程碑（需 GitHub token）
curl -s -H "Authorization: Bearer $env:GITHUB_TOKEN" `
  "https://api.github.com/repos/hbuas-se-2026fall/cs2411-team03-campus-overflow/pulls?state=all&per_page=100"
```

## 8. 附录：PR 全量清单

见 [D5-PR清单.md](D5-PR清单.md)（由脚本按 API 数据生成，含编号、标题、作者、合并时间、Approve 数）。
