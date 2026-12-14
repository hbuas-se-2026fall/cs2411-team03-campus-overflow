# D5 Git 协作报告

> 统计口径：组织仓库 `hbuas-se-2026fall/cs2411-team03-campus-overflow`，导出时间 2026-12-14。
> 数据来源：`git log --all`、GitHub REST API（pulls / reviews / issues / milestones）。文中每个数字都可按附录命令复现。
> 注：提交数、PR 数与增删行按 2026-12-14 仓库实测刷新；评审条数、评审人分布与 Issue 数沿用 2026-12-09 快照，待登录账号后复核。

## 1. 仓库基本信息

| 项目 | 内容 |
| --- | --- |
| 仓库地址 | https://github.com/hbuas-se-2026fall/cs2411-team03-campus-overflow |
| 默认分支 | main |
| 分支保护 | main、develop 受保护，禁止直推；合并须至少 1 个 Approve，CI 须通过 |
| 总提交（不含合并） | 76 |
| 含合并提交总数 | 127 |
| 合并 PR 数 | 38（100% 已合并） |
| 关闭 Issue 数 | 68（2026-12-09 快照，待复核） |
| 最终标签 | v1.0-final（答辩交付版，main HEAD 412775a） |

## 2. 分支模型

```
main            受保护，只接受来自 develop 的发布 PR
└── develop     集成分支，功能 PR 合到这里
    └── feature/* 、docs/* 、fix/*    短生命周期分支，按 Issue 编号命名
```

规则：

- 一个 Issue 一个分支，分支名与 Issue 编号对应（如 `feature/s3-demo-dataset`）。
- 功能分支只能合到 `develop`，`develop` 稳定后由 PO 发起 release PR 合到 `main` 并打标签。
- `main` 上禁止直接推送，全部改动走 PR。

## 3. 提交规范

提交信息采用约定式提交（Conventional Commits），格式为 `<类型>(<范围>): 描述`：

- 类型：`feat` 新功能、`fix` 缺陷修复、`docs` 文档、`refactor` 重构、`test` 测试、`chore` 构建/杂项、`perf` 性能优化。
- 范围：模块、层或所改 Issue 编号（如 `discovery`、`bootstrap`、`D2`）。
- 描述先写做了什么；涉及原因或取舍时在正文补充。

仓库内的真实提交示例：

- `feat(discovery): 实现 Sprint 3 通知与搜索推荐（T3-01/02/03/06/08）`
- `fix(bootstrap): 播种期暂停发件箱中继，消除启动竞态死锁`
- `docs(D2): 封面指导教师填入胡春阳`
- `test(perf): 问题列表与详情压测报告（#51）`

分支命名与 Issue 一一对应，功能/修复/文档分支分别走 `feature/*`、`fix/*`、`docs/*`；一个分支只承载一个 Issue 的改动，避免混改。

## 4. 提交统计

| 成员（GitHub） | 非合并提交 | 新增行 | 删除行 | 首次提交 | 末次提交 |
| --- | --- | --- | --- | --- | --- |
| zhaojeak（赵金爽，PO/QA） | 44 | 20 153 | 355 | 2026-10-22 | 2026-12-13 |
| Arthur20060209（梁增铸） | 13 | 4 871 | 170 | 2026-10-24 | 2026-11-19 |
| Sherpherd-W（王乐） | 12 | 1 565 | 96 | 2026-10-25 | 2026-11-21 |
| Can0401（靳炜博） | 7 | 1 671 | 166 | 2026-10-25 | 2026-11-18 |
| **合计** | **76** | **28 260** | **787** | 2026-10-22 | 2026-12-13 |

全部分支（含合并提交）共 **127** 次提交。改动集中在后端 Java（319 个文件）、文档（82）、构建配置（34）、前端组件（28）。

> 说明：`zhaojeak` 行数偏高，因为初始骨架、Flyway 迁移、CI 配置与答辩材料都在这条线上；判个人贡献时以 PR 与 Issue 归属为准，不能只看行数。

## 5. Pull Request 与 Code Review

| 指标 | 数值 |
| --- | --- |
| PR 总数 | 38 |
| 已合并 | 38（100%） |
| 按作者 | zhaojeak 23、Sherpherd-W 7、Arthur20060209 5、Can0401 3 |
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

### Code Review 示例

| PR | 作者 | 评审人 | 评审意见摘要 | 作者的修改 | 修改提交 |
| --- | --- | --- | --- | --- | --- |
| #99 fix(bootstrap): 播种期暂停发件箱中继，消除启动竞态死锁 | Sherpherd-W（王乐） | zhaojeak（赵金爽） | QA 复核：要求结构性修复而非循环重试；`runPaused` 在 finally 中恢复暂停，深度计数器保证嵌套窗口安全，多余 `resume` 响亮失败；`OutboxRelayPausedTest` 用会抛错的 JdbcTemplate 桩证明暂停期间零 SQL。结论：Approve。 | 初稿「整段播种全程暂停」被首轮 CI 打挂（声誉账户不存在）；改为播种线程在注册/认证阶段末尾主动调 `relayOnce()` 补投，新增 `OutboxRelayGate` 控制暂停深度，`relay()` 判 gate、`relayOnce()` 不受开关约束。 | 1038ee2（合并 2e97775） |
| #100 feat(identity): 个人资料编辑 + 管理员禁用账号 | zhaojeak（赵金爽） | Sherpherd-W（王乐） | 复核个人资料修改与「禁用即立即下线」两步实现：`updateProfile` 限定本人可改并复用注册格式校验；禁用先落库再经会话终止端口踢人，应用层不依赖 Redis，会话仓库不在场时由 `canLogin` 兜底；审计只记字段名、不落 PII。结论：Approve。 | `User.updateProfile` 开放本人改昵称/邮箱/学院/班级；`AdminUserService.disable` 落库后调 `SessionTerminator`；`RedisSessionTerminator` 按 principal name 删会话；新增 `PATCH /auth/me` 与账号管理页。 | 8f3e55c、8f83386（合并 53ffd18） |

## 6. Issue 与里程碑

| 里程碑 | 状态 | Issue 数 | 已关闭 |
| --- | --- | --- | --- |
| Sprint 0 | closed | 5 | 5 |
| Sprint 1 | closed | 15 | 15 |
| Sprint 2 | closed | 15 | 15 |
| Sprint 3 | closed | 9 | 9 |
| Sprint 4 | closed | 8 | 8 |

仓库累计 Issue **68 个，全部关闭**（68/68）。

## 7. 版本标签

| 标签 | 含义 |
| --- | --- |
| v0.1.0 | Sprint 1 行走骨架 |
| v0.2.0 | Sprint 2 问答主链路 |
| v0.3.0 | Sprint 3 Reputation + Discovery |
| v0.9.0 | 功能冻结候选 |
| v1.0.0 | 正式发布 |
| v1.0.1 / v1.0.2 | 发布后修复与文档收尾 |
| v1.0-final | 答辩交付版（功能冻结，main HEAD 412775a） |

## 8. 提交时间分布

下图为 GitHub Insights 提交活动分布：提交集中在各 Sprint 迭代周期内，按周持续推进，不存在期末集中突击。

![提交活动分布](evidence/fig-commit-timeline.png)

## 9. 过程改进（两条，来自实际踩坑）

1. **PR 模板缺「验收标准勾选」导致评审空转**（Sprint 1）：评审人只看代码不看验收条件，出现过「CI 绿但接口返回字段缺失」。改进：PR 描述强制引用 Issue 的 GWT，评审时逐条勾选；从 Sprint 2 起 PR 描述统一带「验收标准」小节。
2. **发布 PR 与环境配置冲突**（Sprint 4，PR #95 前后）：`deploy/.env.example` 与本地 `.env` 不一致，导致一键启动时后端连不上库。改进：`docker-compose.yml` 提到仓库根目录、`.env` 由根目录统一读取，并在 ADR-011 固化「一键部署门禁」。

## 10. 附录：复现命令

```powershell
# 提交与作者
git shortlog -sn --all --no-merges
git log --all --no-merges --author=<login> --numstat --format=""

# PR / 评审 / Issue / 里程碑（需 GitHub token）
curl -s -H "Authorization: Bearer $env:GITHUB_TOKEN" `
  "https://api.github.com/repos/hbuas-se-2026fall/cs2411-team03-campus-overflow/pulls?state=all&per_page=100"
```

## 11. 附录：PR 全量清单

见 [D5-PR清单.md](D5-PR清单.md)（由脚本按 API 数据生成，含编号、标题、作者、合并时间、Approve 数）。
