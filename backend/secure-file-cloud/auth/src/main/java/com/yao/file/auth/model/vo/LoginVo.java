package com.yao.file.auth.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录返回信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginVo {
    //只返回token就行，userid在token内包含
    private String accessToken; // 短token
}
