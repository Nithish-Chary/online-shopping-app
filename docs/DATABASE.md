# 4 · Read the MySQL database

[Project home](../README.md) · [Setup](SETUP.md) · [Shopping walkthrough](WALKTHROUGH.md) · [Java and Spring](REVISION.md) · **MySQL** · [Routes and review](REFERENCE.md)

**MySQL is the database management system (DBMS).** It runs as a separate server. The project uses the database `online_shopping_application`. Inside it, a table groups similar records, a row is one record, and a column stores one piece of information. SQL is the language used to query those records.

Use a [fresh local database](SETUP.md). The queries in this chapter only read data. Run them after the example in the [walkthrough](WALKTHROUGH.md).

## 1. Find the database connection

Read [application.properties](../src/main/resources/application.properties). The JDBC URL is `jdbc:mysql://localhost:3307/online_shopping_application`.

| Setting | Meaning |
| --- | --- |
| `jdbc:mysql` | Java uses the MySQL JDBC driver, Connector/J. |
| `localhost:3307` | The original server address and MySQL port. The app's web port is 9977. |
| `online_shopping_application` | The database name to select in Workbench. |
| `org.hibernate.dialect.MySQLDialect` | Hibernate uses SQL suitable for MySQL. |
| `spring.jpa.hibernate.ddl-auto=update` | Compare the mapped entities with existing tables and apply schema updates at startup. It does not insert the initial role values. |

```sql
USE online_shopping_application;
SELECT DATABASE(), @@port;
SHOW TABLES;
```

## 2. Match all seven tables to Java

A **primary key** uniquely identifies one row. A **foreign key** makes MySQL check that a referenced row exists. A plain integer can also carry another row's ID in Java without a database constraint.

| Java entity and table | Primary key | Other columns in the verified database |
| --- | --- | --- |
| [Role](../src/main/java/com/genpact/online_shopping_app/entity/Role.java) · `role` | `role_id` | `role_name` |
| [User](../src/main/java/com/genpact/online_shopping_app/entity/User.java) · `user` | `id` | `email`, `password`, `phone`, `user_name`, `role_id` |
| [Vendor](../src/main/java/com/genpact/online_shopping_app/entity/Vendor.java) · `vendor` | `id` | `email`, `password`, `phone`, `vendor_name`, `role_id` |
| [Admin](../src/main/java/com/genpact/online_shopping_app/entity/Admin.java) · `admin` | `id` | `email`, `password`, `phone` |
| [Product](../src/main/java/com/genpact/online_shopping_app/entity/Product.java) · `product` | `product_id` | `category`, `price`, `product_description`, `product_name`, `stock_quantity` |
| [Cart](../src/main/java/com/genpact/online_shopping_app/entity/Cart.java) · `cart` | `cart_id` | `quantity`, `v_product_id`, `virtual_id` |
| [OrderEntity](../src/main/java/com/genpact/online_shopping_app/entity/OrderEntity.java) · `order_entity` | `order_id` | `order_date`, `total_amount`, `virtual_id`, `cart_id` |

An entity can create a table even when a screen does not use that table. For example, the `admin` table exists, while the admin login compares the configured values directly. The product table has no vendor ID. The original catalogue is shared across vendors.

## 3. Know which relationships MySQL enforces

```mermaid
erDiagram
    ROLE ||--o{ USER : "role_id"
    ROLE ||--o{ VENDOR : "role_id"
    CART ||--o| ORDER_ENTITY : "unique cart_id"
```

The diagram describes the normal registration and order flow. In the generated schema, the three foreign-key columns are the ones below. The Java annotations do not explicitly make these join columns mandatory.

| Referencing column | Target | Practical meaning |
| --- | --- | --- |
| `user.role_id` | `role.role_id` | Many users can share role 101. |
| `vendor.role_id` | `role.role_id` | Many vendors can share role 102. |
| `order_entity.cart_id` | `cart.cart_id` | The join column is unique. One specific cart row can appear in at most one order. |

**Links kept as numbers in the Java code**

| Stored number | Compared with | Example |
| --- | --- | --- |
| `cart.v_product_id` | `product.product_id` | Select the USB Mouse when displaying a cart. |
| `cart.virtual_id` | `user.id` | Find this user's cart rows. |
| `order_entity.virtual_id` | `user.id` | Find this user's order history. |

The [Cart class](../src/main/java/com/genpact/online_shopping_app/entity/Cart.java) has commented-out relationship annotations. Java ignores those lines. The active fields are integers. Use this query to check the actual constraints for yourself.

```sql
SELECT table_name, column_name, referenced_table_name, referenced_column_name
FROM information_schema.key_column_usage
WHERE table_schema = DATABASE()
  AND referenced_table_name IS NOT NULL
ORDER BY table_name, column_name;
```

## 4. Decode the JPA annotations

| Annotation | What to look for |
| --- | --- |
| `@Entity` | Hibernate maps objects of this class to rows. |
| `@Table(name="cart")` | Sets a table name explicitly. Other names can come from the class naming convention. |
| `@Id` | Marks the primary key field. |
| `@GeneratedValue(strategy=GenerationType.IDENTITY)` | MySQL generates the ID when a new row is inserted. Five entities use this strategy. Role and Admin have assigned IDs. |
| `@Column(name="id")` | Maps the Java field to the specified column, as with `User.userId`. |
| `@ManyToOne` | Multiple account rows can reference one role. |
| `@OneToOne(cascade = CascadeType.ALL)` | The order references one cart. JPA can propagate persistence operations from the order to its cart. |
| `@JoinColumn(name = "cart_id", unique=true)` | Stores the link on the order row and prevents a second order from using the same non-null cart ID. |

Check the generated SQL definition with `SHOW CREATE TABLE order_entity;`. Look for the primary key, the unique index on `cart_id` and the foreign key to `cart`.

## 5. Watch the rows change

Assume a new database. On a reused database the IDs can be different. Run each query in a tab where you already selected the project database.

**After setup and registration**

```sql
SELECT role_id, role_name FROM role ORDER BY role_id;
SELECT id, user_name, role_id FROM user;
SELECT id, vendor_name, role_id FROM vendor;
```

The sample customer is Asha with role 101. The sample vendor is Sample Shop with role 102. The queries deliberately omit passwords.

**After the vendor adds the product**

```sql
SELECT product_id, product_name, category, price, stock_quantity
FROM product WHERE product_name = 'USB Mouse';
```

Look for `electronics`, `500` and `10`. The Java class uses `Integer` for both price and stock.

**After adding to the cart and changing the quantity**

```sql
SELECT c.cart_id, c.virtual_id AS user_id, c.v_product_id AS product_id,
       p.product_name, c.quantity, p.price,
       c.quantity * p.price AS expected_total
FROM cart AS c
JOIN product AS p ON p.product_id = c.v_product_id;
```

At quantity 1 the calculated result is 500. At quantity 2 it becomes 1000. The alias `expected_total` names a calculated result in this query. The cart table has no column with that name.

**After placing the order**

```sql
SELECT o.order_id, o.order_date, u.user_name, c.cart_id,
       p.product_name, c.quantity, p.price, o.total_amount,
       p.stock_quantity
FROM order_entity AS o
JOIN cart AS c ON c.cart_id = o.cart_id
JOIN product AS p ON p.product_id = c.v_product_id
JOIN user AS u ON u.id = o.virtual_id
WHERE c.virtual_id = u.id
ORDER BY o.order_id DESC;
```

Read the query one step at a time.

1. Start with the order. The alias `o` is a short name for `order_entity`.
2. Follow `o.cart_id` to the exact cart row. A `JOIN` combines rows where the `ON` condition matches.
3. Follow that cart's product ID to get the product name and price.
4. Match the order's customer ID to `user.id`. The `WHERE` clause keeps rows where the customer also matches the cart.
5. Read `o.total_amount`. The demo saved 1000. The cart row remains, and the product still has 10 in stock.

**What is permanent?** The order stores the date, total, user ID and cart link. It has no independent copy of product name, unit price or quantity. A later change to the product or cart can alter what a join shows next to the saved total.

## 6. Connect SQL to the repository layer

CRUD means Create, Read, Update and Delete. Repositories let the Java code request these operations without writing SQL for every action.

| Java operation | SQL idea | Where to find it |
| --- | --- | --- |
| `save(newProduct)` | `INSERT` a new product | [ProductServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/ProductServiceImpl.java) |
| `findAll()` | `SELECT` all rows | [VendorServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/VendorServiceImpl.java) |
| `findAllByVirtualId(id)` | Filter cart rows by the customer ID | [CartRepository](../src/main/java/com/genpact/online_shopping_app/repository/CartRepository.java) |
| `save(existingCart)` | `UPDATE` the quantity of an existing cart | [CartServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/CartServiceImpl.java) |
| `deleteById(id)` | `DELETE` a row by key | [UserServiceImpl](../src/main/java/com/genpact/online_shopping_app/service/UserServiceImpl.java) |
| `findByVirtualId(id)` | Read one customer's orders | [OrderRepository](../src/main/java/com/genpact/online_shopping_app/repository/OrderRepository.java) |

Spring Data understands method names such as `findByCategory` and `findByProductName` in [ProductRepository](../src/main/java/com/genpact/online_shopping_app/repository/ProductRepository.java). These are equality lookups. A free-text search for part of a product name is a different operation.

[Previous · Java and Spring](REVISION.md) · [Next · Route map and revision questions](REFERENCE.md)
