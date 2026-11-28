@echo off
call build.bat
if %errorlevel% neq 0 (
    pause
    exit /b %errorlevel%
)

echo Starting Library Management System...
java --module-path lib --add-modules javafx.controls --enable-native-access=javafx.graphics -Djavafx.cachedir=lib\.cache -cp out library.Main
