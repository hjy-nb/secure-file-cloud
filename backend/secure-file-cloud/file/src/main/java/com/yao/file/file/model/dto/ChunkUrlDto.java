package com.yao.file.file.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分片时申请预签名url
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChunkUrlDto {
    @NotBlank(message = "文件hash不能为空")
    private String fileHash;
    @NotNull(message = "分片起始位置不能为空")
    private Integer startIndex;
    @NotNull(message = "分片数量不能为空")
    private Integer batchChunkNum;
}
