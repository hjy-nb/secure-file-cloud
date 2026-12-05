package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 返回预签名url时的vo
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UrlVo {
    private String url;
    private Long id;
}
