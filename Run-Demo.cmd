@echo off
setlocal
cd /d "%~dp0"
echo MarketLane - Online Shopping App
echo This local demo uses temporary data and never charges a card.
echo.
where java >nul 2>nul
if errorlevel 1 goto needjava
where javac >nul 2>nul
if errorlevel 1 goto needjava
if not exist "pom.xml" goto needfiles
if not exist ".mvn\wrapper\maven-wrapper.properties" goto needfiles
echo Running the tests and building the app. The first run needs internet.
call mvnw.cmd -B -ntp clean verify
if errorlevel 1 goto failed
echo.
echo Wait for Started OnlineShoppingApp, then open http://127.0.0.1:9977/
echo Leave this window open. Press Ctrl+C to stop the app.
java -jar target\online-shopping-app.war --spring.profiles.active=demo
if errorlevel 1 goto failed
exit /b 0
:needjava
echo Install JDK 17 or 21, add Java to PATH, then reopen this file.
echo See docs\FIRST-RUN.md for the steps.
pause
exit /b 1
:needfiles
echo Extract the whole ZIP and keep the .mvn folder beside this file.
pause
exit /b 1
:failed
echo Please read the first error above and see docs\FIRST-RUN.md.
pause
exit /b 1
