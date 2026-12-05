package com.yao.file.file.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件上传完成
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FinishDto {
    @NotNull(message = "文件ID不能为空")
    private Long id;
    @NotNull(message = "文件大小不能为空")
    private Long fileSize;
}
