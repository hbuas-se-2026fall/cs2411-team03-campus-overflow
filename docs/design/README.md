# 设计文档（docs/design）

答辩材料规范要求 `docs/design/` 收拢「架构图、ER 图、ADR、接口文档」。本目录只放**入口与新增图示**，已有的详细文档沿用原路径，避免两份内容各自演化。

| 材料 | 文件 | 说明 |
| --- | --- | --- |
| 架构说明与上下文图 | [architecture.md](architecture.md) | 模块化单体、六个上下文、请求链路；含 Mermaid 上下文图 |
| ER 图与表结构 | [er.md](er.md) | 主表关系图（Mermaid ER）、按上下文分组的表清单、索引与约束说明 |
| 接口文档 | [interfaces.md](interfaces.md) | 由运行中的 `/v3/api-docs` 导出的全量接口清单（35 个操作），含错误码约定入口 |
| 架构决策记录 | [../adr/README.md](../adr/README.md) | 12 条 ADR：模块化单体、事务性发件箱、服务端会话、声誉账本、中文全文检索、软删除、契约优先、领域与持久化分离、渐进式质量门禁、初始悬赏积分、一键部署门禁、可观测面板 provisioning |
| 领域模型细节 | [../ddd/domain-model.md](../ddd/domain-model.md) | 聚合、实体、值对象与不变量 |
| 聚合清单 | [../ddd/aggregate-inventory.md](../ddd/aggregate-inventory.md) | 每个上下文的聚合根与仓储边界 |
| 上下文映射 | [../ddd/context-map.md](../ddd/context-map.md) | 上下文之间的调用关系（另附 `context-map.png`） |
| 事件目录 | [../ddd/event-catalog.md](../ddd/event-catalog.md) | 领域事件与订阅方 |
| 统一语言 | [../ddd/ubiquitous-language.md](../ddd/ubiquitous-language.md) | 术语表 |
| 接口调试集合 | [../api/campus-overflow.postman_collection.json](../api/campus-overflow.postman_collection.json) | Postman 集合，含 CSRF 双提交与登录态示例 |
| 错误码 | [../错误码.md](../错误码.md) | 统一错误码与前端提示映射 |

## 阅读顺序建议

评委按「系统怎么划分 → 数据怎么落 → 接口怎么定 → 为什么这么定」看，对应顺序是
`architecture.md` → `er.md` → `interfaces.md` → `../adr/`。

## 生成方式

- `interfaces.md` 由 `docs/defense/tools/export-openapi.ps1` 从运行中的后端导出，接口有变更时重跑即可。
- `er.md` 的 ER 图是 Mermaid 源码，GitHub 与飞书文档均可直接渲染；表清单与迁移脚本一一对应。
