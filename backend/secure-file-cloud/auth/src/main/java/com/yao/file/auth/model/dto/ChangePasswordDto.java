package com.yao.file.auth.model.dto;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;

/**
 * 用户修改密码参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordDto {
    @NotBlank(message="用户名不能为空")
    private String username;

    @NotBlank(message="手机号不能为空")
    private String phone;

    @NotBlank(message="验证码不能为空")
    private String code;

    @NotBlank(message="新密码不能为空")
    private String newPassword;

    @NotBlank(message="确认密码不能为空")
    private String confirmPassword;
}
