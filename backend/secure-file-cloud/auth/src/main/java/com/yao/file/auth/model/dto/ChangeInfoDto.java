package com.yao.file.auth.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 修改用户信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeInfoDto {
    @NotBlank(message = "昵称不能为空")
    private String nickname; // 昵称
}
