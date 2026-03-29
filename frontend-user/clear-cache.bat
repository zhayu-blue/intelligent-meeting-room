@echo off
echo 正在清除前端缓存...

echo 1. 停止开发服务器...
taskkill /f /im node.exe >nul 2>&1

echo 2. 清除Vite缓存...
if exist "node_modules\.vite" (
    rmdir /s /q "node_modules\.vite"
    echo Vite缓存已清除
)

echo 3. 清除dist目录...
if exist "dist" (
    rmdir /s /q "dist"
    echo dist目录已清除
)

echo 4. 清除package-lock.json...
if exist "package-lock.json" (
    del "package-lock.json"
    echo package-lock.json已删除
)

echo.
echo 缓存清除完成！
echo 请重新运行: npm run dev
echo.
pause
