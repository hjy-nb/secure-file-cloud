package com.yao.file.utils.token;

import com.yao.file.utils.enums.NumConstant;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

/**
 * 创建密钥
 */
public class SecretKeyCreate {
    public static SecretKey createSecretKey() {
        return Keys.hmacShaKeyFor(NumConstant.T_CONTENT.getBytes());
    }
}
