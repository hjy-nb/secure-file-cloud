package com.yao.file.utils;

/**
 * 数据脱敏工具类
 */
public class MaskUtil {
    public static String mask(String value,int pre,int nex,int num){
        if(value.length() <= pre + nex) return value;

        return value.substring(0,pre) + "*".repeat(num) + value.substring(value.length()-nex);
    }
}
