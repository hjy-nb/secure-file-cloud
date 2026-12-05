package com.yao.file.utils.rocketmq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用消息模板
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message<T> {
    private String messageId;
    private T data;
    private String serviceName;
}
