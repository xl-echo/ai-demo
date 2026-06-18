package com.aidemo;

import com.aidemo.logger.AppLogger;
import com.aidemo.process.ProcessManager;
import com.aidemo.ui.MainWindow;

import javax.swing.*;

/**
 * 应用主入口
 * AI搜索工具箱 - 百度搜索桌面工具
 *
 * 功能特性:
 * 1. Java Swing界面，鲜艳活泼主题
 * 2. 百度搜索，展示前10条结果
 * 3. 所有数据通过本地文件交互
 * 4. 详细日志记录到文件
 * 5. 进程管理，退出时自动清理
 * 6. Windows 10/11兼容，低配流畅运行
 */
public class App {

    public static void main(String[] args) {
        // 1. 设置应用根目录
        String appDir = determineAppDir();
        System.setProperty("app.dir", appDir);
        System.out.println("[APP] 应用目录: " + appDir);

        // 2. 初始化日志系统（最先初始化）
        AppLogger.init();

        // 3. 注册进程管理器（ShutdownHook）
        ProcessManager.registerShutdownHook();

        AppLogger.info("===== AI搜索工具箱 v1.0.0 启动 =====");
        AppLogger.info("应用目录: " + appDir);
        AppLogger.info("Java运行环境: " + System.getProperty("java.version") +
                " (" + System.getProperty("java.vendor") + ")");
        AppLogger.info("操作系统: " + System.getProperty("os.name") +
                " " + System.getProperty("os.version") +
                " (" + System.getProperty("os.arch") + ")");
        AppLogger.info("可用处理器: " + Runtime.getRuntime().availableProcessors());
        AppLogger.info("最大内存: " + (Runtime.getRuntime().maxMemory() / 1024 / 1024) + "MB");

        // 4. 设置系统外观
        setupLookAndFeel();

        // 5. 启动GUI
        AppLogger.info("启动图形界面...");
        SwingUtilities.invokeLater(() -> {
            try {
                MainWindow window = new MainWindow();
                window.setVisible(true);
                AppLogger.info("主窗口已显示");
            } catch (Exception e) {
                AppLogger.error("启动主窗口失败", e);
                JOptionPane.showMessageDialog(null,
                        "启动失败: " + e.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }

    /**
     * 确定应用根目录
     * 优先使用user.dir（兼容jpackage和直接运行），
     * 对于jpackage app-image结构（JAR在app/子目录），自动上溯到app-image根目录
     */
    private static String determineAppDir() {
        try {
            // 先获取user.dir作为基准（jpackage启动时CWD即为app-image根目录）
            String userDir = System.getProperty("user.dir", ".");
            java.io.File baseDir = new java.io.File(userDir);

            // 尝试获取JAR路径来检测jpackage环境
            String jarPath = App.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI()
                    .getPath();

            java.io.File jarFile = new java.io.File(jarPath);
            if (jarFile.isFile()) {
                // JAR运行模式
                java.io.File jarDir = jarFile.getParentFile();
                // jpackage: JAR在 app/ 子目录下，根目录是 app/ 的父目录
                if ("app".equals(jarDir.getName())) {
                    return jarDir.getParentFile().getAbsolutePath();
                }
                // 直接运行JAR
                return jarDir.getAbsolutePath();
            }

            // 开发环境（class运行），使用user.dir
            return baseDir.getAbsolutePath();
        } catch (Exception e) {
            System.err.println("[APP] 无法确定应用目录，使用user.dir: " + e.getMessage());
            return new java.io.File(System.getProperty("user.dir", ".")).getAbsolutePath();
        }
    }

    /**
     * 设置系统外观
     */
    private static void setupLookAndFeel() {
        try {
            // 尝试设置Windows原生外观
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");
            AppLogger.info("已设置Windows原生外观");

            // 自定义UIManager默认值
            UIManager.put("Button.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 14));
            UIManager.put("Label.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 13));
            UIManager.put("TextField.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 14));
            UIManager.put("TextArea.font", new java.awt.Font("Microsoft YaHei", java.awt.Font.PLAIN, 13));

        } catch (Exception e) {
            AppLogger.warn("无法设置Windows外观，使用默认外观: " + e.getMessage());
            try {
                // 回退到系统外观
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                AppLogger.warn("无法设置系统外观: " + ex.getMessage());
            }
        }

        // 开启抗锯齿
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }
}
