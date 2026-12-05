package com.yao.file.auth.control;


import com.yao.file.utils.Result;
import com.yao.file.utils.enums.ErrorCode;
import com.yao.file.utils.error.BaseError;
import com.yao.file.utils.logger.GetLogger;
import io.minio.errors.MinioException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

/**
 * 全局异常处理
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private final static Logger E_LOGGER = GetLogger.getErrorLogger();
    @ExceptionHandler(BaseError.class)
    public Result<Void> handleException(BaseError e) {
        E_LOGGER.error("异常：{}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MinioException.class)
    public Result<Void> handleException(MinioException e) {
        E_LOGGER.error("异常：{}", e.getMessage());
        return Result.error(ErrorCode.MINIO_ERROR.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleException(MethodArgumentNotValidException e) {
        E_LOGGER.error("字段校验异常：{}", e.getMessage());
        return Result.error(ErrorCode.FIELD_ERROR.getCode(), Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage());
    }

    /**
     * e.getBindingResult()：MethodArgumentNotValidException 异常对象包含了校验结果，此方法获取绑定结果对象 BindingResult。
     * .getFieldError()：从 BindingResult 中获取第一个发生校验错误的字段信息对象 FieldError。如果所有字段都校验通过，则返回 null。
     * Objects.requireNonNull(...)：这是 Java 的空检查工具方法。由于 getFieldError() 可能返回 null，这里强制要求其不能为空，若为空则直接抛出 NullPointerException，从而避免后续调用产生更模糊的错误。
     * .getDefaultMessage()：获取该校验失败字段上配置的默认错误提示信息（如 @NotNull(message = "用户名不能为空") 中的 "用户名不能为空"）。
     */

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleException(ConstraintViolationException e) {
        E_LOGGER.error("字段校验异常 ：{}", e.getMessage());

        return Result.error(ErrorCode.FIELD_ERROR.getCode(), Objects.requireNonNull(e.getConstraintViolations().stream().findFirst().orElse(null)).getMessage());
    }

    /**
     * e.getConstraintViolations()：从 ConstraintViolationException 异常中获取所有违反校验约束的集合。这种异常通常由校验 @RequestParam 或 @PathVariable 参数触发（如 IController.java 中的 @NotBlank）。
     * .stream().findFirst()：将集合转为 Stream 流，并获取第一个校验失败的对象。返回一个 Optional 对象。
     * .orElse(null)：如果 Optional 为空（即没有校验失败项），则返回 null；否则返回第一个校验失败对象。
     * Objects.requireNonNull(...)：强制空检查。如果上一步得到了 null，则立刻抛出 NullPointerException，避免后续调用产生更模糊的错误。
     * .getMessage()：获取该校验失败字段上配置的默认错误提示信息（例如 @NotBlank(message = "邮箱不能为空") 中的 "邮箱不能为空"）。
     */

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleException(MissingServletRequestParameterException e) {
        E_LOGGER.error("字段转换异常 ：{}", e.getMessage());

        return Result.error(ErrorCode.FIELD_TRANSFER_ERROR.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        E_LOGGER.error("异常：{}", e.getMessage());

        return Result.error(ErrorCode.UNKNOWN_ERROR.getCode(),e.getMessage());
    }
}
