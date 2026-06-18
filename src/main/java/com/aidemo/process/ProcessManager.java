package com.aidemo.process;

import com.aidemo.logger.AppLogger;

import java.util.ArrayList;
import java.util.List;

/**
 * 进程管理器
 * 程序退出时自动关闭所有子进程，防止数据丢失
 * 使用 JVM ShutdownHook 确保任何退出方式都能触发清理
 */
public class ProcessManager {

    private static final List<Process> childProcesses = new ArrayList<>();
    private static final List<Runnable> cleanupTasks = new ArrayList<>();
    private static volatile boolean shuttingDown = false;

    /**
     * 注册JVM关闭钩子
     * 在 main 方法中第一时间调用
     */
    public static void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            shuttingDown = true;
            AppLogger.info("========================================");
            AppLogger.info("进程管理器：开始执行关闭清理...");
            AppLogger.info("待清理子进程数: " + childProcesses.size());
            AppLogger.info("待执行清理任务数: " + cleanupTasks.size());

            // 1. 先执行清理任务
            for (int i = 0; i < cleanupTasks.size(); i++) {
                try {
                    AppLogger.info("执行清理任务 [" + (i + 1) + "/" + cleanupTasks.size() + "]");
                    cleanupTasks.get(i).run();
                    AppLogger.info("清理任务 [" + (i + 1) + "] 完成");
                } catch (Exception e) {
                    AppLogger.error("清理任务 [" + (i + 1) + "] 失败", e);
                }
            }

            // 2. 关闭所有子进程
            for (int i = 0; i < childProcesses.size(); i++) {
                Process p = childProcesses.get(i);
                try {
                    if (p.isAlive()) {
                        AppLogger.info("关闭子进程 [" + (i + 1) + "/" + childProcesses.size() + "] PID: " + getPid(p));
                        p.destroy();
                        // 等待最多3秒
                        long start = System.currentTimeMillis();
                        while (p.isAlive() && System.currentTimeMillis() - start < 3000) {
                            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                        }
                        // 如果还没结束，强制终止
                        if (p.isAlive()) {
                            AppLogger.warn("子进程未响应，强制终止 PID: " + getPid(p));
                            p.destroyForcibly();
                        }
                        AppLogger.info("子进程 [" + (i + 1) + "] 已关闭");
                    }
                } catch (Exception e) {
                    AppLogger.error("关闭子进程 [" + (i + 1) + "] 失败", e);
                }
            }

            AppLogger.info("进程管理器：清理完成，应用安全退出");
            AppLogger.info("========================================");

            // 等待日志写入完成
            try { Thread.sleep(200); } catch (InterruptedException ignored) {}
        }, "ShutdownHook"));

        AppLogger.info("进程管理器：ShutdownHook 已注册");
    }

    /**
     * 注册子进程
     */
    public static synchronized void registerProcess(Process process) {
        if (!shuttingDown && process != null) {
            childProcesses.add(process);
            AppLogger.info("进程管理器：已注册子进程 PID=" + getPid(process) + " (当前总数: " + childProcesses.size() + ")");
        }
    }

    /**
     * 注销子进程
     */
    public static synchronized void unregisterProcess(Process process) {
        if (process != null) {
            childProcesses.remove(process);
            AppLogger.info("进程管理器：已注销子进程 PID=" + getPid(process) + " (当前总数: " + childProcesses.size() + ")");
        }
    }

    /**
     * 注册清理任务（在关闭时执行）
     */
    public static synchronized void registerCleanupTask(Runnable task) {
        if (!shuttingDown && task != null) {
            cleanupTasks.add(task);
            AppLogger.info("进程管理器：已注册清理任务 (当前总数: " + cleanupTasks.size() + ")");
        }
    }

    /**
     * 获取进程PID（Java 9+可用，Java 8回退）
     */
    private static long getPid(Process process) {
        try {
            // Java 9+ 方式
            return (long) Process.class.getMethod("pid").invoke(process);
        } catch (Exception e) {
            // Java 8 回退：返回hashCode作为标识
            return process.hashCode();
        }
    }

    /**
     * 检查是否正在关闭
     */
    public static boolean isShuttingDown() {
        return shuttingDown;
    }
}
