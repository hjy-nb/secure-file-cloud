package com.yao.file.utils.error;

import com.yao.file.utils.enums.ErrorCode;
import lombok.Getter;

/**
 * 基础错误类
 */
@Getter
public class BaseError extends RuntimeException {
    private String code;

    public BaseError(String message) {
        super(message);
    }

    public BaseError(ErrorCode cause){
        super(cause.getMessage());
        this.code = cause.getCode();
    }


}
