@echo off
chcp 65001 >nul
title AI搜索工具箱 - 打包脚本
echo ========================================
echo   AI搜索工具箱 - 打包为便携版
echo ========================================
echo.

:: 需要 JDK 17+ 的 jpackage
set JPACKAGE=%JAVA_HOME%\bin\jpackage.exe
if not exist "%JPACKAGE%" (
    echo 尝试使用 JDK 17...
    set JPACKAGE=D:\develop\jdk17\bin\jpackage.exe
)
if not exist "%JPACKAGE%" (
    echo [错误] 未找到 jpackage，需要 JDK 17+
    pause
    exit /b 1
)

if not exist ai-search-tool.jar (
    echo [错误] 未找到 ai-search-tool.jar，请先运行 build.bat
    pause
    exit /b 1
)

echo [1/2] 创建应用镜像（便携版）...
if exist dist\AI-Search-Tool rmdir /s /q dist\AI-Search-Tool

"%JPACKAGE%" --type app-image ^
    --input . ^
    --main-jar ai-search-tool.jar ^
    --main-class com.aidemo.App ^
    --name "AI-Search-Tool" ^
    --dest dist ^
    --app-version "1.0.0" ^
    --vendor "AI-Demo" ^
    --description "AI搜索工具箱 - 百度搜索桌面工具" ^
    --icon assets\icon.ico ^
    --java-options "-Dapp.dir=%%APP_DIR%%"

if %errorlevel% neq 0 (
    echo [警告] jpackage带参数失败，尝试基础配置...
    "%JPACKAGE%" --type app-image --input . --main-jar ai-search-tool.jar --name "AI-Search-Tool" --dest dist
)

echo.
echo [2/2] 打包完成！
echo.
echo 便携版路径: dist\AI-Search-Tool\
echo 启动程序: dist\AI-Search-Tool\AI-Search-Tool.exe
echo.
echo 提示：
echo   1. 将 dist\AI-Search-Tool 文件夹复制到任意位置即可运行
echo   2. 首次启动会自动创建 data\ 和 logs\ 目录
echo   3. 完全绿色，无需安装任何运行库
echo.
pause
