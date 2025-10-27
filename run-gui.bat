@echo off
REM ========================================
REM Medicine Reminder App - GUI Launcher
REM ========================================
REM This script runs the JavaFX GUI version of the Medicine Reminder application.
REM 
REM Prerequisites:
REM   - Java 17+ installed and on PATH
REM   - JavaFX SDK extracted to a location on your machine
REM
REM Setup:
REM   1. Update JAVAFX_PATH below to point to your JavaFX SDK lib folder
REM   2. Ensure Java is installed (test with: java -version)
REM   3. Double-click this file to run the app
REM ========================================

echo.
echo ========================================
echo  Medicine Reminder App - Starting...
echo ========================================
echo.

REM ========================================
REM CONFIGURATION - UPDATE THIS PATH!
REM ========================================
REM Set the path to your JavaFX SDK lib folder
REM Examples:
REM   set JAVAFX_PATH=C:\javafx-sdk-25\lib
REM   set JAVAFX_PATH=C:\javafx-sdk-21\lib
REM   set JAVAFX_PATH=%~dp0javafx-sdk-25\lib  (if bundled with app)

set JAVAFX_PATH=C:\javafx-sdk-25\lib

REM ========================================
REM AUTO-DETECT PROJECT DIRECTORY
REM ========================================
set SCRIPT_DIR=%~dp0
set APP_CLASSES=%SCRIPT_DIR%target\classes
set LIB_DIR=%SCRIPT_DIR%lib

REM ========================================
REM BUILD CLASSPATH
REM ========================================
REM Check if lib folder exists (for bundled distribution)
if exist "%LIB_DIR%" (
    echo [INFO] Using bundled libraries from lib folder
    set CLASSPATH=%APP_CLASSES%;%LIB_DIR%\*
) else (
    echo [INFO] Using Maven repository libraries
    REM Use dependencies from Maven local repository
    set M2_REPO=%USERPROFILE%\.m2\repository
    set CLASSPATH=%APP_CLASSES%;%M2_REPO%\org\xerial\sqlite-jdbc\3.42.0.0\sqlite-jdbc-3.42.0.0.jar;%M2_REPO%\com\fasterxml\jackson\core\jackson-databind\2.15.2\jackson-databind-2.15.2.jar;%M2_REPO%\com\fasterxml\jackson\core\jackson-core\2.15.2\jackson-core-2.15.2.jar;%M2_REPO%\com\fasterxml\jackson\core\jackson-annotations\2.15.2\jackson-annotations-2.15.2.jar;%M2_REPO%\org\controlsfx\controlsfx\11.1.2\controlsfx-11.1.2.jar;%M2_REPO%\org\slf4j\slf4j-simple\2.0.7\slf4j-simple-2.0.7.jar;%M2_REPO%\org\slf4j\slf4j-api\2.0.7\slf4j-api-2.0.7.jar
)

REM ========================================
REM VALIDATION CHECKS
REM ========================================
echo [CHECK] Verifying Java installation...
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java is not installed or not on PATH
    echo [ERROR] Please install Java 17 or higher from:
    echo [ERROR]   - https://adoptium.net/
    echo [ERROR]   - https://www.oracle.com/java/technologies/downloads/
    echo.
    pause
    exit /b 1
)
echo [OK] Java found

echo [CHECK] Verifying JavaFX SDK...
if not exist "%JAVAFX_PATH%" (
    echo [ERROR] JavaFX SDK not found at: %JAVAFX_PATH%
    echo [ERROR] Please:
    echo [ERROR]   1. Download JavaFX SDK from https://gluonhq.com/products/javafx/
    echo [ERROR]   2. Extract it to a folder (e.g., C:\javafx-sdk-25)
    echo [ERROR]   3. Update JAVAFX_PATH in this script to point to the lib folder
    echo.
    pause
    exit /b 1
)
echo [OK] JavaFX SDK found

echo [CHECK] Verifying application classes...
if not exist "%APP_CLASSES%" (
    echo [ERROR] Application classes not found at: %APP_CLASSES%
    echo [ERROR] Please compile the project first using: mvn clean compile
    echo.
    pause
    exit /b 1
)
echo [OK] Application classes found

REM ========================================
REM RUN APPLICATION
REM ========================================
echo.
echo [START] Launching Medicine Reminder App...
echo [INFO] JavaFX SDK: %JAVAFX_PATH%
echo [INFO] Classpath: %CLASSPATH%
echo.

java --module-path "%JAVAFX_PATH%" --add-modules javafx.controls,javafx.fxml -cp "%CLASSPATH%" com.medicinereminder.Main

REM ========================================
REM ERROR HANDLING
REM ========================================
if errorlevel 1 (
    echo.
    echo ========================================
    echo  Application Error
    echo ========================================
    echo [ERROR] The application failed to start.
    echo [ERROR] Common issues:
    echo [ERROR]   1. JavaFX SDK path is incorrect
    echo [ERROR]   2. Missing dependencies (check lib folder or Maven repo)
    echo [ERROR]   3. Java version mismatch
    echo.
    echo [HELP] For detailed troubleshooting, see README.md
    echo.
) else (
    echo.
    echo [EXIT] Application closed successfully
)

pause
