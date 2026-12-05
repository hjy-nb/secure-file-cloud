package com.yao.file.utils.token;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;

/**
 * token解析类
 */
public class TokenParse {
    public static Claims parseToken(String token, SecretKey secretKey) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
