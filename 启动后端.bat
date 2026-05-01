@echo off
chcp 65001 >nul
echo ========================================
echo   企业OA系统 - 后端启动脚本
echo ========================================
echo.

cd /d "%~dp0oa-backend"

echo 正在检查Java环境...
java -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Java环境，请先安装JDK 8或以上版本
    pause
    exit /b 1
)

echo 正在检查Maven环境...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Maven环境，请先安装Maven
    pause
    exit /b 1
)

echo.
echo 正在启动后端服务...
echo 访问地址: http://localhost:8080/api
echo 默认管理员账号: admin / admin123
echo.
echo 按 Ctrl+C 停止服务
echo ========================================

mvn spring-boot:run

pause
