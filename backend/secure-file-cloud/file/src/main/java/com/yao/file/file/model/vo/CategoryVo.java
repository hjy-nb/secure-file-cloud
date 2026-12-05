package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件分类的vo
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryVo {
    private String typeName; // 类型名称(如 JPG图片、PDF文档)
}
