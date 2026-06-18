package com.aidemo.search;

/**
 * 搜索结果数据模型
 * 存储百度搜索的每一条结果
 */
public class SearchResult {

    private String title;       // 结果标题
    private String url;         // 结果URL
    private String snippet;     // 结果摘要
    private int rank;           // 排名（1-10）

    public SearchResult() {}

    public SearchResult(int rank, String title, String url, String snippet) {
        this.rank = rank;
        this.title = title;
        this.url = url;
        this.snippet = snippet;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getSnippet() {
        return snippet;
    }

    public void setSnippet(String snippet) {
        this.snippet = snippet;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    @Override
    public String toString() {
        return "[" + rank + "] " + title + " - " + url;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SearchResult that = (SearchResult) o;
        return url != null && url.equals(that.url);
    }

    @Override
    public int hashCode() {
        return url != null ? url.hashCode() : 0;
    }
}
