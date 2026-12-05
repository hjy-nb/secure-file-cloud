package com.yao.file.file.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合并分片dto
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MergeChunkDto {
    @NotBlank(message = "文件hash不能为空")
    private String fileHash;
    @NotNull(message = "分片数量不能为空")
    private Integer chunkNum;
    @NotBlank(message = "文件名不能为空")
    private String fileName;
    @NotBlank(message = "uid不能为空")
    private String uid;
    @NotNull(message = "文件大小不能为空")
    private Long fileSize;
    @NotNull(message = "文件id不能为空")
    private Long id;
}
