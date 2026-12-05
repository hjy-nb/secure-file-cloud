package com.yao.file.file.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 上传记录完分片
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChunkUploadDto {
    @NotBlank(message = "文件哈希不能为空")
    private String fileHash;
    @NotNull(message = "分片索引不能为空")
    private Integer chunkIndex;
}
