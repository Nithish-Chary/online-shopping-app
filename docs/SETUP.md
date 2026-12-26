# 1 · Run the project on your computer

[Project home](../README.md) · **Setup** · [Shopping walkthrough](WALKTHROUGH.md) · [Java and Spring](REVISION.md) · [MySQL](DATABASE.md) · [Routes and review](REFERENCE.md)

The goal is to open the blue **Login** page, register two fictional accounts and save one order in MySQL. Use a **new local database**. Hibernate can change tables at startup, including during the test. Keep this demo on your own computer. The original code stores passwords as text and can display them after registration. Use disposable details throughout.

## Step 1 · Identify what runs where

| Where you work | What happens there |
| --- | --- |
| Windows PowerShell | Run Java, build the project with Maven and start the server. |
| MySQL Workbench or the MySQL client | Run the SQL blocks. MySQL Server holds the data. Workbench is a separate tool for talking to it. |
| Web browser | Use the app at `http://127.0.0.1:9977/login.jsp`. This address works on the computer running Java. |

**Keep the ports separate.** The browser talks to the Java application on **9977**. Java talks to MySQL on **3307** in [application.properties](../src/main/resources/application.properties). The database name is `online_shopping_application`.

## Step 2 · Install and check the tools

1. Install a [Java Development Kit](https://adoptium.net/temurin/releases/?version=17) for your operating system. Choose **JDK 17**. On Windows, enable the installer options for `PATH` and `JAVA_HOME` if offered. Reopen PowerShell after installation.
2. Install [MySQL Community Server](https://dev.mysql.com/downloads/mysql/) locally. The walkthrough was checked with MySQL 8.4. Use TCP port `3307` for a new installation that matches this project. If you already use `3306`, keep it and use the optional setting in step 5. Remember your local administrator password.
3. Open [MySQL Workbench](https://dev.mysql.com/downloads/workbench/) or a MySQL command-line client. Create a local TCP connection with host `127.0.0.1`, your actual MySQL port and a local administrator account. Test it, connect and open a SQL tab.
4. In PowerShell, check the compiler and runtime.

```powershell
java -version
javac -version
```

Both should show version **17**. The project includes the Maven Wrapper, so a separate Maven installation is optional. The executable WAR starts Tomcat for you.

## Step 3 · Get the source and find the right folder

1. Open the [repository](https://github.com/Nithish-Chary/online-shopping-app). Choose **Code → Download ZIP**, then **Extract All**. Keep the hidden `.mvn` folder. Alternatively, use the Git commands below.
2. Open the extracted folder that contains `pom.xml`, `mvnw.cmd` and `src`. In File Explorer, type `powershell` into that folder's address bar and press Enter. This is the **project root**.
3. If you prefer an editor, open this folder as a Maven project. In Eclipse or Spring Tool Suite, choose **File → Import → Maven → Existing Maven Projects**, select this folder and finish. In IntelliJ IDEA, open `pom.xml` as a project. Select JDK 17. The following steps run in PowerShell, so you can keep the editor for reading the code.

**Git alternative** (skip these two commands if you extracted the ZIP)

```powershell
git clone https://github.com/Nithish-Chary/online-shopping-app.git
cd online-shopping-app
```

Check the wrapper from the project root.

```powershell
.\mvnw.cmd -v
```

Look for **Apache Maven 3.9.5** and **Java 17**. The first run needs internet access to download Maven and dependencies. The [wrapper settings](../.mvn/wrapper/maven-wrapper.properties) fix the Maven version.

## Step 4 · Create an empty MySQL database and a local account

In your **MySQL** tab, run the first query. Confirm the actual port. If a database with this name already contains data, leave it alone and use a separate local instance for this exercise.

```sql
SELECT VERSION(), @@port;
SHOW DATABASES LIKE 'online_shopping_application';
```

On a fresh local MySQL 8.4 instance, run these statements once. Run the `CREATE USER` line separately so you can copy the generated password from its result. Keep it private.

```sql
CREATE DATABASE online_shopping_application CHARACTER SET utf8mb4;

CREATE USER 'shop_local'@'127.0.0.1' IDENTIFIED BY RANDOM PASSWORD;

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
ON online_shopping_application.* TO 'shop_local'@'127.0.0.1';
```

The administrator creates the database. The app uses `shop_local` for that database. The first four permissions let the app read and change rows. The others let Hibernate create and update the tables, indexes and relationships. This project supplies Java mappings. It does not include a copy of an existing MySQL server or customer records.

## Step 5 · Set the four local values in PowerShell

Keep using **one PowerShell window** from now on. Paste the block. When asked for the MySQL password, enter the one generated in step 4. For the admin password, choose a new disposable value for this demo. The masked prompts keep it out of the command history.

```powershell
$env:SHOP_DB_USER = 'shop_local'
$dbSecret = Read-Host 'MySQL password for shop_local' -AsSecureString
$env:SHOP_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $dbSecret).Password
$env:SHOP_ADMIN_EMAIL = 'admin@example.test'
$adminSecret = Read-Host 'Choose a local demo admin password' -AsSecureString
$env:SHOP_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', $adminSecret).Password
$env:SERVER_ADDRESS = '127.0.0.1'
```

The first two settings connect Java to MySQL. The other pair is for the **Admin** choice on the login page. `SERVER_ADDRESS` keeps the demo bound to this computer. Vendor and User accounts will be created in the browser.

**Only if MySQL uses 3306**, run the following line in the same terminal. For a different port, substitute the number from step 4. Spring Boot reads this setting at runtime and the source file stays unchanged.

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/online_shopping_application'
```

<details>
<summary>macOS or Linux with Bash</summary>

Open Bash from the project root. Use `bash ./mvnw -v` to check the wrapper, then run these commands instead of the PowerShell block.

```bash
export SHOP_DB_USER=shop_local
read -rs -p 'MySQL password for shop_local: ' SHOP_DB_PASSWORD
echo
export SHOP_DB_PASSWORD
export SHOP_ADMIN_EMAIL=admin@example.test
read -rs -p 'Choose a local demo admin password: ' SHOP_ADMIN_PASSWORD
echo
export SHOP_ADMIN_PASSWORD
export SERVER_ADDRESS=127.0.0.1
```

If you use port 3306, run `export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/online_shopping_application'`. Build with `bash ./mvnw clean package`, then use the same `java -jar` command below.

</details>

## Step 6 · Compile, test and package

In the same **PowerShell** window, run the wrapper.

```powershell
.\mvnw.cmd clean package
```

1. `clean` removes the previous Maven build output under `target`.
2. Maven reads [pom.xml](../pom.xml), downloads libraries and compiles the Java files.
3. [The original test](../src/test/java/com/genpact/online_shopping_app/OnlineShoppingApp10ApplicationTests.java) starts the Spring context. It uses MySQL, so the server and connection settings must already work.
4. `package` builds `target/online_shopping_app-0.0.1-SNAPSHOT.war`. A WAR is a web application archive with compiled classes, libraries and web pages.

Look for **Tests run: 1**, zero failures and errors, and **BUILD SUCCESS**. The single test checks startup. The next chapter checks the shopping behaviour separately.

## Step 7 · Start the server

```powershell
java -jar target/online_shopping_app-0.0.1-SNAPSHOT.war
```

Leave the process running. Wait for `Started OnlineShoppingApp10Application` and port `9977`. Spring reads the configuration, connects to MySQL and uses Hibernate to update the table definitions. You can now switch to your MySQL tab without closing PowerShell.

## Step 8 · Add the two required roles before registration

In **MySQL**, run these checks.

```sql
USE online_shopping_application;
SHOW TABLES;
SELECT role_id, role_name FROM role ORDER BY role_id;
```

Expect seven tables named `admin`, `cart`, `order_entity`, `product`, `role`, `user` and `vendor`. If the role table is empty, run the insert **once**.

```sql
INSERT INTO role (role_id, role_name)
VALUES (101, 'user'), (102, 'vendor');

SELECT role_id, role_name FROM role ORDER BY role_id;
```

| role_id | role_name | Used during |
| --- | --- | --- |
| 101 | user | Customer registration |
| 102 | vendor | Vendor registration |

If both rows already exist, skip the insert. If just one is missing, insert only that missing pair. [RegistrationController](../src/main/java/com/genpact/online_shopping_app/controller/RegistrationController.java) creates a Java role with a known ID. It saves the account, and MySQL expects the referenced role to exist. Hibernate creates the table but supplies no starting rows. **103** is a login option for the admin. That branch reads the two admin environment values directly.

## Step 9 · Open the app

Open [the login page](http://127.0.0.1:9977/login.jsp) in your browser. The address ends with `/login.jsp`. The root address alone can return a missing page.

<img src="images/login.png" width="550" alt="Original blue login page with email, password, role and Sign up here">

Choose **Sign up here** and continue to the [walkthrough with screenshots](WALKTHROUGH.md).

## Step 10 · Stop and restart later

Press **Ctrl+C** in the Java window when you finish. Close that terminal to discard its temporary settings. MySQL keeps the saved rows. On a later day, start MySQL, open the project folder, repeat step 5 and run step 7. Rebuild with step 6 if the source changed. You only need to create the database, account and roles once.

## If a step fails

| What you see | First thing to check |
| --- | --- |
| `java` or `javac` is missing | Reopen the terminal after installing the JDK. Verify `JAVA_HOME` points to JDK 17 and its `bin` is on `PATH`. |
| `mvnw.cmd` is missing | Check that the folder contains `pom.xml` and the wrapper files. Extract the entire ZIP. |
| Maven cannot download dependencies | Check connectivity to Maven Central. Retry the wrapper from the same folder. |
| `Communications link failure` | Make sure MySQL is running. Compare `@@port` with step 5 and the original port 3307. |
| `Access denied` or `Unknown database` | Check the local account, password and exact database name in steps 4 and 5. A separate IDE run needs its own environment settings. |
| Build fails during `contextLoads` | Read the first meaningful `Caused by` line and check MySQL first. The startup test needs a connection. |
| Registration reports a foreign-key error | Check both role IDs in the same database that Java is using. |
| Port 9977 already in use | Check for another running copy of this app. Stop your earlier copy with Ctrl+C before starting again. |
| Login fails or the cart is blank | Use the correct role, return to `/login.jsp` and sign in again in the same browser session. |
| A page looks plain | The JSPs use local styles and external Bootstrap files. Check internet access for the CDN. Some original result pages display only text. |

[Next · Place and verify a ₹1,000 order](WALKTHROUGH.md)
