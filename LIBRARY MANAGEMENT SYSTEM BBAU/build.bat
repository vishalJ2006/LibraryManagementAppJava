@echo off
echo Compiling Library Management System...
if not exist out mkdir out
if not exist out\library\ui mkdir out\library\ui

javac --module-path lib --add-modules javafx.controls -d out ^
    src\library\service\*.java ^
    src\library\model\*.java ^
    src\library\ui\*.java ^
    src\library\Main.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    exit /b %errorlevel%
)

copy /Y src\library\ui\styles.css out\library\ui\styles.css >nul
copy /Y src\library\ui\library_bg.jpg out\library\ui\library_bg.jpg >nul
echo Build successful!
