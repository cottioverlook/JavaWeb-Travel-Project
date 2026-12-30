// Run only against an isolated local seeded demo with MOCK_PAYMENT_ENABLED=true.
// npm install --no-save --package-lock=false playwright-core
// Set EXE to Chromium, FLIGHT_DATE and TRAIN_DATE to seeded Beijing-Shanghai dates.
// Set VITE_PORT to the local dev port, then run node tests/tickets.cjs.
const { chromium } = require('playwright-core')
const assert = require('node:assert/strict')

async function run() {
  const port = Number(process.env.VITE_PORT || 5173)
  const root = 'http://127.0.0.1:' + port
  const dates = { flight: process.env.FLIGHT_DATE, train: process.env.TRAIN_DATE }
  for (const date of Object.values(dates)) assert.match(date, /^\d{4}-\d{2}-\d{2}$/)
  const browser = await chromium.launch({ executablePath: process.env.EXE })
  try {
    const page = await browser.newPage({ locale: 'zh-CN', timezoneId: 'Asia/Shanghai' })
    const errors = []
    page.on('pageerror', e => errors.push(e.message))
    await page.route('**/*', route => new URL(route.request().url()).origin === root
      ? route.continue() : route.abort())
    page.setDefaultTimeout(15000)
    await page.goto(root + '/login')
    await page.locator('input').first().fill('user@ctrip.com')
    await page.locator('input[type=password]').fill('123456')
    await page.locator('.agreement .el-checkbox').click()
    await page.locator('.submit-btn').click()
    await page.waitForURL(root + '/')

    for (const [type, date] of Object.entries(dates)) {
      for (const mode of ['defer', 'alipay', 'direct']) {
        const unpaid = mode === 'defer'
        await page.goto(root + '/' + type + '-list?date=' + date)
        const row = page.locator('.' + type + '-card').first()
        await row.getByText(/^¥\d/).first().waitFor()
        await row.getByText('预订', { exact: true }).first().click()
        await page.waitForURL(root + '/pay?**')
        if (mode === 'alipay') await page.getByText('支付宝演示', { exact: true }).click()
        const created = page.waitForResponse(r => r.url() === root + '/api/orders' && r.request().method() === 'POST')
        await page.locator(unpaid ? '.defer-btn' : '.pay-btn').click()
        const response = await created
        assert.ok(response.ok())
        const order = response.request().postDataJSON()
        let id
        assert.ok(order.productId.startsWith(type.toUpperCase() + '_') && order.productId.length <= 64)
        assert.doesNotMatch(order.productName, /null|undefined/)
        if (mode === 'alipay') {
          await page.waitForURL(root + '/alipay/pay?**')
          id = new URL(page.url()).searchParams.get('outTradeNo')
          await page.getByText('确认演示付款', { exact: true }).click()
          await page.waitForURL(root + '/user?payment=success')
        } else {
          const { data } = await response.json()
          assert.equal(data.status, 'Pending')
          id = data.id
          await page.waitForURL(root + '/user')
        }
        assert.ok(id)
        const card = page.locator('.order-card').filter({ hasText: id })
        await card.getByText(unpaid ? '待支付' : '已完成', { exact: true }).waitFor()
        await card.getByText(unpaid ? '取消订单' : '退票', { exact: true }).click()
        await page.locator('.el-message-box').getByText('确定', { exact: true }).click()
        const status = card.getByText(unpaid ? '已取消' : '已退款', { exact: true })
        await status.waitFor()
        await page.reload()
        await status.waitFor()
        assert.deepEqual(errors, [])
        console.log('PASS', type, mode)
      }
    }
  } finally {
    await browser.close()
  }
}
run().catch(error => { console.error(error); process.exitCode = 1 })
