package com.mycompany.myapp.graphql;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import org.springframework.data.domain.Page;

/**
 * Wrapper phân trang generic — mỗi *Page ghi đè getContent() với kiểu cụ thể
 * để graphql-java-tools không suy luận thành Object.
 */
public class PagePayload<T> {

    private List<T> content;
    private PageInfo pageInfo;

    public PagePayload() {}

    public PagePayload(List<T> content, PageInfo pageInfo) {
        this.content = content;
        this.pageInfo = pageInfo;
    }

    public static <T, P extends PagePayload<T>> P from(Page<T> page, Supplier<P> factory) {
        P payload = factory.get();
        payload.setContent(page.getContent());
        payload.setPageInfo(PageInfo.from(page));
        return payload;
    }

    public static <T, P extends PagePayload<T>> P fromList(List<T> all, Integer page, Integer size, Supplier<P> factory) {
        int p = page == null || page < 0 ? 0 : page;
        int s = size == null || size < 1 ? 20 : Math.min(size, 500);
        P payload = factory.get();
        if (all == null || all.isEmpty()) {
            payload.setContent(Collections.emptyList());
            payload.setPageInfo(new PageInfo(p, s, 0, 0, false, false));
            return payload;
        }
        long total = all.size();
        int totalPages = (int) Math.ceil((double) total / s);
        int from = Math.min(p * s, all.size());
        int to = Math.min(from + s, all.size());
        payload.setContent(all.subList(from, to));
        payload.setPageInfo(new PageInfo(p, s, total, totalPages, p + 1 < totalPages, p > 0));
        return payload;
    }

    public List<T> getContent() {
        return content;
    }

    public void setContent(List<T> content) {
        this.content = content;
    }

    public PageInfo getPageInfo() {
        return pageInfo;
    }

    public void setPageInfo(PageInfo pageInfo) {
        this.pageInfo = pageInfo;
    }
}
