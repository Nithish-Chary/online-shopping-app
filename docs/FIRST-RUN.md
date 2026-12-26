# Your first run on Windows

[Back to the project](../README.md) · [Understand the code](CODE-GUIDE.md)

**Goal** — open the store, place one order and confirm it from three accounts. You can do this without an IDE, MySQL, a payment card or a GitHub account.

## 1. Get the files

1. If you already have the project ZIP, open **Downloads** in File Explorer. Otherwise, open the GitHub repository, select the green **Code** button and choose **Download ZIP**.
2. Right-click the ZIP and choose **Extract All**. Choose a short location such as `C:\Projects` or a folder inside Documents. Select **Extract**.
3. Open the extracted folder. If you see another folder with a similar name, open it too. Stop when you see `pom.xml`, `mvnw.cmd`, `Run-Demo.cmd` and `src` together.
4. Keep the `.mvn` folder with those files. The scripts use it to find the correct Maven version. If extensions are hidden, the file may appear as **Run-Demo**.

**Check** — double-clicking a ZIP only opens a compressed view. Use the extracted folder for all the remaining steps.

## 2. Check Java

1. Press the **Windows** key, type **PowerShell** and open it.
2. Run each command on its own line. Press **Enter** after each.

```powershell
java -version
javac -version
```

3. If both commands report 17 or both report 21, go to step 3. The first command starts Java and the second checks the compiler.
4. If either command is missing, open [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=21). Choose **Windows**, the architecture for your computer, **JDK**, version **21**, and the **MSI** installer. Most Intel and AMD laptops use **x64**. To check, open **Settings → System → About → System type**.
5. Run the installer. Enable the options for **PATH** and **JAVA_HOME** if offered. Finish the installation, close the old PowerShell window and open a new one.
6. Repeat both commands. When both show the same major version, continue.

## 3. Start the store

**Simplest route**

1. In the extracted project folder, double-click **Run-Demo.cmd** once.
2. The script checks for Java, downloads Maven and dependencies on first use, runs the Java tests, creates the application and starts it.
3. Leave the black window open. The first build may take several minutes. Look for **BUILD SUCCESS**, followed by **Started OnlineShoppingApp**. Wait another moment for the sample products to load.
4. Open [http://127.0.0.1:9977/](http://127.0.0.1:9977/) in Chrome or Edge on that same computer. The address points to your own computer.

**Manual route** — use this if you want to see each command. If the script already started the app, skip this block.

1. Click the address bar at the top of the extracted folder in File Explorer. Type `powershell` and press **Enter**.
2. Run `Get-ChildItem`. You should see `pom.xml`. If you do not, open the correct folder first.
3. Run the build and wait for **BUILD SUCCESS**.

```powershell
.\mvnw.cmd clean verify
```

4. Start the packaged application.

```powershell
java -jar .\target\online-shopping-app.war
```

5. When the server has started, open [the shop](http://127.0.0.1:9977/).

![The three demo choices at the top of the store](images/start.png)

## 4. Shop as a customer

1. Under **Try the demo**, click **Customer**. The header shows Maya, My orders and Cart 0.
2. Select **Audio**, enter `head` in Search products and press **Enter**. You should see **Arc Headphones**.
3. Select **Add to cart** and then **View cart**.
4. Type `2` in Quantity and select **Update**. Check the new amount of **$178.00**.
5. Choose **Continue shopping**. Add one **Loop Bottle** and open **Cart 3**. The count includes two pairs of headphones and one bottle.
6. Check the total of **$202.50**. Choose **Place demo order** once. No payment details are requested.
7. The receipt appears under **My orders**. Open **Cart 0** to confirm it is empty.

![The three-unit order before checkout](images/cart.png)

## 5. Check the same sale as a vendor and administrator

1. Choose **Sign out**. Leave the server running to keep your order.
2. Select **Vendor**. In **Inventory**, locate Arc Headphones. It should show 10 in stock. Loop Bottle should show 14.
3. Expand **Edit product** below Arc Headphones. Change Price to `99.00`. Leave Stock at 10 and choose **Save product**.
4. Sign out, choose **Admin** and select **Orders**. The receipt should still show two pairs at $89.00 each. The total remains $202.50.
5. Sign out and return as **Customer**. The current listing shows $99.00. **My orders** shows the original price.

![Order history keeps the old price even after the product is edited](images/receipt.png)

## 6. Try the other controls

- **Remove an item** — add another product, select **Cart**, then **Remove**. Only the cart changes.
- **Add a product** — as Vendor, select **Add product**. Enter a name, category, price, stock and description. Select **Save product**. The new listing has a bag icon. Choose **Archive** to hide it or **Relist** to bring it back.
- **Test your own account** — sign out, select **Register** and enter a fictional name, an email such as `visitor@example.test` and a unique demo password of at least 10 characters. Choose **Customer**, register and sign in. The new account has an empty order history.
- **Manage access** — sign out, choose **Admin**, find your new account and select **Disable**. You can also enable it again. The three sample accounts are protected.

## 7. Stop, restart or open the code

- Click the terminal running the app and press **Ctrl+C**. If Windows asks whether to terminate the batch job, enter **Y**. The local address now stops responding.
- To start a fresh demo, run **Run-Demo.cmd** again. To keep data across restarts, follow [the optional MySQL guide](MYSQL.md).
- To read the code in IntelliJ IDEA, select **File → Open** and choose the folder containing `pom.xml`. Set the project JDK to the version you checked and let Maven load. In VS Code, use **File → Open Folder**. The packaged command above works in either editor’s terminal.
- Read [the code guide](CODE-GUIDE.md) alongside the source. It follows the same $202.50 order.

## If something goes wrong

| What you see | What to do |
| --- | --- |
| Java is not recognized or no compiler is available | Install a full JDK. Reopen PowerShell. Check both commands from step 2. |
| The wrapper or POM cannot be found | Extract the ZIP again and open the folder that contains `pom.xml` and `.mvn`. |
| Maven cannot download a dependency | Check internet access to Maven Central. Retry with `.\mvnw.cmd -U clean verify`. |
| The build fails | Read the first error above **BUILD FAILURE**. The test details are in `target\surefire-reports`. |
| Port 9977 is busy | Stop your earlier copy or run `java -jar .\target\online-shopping-app.war --server.port=9988` and open [port 9988](http://127.0.0.1:9988/). |
| The page will not open | Check that the terminal is still running and that the browser address starts with `http://`. |
| A form stops working after a restart | Refresh the page, choose a demo role again and retry. Restarting creates a new session. |
| No sample buttons | Stop the app and start it with `--spring.profiles.active=demo` after the WAR filename. |

Keep any real database passwords out of screenshots, bug reports and commits.
