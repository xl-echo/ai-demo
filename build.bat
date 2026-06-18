@echo off
chcp 65001 >nul
title AI搜索工具箱 - 构建脚本
echo ========================================
echo   AI搜索工具箱 - 构建脚本
echo ========================================
echo.

:: 检查JDK
if not exist "%JAVA_HOME%\bin\javac.exe" (
    echo [错误] 未找到JDK，请设置JAVA_HOME环境变量
    pause
    exit /b 1
)

echo [1/4] 清理旧构建...
if exist target rmdir /s /q target
if exist dist rmdir /s /q dist

echo [2/4] 编译Java源码...
mkdir target\classes
"%JAVA_HOME%\bin\javac" -encoding UTF-8 -cp "lib\jsoup-1.15.4.jar;lib\gson-2.10.1.jar" -d target\classes src\main\java\com\aidemo\App.java
if %errorlevel% neq 0 (
    echo [错误] 编译失败！
    pause
    exit /b 1
)

echo [3/4] 打包依赖并创建JAR...
cd target\classes
"%JAVA_HOME%\bin\jar" xf ..\..\lib\jsoup-1.15.4.jar
"%JAVA_HOME%\bin\jar" xf ..\..\lib\gson-2.10.1.jar
cd ..\..

mkdir target\META-INF
echo Manifest-Version: 1.0> target\META-INF\MANIFEST.MF
echo Main-Class: com.aidemo.App>> target\META-INF\MANIFEST.MF
cd target\classes
"%JAVA_HOME%\bin\jar" cfm ..\ai-search-tool.jar ..\META-INF\MANIFEST.MF .
cd ..\..

copy target\ai-search-tool.jar ai-search-tool.jar >nul

echo [4/4] 构建完成！
echo.
echo JAR文件: target\ai-search-tool.jar
echo.
echo 运行方式: java -jar target\ai-search-tool.jar
echo.
echo 如需打包为exe，请使用以下命令:
echo   jpackage --type app-image --input . --main-jar ai-search-tool.jar --name "AI-Search-Tool" --dest dist
echo.
pause
