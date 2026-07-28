package com.mycompany.myapp.graphql;

import java.util.Collections;
import java.util.List;
import org.springframework.data.domain.Page;

/**
 * Wrapper phân trang dùng chung cho mọi *Page GraphQL type.
 */
public class PagePayload {

    private List<?> content;
    private PageInfo pageInfo;

    public PagePayload() {}

    public PagePayload(List<?> content, PageInfo pageInfo) {
        this.content = content;
        this.pageInfo = pageInfo;
    }

    public static PagePayload from(Page<?> page) {
        return new PagePayload(page.getContent(), PageInfo.from(page));
    }

    /**
     * Phân trang in-memory khi nguồn dữ liệu là List (FullServices).
     */
    public static <T> PagePayload fromList(List<T> all, Integer page, Integer size) {
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null || size < 1 ? 20 : Math.min(size, 500);
        if (all == null || all.isEmpty()) {
            return new PagePayload(Collections.emptyList(), new PageInfo(p, s, 0, 0, false, false));
        }
        long total = all.size();
        int totalPages = (int) Math.ceil((double) total / s);
        int from = Math.min(p * s, all.size());
        int to = Math.min(from + s, all.size());
        List<T> slice = all.subList(from, to);
        return new PagePayload(slice, new PageInfo(p, s, total, totalPages, p + 1 < totalPages, p > 0));
    }

    public List<?> getContent() {
        return content;
    }

    public void setContent(List<?> content) {
        this.content = content;
    }

    public PageInfo getPageInfo() {
        return pageInfo;
    }

    public void setPageInfo(PageInfo pageInfo) {
        this.pageInfo = pageInfo;
    }
}
