package com.yao.file.auth.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 修改邮箱参数
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePhoneDto {
    @NotBlank(message = "邮箱不能为空")
    private String phone;

    @NotBlank(message = "验证码不能为空")
    private String code;
}
