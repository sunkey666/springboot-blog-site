@echo off
setlocal

call mvn package
if errorlevel 1 (
    echo Build failed.
    exit /b 1
)

java -jar target\springboot-blog-site-0.0.1-SNAPSHOT.jar
