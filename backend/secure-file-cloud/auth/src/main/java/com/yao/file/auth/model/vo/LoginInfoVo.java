package com.yao.file.auth.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 返回登录信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginInfoVo {
    private String username; // 登录账号
    private String phone; // 登录手机号
    private String nickname; // 昵称
}
