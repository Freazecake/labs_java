package com.factory.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;

public class Encryptor {
    public static String md5(String text) {
        try {
            byte[] hash = md5Bytes(text);
            String hex = HexFormat.of().formatHex(hash);
            return hex;
        } catch (Exception e) {
            throw new RuntimeException("MD5 error", e);
        }
    }

    public static String encrypt(String text, String key) throws Exception {
        SecretKeySpec secretKey = keySpec(key);
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        byte[] plainBytes = text.getBytes(StandardCharsets.UTF_8);
        byte[] encryptedBytes = cipher.doFinal(plainBytes);
        String result = Base64.getEncoder().encodeToString(encryptedBytes);
        return result;
    }

    public static String decrypt(String text, String key) {
        try {
            SecretKeySpec secretKey = keySpec(key);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            byte[] encryptedBytes = Base64.getDecoder().decode(text.trim());
            byte[] plainBytes = cipher.doFinal(encryptedBytes);
            String result = new String(plainBytes, StandardCharsets.UTF_8);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("AES decryption error", e);
        }
    }

    private static SecretKeySpec keySpec(String key) {
        try {
            byte[] keyBytes = md5Bytes(key);
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
            return secretKey;
        } catch (Exception e) {
            throw new RuntimeException("AES key error", e);
        }
    }

    private static byte[] md5Bytes(String text) throws Exception {
        byte[] textBytes = text.getBytes(StandardCharsets.UTF_8);
        MessageDigest digest = MessageDigest.getInstance("MD5");
        byte[] hash = digest.digest(textBytes);
        return hash;
    }
}