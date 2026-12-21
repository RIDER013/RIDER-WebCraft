@echo off
setlocal
set APP_HOME=%~dp0
set WRAPPER_JAR=%APP_HOME%..\gradle\wrapper\gradle-wrapper.jar
where java >nul 2>nul || (echo Java is required. Install JDK 17. & exit /b 1)
java -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain -p "%APP_HOME%" %*
