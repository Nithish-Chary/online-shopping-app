# How to verify the store

[Project overview](../README.md) · [First run](FIRST-RUN.md)

## 1. Run the Java suite

Open a terminal beside `pom.xml`. In Windows PowerShell run `.\mvnw.cmd clean verify`. On macOS or Linux run `sh mvnw clean verify`.

The command removes old build output, compiles the app, runs [15 tests](../src/test/java/io/github/nithishchary/shop/ShoppingFlowTest.java) and packages the WAR. Test data lives in a separate in-memory H2 database.

Look for **Tests run: 15, Failures: 0, Errors: 0, Skipped: 0** and **BUILD SUCCESS**. Reports are written under `target/surefire-reports/`.

| Group | What is checked |
| --- | --- |
| Checkout | Two-product sale, receipt after a listing edit, repeated checkout, rollback, changed total and a race for the last unit. |
| Cart | Positive quantities, available stock and separation between customers. |
| Catalog | Ownership, outdated vendor edits, archiving, name search, price order and categories. |
| Accounts | Password encoding, duplicate email handling, blocked admin registration, disabled users and protected demo accounts. |
| HTTP | Access checks, form protection, placing an order and redirecting to history. |

For a single test, run the following in PowerShell.

```powershell
.\mvnw.cmd "-Dtest=ShoppingFlowTest#twoCustomersCannotBothBuyTheLastUnit" test
```

The test gives two different buyers a cart containing the same final unit. Both try to check out together. Exactly one purchase should succeed. Remaining stock must be zero.

## 2. Optional browser test

This test needs Node.js 22 or newer and Playwright. The Java store itself runs without Node.js.

1. Start a **fresh demo** on port 9977. Make sure no orders have been placed since it started.
2. Leave it running and open a second terminal in the same project folder.
3. Run the commands below. The first two fetch the optional browser test dependencies.
4. Check the output for one passing test. Open `target/screenshots` to inspect the pages. Restart the demo before running the same test again.

```sh
npm install --prefix qa --no-save --no-package-lock playwright@1.62.1
npx --prefix qa playwright install chromium --only-shell
node --test qa/store.test.cjs
```

[The browser test](../qa/store.test.cjs) checks the storefront at desktop and phone widths, search and filters, quantity changes, the $202.50 sale, the saved price after an edit, registration and account access. It writes sample data only to the running demo.

## 3. Optional database check

Follow [the MySQL guide](MYSQL.md). Start the application twice using the same database. Your first purchase should still be visible under **My orders** after you sign in again. This checks persistence separately from the in-memory Java tests.
