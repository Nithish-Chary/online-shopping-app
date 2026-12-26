// Optional end-to-end check for a fresh, local demo. Run from the repository root.
// It creates sample records and only visits the local store.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { chromium } = require('playwright');
const { mkdirSync } = require('node:fs');
const { randomUUID } = require('node:crypto');

const base = 'http://127.0.0.1:9977';
const evidence = process.env.CAPTURE_DOCS === 'yes' ? 'docs/images' : 'target/screenshots';

test('a purchase reaches the customer, vendor and admin pages', { timeout: 90000 }, async () => {
    const browser = await chromium.launch({ executablePath: process.env.CHROMIUM_PATH || undefined });
    const page = await browser.newPage({ viewport: { width: 1410, height: 915 }, locale: 'en-US' });
    page.setDefaultTimeout(12000);
    const issues = [];
    page.on('response', response => {
        if (response.status() >= 400) issues.push([response.status(), response.url()]);
    });
    page.on('pageerror', error => issues.push(error.message));
    const button = name => page.getByRole('button', { name, exact: true });
    const link = name => page.getByRole('link', { name, exact: true });
    const content = () => page.locator('main').innerText();
    const product = name => page.locator('.product').filter({ hasText: name });
    const image = async name => {
        assert.equal(await page.locator('body').evaluate(el => el.scrollWidth <= el.clientWidth + 1), true);
        await page.screenshot({ path: evidence + '/' + name + '.png' });
    };
    mkdirSync(evidence, { recursive: true });
    try {
        await page.goto(base);
        await image("start");
        assert.equal(await page.locator('.product').count(), 8);
        await button('Customer').click();
        await page.waitForURL(base + '/');
        await page.waitForLoadState('load');
        await link('Cart 0').waitFor();
        await image('shop');
        await page.setViewportSize({ width: 390, height: 844 });
        await image('mobile');
        await button('Audio').click();
        assert.equal(await page.locator('.product').count(), 2);
        await page.getByRole('searchbox').fill('head');
        await button('Search').click();
        assert.equal(await page.locator('.product').count(), 1);
        await product('Arc Headphones').getByRole('button').click();
        await link('View cart →').click();
        await page.locator('input[name=quantity]').fill('2');
        await button('Update').click();
        assert.match(await content(), /\$178\.00/);
        await link('Continue shopping →').click();
        await product('Loop Bottle').getByRole('button').click();
        await link('Cart 3').click();
        assert.match(await content(), /\$202\.50/);
        await image('cart-mobile');
        await page.setViewportSize({ width: 1320, height: 740 });
        await image('cart');
        await button('Place demo order →').click();
        assert.match(await content(), /Order #1 placed/);
        assert.match(await content(), /\$202\.50/);
        await image('receipt');
        await link('Cart 0').click();
        assert.match(await content(), /Your cart is empty/);
        await button('Sign out').click();
        await button('Vendor').click();
        const headphones = page.locator('.inventory').filter({ hasText: 'Arc Headphones' });
        assert.match(await headphones.innerText(), /10 in stock/);
        await image('inventory');
        await headphones.locator('summary').click();
        await headphones.locator('input[name=price]').fill('99');
        await headphones.getByRole('button', { name: 'Save product' }).click();
        assert.match(await content(), /Product saved/);
        await headphones.getByRole('button', { name: 'Archive' }).click();
        await headphones.getByRole('button', { name: 'Relist' }).click();
        await button('Sign out').click();
        await button('Admin').click();
        assert.match(await content(), /\$202\.50/);
        assert.match(await content(), /2 × \$89\.00/);
        await image('admin');
        await button('Sign out').click();

        await link('Register').click();
        const password = randomUUID();
        await page.locator('input[name=name]').fill('Test visitor');
        await page.locator('input[name=email]').fill('visitor@example.test');
        await page.locator('input[name=password]').fill(password);
        await button('Register').click();
        await page.locator('input[name=username]').fill('visitor@example.test');
        await page.locator('input[name=password]').fill(password);
        await button('Sign in').click();
        await link('My orders').click();
        assert.match(await content(), /No orders yet/);
        await button('Sign out').click();
        await button('Admin').click();
        await button('Disable').click();
        assert.match(await content(), /Disabled/);
        await button('Enable').click();
        assert.deepEqual(issues, []);
    } catch (error) {
        console.error(page.url(), issues, (await page.locator('body').innerText()).slice(0, 800));
        throw error;
    } finally {
        await browser.close();
    }
});
