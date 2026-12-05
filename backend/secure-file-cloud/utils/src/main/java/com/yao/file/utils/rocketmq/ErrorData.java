package com.yao.file.utils.rocketmq;

import com.yao.file.utils.Result;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 服务推送错误消息体模板
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class ErrorData {
    private String userId;
    private Result<Void> error;
}
