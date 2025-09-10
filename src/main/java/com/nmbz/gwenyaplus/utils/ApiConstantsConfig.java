package com.nmbz.gwenyaplus.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Map;
import java.util.Properties;

@Slf4j
public class ApiConstantsConfig {

    public static String FINAL_KEY;
    public static String FINAL_IV;
    public static String FINAL_BASEURL;
    public static String BA_USERNAME;
    public static String TIANYU_KEY;
    public static String BA_PASSWORD;

    public static String XPLUGSOCKET_FULFILLMENT_URL;
    public static String XPLUGSOCKET_APP_ID;
    public static String XPLUGSOCKET_APP_SECRET;

    public static String XPLUG_DSTV_BILLER_APP_ID;
    public static String XPLUG_DSTV_SECRETKEY;

    public static String COH_APPID;
    public static String COH_APPSECRET;

    public static String ZIG_TERMINAL_ID;
    public static String ZIG_CARD_ACCEPTOR_ID;


    public static String SOURCE_IP;
    public static String DESTINATION_IP;


    public static String USD_TERMINAL_ID;
    public static String USD_CARD_ACCEPTOR_ID;


    public static String Zig_Cash;
    public static String Zig_RTGS;
    public static String GBP;

    public ApiConstantsConfig() {
    }

    public static void init() {
        Properties prop = new Properties();
        InputStream input = null;

        try {
            input = getEnvSettings();
            prop.load(input);

            ZIG_TERMINAL_ID = prop.getProperty("ZIG_TERMINAL_ID");
            ZIG_CARD_ACCEPTOR_ID = prop.getProperty("ZIG_CARD_ACCEPTOR_ID");
            USD_TERMINAL_ID = prop.getProperty("USD_TERMINAL_ID");
            USD_CARD_ACCEPTOR_ID = prop.getProperty("USD_CARD_ACCEPTOR_ID");
            SOURCE_IP = prop.getProperty("SOURCE_IP_ADDRESS");
            DESTINATION_IP = prop.getProperty("DESTINATION_IP_ADDRESS");

            FINAL_KEY = prop.getProperty("FINAL_KEY");
            FINAL_IV = prop.getProperty("FINAL_IV");
            FINAL_BASEURL = prop.getProperty("FINAL_BASEURL");
            BA_USERNAME = prop.getProperty("BA_USERNAME");
            BA_PASSWORD = prop.getProperty("BA_PASSWORD");
            TIANYU_KEY = prop.getProperty("TIANYU");
            XPLUGSOCKET_FULFILLMENT_URL = prop.getProperty("XPLUGSOCKET_FULFILLMENT_URL_DSTV");
            XPLUGSOCKET_APP_ID = prop.getProperty("XPLUGSOCKET_APP_ID");
            XPLUGSOCKET_APP_SECRET = prop.getProperty("XPLUGSOCKET_APP_SECRET");

            XPLUG_DSTV_BILLER_APP_ID = prop.getProperty("XPLUGSOCKET_APP_ID_DSTV");
            XPLUG_DSTV_SECRETKEY = prop.getProperty("XPLUGSOCKET_APP_SECRET_DSTV");

            COH_APPID = prop.getProperty("COH_APPID");
            COH_APPSECRET = prop.getProperty("COH_APPSECRET");

//            RATES

            Zig_Cash = prop.getProperty("Zig_Cash");
            Zig_RTGS = prop.getProperty("Zig_RTGS");
            GBP = prop.getProperty("GBP");
            return;
        } catch (IOException var11) {
            var11.printStackTrace();
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException var10) {
                    var10.printStackTrace();
                }
            }

        }

    }

    public static InputStream getEnvSettings() throws IOException {
        String osType = getEnvironmentType();
        String filePath;
        if (osType.equals("WINDOWS")) {
            filePath = "C:\\Users\\chuwe\\gwenya-configs\\gwenya_postilion.ini";
        } else {
            filePath = System.getProperty("user.home") + File.separator + "configs" + File.separator + "rest_postilion.ini";
        }
        File configFile = new File(filePath);
        if (!configFile.exists()) {
            throw new FileNotFoundException("Configuration file not found");
        }
        return Files.newInputStream(configFile.toPath());
    }

    public static String getEnvironmentType() {
        Map<String, String> env = System.getenv();
        if (env != null && env.containsKey("COMPUTERNAME") && env.containsKey("USERNAME")) {
            return "WINDOWS";
        }
        return "LINUX";
    }
}
