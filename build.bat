@echo off
setlocal
where java >nul 2>nul || (echo Java was not found. Install a 64-bit JDK 21 and reopen this window.& exit /b 1)
java -version 2>&1 | findstr /C:"21." >nul || (echo This project requires JDK 21. Set JAVA_HOME to your JDK 21 folder.& exit /b 1)
where gradle >nul 2>nul || (echo Gradle was not found. Install Gradle 8.14+ or use the Gradle wrapper if you add one.& echo Then run this file again.& exit /b 1)
gradle --no-daemon clean build
if errorlevel 1 exit /b %errorlevel%
echo.
echo Build complete. Your mod JAR should be in build\libs\
explorer build\libs
