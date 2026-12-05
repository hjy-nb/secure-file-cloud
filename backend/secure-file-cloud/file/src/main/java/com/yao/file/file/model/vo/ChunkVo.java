package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 判断分片返回url
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChunkVo {
    private Integer chunkIndex;
    private String url;
}
