# Keep orders with MySQL

[Project overview](../README.md) · [Start with the temporary demo](FIRST-RUN.md)

The default demo stores data in memory. Use this optional setup to keep orders when the server stops. Use a **new, empty local database**. The schema in this portfolio edition differs from the earlier project. There is no automatic import.

## 1. Prepare a separate database

1. Complete the [Java setup](FIRST-RUN.md) and run `.\mvnw.cmd clean verify` from the folder containing `pom.xml`. Stop any running demo with **Ctrl+C**.
2. If MySQL is missing, install [MySQL Community Server](https://dev.mysql.com/downloads/mysql/) for your platform. Use a local development instance and note its port. The steps below use MySQL 8.4 and port 3306.
3. Connect to the local server with an account allowed to create databases and users. Use MySQL Workbench or the MySQL command-line client. With Workbench, open the local connection and a new SQL tab.
4. Run the statements below **once**. If the name `shop_demo` or `local_shop` is already in use, choose unused names and update the PowerShell settings to match. Leave existing data alone.

```sql
CREATE DATABASE shop_demo CHARACTER SET utf8mb4;
CREATE USER 'local_shop'@'127.0.0.1' IDENTIFIED BY RANDOM PASSWORD;
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON shop_demo.* TO 'local_shop'@'127.0.0.1';
```

5. Copy the generated password from the result of `CREATE USER` into your password manager. The database user is for the Java application. A customer or store administrator signs in separately through the web page.

## 2. Configure the current PowerShell window

Open PowerShell in the project folder and run these lines. The prompt hides the database password while you type. Keep this terminal open for the next step.

```powershell
$env:SHOP_DB_URL = 'jdbc:mysql://127.0.0.1:3306/shop_demo'
$env:SHOP_DB_USER = 'local_shop'
$secret = Read-Host 'Database password' -AsSecureString
$env:SHOP_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
Remove-Variable secret
```

**Optional administrator** — on the first launch with an empty accounts table, set both of the following values. Choose a different password of at least 10 characters and at most 72 UTF-8 bytes. Skip this block if you only need customer and vendor accounts.

```powershell
$env:SHOP_ADMIN_EMAIL = 'admin@example.test'
$secret = Read-Host 'New local store admin password' -AsSecureString
$env:SHOP_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password
Remove-Variable secret
```

## 3. Start the persistent version

```powershell
java -jar .\target\online-shopping-app.war --spring.profiles.active=mysql
```

Look for the active `mysql` profile and `Started OnlineShoppingApp`. Open [the local shop](http://127.0.0.1:9977/). There are no one-click sample accounts or preloaded products in this mode. Hibernate creates the tables in the selected local database.

## 4. Verify persistence

1. Register a **Vendor** with fictional details, then sign in.
2. Add **Arc Headphones** under Audio for `89.00` with stock `12`. Add **Loop Bottle** under Travel for `24.50` with stock `15`. Enter a short description for each.
3. Sign out. Register a **Customer** with a different email and sign in. Order two pairs of headphones and one bottle. The receipt total should be **$202.50**.
4. Press **Ctrl+C** in PowerShell. Clear the optional admin settings before starting again. The stored account keeps its original password.

```powershell
Remove-Item Env:SHOP_ADMIN_EMAIL, Env:SHOP_ADMIN_PASSWORD -ErrorAction SilentlyContinue
java -jar .\target\online-shopping-app.war --spring.profiles.active=mysql
```

5. Sign in again as the same customer. Open **My orders**. Verify that the $202.50 receipt is still there and the cart is empty.
6. Optionally run these read-only queries in the MySQL client.

```sql
USE shop_demo;
SELECT id, total_amount FROM shop_orders;
SELECT product_name, stock_quantity FROM shop_products;
SELECT COUNT(*) AS remaining_cart_lines FROM cart_items;
```

For this single order on a new database, the stock counts should be 10 and 14, with zero cart rows. Stop the app and close the PowerShell window to discard its temporary environment settings.

## Common issues

- **Access denied** — check the host, port, database user and database password. The web sign-in password belongs to a different account.
- **Empty shop** — create a vendor listing. The eight sample products only appear in the temporary demo.
- **Sample buttons still visible** — check the launch command. `Run-Demo.cmd` always starts the temporary profile.
- **Existing accounts and no admin** — the setup creates the first admin only while the account table is empty. For a separate test with admin access, use another new database.

The environment variables belong in the current terminal session. Keep them out of source files and screenshots. For the SQL syntax, see the [MySQL 8.4 account documentation](https://dev.mysql.com/doc/refman/8.4/en/create-user.html).
