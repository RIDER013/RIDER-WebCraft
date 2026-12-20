@echo off
set APP_DIR=%~dp0
call "%APP_DIR%..\gradlew.bat" -p "%APP_DIR%" %*
