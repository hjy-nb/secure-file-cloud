package com.yao.file.auth.model.dto;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;

/**
 * 手机号登录或注册
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneLoginDto {
    @NotBlank(message="手机号不能为空")
    private String phone;

    @NotBlank(message="验证码不能为空")
    private String code;

    @NotBlank(message="角色不能为空")
    private String role;
}
