package com.yao.file.file.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 删除上传中文件
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeleteUploading {
    @NotNull(message = "文件ID不能为空")
    private Long fileId;
}
