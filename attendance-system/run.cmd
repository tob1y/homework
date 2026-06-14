@echo off
cd /d %~dp0
echo Starting Attendance System (dev mode with H2)...
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
pause
