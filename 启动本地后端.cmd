@echo off
chcp 65001 >nul
cd /d "%~dp0"
node scripts\start-local-backend.cjs
if errorlevel 1 (
  echo.
  echo 后端未就绪，请查看上面的提示。请确认已安装 Node.js 和 Java 17 或更新版本。
)
echo.
pause
