package com.factory.dto;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private long total;
    private long pages;
    private List<T> records;

    public static <T> PageResult<T> of(long total, long pages, List<T> records) {
        PageResult<T> r = new PageResult<>();
        r.total = total;
        r.pages = pages;
        r.records = records;
        return r;
    }
}
