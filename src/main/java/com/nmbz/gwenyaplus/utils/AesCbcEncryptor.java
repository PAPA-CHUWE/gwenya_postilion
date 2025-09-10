package com.nmbz.gwenyaplus.utils;

import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

import static com.nmbz.gwenyaplus.utils.ApiConstantsConfig.*;


@Component
public class AesCbcEncryptor {

    public static String aesCbcEncrypt(String plainText) {
        init();
        try {
            // Convert hex key to byte array
            byte[] keyBytes = hexStringToByteArray(FINAL_KEY);

            // Create secret key
            SecretKey secretKey = new SecretKeySpec(keyBytes, "AES");

            // Create IV
            IvParameterSpec ivParameterSpec = new IvParameterSpec(FINAL_IV.getBytes());

            // Create Cipher
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec);

            // Encrypt the plaintext
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes());

            // Encode the encrypted bytes to Base64 and return
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Handle the exception appropriately in your application
        }
    }


    private static byte[] hexStringToByteArray(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Input string cannot be null");
        }
        int len = s.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have an even number of characters");
        }
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }


    public static String aesCbcDecrypt(String input) {
        init();
        try {
            // Convert hex key to byte array
            byte[] keyBytes = hexStringToByteArray(FINAL_KEY);

            // Create secret key
            SecretKey secretKey = new SecretKeySpec(keyBytes, "AES");

            // Create IV
            IvParameterSpec ivParameterSpec = new IvParameterSpec(FINAL_IV.getBytes());

            // Create Cipher
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);

            // Decode Base64 input
            byte[] encryptedBytes = Base64.getDecoder().decode(input);

            // Decrypt the ciphertext
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            // Convert decrypted bytes to string
            return new String(decryptedBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return null; // Handle the exception appropriately in your application
        }
    }


}