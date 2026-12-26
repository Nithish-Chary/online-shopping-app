# MarketLane · Online shopping app

What happens if two people try to buy the last pair of headphones? MarketLane uses a database transaction to let one order through and to keep the other customer’s cart intact.

This Java project follows one purchase through three screens. A customer places an order, a vendor sees the new stock count, and an administrator checks the receipt. You can try all three roles on your computer without creating an account.

[First run on Windows](docs/FIRST-RUN.md) · [How checkout works](docs/CODE-GUIDE.md) · [MySQL setup](docs/MYSQL.md) · [Tests](docs/TESTING.md)

![MarketLane storefront with four product cards, product search, category filters and a cart](docs/images/shop.png)

## Run it locally

Install a **JDK 17 or 21**. You need internet for the first build. The included Maven Wrapper downloads the build tools and libraries. The demo starts with eight products and an in-memory H2 database.

1. Download the source ZIP and extract the whole folder. Open the folder containing `pom.xml`.
2. On Windows, double-click **Run-Demo.cmd**. For the manual commands, open a terminal in the same folder and use the matching block below.
3. Wait for `Started OnlineShoppingApp`. Open [the local shop](http://127.0.0.1:9977/) and choose **Customer**.
4. Keep the terminal open while shopping. Press **Ctrl+C** there to stop the app. Restarting the demo resets the data.

**Windows PowerShell**

```powershell
.\mvnw.cmd clean verify
java -jar .\target\online-shopping-app.war
```

**macOS or Linux**

```sh
sh mvnw clean verify
java -jar target/online-shopping-app.war
```

## Try one order

Start from a fresh demo. Use **Sign out** between roles and keep the server running.

| Step | What to do | How to check it |
| --- | --- | --- |
| 1 | Choose **Customer** and add **Arc Headphones** to the cart. | The cart count becomes 1. |
| 2 | Open **Cart**, set quantity to 2 and select **Update**. | Two pairs at $89.00 cost $178.00. |
| 3 | Choose **Continue shopping** and add one **Loop Bottle**. | Three units cost $202.50. |
| 4 | Open **Cart** and choose **Place demo order**. | **My orders** shows the receipt. The cart count returns to 0. |
| 5 | Sign out, choose **Vendor** and check inventory. | Headphones drop from 12 to 10 and bottles from 15 to 14. |
| 6 | Change the headphones price to $99.00. Save, sign out and choose **Admin**. | The old receipt still shows $89.00 per pair and $202.50 total. |

[See the cart](docs/images/cart.png) · [See the receipt](docs/images/receipt.png) · [Mobile layout](docs/images/mobile.png) · [Inventory](docs/images/inventory.png) · [Admin view](docs/images/admin.png)

## What each role can do

- **Customers** search by product name, filter by category, sort prices, edit the cart and review their orders.
- **Vendors** create, edit, archive and relist their own products. An old edit form cannot silently overwrite stock changed by a sale.
- **Administrators** review orders and listings, and disable or enable registered accounts. The sample accounts stay available.

## Inside the app

| Part | Technology | Job |
| --- | --- | --- |
| Browser | JSP, Jakarta Tags, CSS | Render product cards, forms, cart totals and receipts. |
| Requests | Java 17, Spring Boot, Spring MVC | Route form submissions and select the next page. |
| Access | Spring Security | Authenticate accounts, check roles and protect form submissions. |
| Data | Spring Data JPA, Hibernate, H2 or MySQL | Store accounts, stock, carts and order history. |
| Verification | JUnit, MockMvc, optional Playwright | Check checkout rules, permissions and the three-role journey. |

[OrderService](src/main/java/io/github/nithishchary/shop/checkout/OrderService.java) recalculates the total from stored prices. It updates stock, saves the receipt and clears the cart in one transaction. If an item sells out, the whole purchase rolls back. [ShoppingFlowTest](src/test/java/io/github/nithishchary/shop/ShoppingFlowTest.java) includes a test that sends two customers to checkout for one remaining unit.

## Scope and credits

This is a local portfolio edition of an earlier Spring MVC and JSP shopping project. The portfolio revision was developed with AI assistance. It keeps the three shopping roles and reworks account handling, checkout, tests, documentation and the interface. The product photographs are AI-generated examples. Names, accounts, products and prices are fictional.

The application listens on the local computer. The demo includes one-click admin access and resets on restart. Use fictional data only. There is no real payment, shipping, tax calculation or public deployment. The optional MySQL mode uses a new, separate database and disables the demo buttons.
