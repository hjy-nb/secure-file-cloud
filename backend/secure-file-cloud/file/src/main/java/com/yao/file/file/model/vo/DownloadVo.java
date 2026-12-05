package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 下载历史返回信息
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DownloadVo {
    private String typeName;
    private Long fileSize;
    private String nickname;
    private LocalDateTime createdAt;
    private String originalName;
    private String description;
}
