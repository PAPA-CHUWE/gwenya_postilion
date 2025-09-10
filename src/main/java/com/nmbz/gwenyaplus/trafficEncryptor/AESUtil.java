package com.nmbz.gwenyaplus.trafficEncryptor;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.tomcat.util.codec.binary.Base64;

import java.nio.charset.StandardCharsets;


public enum AESUtil {
    ;

    private static final String POSTILION_INIT_VECTOR = "s4MsrdUpxSqilpDNgtckZZ2MqJZlADkm9bE7gymreZA=";
    private static final String POSTILION_KEY = "aF3GET/Wnb4e0fpEpP61Ip2MqJZlADkm9bE7gymreZA=";
    private static final String SECRET = "silenceeeeeeee!!!!";

    public static String encrypt(String value) {
        try {
            IvParameterSpec iv = new IvParameterSpec(AES.decrypt(POSTILION_INIT_VECTOR, SECRET).getBytes(StandardCharsets.UTF_8));
            SecretKeySpec skeySpec = new SecretKeySpec(AES.decrypt(POSTILION_KEY, SECRET).getBytes(StandardCharsets.UTF_8), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);

            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(encrypted);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    public static String decrypt(String encrypted) {
        try {

            IvParameterSpec iv = new IvParameterSpec(AES.decrypt(POSTILION_INIT_VECTOR, SECRET ).getBytes("UTF-8"));
            SecretKeySpec skeySpec = new SecretKeySpec(AES.decrypt(POSTILION_KEY, SECRET ).getBytes("UTF-8"), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
            byte[] original = cipher.doFinal(Base64.decodeBase64(encrypted));

            return new String(original);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return null;
    }}