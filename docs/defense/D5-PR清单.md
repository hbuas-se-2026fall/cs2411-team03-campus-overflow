# D5 附录：PR 全量清单

> 数据来源：GitHub REST API（pulls），导出时间 2026-12-14。Approve 数来自每个 PR 的 reviews 接口；本轮匿名 API 限流，Approve 数与 #106–#111 时间依本地 git 提交记录还原，待登录账号复核。

| # | 标题 | 作者 | 创建 | 合并 | Approve |
| --- | --- | --- | --- | --- | --- |
| 69 | docs(s0): 补 T0-05 架构笔记 + T0-08 冒烟脚本 | zhaojeak | 11-05 03:01 | 11-05 03:01 | 0 |
| 70 | docs(s2): ADR-010 初始悬赏积分 + PB-23 徽章 Gherkin | zhaojeak | 11-05 03:31 | 11-05 03:31 | 0 |
| 71 | feat(s2): Reputation 领域规则 + 事件处理 + 对账 | zhaojeak | 11-05 03:38 | 11-05 04:09 | 0 |
| 72 | Lab3: Reputation 领域层/排行榜服务 + 前端悬赏对话框/声誉主页/排行榜周期 | Arthur20060209 | 11-10 02:26 | 11-10 12:05 | 0 |
| 75 | feat(rep): 实现 Bounty 状态机 open/award/close/isDue/ensureOpen (#73) | Can0401 | 11-10 03:29 | 11-10 12:04 | 0 |
| 76 | feat(rep): 实现 BountyService 悬赏用例 open/latest/settleOnAccept/expireDue/closeAndRefund (#74) | Can0401 | 11-10 03:29 | 11-10 12:05 | 0 |
| 79 | feat(s2): Sprint 2 剩余任务（T2-09/11/12/14 + 5 项） | zhaojeak | 11-12 08:23 | 11-12 08:23 | 0 |
| 80 | release(s2): Sprint 2 develop 合并到 main（v0.3.0） | zhaojeak | 11-12 08:25 | 11-12 08:25 | 0 |
| 81 | docs(s0-s2): 补事件清单与 Sprint 0/1/2 记录 | zhaojeak | 11-12 09:10 | 11-12 09:10 | 0 |
| 82 | feat(discovery): 实现 Sprint 3 通知与搜索推荐（T3-01/02/03/06/08） | zhaojeak | 11-18 02:03 | 11-18 02:16 | 0 |
| 83 | docs(s3): Sprint 3 进行中记录与 DIS 错误码 | zhaojeak | 11-18 02:25 | 11-19 02:07 | 0 |
| 84 | feat(discovery): 实现搜索与相关问题查询 + 收紧 S3 质量门禁（T3-05/T3-09/T3-10） | Sherpherd-W | 11-18 02:35 | 11-19 02:06 | 0 |
| 85 | feat(discovery): 实现搜索索引投影（T3-04） | Can0401 | 11-18 06:10 | 11-19 02:00 | 0 |
| 86 | feat: 通知服务用例与前端通知中心、搜索筛选（T3-07/T3-11） | Arthur20060209 | 11-18 06:18 | 11-19 02:01 | 0 |
| 87 | feat(demo): 补齐悬赏结算场景并加 demo profile 验收测试（#44） | zhaojeak | 11-19 02:17 | 11-19 02:36 | 0 |
| 88 | feat(deploy): 一键部署门禁与 v1.0.0 发布说明（#52） | zhaojeak | 11-19 02:50 | 11-19 02:59 | 0 |
| 89 | feat(frontend): Markdown 渲染与代码高亮（#48） | Arthur20060209 | 11-19 03:04 | 11-19 03:31 | 0 |
| 90 | feat(deploy): Grafana 面板自动 provisioning（#50） | Sherpherd-W | 11-19 03:06 | 11-19 03:31 | 0 |
| 91 | feat(frontend): 管理页认证学生与创建教职工（#53） | Arthur20060209 | 11-19 03:06 | 11-19 03:38 | 0 |
| 92 | feat(discovery): 通知红点 SSE 实时刷新（#49） | Arthur20060209 | 11-19 03:11 | 11-19 03:32 | 0 |
| 93 | fix(deploy): 修正后端镜像 jar 路径，使一键部署真正可用 | zhaojeak | 11-19 03:13 | 11-19 03:25 | 0 |
| 94 | docs: ADR-011 与用户手册（T4-07） | Sherpherd-W | 11-19 03:21 | 11-19 03:33 | 0 |
| 95 | test(perf): 问题列表与详情压测报告（#51） | Sherpherd-W | 11-19 03:21 | 11-19 03:35 | 0 |
| 97 | docs(perf): Sprint 4 压测实测数据回填（列表 1950 RPS / 详情 P95 99.8ms） | Sherpherd-W | 11-19 04:54 | 11-25 01:48 | 0 |
| 98 | fix(metrics): 开启 percentile histogram，让详情页 P95 面板真正有数据 | Sherpherd-W | 11-19 04:54 | 11-25 01:47 | 0 |
| 99 | fix(bootstrap): 播种期暂停发件箱中继，消除启动竞态死锁 | Sherpherd-W | 11-21 07:43 | 11-25 01:48 | 0 |
| 100 | feat(identity): 个人资料编辑 + 管理员禁用账号（PB-41 #47 / PB-40 #46） | zhaojeak | 11-25 02:07 | 11-25 02:29 | 0 |
| 101 | docs(lab): 补齐 Lab2/Lab3/Lab4 提交物（故事地图图、上下文映射图、聚合清单、Postman 集合） | zhaojeak | 11-25 03:15 | 11-25 03:21 | 0 |
| 102 | docs(final): 补齐 9.4 剩余交付物（领域模型 / Sprint 4 / 燃尽图 / 覆盖率报告 / 答辩文稿） | zhaojeak | 11-26 02:25 | 11-26 02:58 | 0 |
| 103 | chore: 同步 develop 到 main（48 个提交） | zhaojeak | 11-26 02:25 | 11-26 02:58 | 0 |
| 104 | chore: 把 develop 再同步到 main（补 #102 合入后的差异） | zhaojeak | 11-26 03:11 | 12-02 01:54 | 0 |
| 105 | docs: 版本收尾到 v1.0.2（README 与 Sprint 4 版本列表） | zhaojeak | 11-26 03:13 | 12-02 01:54 | 0 |
| 106 | docs(defense): 补齐 D1-D8 答辩材料与 docs/design 设计文档 | zhaojeak | 12-09 10:53 | 12-09 10:53 | 0 |
| 107 | docs(D2): 按模板补封面信息表与 6 列团队成员表 | zhaojeak | 12-09 11:37 | 12-09 11:37 | 0 |
| 108 | docs(D2): 封面指导教师填入胡春阳 | zhaojeak | 12-09 14:09 | 12-09 14:09 | 0 |
| 109 | docs(final): 用最新 14 页演示文稿替换旧版，补交付说明 | zhaojeak | 12-09 14:22 | 12-13 17:18 | 0 |
| 110 | docs(evidence): GitHub 协作证据图文说明（D10） | zhaojeak | 12-13 17:18 | 12-13 17:18 | 0 |
| 111 | docs(demo): 同步演示种子问题数为 20 | zhaojeak | 12-13 17:37 | 12-13 17:37 | 0 |
