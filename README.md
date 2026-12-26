# Online Shopping App

**Java 17 · Spring Boot 3.2.2 · Spring MVC · Spring Data JPA · Hibernate · MySQL · JSP · Bootstrap**

A vendor lists a USB mouse for ₹500. A customer adds one to the cart, changes the quantity to two and places an order. The customer and an administrator can both see the ₹1,000 order. This final project follows that purchase from an HTML form to a row in MySQL.

[Run locally](docs/SETUP.md) · [See the purchase](docs/WALKTHROUGH.md) · [Read the Java code](docs/REVISION.md) · [Explore MySQL](docs/DATABASE.md) · [Revise in five minutes](docs/REFERENCE.md)

| Sign in by role | Choose a product |
| --- | --- |
| [![Original Login page](docs/images/login.png)](docs/images/login.png) | [![USB Mouse product card in the original app](docs/images/products.png)](docs/images/products.png) |

## Start here

| Step | Guide | What you will learn |
| --- | --- | --- |
| 01 | [Set up Java and MySQL](docs/SETUP.md) | Install the tools, create an empty database, configure credentials, build the WAR and add the two required roles. |
| 02 | [Place one order with screenshots](docs/WALKTHROUGH.md) | Register as a vendor and a user, add a product, update the cart and check both order screens. |
| 03 | [Follow a request through Spring MVC](docs/REVISION.md) | Read the code in order, understand each technology and find the exact calculation for the order amount. |
| 04 | [Read the database](docs/DATABASE.md) | Match seven Java entities to MySQL tables and use SQL to verify the saved order. |
| 05 | [Review all 22 routes](docs/REFERENCE.md) | Match screen actions to Java methods, review limitations and test yourself with ten questions. |

## Three roles

| Login choice | What the screens let you do |
| --- | --- |
| User · 101 | Browse products, search by name, change cart quantities, place an order for a cart row and view order history. |
| Vendor · 102 | Add, list, filter, edit and remove products in the shared catalogue. |
| Admin · 103 | Review users, vendors, products and orders. The account lists also have removal controls. |

## How an order reaches MySQL

1. [cart_view.jsp](src/main/webapp/WEB-INF/views/cart_view.jsp) sends the selected cart ID when the customer clicks **Place Order**.
2. [OrderController](src/main/java/com/genpact/online_shopping_app/controller/OrderController.java) reads the session user, finds the cart row and matches the product. It calculates `price × quantity` and creates an [OrderEntity](src/main/java/com/genpact/online_shopping_app/entity/OrderEntity.java).
3. [OrderServiceImpl](src/main/java/com/genpact/online_shopping_app/service/OrderServiceImpl.java) calls [OrderRepository](src/main/java/com/genpact/online_shopping_app/repository/OrderRepository.java). Hibernate stores the order in MySQL.
4. The controller returns a `ModelAndView`. [order_details.jsp](src/main/webapp/WEB-INF/views/order_details.jsp) displays the result. [Track Order](src/main/webapp/WEB-INF/views/order_details_user.jsp) shows the user's order history.

## Run locally

Use JDK 17, MySQL and the included Maven Wrapper. The original [settings](src/main/resources/application.properties) use `localhost:3307/online_shopping_application` for MySQL and port `9977` for the web server. Follow [setup steps 1–5](docs/SETUP.md) first. Once the local database and environment are ready, run these commands in PowerShell from the folder containing [pom.xml](pom.xml).

```powershell
.\mvnw.cmd clean package
java -jar target/online_shopping_app-0.0.1-SNAPSHOT.war
```

After Hibernate creates the tables, [insert the two role rows](docs/SETUP.md#step-8--add-the-two-required-roles-before-registration) before registering. Open [the local login page](http://127.0.0.1:9977/login.jsp). Keep MySQL and the Java process running during the exercise.

## Verification and scope

The [original context test](src/test/java/com/genpact/online_shopping_app/OnlineShoppingApp10ApplicationTests.java) passed on JDK 17 with MySQL 8.4. A separate browser check covered the vendor, customer and admin steps above. The database query returned a unit price of 500, quantity 2 and saved total 1000. The original code keeps the cart row and leaves stock at 10 after the order. There is no payment gateway.

This public copy preserves the original Java package, application logic, JSPs, MySQL mappings and build configuration. Four values come from the local environment so credentials stay out of GitHub. The [setup guide](docs/SETUP.md) explains `SHOP_DB_USER`, `SHOP_DB_PASSWORD`, `SHOP_ADMIN_EMAIL` and `SHOP_ADMIN_PASSWORD`.

**Use fictional data and disposable passwords on localhost.** The original application stores passwords as text and can display them in registration results and admin lists. Read the [behaviour and limitations](docs/REFERENCE.md#what-to-mention-honestly-in-a-project-review) before demonstrating it.
