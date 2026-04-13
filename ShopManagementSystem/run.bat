@echo off
echo =============================
echo Running Shop Management System
echo =============================

set JAVAFX_PATH=C:\Users\dhruv\Downloads\New folder\openjfx-25.0.1_windows-x64_bin-sdk\javafx-sdk-25.0.1\lib

set MYSQL_JAR=lib\mysql-connector-j-9.5.0.jar
set ITEXT_JAR=lib\itextpdf-5.5.13.3.jar

set PDFBOX_CORE=lib/pdfbox-3.0.3.jar
set PDFBOX_IO=lib/pdfbox-io-3.0.3.jar
set PDFBOX_FONT=lib/fontbox-3.0.3.jar
set COMMONS_IO=lib/commons-io-2.15.0.jar
set COMMONS_LOG=lib/commons-logging-1.2.jar

java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml ^
 -cp "bin;%MYSQL_JAR%;%PDFBOX_CORE%;%PDFBOX_IO%;%PDFBOX_FONT%;%COMMONS_IO%;%COMMONS_LOG%" ^
 com.shop.management.MainApp


pause
