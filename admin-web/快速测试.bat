@echo off
chcp 65001 >nul
echo ========================================
echo 智慧城市后台管理系统 - 快速测试
echo ========================================
echo.

echo [1/4] 检查 Node.js 环境...
node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ 未检测到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)
echo ✅ Node.js 已安装

echo.
echo [2/4] 检查依赖...
if not exist "node_modules" (
    echo 📦 首次运行，正在安装依赖...
    call npm install
    if errorlevel 1 (
        echo ❌ 依赖安装失败
        pause
        exit /b 1
    )
) else (
    echo ✅ 依赖已安装
)

echo.
echo [3/4] 启动开发服务器...
echo 🚀 前端将运行在 http://localhost:5173
echo.
echo ⚠️  请确保后端已启动（端口 8086）
echo ⚠️  请确保已执行 database/add_admin_user.sql
echo.
echo 📝 测试账号：
echo    手机号: 13800138000
echo    验证码: 123456
echo.
echo [4/4] 正在启动...
echo.

start http://localhost:5173

call npm run dev

pause
