@echo off
cd /d %~dp0
echo ========================================
echo   班级考勤系统 - 局域网服务器模式
echo ========================================
echo.

for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4"') do (
    set IP=%%a
    goto :found
)
:found
set IP=%IP:~1%
echo 你的电脑 IP 地址: %IP%
echo.
echo 同学们在同一 WiFi 下，用手机/电脑浏览器访问:
echo   http://%IP%:8080
echo.
echo 首次使用请开放防火墙端口 8080（只需执行一次）:
echo   netsh advfirewall firewall add rule name="Attendance8080" dir=in action=allow protocol=TCP localport=8080
echo.
echo 正在启动服务...
echo ========================================
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
pause
