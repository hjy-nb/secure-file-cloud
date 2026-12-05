package com.yao.file.file.model.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件查询
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileEsQuery {
    private String input; // 查询输入
    private String type; // 查询类型

    @NotNull(message = "排序字段不能为空")
    private Integer sort; // 排序字段

    @Min(1)
    private Integer page=1;  // 查询页码
    @Min(1)
    @Max(10)
    private Integer size=6;  // 每页大小
}
