package com.yao.file.utils;

import java.security.SecureRandom;
import java.util.Random;

/**
 * 生成指定长度随机字符串或数字字符串
 */
public class RandomUtil {

    private static final String NUMBERS   = "0123456789";
    private static final String LETTERS   = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String ALPHANUM  = NUMBERS + LETTERS;

    private static final Random RANDOM = new SecureRandom();

    /** 生成指定长度的纯数字字符串，如 6 位短信验证码 */
    public static String randomNumber(int length) {
        return generate(NUMBERS, length);
    }

    /** 生成指定长度的字母+数字字符串 */
    public static String randomString(int length) {
        return generate(ALPHANUM, length);
    }

    /** 自定义字符集生成 */
    public static String generate(String source, int length) {
        if (length <= 0) return "";

        StringBuilder sb = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            sb.append(source.charAt(RANDOM.nextInt(source.length())));
        }

        return sb.toString();
    }
}
