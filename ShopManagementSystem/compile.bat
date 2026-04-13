@echo off
echo =============================
echo Compiling Shop Management System
echo =============================

set JAVAFX_PATH=C:\Users\dhruv\Downloads\New folder\openjfx-25.0.1_windows-x64_bin-sdk\javafx-sdk-25.0.1\lib

set MYSQL_JAR=lib\mysql-connector-j-9.5.0.jar
set ITEXT_JAR=lib\itextpdf-5.5.13.3.jar

set MYSQL_JAR=lib/mysql-connector-j-9.5.0.jar
set PDFBOX_CORE=lib/pdfbox-3.0.3.jar
set PDFBOX_IO=lib/pdfbox-io-3.0.3.jar
set PDFBOX_FONT=lib/fontbox-3.0.3.jar
set COMMONS_IO=lib/commons-io-2.15.0.jar
set COMMONS_LOG=lib/commons-logging-1.2.jar

javac --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml ^
 -cp ".;%MYSQL_JAR%;%PDFBOX_CORE%;%PDFBOX_IO%;%PDFBOX_FONT%;%COMMONS_IO%;%COMMONS_LOG%" ^
 -d bin ^
 src\com\shop\management\MainApp.java ^
 src\com\shop\management\*.java ^
 src\com\shop\management\controllers\*.java ^
 src\com\shop\management\models\*.java ^
 src\com\shop\management\database\*.java ^
 src\com\shop\management\utils\*.java


xcopy /E /Y "resources" "bin" >nul

echo ✓ Compilation finished!
pause

