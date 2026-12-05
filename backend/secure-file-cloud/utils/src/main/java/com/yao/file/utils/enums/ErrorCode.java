package com.yao.file.utils.enums;

import lombok.Getter;

/**
 * 错误码枚举类
 */
@Getter
public enum ErrorCode {
    //common
    FIELD_ERROR("1001", "字段校验异常"),
    FIELD_TRANSFER_ERROR("1002", "字段转换异常"),
    UNKNOWN_ERROR("1003", "未知异常"),
    USER_NOT_EXIST_ERROR("1004", "用户不存在"),
    UPDATE_ERROR("1005", "更新内容失败"),
    CREATE_ERROR("1006", "创建内容失败"),
    MINIO_ERROR("1007", "MinIO异常"),
    FILE_ERROR("1008", "文件异常"),

    //auth
    TOKEN_EXPIRED("2001", "Token已过期"),
    TOKEN_INVALID("2002", "Token无效"),
    USERNAME_ERROR("2003", "用户名错误"),
    PASSWORD_ERROR("2004", "密码错误"),
    CODE_ERROR("2005", "验证码错误"),
    PASSWORD_CHECK_ERROR("2006", "两次密码不一致"),
    CODE_SEND_ERROR("2007", "验证码发送失败"),
    PHONE_ERROR("2008", "手机号绑定错误"),
    PHONE_EXIST_ERROR("2009", "手机号已存在"),
    NOT_SUPPORT("2010", "不支持该格式"),

    //file
    FILE_EXIST_ERROR("3001", "文件已上传"),
    FILE_NOT_EXIST_ERROR("3002", "文件不存在"),
    PARAM_ERROR("3003", "参数错误"),
    FILE_EXIST("3004", "文件已存在"),
    FILE_UPLOADING_ERROR("3005", "文件上传中"),
    FILE_NOT_UPLOADING_ERROR("3006", "文件已上传完成"),
    CHUNK_EXIST_ERROR("3007", "分片已存在"),
    CHUNK_NOT_COMPLETE_ERROR("3008", "分片未上传完成"),
    FILE_NOT_EXIST("3009", "文件不存在"),
    FILE_TIME_ERROR("3010", "操作频繁,请稍后再试");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
