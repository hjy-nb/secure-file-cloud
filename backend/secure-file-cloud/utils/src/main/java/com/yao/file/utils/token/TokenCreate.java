package com.yao.file.utils.token;

import com.yao.file.utils.enums.NumConstant;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * 创建token
 */
public class TokenCreate {
    //有权限验证的话要token要加权限数组
    public static String createToken(Long id, SecretKey secretkey,Long expireTime,String role) {
        return  Jwts.builder()
                .claim(NumConstant.T_ID,id)    //token中存储用户id，防止前端传入的id是伪造的，确保用户只能访问自己的信息
                .claim(NumConstant.T_ROLE,role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expireTime))
                .signWith(secretkey)
                .compact();
    }
}
