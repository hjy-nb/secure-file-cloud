package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件类别上传大小的vo
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategorySizeVo {
    private String category;
    private Long totalSize;
}
