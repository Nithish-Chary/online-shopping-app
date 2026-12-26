# Follow a purchase through the code

[Return to the overview](../README.md) · [Run the example first](FIRST-RUN.md)

Start with a practical question. A customer buys two pairs of headphones at $89 each. Tomorrow the vendor raises the price to $99. Which price should the customer’s receipt show?

The answer is **$89**. The app stores the product’s name, price and quantity on the order when the sale takes place. A receipt never has to ask the current listing what yesterday’s price was.

## 1. Find the moving parts

The project uses Model–View–Controller, usually called MVC. The **model** holds data, the **view** renders a page, and the **controller** decides how to handle a browser request. A service applies business rules. A repository loads and saves database records.

| Open this file | What to find |
| --- | --- |
| [pom.xml](../pom.xml) | Which libraries Maven downloads and why the build creates a WAR. |
| [OnlineShoppingApp.java](../src/main/java/io/github/nithishchary/shop/OnlineShoppingApp.java) | The `main` method starts Spring Boot and the embedded Tomcat web server. |
| [application.properties](../src/main/resources/application.properties) | The local address, port, JSP folder and default demo profile. |
| [DemoData.java](../src/main/java/io/github/nithishchary/shop/account/DemoData.java) | Three fictional accounts and the names, prices, stock and pictures of eight products. |
| [SecurityConfig.java](../src/main/java/io/github/nithishchary/shop/account/SecurityConfig.java) | Which roles can submit a cart, change listings or access the admin screen. |
| [ShopController.java](../src/main/java/io/github/nithishchary/shop/web/ShopController.java) | The methods that receive browser requests and return a view or redirect. |
| [OrderService.java](../src/main/java/io/github/nithishchary/shop/checkout/OrderService.java) | Rules for cart quantities, stock, money and completing an order. |
| [JSP views](../src/main/webapp/WEB-INF/views) | Pages sent to the browser. The shared header, footer and forms use JSP fragments. |
| [shop.css](../src/main/resources/static/assets/shop.css) | The layout, including the mobile grid and cart. |

The app uses server-rendered pages and form submissions. GET reads a page. POST changes state. The JavaScript in the sort control submits the selection immediately. A separate button handles sorting when JavaScript is off.

## 2. Watch a customer action

1. **Open the shop.** `GET /` reaches `ShopController.shop`. [CatalogService](../src/main/java/io/github/nithishchary/shop/catalog/CatalogService.java) filters active products by name and category and sorts the results. [shop.jsp](../src/main/webapp/WEB-INF/views/shop.jsp) renders each result as a card.
2. **Choose Customer.** A POST to `/try/CUSTOMER` signs the browser into the sample account. The demo creates fresh random credentials on startup. Registered accounts use the regular sign-in form and a password hash.
3. **Add a product.** `POST /cart/add` sends the product ID and quantity. The server determines the customer from the signed-in session. It checks available stock and combines repeated additions.
4. **Edit the quantity.** `POST /cart/update` changes that customer’s row. [CartView](../src/main/java/io/github/nithishchary/shop/checkout/CartView.java) calculates what to show. `POST /cart/remove` removes the selected row.
5. **Buy the cart.** `POST /checkout` hands the order to `OrderService.checkout`. The controller redirects to `GET /orders` after success. Refreshing the history page simply reads it again.

## 3. Trace the transaction

```mermaid
flowchart TD
    A["Place demo order"] --> B["Lock customer and read cart"]
    B --> C{"Cart has items?"}
    C -- No --> H["Show a message"]
    C -- Yes --> D["Lock products in ID order"]
    D --> E{"Stock and total still valid?"}
    E -- No --> F["Roll back all stock changes"]
    F --> H
    E -- Yes --> G["Save receipt and clear cart"]
    G --> I["Commit and show order history"]
```

A **transaction** is a group of changes that succeed or fail together. Suppose the shop has enough headphones but the bottle sells out while the cart is open. The checkout method might already have adjusted headphone stock when it detects the shortage. Throwing a `ShopException` makes Spring undo that adjustment. The customer can review the original cart and try again.

The server uses `BigDecimal` to calculate prices in decimal units. The amount from the browser is a comparison value. The stored product prices determine what the order actually costs.

| Item | Calculation | Before checkout | After checkout |
| --- | --- | --- | --- |
| Arc Headphones | 2 × $89.00 = $178.00 | 12 | 10 |
| Loop Bottle | 1 × $24.50 = $24.50 | 15 | 14 |
| **Receipt** | **$202.50** | 3 units in the cart | 0 units in the cart |

## 4. See where data lives

| Database table | One row represents |
| --- | --- |
| `shop_accounts` | A customer, vendor or admin and their sign-in details. |
| `shop_products` | A vendor’s listing with price, stock, availability and a revision number. |
| `cart_items` | A quantity for one customer and one product. This pair must be unique. |
| `shop_orders` | The customer, purchase time in UTC and order total. |
| `order_lines` | A copy of the name, unit price and quantity sold on one order. |

[OrderLine](../src/main/java/io/github/nithishchary/shop/checkout/OrderLine.java) stores each purchased item. [OrderEntity](../src/main/java/io/github/nithishchary/shop/checkout/OrderEntity.java) groups the lines and computes their total. [StaffController](../src/main/java/io/github/nithishchary/shop/web/StaffController.java) supplies inventory and administrative pages.

## 5. Reproduce a conflict

1. In a normal browser window, sign in as **Customer**, add the headphones and open the cart.
2. Open the same local URL in a private window and choose **Vendor**. A private window gives the vendor a separate session.
3. Set the headphones price to $99.00 and save.
4. Without refreshing the customer’s cart, choose **Place demo order**.
5. Check for a price-change message and a refreshed total. No order should appear until the customer confirms the new amount.
6. Read `oldTotalRequiresReviewWhenVendorChangesPrice` in [the tests](../src/test/java/io/github/nithishchary/shop/ShoppingFlowTest.java). It checks the same rule.

Two other cases use different safeguards. At checkout, database locks let one customer buy the last unit. During vendor edits, a revision number spots changes made since the form was opened. A vendor must review the newer stock before saving an outdated form.

## 6. Make one change yourself

Try adding a **Stationery** category. In [Product.java](../src/main/java/io/github/nithishchary/shop/catalog/Product.java), add `"Stationery"` to `CATEGORIES`. In [DemoData.java](../src/main/java/io/github/nithishchary/shop/account/DemoData.java), move Studio Notebook from Home to Stationery. Add a search test for the new category. Build again and check that the new filter shows only the notebook. Revert the experiment if you want to keep the original sample.

## Design limits

This local application keeps the catalog small, loads listings in memory for filtering, and displays whole order histories. It checks whether the total has changed, so changes that exactly offset each other can leave the same total. A larger store could compare line revisions, paginate database queries, add migrations and connect a payment provider. Those features are outside this demo.
