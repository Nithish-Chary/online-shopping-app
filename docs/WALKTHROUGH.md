# 2 · Follow one order from start to finish

[Project home](../README.md) · [Setup](SETUP.md) · **Shopping walkthrough** · [Java and Spring](REVISION.md) · [MySQL](DATABASE.md) · [Routes and review](REFERENCE.md)

A shop lists a USB mouse for ₹500. A customer adds one, changes the quantity to two and orders that row. The administrator checks the same order. Follow the example on a fresh local database after [setup](SETUP.md). All screenshots are from the original JSP application running with fictional data.

**Before you begin** · Keep the server running. Use only disposable passwords, fictional names and fake phone numbers. The registration result can display the password. Avoid refreshing a result page. Some buttons use a GET request that can repeat the action on refresh.

## 1. Register a vendor

1. Open [login.jsp](http://127.0.0.1:9977/login.jsp) and select **Sign up here**. You can also open [register.jsp](http://127.0.0.1:9977/register.jsp) directly.
2. Enter `Sample Shop`, `vendor@example.test`, `0000000000` and a new demo password.
3. Change the default **User** role to **Vendor**. Click **Register** once.
4. Look for **Registration Successful**. Return to [login.jsp](http://127.0.0.1:9977/login.jsp) using this link. The result page displays the saved account.

<img src="images/register.png" width="550" alt="Original registration screen showing the default User selection before choosing Vendor">

**Inside the code** · [register.jsp](../src/main/webapp/register.jsp) submits `POST /signup`. [RegistrationController](../src/main/java/com/genpact/online_shopping_app/controller/RegistrationController.java) assigns role `102`. `VendorServiceImpl.register` calls `vendorRepository.save`. A row appears in `vendor`.

## 2. Sign in and add a product

1. At [login.jsp](http://127.0.0.1:9977/login.jsp), enter the vendor email and password. Select **Vendor** and click **Login**. The application stores the vendor in the current browser session as `activeVendor`.
2. Click **Product** to open the entry form. **Product view** opens the list instead.
3. Complete the fields below. Type only digits for price and stock.

| Form field | Type or select | Java parameter |
| --- | --- | --- |
| Product Name | USB Mouse | `productName` |
| Category | Electronics | `category` receives `electronics` |
| Product Description | Wired mouse | `productDescription` |
| Price | 500 | `price` |
| Stock Quantity | 10 | `stockQuantity` |

<img src="images/add-product.png" width="760" alt="Original vendor form filled with USB Mouse, Electronics, Wired mouse, 500 and 10">

4. Click **Add Product** once. The confirmation is a plain text description of the saved product.
5. Open [Product view](http://127.0.0.1:9977/view/all/products) in the same window. Check that **USB Mouse** is listed.

**Inside the code** · [product_details.jsp](../src/main/webapp/product_details.jsp) sends `POST /product`. [VendorController.addNewProduct](../src/main/java/com/genpact/online_shopping_app/controller/VendorController.java) checks the session, builds a `Product` object and asks `ProductServiceImpl` to save it. MySQL assigns the product ID.

## 3. Register and sign in as the customer

1. Open a new private browsing window to separate the customer session from the vendor. Opening another ordinary tab usually reuses the same session.
2. In that window, visit `http://127.0.0.1:9977/register.jsp`. Enter `Asha`, `user@example.test`, `0000000000` and a second disposable password. Select **User** and register.
3. Go to `http://127.0.0.1:9977/login.jsp` in that same window. Select **User**, enter the customer credentials and click **Login**.
4. Look for **view products**, **cart** and **Track Order** on the user home page. Keep that tab available.

**Inside the code** · Registration links the account to role `101`. [LoginController](../src/main/java/com/genpact/online_shopping_app/controller/LoginController.java) saves the matching user as `activeUser` in `HttpSession`. Later requests can read this object without asking the person to type their email again.

## 4. Add one mouse to the cart

1. Click **view products**. Find **USB Mouse**. The original card has the word **Image** as a placeholder.
2. Leave **Quantity** at `1` and click **Add to cart** once.
3. Look for `Cart` with `quantity=1` in the result. Type `http://127.0.0.1:9977/view/all/cart` in the same customer window to view the saved row.

<img src="images/products.png" width="650" alt="The original product card for USB Mouse showing price 500, stock 10 and quantity 1">

**Inside the code** · [The product card](../src/main/webapp/WEB-INF/views/all_products_user_view.jsp) includes the product ID in the URL, the user ID in a hidden input and the quantity in a number field. [UserController.addToCart](../src/main/java/com/genpact/online_shopping_app/controller/UserController.java) constructs `new Cart(productId, userId, quantity)`. MySQL gives this row its own `cart_id`.

## 5. Change the quantity to two

1. In the **Update cart** column, replace `1` with `2` and click **Update Cart**.
2. After the message, open `http://127.0.0.1:9977/view/all/cart` again. Confirm the saved quantity is **2**.
3. Seeing `electronics` twice is expected in this version. [cart_view.jsp](../src/main/webapp/WEB-INF/views/cart_view.jsp) prints the category in both the Product Name and Category columns. The database still holds the name `USB Mouse`.

<img src="images/cart.png" width="860" alt="Original Cart Items table with quantity two, Update Cart, Delete Cart and Place Order">

**Inside the code** · `updateCart` finds the existing cart row for the signed-in user, changes its quantity and passes it back through `cartService.addToCart`. The existing ID allows `save` to update the same row.

## 6. Place the order once

Click **Place Order** on that row. Look for `totalAmount=1000.0`. The original result page prints the saved Java object. The [full confirmation screenshot](images/placed.png) shows a sample order ID and timestamp. Yours may differ.

| What the controller reads | Example |
| --- | --- |
| Unit price from `product` | ₹500 |
| Quantity from `cart` | 2 |
| Calculation in `placedOrder` | 500 × 2 |
| Saved `order_entity.total_amount` | ₹1,000 |

**Inside the code** · [OrderController](../src/main/java/com/genpact/online_shopping_app/controller/OrderController.java) calculates the amount. [OrderServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/OrderServiceImpl.java) saves the order. The selected cart row stays in MySQL. The product stock remains **10**. This step records an order without taking payment.

## 7. Confirm the same order twice

1. **User** · In the customer window, open `http://127.0.0.1:9977/ordersView`. The **Track Order** link leads here. The table should show the USB mouse and `1000.0`.
2. **Admin** · Close all private windows and open a fresh one or use a separate browser profile. Visit `http://127.0.0.1:9977/login.jsp`. Choose **Admin** and enter the `SHOP_ADMIN_EMAIL` and `SHOP_ADMIN_PASSWORD` from setup. The example email is `admin@example.test`.
3. Click **Orders**. Compare the order ID and total with the customer view. Admin uses `/orders`. The customer uses `/ordersView`.

<img src="images/history.png" width="860" alt="Customer order history with one USB Mouse order, its date and a total amount of 1000.0">

The user page filters orders by user ID. The admin page requests all orders. In this one-row example, both show the same amount. With multiple cart rows the original display loops can repeat or mismatch products. The next query checks the stored link directly.

## 8. Verify the result independently

Run this in MySQL Workbench.

```sql
USE online_shopping_application;
SELECT o.order_id, p.product_name, c.quantity, p.price,
       o.total_amount, p.stock_quantity
FROM order_entity AS o
JOIN cart AS c ON c.cart_id = o.cart_id
JOIN product AS p ON p.product_id = c.v_product_id
WHERE o.virtual_id = c.virtual_id
ORDER BY o.order_id DESC;
```

| order_id | product_name | quantity | price | total_amount | stock_quantity |
| --- | --- | --- | --- | --- | --- |
| 1 | USB Mouse | 2 | 500 | 1000 | 10 |

An ID of `1` assumes a fresh database. The stored total belongs to the order. The name and price come from the current product, and the quantity comes from the current cart row. If you edit those rows later, the result can show different current values beside the saved total.

**Try recalling the flow.** Close the code and explain where 500, 2 and 1000 each live. Then check the [Java walkthrough](REVISION.md) or [database guide](DATABASE.md).

[Previous · Setup](SETUP.md) · [Next · Read the Java code](REVISION.md)
