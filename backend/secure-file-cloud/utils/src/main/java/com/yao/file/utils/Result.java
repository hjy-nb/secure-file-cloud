package com.yao.file.utils;

import com.yao.file.utils.enums.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一返回结果类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Result<T>{
    private String code;
    private String message;
    private T data;
    private boolean success;

    // 成功
    public static <T> Result<T> ok(T data) {
        return Result.<T>builder()
                .code("200")
                .message("成功")
                .data(data)
                .success(true)
                .build();
    }

    // 失败
    public static <T> Result<T> error(String code, String message) {
        return Result.<T>builder()
                .code(code)
                .message(message)
                .data(null)
                .success(false)
                .build();
    }
    public static <T> Result<T> error(ErrorCode statusCode) {
        return error(statusCode.getCode(), statusCode.getMessage());
    }
}
