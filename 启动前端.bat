@echo off
chcp 65001 >nul
echo ========================================
echo   企业OA系统 - 前端启动脚本
echo ========================================
echo.

cd /d "%~dp0oa-frontend"

echo 正在检查Node.js环境...
node -v >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Node.js环境，请先安装Node.js
    pause
    exit /b 1
)

echo 正在检查npm环境...
npm -v >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到npm环境
    pause
    exit /b 1
)

if not exist "node_modules" (
    echo.
    echo 首次运行，正在安装依赖...
    npm install
)

echo.
echo 正在启动前端服务...
echo 访问地址: http://localhost:5173
echo 默认管理员账号: admin / admin123
echo.
echo 按 Ctrl+C 停止服务
echo ========================================

npm run dev

pause
