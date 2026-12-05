package com.yao.file.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 统一分页结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    private long current;       // 当前页
    private long pages;         // 总页数
    private long size;         // 每页大小
    private long total;        // 总条数
    private List<T> records;    // 数据列表

    //返回PageResult
    public static <T> PageResult<T> getPageResult(Page<T> page) {
        return PageResult.<T>builder()
                .current(page.getCurrent())
                .pages(page.getPages())
                .size(page.getSize())
                .total(page.getTotal())
                .records(page.getRecords())
                .build();
    }

    public static <T> PageResult<T> getPageResult(long current, long pages, long size, long total, List<T> records) {
        return PageResult.<T>builder()
                .current(current)
                .pages(pages)
                .size(size)
                .total(total)
                .records(records)
                .build();
    }
}
