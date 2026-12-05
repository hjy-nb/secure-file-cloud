package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合并分片Vo
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MergeChunkVo {
    private Integer chunkIndex; // 分片索引
    private String objectName; // 对象名
}
