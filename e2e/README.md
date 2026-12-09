# E2E 端到端冒烟测试

一条命令跑通「登录 → 列表/搜索 → 提问 → 回答 → 采纳 → 通知」整条主链路，对应答辩材料清单里的「E2E 一键跑」。

## 前置条件

1. **后端**：以 `demo` profile 启动在 `8080`，数据库已加载演示数据（20 个问题、5 个回答、6 类账号）。
   ```powershell
   $env:SPRING_PROFILES_ACTIVE="demo"
   $env:DB_NAME="campus_overflow"
   java -jar backend\co-bootstrap\target\campus-overflow.jar
   ```
   首次演示前建议用空库 + `docker compose up -d --build` 从零起，确认 Flyway 与种子数据一起生效。
2. **前端**：`cd frontend && npm run dev`，监听 `5173`（`/api` 自动代理到 `8080`）。
3. **浏览器**：本机已装 Microsoft Edge（配置默认 `channel: 'msedge'`，无需下载额外浏览器）。
   如需换浏览器或换地址：
   ```powershell
   $env:E2E_BROWSER_CHANNEL="chrome"     # 或 chromium（需先 npx playwright install chromium）
   $env:E2E_BASE_URL="http://localhost:5173"
   ```

## 运行

```powershell
cd e2e
npm install          # 首次
npm test             # 无头执行，输出 list + HTML 报告到 e2e/report
npm run test:headed  # 想看着浏览器跑
```

## 测试账号

| 账号 | 角色 | 密码 |
| --- | --- | --- |
| 2023001 | 学生（小明） | Campus2026 |
| 2023002 | 学生（小红） | Campus2026 |
| 2023003 | 学生（小刚） | Campus2026 |
| 2023004 | 学生（小美） | Campus2026 |
| T2001 | 教师 | Campus2026 |
| TA3001 | 助教 | Campus2026 |
| admin01 | 管理员 | Campus2026 |

> 教师、助教、管理员账号在答辩演示时同样需要能登录，脚本只用了两个学生账号避免互相干扰。

## 说明

- 脚本每跑一次会在库里新增一条标题以 `E2E 冒烟问题` 开头的问题，演示前如要干净数据，重跑一次空库初始化即可。
- 失败时 `e2e/report/` 里有截图和 trace，可直接用于 D4 测试报告的问题记录。
