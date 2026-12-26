# 5 · Route map and revision questions

[Project home](../README.md) · [Setup](SETUP.md) · [Shopping walkthrough](WALKTHROUGH.md) · [Java and Spring](REVISION.md) · [MySQL](DATABASE.md) · **Routes and review**

## How to read a route

A route pairs an HTTP method and a path with a Java method. `GET` typically reads a page. `POST` typically submits form data. This project also uses GET for several changes, including placing orders. Use the original buttons with disposable local data and avoid refreshing a change confirmation.

For `GET /view/all/order/{cartId}`, the braces identify the changing part of the address. In `/view/all/order/7`, `@PathVariable` reads `7`. A field such as `quantity` is read by `@RequestParam`. A view name such as `order_details` resolves to `WEB-INF/views/order_details.jsp`.

## All 22 controller mappings

These tables describe the code paths. The [walkthrough](WALKTHROUGH.md) identifies the specific flow verified in a browser. The three directly accessible JSP files are separate from the mappings below.

### Accounts · 2

[RegistrationController](../src/main/java/com/genpact/online_shopping_app/controller/RegistrationController.java) and [LoginController](../src/main/java/com/genpact/online_shopping_app/controller/LoginController.java)

| Request | Java method | Result on success |
| --- | --- | --- |
| `POST /signup` | `registerUser` | `registration_view` with `User` or `Vendor` |
| `POST /login` | `loginByRole` | `user_index`, `vendor_index` or `admin_index` |

Registration sends `User` or `Vendor` as text. Login sends `101`, `102` or `103`. Compare the options in [register.jsp](../src/main/webapp/register.jsp) and [login.jsp](../src/main/webapp/login.jsp).

### Product management · 6

[VendorController](../src/main/java/com/genpact/online_shopping_app/controller/VendorController.java) · [ProductServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/ProductServiceImpl.java) · [ProductRepository](../src/main/java/com/genpact/online_shopping_app/repository/ProductRepository.java)

| Request | Java method | Result on success |
| --- | --- | --- |
| `POST /product` | `addNewProduct` | `product_details_view` with `product` |
| `GET /view/all/products` | `viewAllProducts` | `product_view` with `productList` |
| `GET /products/category/{category}` | `searchProductsByCategory` | `product_view` with filtered products |
| `GET /view/all/update/product/{productId}` | `editProduct` | `update_product` with `productId` |
| `POST /view/all/update/product/update/product` | `updateProduct` | `errorPage_view` with a success message under `update` |
| `GET /view/all/remove/product/{productId}` | `deleteProduct` | `delete_message_view` |

To study editing, follow **Product view → Update Product** on a separate practice product. The form carries the ID and asks for the remaining fields again. Its relative action `update/product` explains the repeated words in the final POST path. Both adding and editing call the same save operation. Inspect the displayed message because the template named `errorPage_view` also renders successful updates.

### User and cart · 7

[UserController](../src/main/java/com/genpact/online_shopping_app/controller/UserController.java) · [CartServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/CartServiceImpl.java) · [CartRepository](../src/main/java/com/genpact/online_shopping_app/repository/CartRepository.java)

| Request | Java method | Result on success |
| --- | --- | --- |
| `GET /view/all` | `viewAllProducts` | `all_products_user_view` |
| `GET /productsearch/{productName}` | `searchProductByName` | `user_search_product_view` |
| `GET /view/add/cart/{productId}` | `addToCart` | `addToCart_view` with `userCart` |
| `GET /view/all/cart` | `viewAllCartItems` | `cart_view` with `cartItems` and `productList` |
| `GET /view/all/update/{cartId}` | `updateCart` | `delete_message_view` with `updated` |
| `GET /view/all/delete/{cartId}` | `deleteCart` | `delete_message_view` with `deleted` |
| `GET /ordersView` | `viewAllOrders` | `order_details_user` |

Name search reads `productName` as a request parameter even though the path also contains a placeholder. The original form literally contains `{productName}` in its action. The category menu points to the vendor-style product view. The Watches link uses `watches` while the add-product form stores `watch`. For the demonstrated purchase use **view products** and the full product name **USB Mouse**.

### Place an order · 1

[OrderController](../src/main/java/com/genpact/online_shopping_app/controller/OrderController.java) · [OrderServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/OrderServiceImpl.java) · [OrderRepository](../src/main/java/com/genpact/online_shopping_app/repository/OrderRepository.java)

| Request | Java method | Result on success |
| --- | --- | --- |
| `GET /view/all/order/{cartId}` | `placedOrder` | `order_details` with `viewOrder` |

### Administration · 6

[AdminController](../src/main/java/com/genpact/online_shopping_app/controller/AdminController.java) · [Admin home page](../src/main/webapp/WEB-INF/views/admin_index.jsp)

| Request | Java method | Result on success |
| --- | --- | --- |
| `GET /add/vendor` | `vendorsList` | `admin_vendors_view` |
| `GET /add/user` | `usersList` | `admin_users_view` |
| `GET /view/product/admin` | `viewAllProducts` | `admin_product_view` |
| `GET /orders` | `viewAllOrders` | `order_details_admin` |
| `GET /add/delete/vendor/{vendorId}` | `deleteVendor` | `delete_message_view` |
| `GET /add/delete/user/{userId}` | `deleteUser` | `delete_message_view` |

The two `/add/` list routes display existing accounts. To understand their names, follow the links from the admin home page and read the methods. Account registration happens at `/signup`.

## A five-minute revision routine

1. **Minute 1** · Open [pom.xml](../pom.xml) and [application.properties](../src/main/resources/application.properties). Recall Java 17, Spring Boot 3.2.2, WAR, the two ports and the database name.
2. **Minute 2** · Open [login.jsp](../src/main/webapp/login.jsp) and [LoginController](../src/main/java/com/genpact/online_shopping_app/controller/LoginController.java). Say which two session attributes the program creates.
3. **Minute 3** · Open [Cart](../src/main/java/com/genpact/online_shopping_app/entity/Cart.java). Explain `cartId`, `vProductId`, `virtualId` and `quantity` without looking at the guide.
4. **Minute 4** · Open [OrderController](../src/main/java/com/genpact/online_shopping_app/controller/OrderController.java). Point to the price calculation, the time, the service call and the selected JSP.
5. **Minute 5** · Read [the final SQL join](DATABASE.md) and explain why the order total is 1000, the stock is 10 and the cart row still exists.

## Check your understanding

<details>
<summary>1. What kind of application did I build?</summary>

A server-rendered shopping application with Java 17, Spring Boot, Spring MVC, JSP, Bootstrap and MySQL. Forms call controllers. The controllers return `ModelAndView` objects. The browser receives rendered HTML.
</details>

<details>
<summary>2. What is the difference between Spring Boot and Spring MVC?</summary>

Spring Boot starts and configures the application. Spring MVC connects incoming web requests to controller methods, models and views.
</details>

<details>
<summary>3. What do JPA, Hibernate, JDBC and MySQL each do?</summary>

JPA defines how objects map to persistent data. Hibernate implements those mappings. JDBC provides the Java interface used by the MySQL driver. MySQL stores and retrieves the rows.
</details>

<details>
<summary>4. Why must I insert roles before registering?</summary>

The account references an existing role ID. Saving the account does not create the referenced role. MySQL checks the foreign key. Registration expects 101 for a user and 102 for a vendor.
</details>

<details>
<summary>5. Why are there six repositories for seven tables?</summary>

There is no separate RoleRepository. The application constructs a role with a known ID when registering an account. The initial rows are supplied during setup.
</details>

<details>
<summary>6. Which values last for one request, one session or across restarts?</summary>

`viewOrder` belongs to the current result page. `activeUser` belongs to the browser session. A successfully saved order row remains in MySQL after Java restarts.
</details>

<details>
<summary>7. Where is the amount calculated, and why is it displayed as 1000.0?</summary>

`OrderController.placedOrder` multiplies integer price by integer quantity and casts the result to `float`. The `OrderEntity` field is `Float`. For 500 × 2, the value prints as `1000.0`.
</details>

<details>
<summary>8. What happens if I order the same cart row again?</summary>

The order's `cart_id` is unique. Saving another order against that same row can raise a data integrity exception. The original controller handles that case with an error view. Add a new cart row for a new demonstration.
</details>

<details>
<summary>9. Does the original test prove that checkout works?</summary>

`contextLoads` checks Spring startup. A separate local browser run checked registration, product creation, the cart update, ordering, the user's history and the admin's order list. The [walkthrough](WALKTHROUGH.md) reproduces those checks.
</details>

<details>
<summary>10. What would I improve in a later version?</summary>

Protect passwords and routes, validate inputs, use suitable HTTP methods for changes, record fixed order lines, and update stock together with the order in a transaction. Use a decimal money type and add automated tests for multiple customers and products. These are future ideas.
</details>

## What to mention honestly in a project review

- **Accounts** · The original comparison uses plain-text passwords. Registration and admin lists can show them. Role selection and session checks do not provide complete access control. Keep this a localhost exercise with fictional accounts.
- **Order scope** · One order references one cart row. There is no payment integration, delivery tracking system, automatic cart clearing or stock deduction.
- **History** · The user and admin JSPs loop over cart rows and products for each order without first matching the order's own cart ID. Multiple rows can produce duplicates or mismatches. Use the SQL join to see the stored relationship.
- **Navigation** · Some success pages show Java object text. A few failure paths name `errorPage_deleted_view`, which has no matching JSP in the supplied project. Some pages rely on external styles. The original code and templates are preserved.
- **Testing scope** · The documented one-item flow was checked locally on JDK 17, Maven 3.9.5 and MySQL 8.4. The mapping list is a source reference. It does not claim every edit, removal, error branch or browser was tested.

[Previous · MySQL](DATABASE.md) · [Back to project home](../README.md)
