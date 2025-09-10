package com.nmbz.gwenyaplus.utils;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 11/13/23
 * Time: 10:36 AM
 */

import javax.crypto.*;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.math.BigInteger;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;

public class EncryptCustomerPin {

    final protected static char[] hexArray = "0123456789ABCDEF".toCharArray();

    public static String encrypt3DesHex(String data) {
        final String key = "1AA606011B064A4DBD4F9AD1FF48B2FD";
        byte[] encryptedBytes = encrypt3Des(hexStringToByteArray(key), hexStringToByteArray(data));
        return bytesToHex(encryptedBytes).toUpperCase();
    }
    public static String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for ( int j = 0; j < bytes.length; j++ ) {
            int v = bytes[j] & 0xFF;
            hexChars[j * 2] = hexArray[v >>> 4];
            hexChars[j * 2 + 1] = hexArray[v & 0x0F];
        }
        return new String(hexChars);
    }

    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }


    public static byte[] encrypt3Des(byte[] key, byte[] data) {

        byte[] key1 = new byte[8];
        byte[] key2 = new byte[8];
        byte[] key3 = new byte[8];

        System.arraycopy(key, 0, key1, 0, 8);
        System.arraycopy(key, 8, key2, 0, 8);

        if (key.length > 16) {
            System.arraycopy(key, 16, key3, 0, 8);
        } else {
            System.arraycopy(key1, 0, key3, 0, 8);
        }

        byte[] encrypt1, decrypt;
        try {
            encrypt1 = encrypt(key1, data);
            decrypt = decrypt(key2, encrypt1);
            return encrypt(key3, decrypt);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return null;

    }

    public static byte[] decrypt(byte[] key, byte[] data) throws Exception {

        try {
            return performCipher(Cipher.DECRYPT_MODE, key, data);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }


    public static byte[] encrypt(byte[] key, byte[] data) throws Exception {

        try {
            return performCipher(Cipher.ENCRYPT_MODE, key, data);
        } catch (Exception e) {
            throw new Exception(e);
        }
    }

    protected static byte[] performCipher(int cipherMode, byte[] key,
                                          byte[] data) throws InvalidKeyException,
            NoSuchAlgorithmException,
            NoSuchPaddingException, InvalidAlgorithmParameterException,
            InvalidKeySpecException, BadPaddingException,
            IllegalBlockSizeException {

        DESKeySpec desKeySpec = new DESKeySpec(key);
        SecretKey secretKey = SecretKeyFactory.getInstance("DES")
                .generateSecret(desKeySpec);

        Cipher cipher = Cipher.getInstance("DES/CBC/NoPadding");
        cipher.init(cipherMode, secretKey, new IvParameterSpec(new byte[] {
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 }));
        return cipher.doFinal(data);
    }


    public static String encryptPinBlock(String pin, String msisdn) {

        String randomHexString = new BigInteger(60, new SecureRandom()).toString(16).substring(0, 10);


        StringBuilder firstBlock = new StringBuilder();
        firstBlock.append("34").append(pin).append(randomHexString);

        String first = firstBlock.toString();
        String second = String.format("%16s", msisdn).replace(' ', '0');

        String result = xorHex(first, second);

        return result;
    }

    private static int fromHex(char c) {

        if (c >= '0' && c <= '9') {
            return c - '0';
        }
        if (c >= 'A' && c <= 'F') {
            return c - 'A' + 10;
        }
        if (c >= 'a' && c <= 'f') {
            return c - 'a' + 10;
        }
        throw new IllegalArgumentException();
    }

    private static char toHex(int nybble) {

        if (nybble < 0 || nybble > 15) {
            throw new IllegalArgumentException();
        }
        return "0123456789ABCDEF".charAt(nybble);
    }

    public static String xorHex(String a, String b) {
        // TODO: Validation
        char[] chars = new char[a.length()];
        for (int i = 0; i < chars.length; i++) {
            chars[i] = toHex(fromHex(a.charAt(i)) ^ fromHex(b.charAt(i)));
        }
        return new String(chars);
    }

}

