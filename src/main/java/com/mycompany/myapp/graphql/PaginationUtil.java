package com.mycompany.myapp.graphql;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Helper tạo Pageable từ tham số GraphQL.
 */
public final class PaginationUtil {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 500;

    private PaginationUtil() {}

    public static Pageable pageable(Integer page, Integer size, String sort) {
        int p = page == null || page < 0 ? DEFAULT_PAGE : page;
        int s = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        if (sort == null || sort.trim().isEmpty()) {
            return PageRequest.of(p, s, Sort.by(Sort.Direction.ASC, "id"));
        }
        String[] parts = sort.trim().split(",");
        String property = parts[0].trim();
        Sort.Direction direction = Sort.Direction.ASC;
        if (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())) {
            direction = Sort.Direction.DESC;
        }
        return PageRequest.of(p, s, Sort.by(direction, property));
    }

    public static int normalizePage(Integer page) {
        return page == null || page < 0 ? DEFAULT_PAGE : page;
    }

    public static int normalizeSize(Integer size) {
        return size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
    }
}
