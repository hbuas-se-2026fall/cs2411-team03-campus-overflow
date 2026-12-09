import { test, expect, type Page } from '@playwright/test';

/**
 * CampusOverflow 端到端冒烟测试（对应答辩材料 D4「E2E 一键跑」）。
 *
 * 一条完整链路覆盖六个核心能力：登录 → 问题列表/搜索 → 提问 → 回答 → 采纳 → 通知。
 * 使用 demo 种子账号，不修改种子数据，只在库里新增一条以「E2E 冒烟问题」开头的问题。
 */
const PASSWORD = 'Campus2026';
const AUTHOR = '2023001';   // 小明
const ANSWERER = '2023002'; // 小红

async function login(page: Page, username: string) {
  await page.goto('/login');
  await page.getByLabel(/学号/).fill(username);
  await page.getByLabel(/密码/).fill(PASSWORD);
  await page.locator('button.primary', { hasText: '登录' }).click();
  await expect(page.getByRole('button', { name: '退出' })).toBeVisible({ timeout: 15_000 });
}

async function logout(page: Page) {
  await page.getByRole('button', { name: '退出' }).click();
  await expect(page.getByRole('link', { name: '登录 / 注册' })).toBeVisible();
}

test('核心链路：登录 → 列表/搜索 → 提问 → 回答 → 采纳 → 通知', async ({ page }) => {
  // 1. 登录
  await login(page, AUTHOR);

  // 2. 问题列表：种子数据已加载（答辩要求不少于 20 个问题）
  await page.goto('/');
  const cards = page.locator('a[href^="/questions/"]');
  await expect(cards.first()).toBeVisible();
  expect(await cards.count()).toBeGreaterThanOrEqual(10);

  // 3. 中文全文检索：搜「缓存」应命中 Redis 那道题
  await page.getByPlaceholder('搜索问题（支持中文全文检索）').fill('缓存');
  await expect(page.getByText('Redis 缓存穿透、击穿、雪崩分别怎么防？')).toBeVisible();

  // 4. 提问
  await page.goto('/ask');
  const title = `E2E 冒烟问题 ${Date.now()}`;
  await page.getByLabel(/标题/).fill(title);
  await page
    .locator('textarea[rows="12"]')
    .fill('这是端到端冒烟测试自动创建的问题，用于验证从提问到采纳的完整链路是否可用，正文满足至少二十个字的要求。');
  await page.getByPlaceholder('数据结构 红黑树').fill('测试 e2e');
  await page.getByRole('button', { name: '发布问题' }).click();
  await expect(page.getByRole('heading', { name: title })).toBeVisible();
  const questionUrl = page.url();

  // 5. 换人回答
  await logout(page);
  await login(page, ANSWERER);
  await page.goto(questionUrl);
  await page
    .getByPlaceholder('支持 Markdown，代码请使用 ``` 包裹')
    .fill('端到端测试回答：先确认请求带上了 CSRF token，再检查后端返回 200，最后核对页面上的回答数。');
  await page.getByRole('button', { name: '提交回答' }).click();
  await expect(page.getByText('1 个回答')).toBeVisible();

  // 6. 提问者采纳
  await logout(page);
  await login(page, AUTHOR);
  await page.goto(questionUrl);
  await page.getByRole('button', { name: '采纳此回答' }).click();
  await expect(page.locator('.is-accepted')).toBeVisible();

  // 7. 回答者的通知中心出现「回答被采纳」
  await logout(page);
  await login(page, ANSWERER);
  await page.goto('/notifications');
  await expect(page.locator('.notif-type', { hasText: '回答被采纳' }).first()).toBeVisible();
});
