package com.aidemo.logger;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 应用日志系统
 * 所有核心功能日志写入本地 logs/ 目录
 */
public class AppLogger {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");

    private static File logDir;
    private static File logFile;
    private static boolean initialized = false;

    /**
     * 初始化日志系统
     */
    public static synchronized void init() {
        if (initialized) return;
        try {
            // 日志目录：应用根目录下的 logs/
            String appDir = System.getProperty("app.dir", ".");
            logDir = new File(appDir, "logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            String dateStr = DATE_FORMAT.format(new Date());
            logFile = new File(logDir, "app-" + dateStr + ".log");

            initialized = true;

            // 写入启动标记
            writeLog("INFO", "========================================");
            writeLog("INFO", "应用日志系统初始化完成");
            writeLog("INFO", "日志文件: " + logFile.getAbsolutePath());
            writeLog("INFO", "Java版本: " + System.getProperty("java.version"));
            writeLog("INFO", "操作系统: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
            writeLog("INFO", "工作目录: " + new File(".").getAbsolutePath());
            writeLog("INFO", "========================================");
        } catch (Exception e) {
            System.err.println("[LOGGER] 日志系统初始化失败: " + e.getMessage());
        }
    }

    /**
     * 记录INFO级别日志
     */
    public static void info(String message) {
        writeLog("INFO", message);
    }

    /**
     * 记录WARN级别日志
     */
    public static void warn(String message) {
        writeLog("WARN", message);
    }

    /**
     * 记录ERROR级别日志（含异常堆栈）
     */
    public static void error(String message, Throwable t) {
        StringBuilder sb = new StringBuilder(message);
        if (t != null) {
            sb.append(" | 异常: ").append(t.toString());
            StringWriter sw = new StringWriter();
            t.printStackTrace(new PrintWriter(sw));
            sb.append("\n").append(sw.toString());
        }
        writeLog("ERROR", sb.toString());
    }

    /**
     * 记录ERROR级别日志（仅消息）
     */
    public static void error(String message) {
        writeLog("ERROR", message);
    }

    /**
     * 记录DEBUG级别日志
     */
    public static void debug(String message) {
        writeLog("DEBUG", message);
    }

    /**
     * 写入日志到文件
     */
    private static synchronized void writeLog(String level, String message) {
        if (!initialized) {
            System.err.println("[LOGGER-未初始化] [" + level + "] " + message);
            return;
        }

        String timestamp = TIME_FORMAT.format(new Date());
        String threadName = Thread.currentThread().getName();
        String logLine = String.format("[%s] [%s] [%s] %s%n", timestamp, level, threadName, message);

        // 同时输出到控制台
        if ("ERROR".equals(level)) {
            System.err.print(logLine);
        } else {
            System.out.print(logLine);
        }

        // 写入文件
        FileWriter fw = null;
        try {
            fw = new FileWriter(logFile, true);
            fw.write(logLine);
            fw.flush();
        } catch (IOException e) {
            System.err.println("[LOGGER] 写入日志文件失败: " + e.getMessage());
        } finally {
            if (fw != null) {
                try { fw.close(); } catch (IOException ignored) {}
            }
        }
    }

    /**
     * 获取日志文件路径
     */
    public static String getLogFilePath() {
        return logFile != null ? logFile.getAbsolutePath() : "未初始化";
    }
}
