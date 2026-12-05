package com.yao.file.file.model.query;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户上传历史查询
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFileQuery {
    @Min(1)
    private Integer page=1;  // 查询页码
    @Min(1)
    @Max(10)
    private Integer size=6;  // 每页大小
}
