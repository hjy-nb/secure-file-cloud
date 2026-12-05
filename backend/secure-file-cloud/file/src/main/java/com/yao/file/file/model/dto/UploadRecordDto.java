package com.yao.file.file.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 记录文件上传
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadRecordDto {
    @NotBlank(message = "文件名不能为空")
    private String fileName;
    @NotBlank(message = "文件uid不能为空")
    private String uid;
    @NotBlank(message = "文件hash不能为空")
    private String hash;
    @NotBlank(message = "文件内容类型不能为空")
    private String contentType;
    @NotNull(message = "文件大小不能为空")
    private Long fileSize;
    @NotBlank(message = "文件描述不能为空")
    private String description;
}
