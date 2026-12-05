package com.yao.file.file.model.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.time.LocalDateTime;

/**
 * 上传文件返回的vo
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadVo {
    private Long id; // 主键
    private String category; // 类别
    private String originalName; // 原始文件名(含后缀)
    private Long fileSize; // 文件大小(字节)
    private LocalDateTime createdAt; // 上传时间
    private String description; // 文件描述
    private String fileHash; // 文件hash
}
