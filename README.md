# Online Shopping App

A vendor adds a USB mouse for ₹500. A user selects two, places an order and sees ₹1,000 in order history. An administrator can review the order from a separate screen. This project shows how a JSP form reaches a Java controller and how a MySQL row becomes part of the next page.

**Java 17 · Spring Boot 3.2.2 · Spring MVC · Spring Data JPA · Hibernate · MySQL · JSP · Bootstrap**

## What to open first

1. Open [pom.xml](pom.xml) for the Java version, dependencies and WAR packaging.
2. Open [application.properties](src/main/resources/application.properties) for the MySQL connection and the JSP view settings.
3. Open [login.jsp](src/main/webapp/login.jsp), then follow the submitted form into [LoginController.java](src/main/java/com/genpact/online_shopping_app/controller/LoginController.java).
4. Follow the selected cart row through [OrderController.java](src/main/java/com/genpact/online_shopping_app/controller/OrderController.java), [OrderServiceImpl.java](src/main/java/com/genpact/online_shopping_app/service/OrderServiceImpl.java) and [OrderRepository.java](src/main/java/com/genpact/online_shopping_app/repository/OrderRepository.java).

## Three roles

| Role | Login value | What the application provides |
| --- | --- | --- |
| User | 101 | Browse products, search by name, edit cart rows, order one row and view orders. |
| Vendor | 102 | Add, list, edit, filter and remove products. |
| Admin | 103 | View users, vendors, products and orders. User and vendor lists also include removal controls. |

## Project structure

The browser submits HTML forms to Spring MVC. Controllers use service classes, the services call Spring Data repositories, and Hibernate maps Java entities to MySQL tables. A controller returns a `ModelAndView` containing the page name and data for a JSP.

The application uses the original `com.genpact.online_shopping_app` package, Java dependencies, MySQL mappings, Bootstrap pages and Maven Wrapper. Four credential values are supplied through the environment in this public copy. The original database URL points to port **3307**. The application uses port **9977** and starts at [login.jsp](http://127.0.0.1:9977/login.jsp).

Use this as a **local learning project** with fictional data and throwaway passwords. The original registration page can display account details, including the submitted password. There is no payment gateway. Keep the running application on your own computer.
