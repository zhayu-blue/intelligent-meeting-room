@echo off
echo 正在清除Admin端Vite缓存...

:: 停止可能运行的开发服务器
echo 停止开发服务器...
taskkill /f /im node.exe 2>nul

:: 清除Vite缓存
echo 清除Vite缓存...
if exist "node_modules\.vite" (
    rmdir /s /q "node_modules\.vite"
    echo 已清除 node_modules\.vite
)

:: 清除dist目录
echo 清除dist目录...
if exist "dist" (
    rmdir /s /q "dist"
    echo 已清除 dist
)

:: 清除package-lock.json重新安装依赖
echo 重新安装依赖...
del package-lock.json 2>nul
npm install

:: 重新启动开发服务器
echo 重新启动开发服务器...
npm run dev

pause
