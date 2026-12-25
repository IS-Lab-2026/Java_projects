@echo off
javac -cp "bin;lib\mysql-connector-j-8.4.0.jar" -d bin src\com\marketdecision\model\*.java src\com\marketdecision\service\*.java src\com\marketdecision\repository\*.java src\com\marketdecision\ui\*.java src\com\marketdecision\Main.java
if %errorlevel% neq 0 exit /b %errorlevel%
java -cp "bin;lib\mysql-connector-j-8.4.0.jar" com.marketdecision.ui.SwingApp