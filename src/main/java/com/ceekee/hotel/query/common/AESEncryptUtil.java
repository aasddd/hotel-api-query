package com.ceekee.hotel.query.common;


import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * AES 加密解密工具类
 */
public class AESEncryptUtil {

    public static String EncryptKey = "$cEeKeE#CeeKee!&";

    /**
     * AES加密
     * @param toEncrypt 加密字符
     * @param encryptKey 加密key
     * @return 加密后字符串
     */
    public static String AESEncrypt(String toEncrypt, String encryptKey) {
        try {
            if (encryptKey.length() > 16)
                encryptKey = encryptKey.substring(0, 16);

            byte[] keyBytes = encryptKey.getBytes(StandardCharsets.UTF_8);
            byte[] dataBytes = toEncrypt.getBytes(StandardCharsets.UTF_8);

            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(keyBytes);

            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

            // 对数据进行补零处理
            int blockSize = cipher.getBlockSize();
            int plaintextLength = dataBytes.length;
            if (plaintextLength % blockSize != 0) {
                plaintextLength = plaintextLength + (blockSize - (plaintextLength % blockSize));
            }

            byte[] plaintext = new byte[plaintextLength];
            System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);

            byte[] encrypted = cipher.doFinal(plaintext);
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception e) {
            return toEncrypt;
        }
    }

    /**
     * AES加密
     * @param toEncrypt 加密字符
     * @return 加密后字符串
     */
    public static String AESEncrypt(String toEncrypt) {
        return AESEncrypt(toEncrypt, EncryptKey);
    }

    /**
     * AES解密
     * @param toDecrypt 解密字符串
     * @param encryptKey 解密key
     * @return 解密后字符串
     */
    public static String AESDecrypt(String toDecrypt, String encryptKey) {
        try {
            if (encryptKey.length() > 16)
                encryptKey = encryptKey.substring(0, 16);

            byte[] keyBytes = encryptKey.getBytes(StandardCharsets.UTF_8);
            byte[] encryptedBytes = Base64.getDecoder().decode(toDecrypt);

            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(keyBytes);

            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

            byte[] decrypted = cipher.doFinal(encryptedBytes);
            return new String(decrypted, StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * AES解密
     * @param toDecrypt 解密字符串
     * @return 解密后字符串
     */
    public static String AESDecrypt(String toDecrypt) {
        return AESDecrypt(toDecrypt, EncryptKey);
    }
}