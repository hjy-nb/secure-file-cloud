package com.yao.file.file.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传文件经过后端dto
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadDto {
    @NotNull(message = "文件不能为空")
    private MultipartFile file;
    @NotBlank(message = "文件uid不能为空")
    private String uid;
    @NotBlank(message = "文件hash不能为空")
    private String hash;
    @NotBlank(message = "文件描述不能为空")
    private String description;
}
