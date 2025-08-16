package com.ceekee.hotel.query.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class MD5EncryptUtil {
    /**
     * MD5加密
     * @param input 输入字符串
     * @param format 格式（"x1"表示小写16进制，其他表示大写）
     * @return 加密后的字符串
     */
    public static String md5Encrypt(String input, String format) {
        if (input == null) {
            return null;
        }

        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }

                // 根据format参数决定大小写
                if ("x1".equals(format)) {
                    hexString.append(hex.toLowerCase());
                } else {
                    hexString.append(hex.toUpperCase());
                }
            }

            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }

    /**
     * MD5加密（默认小写格式）
     * @param input 输入字符串
     * @return 加密后的字符串
     */
    public static String md5Encrypt(String input) {
        return md5Encrypt(input, "x1");
    }
}
