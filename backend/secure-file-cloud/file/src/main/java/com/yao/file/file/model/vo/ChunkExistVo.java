package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 判断分片是否已存在Vo
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChunkExistVo {
    private Integer chunkIndex;
    private Integer isUploaded;
}
