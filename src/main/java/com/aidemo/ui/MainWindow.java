package com.aidemo.ui;

import com.aidemo.logger.AppLogger;
import com.aidemo.process.ProcessManager;
import com.aidemo.search.BaiduSearcher;
import com.aidemo.search.SearchResult;
import com.aidemo.storage.LocalFileStore;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 主窗口
 * 鲜艳活泼的主题风格，包含搜索框、搜索按钮和结果列表
 */
public class MainWindow extends JFrame {

    // ===== 主题色彩 =====
    private static final Color COLOR_BG_START = new Color(0x66, 0x7E, 0xEA);    // 蓝紫渐变起始
    private static final Color COLOR_BG_END = new Color(0x76, 0x4B, 0xA2);      // 深紫渐变结束
    private static final Color COLOR_TITLE_BG = new Color(0x5A, 0x3E, 0x85);     // 标题栏深紫
    private static final Color COLOR_SEARCH_BTN_1 = new Color(0xFF, 0x6B, 0x6B); // 按钮渐变：珊瑚红
    private static final Color COLOR_SEARCH_BTN_2 = new Color(0xFF, 0x8E, 0x53); // 按钮渐变：橘色
    private static final Color COLOR_CARD_BG = new Color(0xFF, 0xFF, 0xFF);     // 卡片背景白
    private static final Color COLOR_CARD_BG_ALT = new Color(0xFA, 0xF5, 0xFF); // 卡片背景浅紫
    private static final Color COLOR_TEXT_PRIMARY = new Color(0x2D, 0x34, 0x36); // 主文字深灰
    private static final Color COLOR_TEXT_SECONDARY = new Color(0x63, 0x6E, 0x72);// 次要文字灰
    private static final Color COLOR_URL = new Color(0x09, 0x8C, 0x5E);          // URL绿色
    private static final Color COLOR_ACCENT_BORDER = new Color(0xFD, 0xC6, 0x6E); // 强调边框黄
    private static final Color COLOR_STATUS_BG = new Color(0x48, 0x3C, 0x6E);    // 状态栏背景

    // 卡片左边框颜色轮换
    private static final Color[] CARD_BORDER_COLORS = {
            new Color(0xFF, 0x6B, 0x6B), // 珊瑚红
            new Color(0x6C, 0x5C, 0xE7), // 紫色
            new Color(0x00, 0xB8, 0x94), // 青绿
            new Color(0xFD, 0xC6, 0x6E), // 金黄
            new Color(0xE1, 0x70, 0x55), // 橙棕
            new Color(0x09, 0x8C, 0x5E), // 深绿
            new Color(0xE8, 0x43, 0x93), // 粉红
            new Color(0x54, 0xA0, 0xFF), // 天蓝
            new Color(0x5F, 0x27, 0xCD), // 深紫
            new Color(0xF3, 0x68, 0x68), // 淡红
    };

    // ===== 组件 =====
    private JTextField searchField;
    private JButton searchButton;
    private JPanel resultsPanel;
    private JScrollPane scrollPane;
    private JLabel statusLabel;
    private JLabel historyLabel;

    // ===== 业务组件 =====
    private final BaiduSearcher searcher;
    private final LocalFileStore fileStore;

    private static final Font FONT_TITLE = new Font("Microsoft YaHei", Font.BOLD, 20);
    private static final Font FONT_SEARCH = new Font("Microsoft YaHei", Font.PLAIN, 15);
    private static final Font FONT_RESULT_TITLE = new Font("Microsoft YaHei", Font.BOLD, 14);
    private static final Font FONT_RESULT_TEXT = new Font("Microsoft YaHei", Font.PLAIN, 12);
    private static final Font FONT_STATUS = new Font("Microsoft YaHei", Font.PLAIN, 11);

    public MainWindow() {
        AppLogger.info("初始化主窗口...");

        // 初始化业务组件
        String appDir = System.getProperty("app.dir", ".");
        this.fileStore = new LocalFileStore(appDir);
        this.searcher = new BaiduSearcher();

        // 窗口设置
        setTitle("AI 搜索工具箱 v1.0");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 680);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null); // 居中显示

        // 设置窗口图标
        try {
            setIconImage(createAppIcon());
        } catch (Exception e) {
            AppLogger.warn("设置窗口图标失败: " + e.getMessage());
        }

        initComponents();
        initLayout();

        // 注册窗口关闭事件：确保清理
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                AppLogger.info("用户关闭窗口，执行退出清理...");
                cleanupAndExit();
            }
        });

        AppLogger.info("主窗口初始化完成");
    }

    /**
     * 初始化UI组件
     */
    private void initComponents() {
        // 搜索框
        searchField = new JTextField();
        searchField.setFont(FONT_SEARCH);
        searchField.setForeground(COLOR_TEXT_PRIMARY);
        searchField.setText(fileStore.getConfig().lastKeyword);
        searchField.setCaretColor(COLOR_SEARCH_BTN_1);
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performSearch();
                }
            }
        });

        // 搜索按钮
        searchButton = createGradientButton("🔍  搜 索");
        searchButton.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        searchButton.setPreferredSize(new Dimension(120, 42));
        searchButton.addActionListener(e -> performSearch());
        searchButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 结果列表面板
        resultsPanel = new JPanel();
        resultsPanel.setLayout(new BoxLayout(resultsPanel, BoxLayout.Y_AXIS));
        resultsPanel.setOpaque(false);

        // 滚动面板
        scrollPane = new JScrollPane(resultsPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        // 美化滚动条颜色
        scrollPane.getVerticalScrollBar().setBackground(new Color(0xF0, 0xEE, 0xFF));

        // 状态标签
        statusLabel = new JLabel("就绪 — 输入关键词开始搜索");
        statusLabel.setFont(FONT_STATUS);
        statusLabel.setForeground(new Color(0xDF, 0xE6, 0xE9));

        // 历史标签
        historyLabel = new JLabel("");
        historyLabel.setFont(new Font("Microsoft YaHei", Font.ITALIC, 11));
        historyLabel.setForeground(new Color(0xDF, 0xE6, 0xE9, 0x80));
    }

    /**
     * 初始化布局
     */
    private void initLayout() {
        // 主面板使用渐变背景
        JPanel mainPanel = new GradientPanel();
        mainPanel.setLayout(new BorderLayout(0, 0));

        // === 顶部区域：标题 + 搜索 ===
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(25, 30, 15, 30));

        // 标题
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        JLabel titleLabel = new JLabel("🚀 AI 搜索工具箱");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);
        titleRow.add(titleLabel);

        JLabel subtitleLabel = new JLabel("— 快速搜索，一站直达");
        subtitleLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(0xDF, 0xE6, 0xE9, 0x90));
        titleRow.add(subtitleLabel);

        topPanel.add(titleRow);
        topPanel.add(Box.createVerticalStrut(18));

        // 搜索栏
        JPanel searchPanel = createSearchPanel();
        topPanel.add(searchPanel);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // === 中间区域：结果提示 + 结果列表 ===
        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(0, 30, 0, 30));

        // 状态/提示
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        statusBar.setOpaque(false);
        statusBar.add(statusLabel);
        centerPanel.add(statusBar, BorderLayout.NORTH);

        // 结果列表（占位）
        JPanel placeholderPanel = createPlaceholderPanel();
        resultsPanel.add(placeholderPanel);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // === 底部状态 ===
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(COLOR_STATUS_BG);
        bottomPanel.setBorder(new EmptyBorder(6, 15, 6, 15));

        JLabel versionLabel = new JLabel("v1.0.0 | Java 8+ | 绿色便携版");
        versionLabel.setFont(FONT_STATUS);
        versionLabel.setForeground(new Color(0xB2, 0xBE, 0xC3));
        bottomPanel.add(versionLabel, BorderLayout.WEST);

        bottomPanel.add(historyLabel, BorderLayout.CENTER);

        JLabel logLabel = new JLabel("📄 日志: logs/");
        logLabel.setFont(FONT_STATUS);
        logLabel.setForeground(new Color(0xB2, 0xBE, 0xC3));
        bottomPanel.add(logLabel, BorderLayout.EAST);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    /**
     * 创建搜索面板（圆角白色背景）
     */
    private JPanel createSearchPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setOpaque(false);
        outer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

        // 圆角搜索栏容器
        JPanel searchBar = new RoundedPanel(20, Color.WHITE);
        searchBar.setLayout(new BorderLayout(10, 0));
        searchBar.setBorder(new EmptyBorder(5, 15, 5, 5));

        // 搜索图标（小装饰）
        JLabel iconLabel = new JLabel("🔎");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        iconLabel.setBorder(new EmptyBorder(0, 0, 0, 5));

        JPanel leftPanel = new JPanel(new BorderLayout(5, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(iconLabel, BorderLayout.WEST);
        leftPanel.add(searchField, BorderLayout.CENTER);

        searchBar.add(leftPanel, BorderLayout.CENTER);
        searchBar.add(searchButton, BorderLayout.EAST);

        // 外层添加阴影效果
        outer.add(searchBar, BorderLayout.CENTER);

        return outer;
    }

    /**
     * 创建占位面板（无结果时显示）
     */
    private JPanel createPlaceholderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(60, 40, 60, 40));

        JLabel emojiLabel = new JLabel("✨");
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        emojiLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hintLabel = new JLabel("输入关键词，发现精彩内容");
        hintLabel.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        hintLabel.setForeground(new Color(0xDF, 0xE6, 0xE9, 0x70));
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hintLabel2 = new JLabel("支持搜索任何你想了解的信息");
        hintLabel2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        hintLabel2.setForeground(new Color(0xDF, 0xE6, 0xE9, 0x50));
        hintLabel2.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(emojiLabel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(hintLabel);
        panel.add(Box.createVerticalStrut(8));
        panel.add(hintLabel2);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    /**
     * 执行搜索
     */
    private void performSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            showStatus("⚠ 请输入搜索关键词", new Color(0xFF, 0xE0, 0x80));
            searchField.requestFocus();
            return;
        }

        AppLogger.info("用户触发搜索，关键词: \"" + keyword + "\"");

        // 保存最后关键词到配置
        LocalFileStore.AppConfig config = fileStore.getConfig();
        config.lastKeyword = keyword;
        fileStore.saveConfig(config);

        // UI状态更新
        searchButton.setEnabled(false);
        searchButton.setText("搜索中...");
        showStatus("⏳ 正在搜索 \"" + keyword + "\"...", new Color(0x80, 0xE0, 0xFF));

        // 后台线程执行搜索
        new Thread(() -> {
            try {
                // 先尝试从缓存获取
                List<SearchResult> results = fileStore.getCachedResults(keyword);

                if (results == null) {
                    // 缓存未命中，执行网络搜索
                    AppLogger.info("缓存未命中，执行网络搜索...");
                    results = searcher.search(keyword);

                    // 保存到历史
                    if (results != null && !results.isEmpty()) {
                        fileStore.addHistory(keyword, results);
                    }
                }

                final List<SearchResult> finalResults = results;
                SwingUtilities.invokeLater(() -> displayResults(finalResults, keyword));
            } catch (Exception e) {
                AppLogger.error("搜索执行失败: " + keyword, e);
                SwingUtilities.invokeLater(() -> {
                    showStatus("❌ 搜索失败: " + e.getMessage(), new Color(0xFF, 0x80, 0x80));
                    searchButton.setEnabled(true);
                    searchButton.setText("🔍  搜 索");
                });
            }
        }, "SearchThread").start();
    }

    /**
     * 显示搜索结果
     */
    private void displayResults(List<SearchResult> results, String keyword) {
        AppLogger.info("显示搜索结果，结果数: " + (results != null ? results.size() : 0));
        resultsPanel.removeAll();

        if (results == null || results.isEmpty()) {
            // 无结果
            JPanel noResultPanel = new JPanel();
            noResultPanel.setLayout(new BoxLayout(noResultPanel, BoxLayout.Y_AXIS));
            noResultPanel.setOpaque(false);
            noResultPanel.setBorder(new EmptyBorder(50, 40, 50, 40));

            JLabel emoji = new JLabel("🔍");
            emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
            emoji.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel msg = new JLabel("未找到 \"" + keyword + "\" 的相关结果");
            msg.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
            msg.setForeground(new Color(0xDF, 0xE6, 0xE9, 0x80));
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel hint = new JLabel("请尝试更换关键词或检查网络连接");
            hint.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
            hint.setForeground(new Color(0xDF, 0xE6, 0xE9, 0x50));
            hint.setAlignmentX(Component.CENTER_ALIGNMENT);

            noResultPanel.add(Box.createVerticalGlue());
            noResultPanel.add(emoji);
            noResultPanel.add(Box.createVerticalStrut(10));
            noResultPanel.add(msg);
            noResultPanel.add(Box.createVerticalStrut(5));
            noResultPanel.add(hint);
            noResultPanel.add(Box.createVerticalGlue());

            resultsPanel.add(noResultPanel);
            showStatus("未找到 \"" + keyword + "\" 的相关结果", new Color(0xFF, 0xE0, 0x80));
            historyLabel.setText("");
        } else {
            // 有结果：创建卡片列表
            JLabel resultCountLabel = new JLabel("找到 " + results.size() + " 条结果");
            resultCountLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
            resultCountLabel.setForeground(new Color(0xDF, 0xE6, 0xE9, 0x80));

            JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            countPanel.setOpaque(false);
            countPanel.add(resultCountLabel);
            countPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
            resultsPanel.add(countPanel);
            resultsPanel.add(Box.createVerticalStrut(8));

            for (int i = 0; i < results.size(); i++) {
                SearchResult result = results.get(i);
                JPanel card = createResultCard(result, i);
                resultsPanel.add(card);
                resultsPanel.add(Box.createVerticalStrut(8));
            }

            resultsPanel.add(Box.createVerticalStrut(10));
            showStatus("✅ 搜索完成，共 " + results.size() + " 条结果", new Color(0x80, 0xFF, 0xB8));

            // 更新历史摘要
            String historySummary = fileStore.getHistory().size() + " 条搜索历史";
            historyLabel.setText(historySummary);
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();

        // 滚动到顶部
        SwingUtilities.invokeLater(() -> {
            scrollPane.getVerticalScrollBar().setValue(0);
        });

        // 恢复按钮状态
        searchButton.setEnabled(true);
        searchButton.setText("🔍  搜 索");
        searchField.requestFocus();
    }

    /**
     * 创建单个搜索结果卡片
     */
    private JPanel createResultCard(SearchResult result, int index) {
        Color borderColor = CARD_BORDER_COLORS[index % CARD_BORDER_COLORS.length];
        Color bgColor = (index % 2 == 0) ? COLOR_CARD_BG : COLOR_CARD_BG_ALT;

        // 卡片外部容器
        JPanel outerCard = new JPanel(new BorderLayout());
        outerCard.setOpaque(false);
        outerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        outerCard.setPreferredSize(new Dimension(780, 110));

        // 圆角卡片
        JPanel card = new RoundedPanel(12, bgColor);
        card.setLayout(new BorderLayout(0, 5));
        card.setBorder(new EmptyBorder(10, 12, 10, 12));

        // 左边框颜色条
        JPanel leftBar = new JPanel();
        leftBar.setBackground(borderColor);
        leftBar.setPreferredSize(new Dimension(5, 0));
        JPanel barWrapper = new JPanel(new BorderLayout());
        barWrapper.setOpaque(false);
        barWrapper.setBorder(new EmptyBorder(0, 0, 0, 8));
        barWrapper.add(leftBar, BorderLayout.CENTER);

        // 内容区域
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // 排名标签
        JLabel rankLabel = new JLabel("#" + result.getRank());
        rankLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 11));
        rankLabel.setForeground(borderColor);

        // 标题行：排名 + 标题
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.add(rankLabel);

        JLabel titleLabel = new JLabel("<html><a href=''>" + escapeHtml(result.getTitle()) + "</a></html>");
        titleLabel.setFont(FONT_RESULT_TITLE);
        titleLabel.setForeground(COLOR_TEXT_PRIMARY);
        titleLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        titleLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openUrl(result.getUrl());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                titleLabel.setForeground(borderColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                titleLabel.setForeground(COLOR_TEXT_PRIMARY);
            }
        });
        titleRow.add(titleLabel);
        contentPanel.add(titleRow);

        // URL行
        String displayUrl = result.getUrl();
        if (displayUrl != null && displayUrl.length() > 50) {
            displayUrl = displayUrl.substring(0, 50) + "...";
        }
        JLabel urlLabel = new JLabel("🔗 " + (displayUrl != null ? displayUrl : ""));
        urlLabel.setFont(FONT_STATUS);
        urlLabel.setForeground(COLOR_URL);
        contentPanel.add(urlLabel);

        // 摘要
        String snippet = result.getSnippet();
        if (snippet != null && !snippet.isEmpty()) {
            JLabel snippetLabel = new JLabel("<html><p style='width:680px;'>" + escapeHtml(snippet) + "</p></html>");
            snippetLabel.setFont(FONT_RESULT_TEXT);
            snippetLabel.setForeground(COLOR_TEXT_SECONDARY);
            contentPanel.add(snippetLabel);
        }

        card.add(barWrapper, BorderLayout.WEST);
        card.add(contentPanel, BorderLayout.CENTER);

        outerCard.add(card, BorderLayout.CENTER);
        return outerCard;
    }

    /**
     * 更新状态栏
     */
    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
        AppLogger.info("状态栏更新: " + message);
    }

    /**
     * 在浏览器中打开URL
     */
    private void openUrl(String url) {
        AppLogger.info("尝试打开URL: " + url);
        try {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.BROWSE)) {
                desktop.browse(new URI(url));
                AppLogger.info("URL已在浏览器中打开: " + url);
            } else {
                // 回退：使用命令行打开
                Runtime rt = Runtime.getRuntime();
                Process p = rt.exec("rundll32 url.dll,FileProtocolHandler " + url);
                ProcessManager.registerProcess(p);
                AppLogger.info("通过命令行打开URL: " + url);
            }
        } catch (Exception e) {
            AppLogger.error("打开URL失败: " + url, e);
            showStatus("❌ 无法打开链接: " + e.getMessage(), new Color(0xFF, 0x80, 0x80));
        }
    }

    /**
     * 创建渐变搜索按钮
     */
    private JButton createGradientButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // 渐变背景
                GradientPaint gp;
                if (getModel().isPressed()) {
                    gp = new GradientPaint(0, 0, COLOR_SEARCH_BTN_1.darker(), w, h, COLOR_SEARCH_BTN_2.darker());
                } else if (getModel().isRollover()) {
                    gp = new GradientPaint(0, 0, COLOR_SEARCH_BTN_1.brighter(), w, h, COLOR_SEARCH_BTN_2.brighter());
                } else {
                    gp = new GradientPaint(0, 0, COLOR_SEARCH_BTN_1, w, h, COLOR_SEARCH_BTN_2);
                }
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);

                // 文字
                g2d.setColor(Color.WHITE);
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (w - fm.stringWidth(getText())) / 2;
                int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(getText(), textX, textY);

                g2d.dispose();
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        return button;
    }

    /**
     * 创建应用图标（程序化生成）
     */
    private Image createAppIcon() {
        int size = 64;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 圆角方形背景
        GradientPaint gp = new GradientPaint(0, 0, COLOR_SEARCH_BTN_1, size, size, COLOR_SEARCH_BTN_2);
        g2d.setPaint(gp);
        g2d.fillRoundRect(2, 2, size - 4, size - 4, 14, 14);

        // 搜索图标
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = size / 2 - 5;
        int cy = size / 2 - 5;
        int r = 12;
        g2d.drawOval(cx - r, cy - r, r * 2, r * 2);
        g2d.drawLine(cx + (int)(r * 0.7), cy + (int)(r * 0.7), cx + (int)(r * 1.5), cy + (int)(r * 1.5));

        g2d.dispose();
        return img;
    }

    /**
     * HTML特殊字符转义
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    /**
     * 清理并退出
     */
    private void cleanupAndExit() {
        try {
            AppLogger.info("执行应用退出清理...");

            // 保存最终状态
            LocalFileStore.AppConfig config = fileStore.getConfig();
            config.lastKeyword = searchField.getText().trim();
            fileStore.saveConfig(config);

            AppLogger.info("清理完成，应用正常退出");
        } catch (Exception e) {
            AppLogger.error("退出清理异常", e);
        }
    }

    // ===== 自定义组件 =====

    /**
     * 渐变背景面板
     */
    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, COLOR_BG_START, 0, h, COLOR_BG_END);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
            g2d.dispose();
        }
    }

    /**
     * 圆角面板
     */
    private static class RoundedPanel extends JPanel {
        private final int cornerRadius;
        private final Color bgColor;

        public RoundedPanel(int cornerRadius, Color bgColor) {
            this.cornerRadius = cornerRadius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(bgColor);
            g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            g2d.dispose();
        }
    }

    /**
     * BufferedImage工具（解决Java 8无直接创建ARGB方式的问题）
     */
    private static class BufferedImage extends java.awt.image.BufferedImage {
        public BufferedImage(int width, int height, int imageType) {
            super(width, height, imageType);
        }
    }
}
