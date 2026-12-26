# 3 · How the Java code works

[Project home](../README.md) · [Setup](SETUP.md) · [Shopping walkthrough](WALKTHROUGH.md) · **Java and Spring** · [MySQL](DATABASE.md) · [Routes and review](REFERENCE.md)

**Start with one question.** When a user orders two ₹500 items, who calculates ₹1,000, who stores it and who displays it?

[OrderController.java](../src/main/java/com/genpact/online_shopping_app/controller/OrderController.java) calculates the amount. [OrderServiceImpl.java](../src/main/java/com/genpact/online_shopping_app/service/OrderServiceImpl.java) asks a repository to save it in MySQL. [order_details.jsp](../src/main/webapp/WEB-INF/views/order_details.jsp) prints the saved object. The rest of this chapter explains how those pieces fit together.

## 1. Understand the design

This is a server-rendered web application. The browser submits an HTML form. Java code on the server processes it, reads or writes MySQL data and returns an HTML page. The Java code and JSP pages ship together in one WAR file.

**MVC** stands for Model, View and Controller.

| Part | Plain meaning | Example in this project |
| --- | --- | --- |
| Model | Data that a page needs | The saved `OrderEntity` is placed in the model under the name `viewOrder`. |
| View | A template that turns data into HTML | `order_details.jsp` reads `${viewOrder}`. |
| Controller | The Java method that handles an incoming request | `OrderController.placedOrder` receives a cart ID, builds an order and chooses the result page. |

A **service** provides operations such as `placeOrder`. A **repository** provides data access such as `save` and `findAll`. An **entity** is a Java class mapped to a database table. These three ideas explain how a controller reaches the database. In this application some business decisions, including the amount calculation, live in controllers.

```mermaid
flowchart TD
    B["Browser submits a form"] --> M["Spring MVC selects a controller"]
    M --> L["LoginController"]
    M --> V["VendorController"]
    M --> U["UserController"]
    M --> O["OrderController"]
    L --> S["Service methods"]
    V --> S
    U --> S
    O --> S
    S --> R["Spring Data repositories"]
    R --> H["Hibernate and Connector/J"]
    H --> D[("MySQL")]
    D -->|Saved or queried data| A["Return through the repository and service"]
    A --> C["Controller builds ModelAndView"]
    C --> J["JSP produces HTML"]
    J --> B
```

The diagram follows the main shopping flow. Registration and administration have their own controllers. The [route map](REFERENCE.md) lists every handler.

## 2. Match each technology to a job

Open [pom.xml](../pom.xml) first. A dependency is a library Maven brings into the project. The Spring Boot parent manages many of their versions.

| Technology | Why this project uses it | Where to verify |
| --- | --- | --- |
| Java 17 and the JDK | Write classes, compile them and run the application. | `java.version` and [Java source](../src/main/java/com/genpact/online_shopping_app) |
| Maven 3.9.5 and the wrapper | Download dependencies, compile, test and package the same project on another machine. | [Wrapper properties](../.mvn/wrapper/maven-wrapper.properties), `mvnw.cmd`, `mvnw` |
| Spring Boot 3.2.2 | Start the app and configure framework components using the dependencies and settings. | `spring-boot-starter-parent`, [main class](../src/main/java/com/genpact/online_shopping_app/OnlineShoppingApp10Application.java) |
| Spring Web and MVC | Match HTTP requests to Java methods and select JSP pages. | `spring-boot-starter-web`, [controllers](../src/main/java/com/genpact/online_shopping_app/controller) |
| HTML, CSS, JSP and Bootstrap | Define forms, render dynamic values, and style pages and tables. Several pages use Bootstrap 5.3.2 from a CDN. | [login.jsp](../src/main/webapp/login.jsp), [Index-Style.css](../src/main/webapp/Index-Style.css), [JSP views](../src/main/webapp/WEB-INF/views) |
| Tomcat and Jasper | Tomcat handles web requests. Jasper compiles and runs JSP templates on the server. | `spring-boot-starter-tomcat`, `tomcat-embed-jasper` |
| Jakarta Servlet `HttpSession` | Remember the active user or vendor across requests in a browser session. | [LoginController](../src/main/java/com/genpact/online_shopping_app/controller/LoginController.java) |
| Jakarta Persistence and Spring Data JPA | Define object-to-table mappings and provide repository operations. | [Entities](../src/main/java/com/genpact/online_shopping_app/entity) and [repositories](../src/main/java/com/genpact/online_shopping_app/repository) |
| Hibernate ORM | Interpret the JPA annotations, turn Java operations into SQL and update table definitions. | `spring.jpa.hibernate.ddl-auto=update` in [settings](../src/main/resources/application.properties) |
| JDBC, MySQL Connector/J and MySQL Server | JDBC is the Java database interface. Connector/J speaks to MySQL. MySQL stores the actual rows. | `mysql-connector-j`, `com.mysql.cj.jdbc.Driver`, `jdbc:mysql://localhost:3307/online_shopping_application` |
| Spring Boot Test and JUnit Jupiter | Start the application context during the test phase. | [contextLoads](../src/test/java/com/genpact/online_shopping_app/OnlineShoppingApp10ApplicationTests.java) |

**Declared dependencies and actual use.** The POM also includes Spring Data JDBC, `javax.servlet:jstl` 1.2 and optional DevTools. The verified startup found six JPA repositories. The original JSPs use Java scriptlets and Expression Language to display data. A library in a POM only tells you that it is available. Follow the method calls to explain what a feature uses.

The build uses `war` packaging. Runtime logs from the walkthrough showed Tomcat 10.1.18 and Hibernate 6.4.1.Final. MySQL 8.4 was the local test server. The project configures a MySQL connection and does not pin a MySQL Server release.

## 3. Read the folders in this order

The Java base package is [com.genpact.online_shopping_app](../src/main/java/com/genpact/online_shopping_app). Start at `src/main`.

| Open | What to look for |
| --- | --- |
| [OnlineShoppingApp10Application.java](../src/main/java/com/genpact/online_shopping_app/OnlineShoppingApp10Application.java) | `main` calls `SpringApplication.run`. This is the entry point for the executable WAR. |
| [ServletInitializer.java](../src/main/java/com/genpact/online_shopping_app/ServletInitializer.java) | Tells a servlet container which Spring Boot class to use when deploying the WAR that way. |
| [resources/application.properties](../src/main/resources/application.properties) | Web port, database connection, Hibernate dialect and JSP folder. |
| [webapp](../src/main/webapp) | Three root JSPs for login, registration and product entry, plus the CSS file. |
| [webapp/WEB-INF/views](../src/main/webapp/WEB-INF/views) | Twenty JSPs used for screens and results. Open the application route in the browser to see a view. |
| [controller](../src/main/java/com/genpact/online_shopping_app/controller) | Six classes handle registration, login, vendor, user, order and admin requests. |
| [service](../src/main/java/com/genpact/online_shopping_app/service) | Six interfaces describe operations. Six `Impl` classes implement them. |
| [repository](../src/main/java/com/genpact/online_shopping_app/repository) | Six interfaces access stored rows. Five extend `CrudRepository`. The order repository extends `JpaRepository`. |
| [entity](../src/main/java/com/genpact/online_shopping_app/entity) | Seven mapped Java classes define the data model. |
| [OnlineShoppingException.java](../src/main/java/com/genpact/online_shopping_app/exception/OnlineShoppingException.java) | A custom checked exception that takes a message. Controllers catch it and select error views. |

There are 34 main Java files, one Java test and 23 JSPs. The generated `target` directory appears after building. Source files remain in `src`.

## 4. What happens when you start Java?

1. The Java runtime opens the executable WAR and calls `main`.
2. `@SpringBootApplication` enables Spring Boot configuration and scanning under the main package. Spring creates managed objects called **beans**, including the controllers and services.
3. Spring Data provides repository implementations. `@Autowired` connects a controller to its services and each service to its repository. For example, the field typed `OrderService` receives the `OrderServiceImpl` bean.
4. The data source opens connections using the JDBC URL and database environment values. Hibernate reads the entities and updates the schema in the database you created. The two initial role rows are a [separate setup step](SETUP.md).
5. Tomcat accepts requests on port `9977`. Spring MVC's `DispatcherServlet` looks up mapped requests. The configured JSP prefix and suffix resolve a logical name such as `cart_view` to `/WEB-INF/views/cart_view.jsp`.

## 5. Read one request from the form to the screen

Open [login.jsp](../src/main/webapp/login.jsp) and [LoginController.java](../src/main/java/com/genpact/online_shopping_app/controller/LoginController.java) side by side.

1. The form declares `action="login"` and `method="post"`. The three field names are `email`, `password` and `role`.
2. Clicking **Login** sends `POST /login`. `@PostMapping("/login")` selects `loginByRole`.
3. `@RequestParam` binds the submitted strings to arguments. Spring converts the role value to an `Integer`.
4. The method loads user and vendor lists through their services. For `101` it compares the entered details with users. For `102` it compares them with vendors.
5. A user match stores `activeUser` in the session and selects `user_index`. A vendor match stores `activeVendor` and selects `vendor_index`.
6. The form sends `103` for Admin. The controller's final `else` branch compares the two configured admin values and selects `admin_index` on success. It does not read the `admin` table or create a corresponding admin session attribute.
7. On an unsuccessful match, the method adds an `error` value and chooses `errorPage_view`. On success, the selected JSP renders the role's home page.

**Request or session?** A model attribute such as `productList` is for the page being rendered. A session attribute such as `activeUser` remains available for later requests from the same session. The MySQL row persists even when the browser session ends.

## 6. Follow the product and cart

| Action | Methods to follow in order | Database effect |
| --- | --- | --- |
| Register User | `registerUser` → `userService.registerUser` → `userRepository.save` | Insert a user with role 101. |
| Register Vendor | `registerUser` → `vendorService.register` → `vendorRepository.save` | Insert a vendor with role 102. |
| Add Product | `VendorController.addNewProduct` → `ProductServiceImpl.addNewProduct` → `productRepository.save` | Insert a product. |
| Show products | `UserController.viewAllProducts` → `ProductServiceImpl.viewAllProducts` → `findAll` | Read products and send `productList` to the JSP. |
| Add to cart | `UserController.addToCart` → `CartServiceImpl.addToCart` → `cartRepository.save` | Insert a cart row with the product ID, user ID and quantity. |
| Open cart | `viewAllCartItems` → `viewAllByVirtualId` → `findAllByVirtualId` | Read the signed-in user's rows and load products for display. |
| Change quantity | `updateCart` → `setQuantity` → `addToCart` → `save` | Update the cart row that already has an ID. |

**Understand the two IDs.** `vProductId` holds the product ID. `virtualId` holds the customer ID. A third value, `cartId`, identifies the cart row itself. They can all be `1` in the first example even though each means something different.

## 7. Trace the exact order calculation

Open [cart_view.jsp](../src/main/webapp/WEB-INF/views/cart_view.jsp), [OrderController.placedOrder](../src/main/java/com/genpact/online_shopping_app/controller/OrderController.java), [CartServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/CartServiceImpl.java) and [OrderEntity](../src/main/java/com/genpact/online_shopping_app/entity/OrderEntity.java).

1. Each cart row has a **Place Order** form. For cart row 1 the browser sends `GET /view/all/order/1`. `@PathVariable` binds the final number to `cartId`.
2. The controller reads `activeUser` from the session and copies the user's ID into `virtualId`.
3. `cartService.getCartById(cartId)` calls `cartRepository.findById(cartId).orElse(null)`. A missing cart leads to `OnlineShoppingException`.
4. The method reads `cart.getQuantity()`, which is `2`, loads the product list and matches `product.getProductId()` with `cart.getvProductId()`.
5. It calculates the amount and records the current local time. These are the actual expressions in the controller.

```java
Float totalAmount = (float) (product.getPrice() * quantity);
LocalDateTime orderDate = LocalDateTime.now();
```

6. `product.getPrice()` is the integer `500`. Java multiplies the integers first and then converts `1000` to a floating-point value, `1000.0`. The method creates an `OrderEntity` and sets its cart, date, amount and customer ID.
7. The controller also adds the object to its in-memory `orderList`. The persistent write happens through [OrderService.placeOrder](../src/main/java/com/genpact/online_shopping_app/service/OrderService.java), [OrderServiceImpl.placeOrder](../src/main/java/com/genpact/online_shopping_app/service/OrderServiceImpl.java) and [OrderRepository.save](../src/main/java/com/genpact/online_shopping_app/repository/OrderRepository.java). `save` is inherited, so you will not see a hand-written insert in `OrderRepository.java`.
8. Hibernate uses the mapping to insert the row into `order_entity`. The result returns to the controller.

```java
mv.addObject("viewOrder", orderService.placeOrder(o));
mv.setViewName("order_details");
```

9. The key `viewOrder` is the name [order_details.jsp](../src/main/webapp/WEB-INF/views/order_details.jsp) reads with `${viewOrder}`. The page displays the object's text representation.
10. **Track Order** sends `/ordersView`. [UserController](../src/main/java/com/genpact/online_shopping_app/controller/UserController.java) uses `findByVirtualId` through the order service. **Admin → Orders** sends `/orders`. [AdminController](../src/main/java/com/genpact/online_shopping_app/controller/AdminController.java) asks for all orders. Both controllers also load product and cart lists for their JSPs.

## 8. Read the Java vocabulary in context

| Term | Concrete example |
| --- | --- |
| Class, object and constructor | `Cart` defines the fields. `new Cart(productId, userId, quantity)` creates one object and sets those fields. |
| Encapsulation | `quantity` is private. `getQuantity()` reads it and `setQuantity(2)` changes it. |
| Interface and implementation | `OrderService` defines an operation. `OrderServiceImpl` supplies its Java body. |
| Generics | `List<Product>` is a list of products. `JpaRepository<OrderEntity, Integer>` works with orders whose key type is Integer. |
| Collection and loop | `for (Product product : productList)` examines products one at a time to find the required ID. |
| Optional | `findById` can return a result with no value. Cart lookup uses `orElse(null)` and product editing checks `isPresent()`. |
| Exception | `try` contains the work and `catch` handles a failure. The order controller catches the custom exception and `DataIntegrityViolationException`. |
| JSP scriptlet and expression | `<% ... %>` runs Java statements in a JSP. `<%= ... %>` prints an expression. `${viewOrder}` is JSP Expression Language. |

**Revision exercise** · Start with a product priced at ₹250 and a cart quantity of three. Predict the saved value before opening the code. The answer is `750.0`. The order handler leaves the cart row and stock unchanged. Find the method and verify which fields it sets.

[Previous · Shopping walkthrough](WALKTHROUGH.md) · [Next · Understand MySQL](DATABASE.md)
