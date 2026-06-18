# AI 搜索工具箱

> 百度搜索桌面工具 — 鲜艳主题 GUI，本地数据存储，绿色便携

## 功能特性

- **百度搜索**：输入关键词，获取前 10 条搜索结果
- **鲜艳主题**：紫蓝渐变配色 + 彩色结果卡片，视觉效果活泼
- **本地存储**：所有数据（搜索历史、缓存、配置）通过本地 JSON 文件交互
- **日志系统**：核心代码全量日志，写入 `logs/` 目录便于调试
- **进程管理**：退出时自动清理所有子进程，防止数据丢失
- **低配优化**：基于 Java Swing，轻量级 GUI，老电脑流畅运行
- **绿色便携**：jpackage 打包为独立文件夹，含 JRE，无需安装

## 技术栈

| 层面 | 技术 |
|------|------|
| GUI | Java Swing（Windows 原生外观） |
| 搜索 | HTTP 请求 + Jsoup HTML 解析 |
| 存储 | 本地 JSON 文件（Gson） |
| 日志 | 自研文件日志系统 |
| 构建 | Maven / javac |
| 打包 | jpackage (JDK 17+) |

## 项目结构

```
ai-demo/
├── src/main/java/com/aidemo/
│   ├── App.java                  # 主入口
│   ├── ui/
│   │   └── MainWindow.java       # 主窗口（搜索框+结果列表+主题）
│   ├── search/
│   │   ├── BaiduSearcher.java    # 百度搜索引擎（HTTP+HTML解析）
│   │   └── SearchResult.java     # 搜索结果数据模型
│   ├── storage/
│   │   └── LocalFileStore.java   # 本地文件存储（搜索历史/缓存/配置）
│   ├── logger/
│   │   └── AppLogger.java        # 日志系统
│   └── process/
│       └── ProcessManager.java   # 进程管理（子进程+清理任务）
├── lib/                          # 依赖 JAR
│   ├── jsoup-1.15.4.jar
│   └── gson-2.10.1.jar
├── build.bat                     # 编译脚本
├── package.bat                   # 打包脚本
└── pom.xml                       # Maven 配置（备选）
```

## 构建和运行

### 方法一：直接编译

```bash
# Windows
build.bat

# 运行
java -jar target/ai-search-tool.jar
```

### 方法二：Maven

```bash
mvn clean package
java -jar target/ai-search-tool.jar
```

### 打包为便携版

```bash
# 需要 JDK 17+ 的 jpackage
package.bat

# 输出在 dist/AI-Search-Tool/
# 直接运行 AI-Search-Tool.exe 即可
```

## 使用说明

1. 启动程序后，在搜索框输入关键词
2. 点击「搜 索」按钮或按 Enter 键
3. 等待搜索完成，前 10 条结果以卡片形式展示
4. 点击结果标题可在浏览器中打开链接
5. 搜索历史自动保存在 `data/search_history.json`
6. 日志文件位于 `logs/app-YYYY-MM-DD.log`

## 日志检查

日志文件包含所有核心操作的详细记录，用于调试和问题排查：

- `logs/app-YYYY-MM-DD.log` — 当日日志
- 日志内容包括：应用启动信息、搜索请求/响应、HTTP 状态码、解析结果、错误堆栈

## 系统要求

- Windows 10/11（兼容 Windows 7+）
- Java 8 Runtime（运行 JAR）
- 或直接使用便携版（自带 JRE，无需安装）

## 许可

MIT License
