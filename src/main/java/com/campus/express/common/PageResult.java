package com.campus.express.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private Long total;
    private Integer pageNum;
    private Integer pageSize;
    private List<T> records;

    public static <T> PageResult<T> of(List<T> all, Integer pageNum, Integer pageSize) {
        int pn = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int ps = pageSize == null || pageSize < 1 ? 10 : pageSize;
        if (all == null || all.isEmpty()) {
            return new PageResult<>(0L, pn, ps, Collections.emptyList());
        }
        int from = (pn - 1) * ps;
        if (from >= all.size()) {
            return new PageResult<>((long) all.size(), pn, ps, Collections.emptyList());
        }
        int to = Math.min(from + ps, all.size());
        return new PageResult<>((long) all.size(), pn, ps, all.subList(from, to));
    }

    public static <T> PageResult<T> ofAll(List<T> all) {
        if (all == null || all.isEmpty()) {
            return new PageResult<>(0L, 1, 10, Collections.emptyList());
        }
        return new PageResult<>((long) all.size(), 1, all.size(), all);
    }
}
