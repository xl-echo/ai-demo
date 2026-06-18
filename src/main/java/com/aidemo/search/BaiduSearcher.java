package com.aidemo.search;

import com.aidemo.logger.AppLogger;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

/**
 * 百度搜索引擎
 * 通过HTTP请求百度搜索页面，使用Jsoup解析HTML提取前10条结果
 */
public class BaiduSearcher {

    private static final String BAIDU_SEARCH_URL = "https://www.baidu.com/s?wd=";
    private static final String BAIDU_SEARCH_URL_MOBILE = "https://m.baidu.com/s?word=";

    // 请求头：模拟浏览器，防止被反爬
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    private static final int CONNECT_TIMEOUT = 8000;   // 连接超时8秒
    private static final int READ_TIMEOUT = 10000;      // 读取超时10秒
    private static final int MAX_RESULTS = 10;          // 最多获取10条

    /**
     * 执行百度搜索
     * @param keyword 搜索关键词
     * @return 搜索结果列表（最多10条，按排名排序）
     */
    public List<SearchResult> search(String keyword) {
        AppLogger.info("开始百度搜索，关键词: \"" + keyword + "\"");
        long startTime = System.currentTimeMillis();

        List<SearchResult> results = new ArrayList<>();

        try {
            // 尝试移动版百度（结构更简单，反爬更弱）
            results = searchMobile(keyword);
            if (results.isEmpty()) {
                AppLogger.warn("移动版搜索无结果，尝试PC版...");
                results = searchDesktop(keyword);
            }

            long elapsed = System.currentTimeMillis() - startTime;
            AppLogger.info("搜索完成，获取到 " + results.size() + " 条结果，耗时 " + elapsed + "ms");
        } catch (Exception e) {
            AppLogger.error("搜索过程异常: " + keyword, e);
        }

        return results;
    }

    /**
     * 使用移动版百度搜索
     */
    private List<SearchResult> searchMobile(String keyword) throws Exception {
        List<SearchResult> results = new ArrayList<>();

        String encodedKeyword = URLEncoder.encode(keyword, "UTF-8");
        String searchUrl = BAIDU_SEARCH_URL_MOBILE + encodedKeyword + "&pn=0";

        AppLogger.info("请求移动版URL: " + searchUrl);

        HttpURLConnection conn = null;
        try {
            URL url = new URL(searchUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8");
            conn.setRequestProperty("Accept-Encoding", "gzip, deflate");
            conn.setRequestProperty("Connection", "keep-alive");
            conn.setInstanceFollowRedirects(true);

            int responseCode = conn.getResponseCode();
            AppLogger.info("移动版HTTP响应码: " + responseCode);

            if (responseCode == 200) {
                // 处理gzip压缩
                String html;
                String encoding = conn.getContentEncoding();
                if ("gzip".equalsIgnoreCase(encoding)) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(new GZIPInputStream(conn.getInputStream()), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    reader.close();
                    html = sb.toString();
                } else {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    reader.close();
                    html = sb.toString();
                }

                AppLogger.info("移动版HTML获取成功，长度: " + html.length() + " 字符");
                results = parseMobileResults(html);
            } else if (responseCode == 302 || responseCode == 301) {
                String location = conn.getHeaderField("Location");
                AppLogger.warn("移动版返回重定向: " + location);
            } else {
                AppLogger.warn("移动版返回非200状态码: " + responseCode);
            }
        } catch (Exception e) {
            AppLogger.error("移动版搜索请求失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Exception ignored) {}
            }
        }

        return results;
    }

    /**
     * 使用PC版百度搜索
     */
    private List<SearchResult> searchDesktop(String keyword) throws Exception {
        List<SearchResult> results = new ArrayList<>();

        String encodedKeyword = URLEncoder.encode(keyword, "UTF-8");
        String searchUrl = BAIDU_SEARCH_URL + encodedKeyword + "&rn=10";

        AppLogger.info("请求PC版URL: " + searchUrl);

        HttpURLConnection conn = null;
        try {
            URL url = new URL(searchUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");
            conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8");
            conn.setRequestProperty("Accept-Encoding", "gzip, deflate");
            conn.setRequestProperty("Connection", "keep-alive");
            conn.setInstanceFollowRedirects(true);

            int responseCode = conn.getResponseCode();
            AppLogger.info("PC版HTTP响应码: " + responseCode);

            if (responseCode == 200) {
                String encoding = conn.getContentEncoding();
                String html;
                if ("gzip".equalsIgnoreCase(encoding)) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(new GZIPInputStream(conn.getInputStream()), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    reader.close();
                    html = sb.toString();
                } else {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    reader.close();
                    html = sb.toString();
                }

                AppLogger.info("PC版HTML获取成功，长度: " + html.length() + " 字符");
                results = parseDesktopResults(html);
            } else {
                AppLogger.warn("PC版返回非200状态码: " + responseCode);
            }
        } catch (Exception e) {
            AppLogger.error("PC版搜索请求失败", e);
            throw e;
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Exception ignored) {}
            }
        }

        return results;
    }

    /**
     * 解析移动版百度搜索结果
     */
    private List<SearchResult> parseMobileResults(String html) {
        List<SearchResult> results = new ArrayList<>();
        AppLogger.info("开始解析移动版搜索结果...");

        try {
            Document doc = Jsoup.parse(html);

            // 移动版百度结果选择器（多种尝试）
            // 百度移动版结果通常包含在 .result 或 article 或 .c-result 元素中
            String[] selectors = {
                ".c-result",
                ".result",
                "article.result",
                "div[class*=result]",
                ".se_result",
            };

            Elements resultElements = null;
            String usedSelector = "";

            for (String selector : selectors) {
                resultElements = doc.select(selector);
                if (!resultElements.isEmpty()) {
                    usedSelector = selector;
                    AppLogger.info("使用选择器 \"" + selector + "\" 找到 " + resultElements.size() + " 个结果元素");
                    break;
                }
            }

            if (resultElements == null || resultElements.isEmpty()) {
                AppLogger.warn("移动版未找到结果元素，尝试通用解析...");
                // 通用解析：直接找包含链接和描述的div
                resultElements = doc.select("div:has(a[href])");
                AppLogger.info("通用解析找到 " + resultElements.size() + " 个可能元素");
            }

            int rank = 0;
            for (Element element : resultElements) {
                if (rank >= MAX_RESULTS) break;

                try {
                    // 提取标题链接
                    Element titleLink = element.selectFirst("a[href]");
                    if (titleLink == null) continue;

                    String title = titleLink.text().trim();
                    String url = titleLink.attr("abs:href");

                    // 跳过空标题、百度内部链接
                    if (title.isEmpty() || url.isEmpty()) continue;
                    if (url.contains("baidu.com") && !url.contains("www.baidu.com/link")) continue;

                    // 提取摘要
                    String snippet = "";
                    Element snippetEl = element.selectFirst(".c-abstract, .c-span-last, .c-line-clamp2, .c-gap-top-small");
                    if (snippetEl != null) {
                        snippet = snippetEl.text().trim();
                    } else {
                        // 尝试从整个元素中提取文字（去掉标题部分）
                        String fullText = element.text().trim();
                        if (fullText.startsWith(title)) {
                            snippet = fullText.substring(title.length()).trim();
                        } else {
                            snippet = fullText;
                        }
                        // 限制摘要长度
                        if (snippet.length() > 200) {
                            snippet = snippet.substring(0, 200) + "...";
                        }
                    }

                    rank++;
                    SearchResult result = new SearchResult(rank, title, url, snippet);
                    results.add(result);
                    AppLogger.info("移动版解析结果[" + rank + "]: " + title + " -> " + url);
                } catch (Exception e) {
                    AppLogger.error("解析单个搜索结果失败", e);
                }
            }

        } catch (Exception e) {
            AppLogger.error("解析移动版HTML失败", e);
        }

        AppLogger.info("移动版解析完成，有效结果: " + results.size());
        return results;
    }

    /**
     * 解析PC版百度搜索结果
     */
    private List<SearchResult> parseDesktopResults(String html) {
        List<SearchResult> results = new ArrayList<>();
        AppLogger.info("开始解析PC版搜索结果...");

        try {
            Document doc = Jsoup.parse(html);

            // PC版百度结果容器
            String[] selectors = {
                ".result.c-container",
                ".result",
                "div.result",
                "div[tpl]",
            };

            Elements resultElements = null;
            String usedSelector = "";

            for (String selector : selectors) {
                resultElements = doc.select(selector);
                if (!resultElements.isEmpty()) {
                    usedSelector = selector;
                    AppLogger.info("使用选择器 \"" + selector + "\" 找到 " + resultElements.size() + " 个结果元素");
                    break;
                }
            }

            if (resultElements == null || resultElements.isEmpty()) {
                resultElements = doc.select("div:has(h3 a[href])");
                AppLogger.info("降级解析找到 " + resultElements.size() + " 个可能元素");
            }

            int rank = 0;
            for (Element element : resultElements) {
                if (rank >= MAX_RESULTS) break;

                try {
                    // 提取标题（h3标签内的链接）
                    Element titleEl = element.selectFirst("h3 a");
                    if (titleEl == null) {
                        titleEl = element.selectFirst("a[href]");
                    }
                    if (titleEl == null) continue;

                    String title = titleEl.text().trim();
                    String url = titleEl.attr("abs:href");

                    if (title.isEmpty()) continue;

                    // 提取摘要
                    String snippet = "";
                    Element snippetEl = element.selectFirst(".c-abstract, .c-span-last, .content-right_8Zs40, span.content-right_8Zs40");
                    if (snippetEl != null) {
                        snippet = snippetEl.text().trim();
                    } else {
                        // 尝试从c-row中提取
                        Elements rows = element.select(".c-row");
                        if (!rows.isEmpty()) {
                            StringBuilder rowText = new StringBuilder();
                            for (Element row : rows) {
                                String txt = row.text().trim();
                                if (!txt.isEmpty() && !txt.equals(title)) {
                                    rowText.append(txt).append(" ");
                                }
                            }
                            snippet = rowText.toString().trim();
                        }
                    }

                    if (snippet.isEmpty()) {
                        snippet = element.ownText().trim();
                    }
                    if (snippet.length() > 200) {
                        snippet = snippet.substring(0, 200) + "...";
                    }

                    rank++;
                    SearchResult result = new SearchResult(rank, title, url, snippet);
                    results.add(result);
                    AppLogger.info("PC版解析结果[" + rank + "]: " + title + " -> " + url);
                } catch (Exception e) {
                    AppLogger.error("解析单个搜索结果失败", e);
                }
            }

        } catch (Exception e) {
            AppLogger.error("解析PC版HTML失败", e);
        }

        AppLogger.info("PC版解析完成，有效结果: " + results.size());
        return results;
    }
}
