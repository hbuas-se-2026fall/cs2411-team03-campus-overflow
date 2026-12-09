import { defineConfig } from '@playwright/test';

/**
 * 端到端冒烟测试配置。
 *
 * 前置条件（见 e2e/README.md）：
 *   1. 后端以 demo profile 启动在 8080，数据库已加载演示数据（20 个问题）；
 *   2. 前端 `npm run dev` 启动在 5173（/api 代理到 8080）；
 *   3. 本机装有 Microsoft Edge（用 channel: 'msedge'，无需额外下载浏览器）。
 *
 * 可用 E2E_BASE_URL 指向其他地址；CI 中把 channel 换成 chromium 并安装浏览器即可。
 */
export default defineConfig({
  testDir: './tests',
  timeout: 90_000,
  expect: { timeout: 10_000 },
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [['list'], ['html', { open: 'never', outputFolder: 'report' }]],

  use: {
    baseURL: process.env.E2E_BASE_URL || 'http://localhost:5173',
    channel: process.env.E2E_BROWSER_CHANNEL || 'msedge',
    viewport: { width: 1440, height: 900 },
    actionTimeout: 10_000,
    screenshot: 'only-on-failure',
    video: 'off',
    trace: 'retain-on-failure',
  },
});
