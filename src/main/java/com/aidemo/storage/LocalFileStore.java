package com.aidemo.storage;

import com.aidemo.logger.AppLogger;
import com.aidemo.search.SearchResult;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * 本地文件存储
 * 所有数据通过本地文件进行交互，使用JSON格式存储
 * 包括：搜索历史、缓存结果、应用配置
 */
public class LocalFileStore {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final File dataDir;
    private final File historyFile;
    private final File cacheFile;
    private final File configFile;

    private List<SearchHistoryItem> searchHistory;
    private AppConfig appConfig;

    public LocalFileStore(String appDir) {
        this.dataDir = new File(appDir, "data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
            AppLogger.info("创建数据目录: " + dataDir.getAbsolutePath());
        }

        this.historyFile = new File(dataDir, "search_history.json");
        this.cacheFile = new File(dataDir, "search_cache.json");
        this.configFile = new File(dataDir, "app_config.json");

        AppLogger.info("本地文件存储初始化完成，数据目录: " + dataDir.getAbsolutePath());

        // 加载数据
        loadHistory();
        loadConfig();
    }

    /**
     * 添加搜索历史记录
     */
    public synchronized void addHistory(String keyword, List<SearchResult> results) {
        SearchHistoryItem item = new SearchHistoryItem(
                System.currentTimeMillis(),
                keyword,
                results.size()
        );
        searchHistory.add(0, item); // 最新在前

        // 限制历史记录数量
        if (searchHistory.size() > 100) {
            searchHistory = searchHistory.subList(0, 100);
        }

        AppLogger.info("添加搜索历史: \"" + keyword + "\" (结果数: " + results.size() + ", 历史总数: " + searchHistory.size() + ")");
        saveHistory();

        // 缓存搜索结果
        saveCache(keyword, results);
    }

    /**
     * 获取搜索历史
     */
    public List<SearchHistoryItem> getHistory() {
        return new ArrayList<>(searchHistory);
    }

    /**
     * 获取缓存的搜索结果
     */
    public synchronized List<SearchResult> getCachedResults(String keyword) {
        try {
            if (!cacheFile.exists()) return null;
            String json = readFile(cacheFile);
            Type type = new TypeToken<SearchCache>(){}.getType();
            SearchCache cache = GSON.fromJson(json, type);
            if (cache != null && cache.keyword.equals(keyword)) {
                // 缓存1小时内有效
                if (System.currentTimeMillis() - cache.timestamp < 3600000) {
                    AppLogger.info("使用缓存结果: \"" + keyword + "\"");
                    return cache.results;
                } else {
                    AppLogger.info("缓存已过期: \"" + keyword + "\"");
                }
            }
        } catch (Exception e) {
            AppLogger.error("读取缓存失败", e);
        }
        return null;
    }

    /**
     * 保存搜索缓存
     */
    private synchronized void saveCache(String keyword, List<SearchResult> results) {
        try {
            SearchCache cache = new SearchCache(keyword, results, System.currentTimeMillis());
            String json = GSON.toJson(cache);
            writeFile(cacheFile, json);
            AppLogger.info("搜索结果已缓存: \"" + keyword + "\"");
        } catch (Exception e) {
            AppLogger.error("保存缓存失败", e);
        }
    }

    /**
     * 获取应用配置
     */
    public AppConfig getConfig() {
        return appConfig;
    }

    /**
     * 保存应用配置
     */
    public synchronized void saveConfig(AppConfig config) {
        this.appConfig = config;
        try {
            String json = GSON.toJson(config);
            writeFile(configFile, json);
            AppLogger.info("配置已保存");
        } catch (Exception e) {
            AppLogger.error("保存配置失败", e);
        }
    }

    /**
     * 加载搜索历史
     */
    private void loadHistory() {
        try {
            if (historyFile.exists()) {
                String json = readFile(historyFile);
                Type type = new TypeToken<List<SearchHistoryItem>>(){}.getType();
                searchHistory = GSON.fromJson(json, type);
                if (searchHistory == null) searchHistory = new ArrayList<>();
                AppLogger.info("加载搜索历史: " + searchHistory.size() + " 条");
            } else {
                searchHistory = new ArrayList<>();
                AppLogger.info("搜索历史文件不存在，初始化空列表");
            }
        } catch (Exception e) {
            AppLogger.error("加载搜索历史失败", e);
            searchHistory = new ArrayList<>();
        }
    }

    /**
     * 保存搜索历史
     */
    private void saveHistory() {
        try {
            String json = GSON.toJson(searchHistory);
            writeFile(historyFile, json);
        } catch (Exception e) {
            AppLogger.error("保存搜索历史失败", e);
        }
    }

    /**
     * 加载应用配置
     */
    private void loadConfig() {
        try {
            if (configFile.exists()) {
                String json = readFile(configFile);
                appConfig = GSON.fromJson(json, AppConfig.class);
                AppLogger.info("加载应用配置");
            } else {
                appConfig = new AppConfig();
                AppLogger.info("应用配置文件不存在，使用默认配置");
            }
        } catch (Exception e) {
            AppLogger.error("加载应用配置失败", e);
            appConfig = new AppConfig();
        }
    }

    // ===== 文件操作工具方法 =====

    private String readFile(File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }

    private void writeFile(File file, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {
            writer.write(content);
            writer.flush();
        }
    }

    // ===== 数据模型 =====

    /**
     * 搜索历史记录项
     */
    public static class SearchHistoryItem {
        public long timestamp;
        public String keyword;
        public int resultCount;

        public SearchHistoryItem() {}

        public SearchHistoryItem(long timestamp, String keyword, int resultCount) {
            this.timestamp = timestamp;
            this.keyword = keyword;
            this.resultCount = resultCount;
        }
    }

    /**
     * 搜索结果缓存
     */
    private static class SearchCache {
        public String keyword;
        public List<SearchResult> results;
        public long timestamp;

        public SearchCache() {}

        public SearchCache(String keyword, List<SearchResult> results, long timestamp) {
            this.keyword = keyword;
            this.results = results;
            this.timestamp = timestamp;
        }
    }

    /**
     * 应用配置
     */
    public static class AppConfig {
        public int maxResults = 10;
        public int connectTimeout = 8000;
        public int readTimeout = 10000;
        public boolean autoSaveHistory = true;
        public String lastKeyword = "";
    }
}
