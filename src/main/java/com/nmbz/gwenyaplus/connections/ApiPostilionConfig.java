package com.nmbz.gwenyaplus.connections;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:27 AM
 */
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.logging.Logger;
import org.apache.commons.lang3.exception.ExceptionUtils;

public class ApiPostilionConfig {
    private static Logger logger = Logger.getLogger(com.nmbz.gwenyaplus.connections.ApiPostilionConfig.class.getName());

    public static String serverIpAddress;

    public static String serverName;

    public static int serverPort;

    public static int readTimeOut;

    public static int expectedRespLen;

    public static int max_retry_count;

    public static long retry_wait_time;
    public static String POSTILION_INIT_VECTOR;
    public static String POSTILION_KEY ;

    public static String SECRET ;

    public static void init() {
        Properties prop = new Properties();
        InputStream input = null;
        try {
            input = getEnvSettings();
            prop.load(input);
            serverIpAddress = prop.getProperty("realtimeServer");
//            if (channel != null && channel.equalsIgnoreCase("HYPERCOM")) {
//                serverPort = Integer.parseInt(prop.getProperty("hypercomServerPort"));
//            } else {
//                serverPort = Integer.parseInt(prop.getProperty("hypercomServerPort"));
////                serverPort = Integer.parseInt(prop.getProperty("realtimeServerPort"));
//            }
            POSTILION_INIT_VECTOR=prop.getProperty("POSTILION_INIT_VECTOR");
            POSTILION_KEY=prop.getProperty("POSTILION_KEY");
            SECRET=prop.getProperty("SECRET");

            serverPort = Integer.parseInt(prop.getProperty("hypercomServerPort"));
            readTimeOut = Integer.parseInt(prop.getProperty("readTimeOut"));
            expectedRespLen = Integer.parseInt(prop.getProperty("expectedRespLen"));
            max_retry_count = Integer.parseInt(prop.getProperty("max_retry_count"));
            retry_wait_time = Long.parseLong(prop.getProperty("retry_wait_time"));
            logger.info(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[] { ":" + UUID.randomUUID().toString(), ":SYSTEM", ":SYSTEM", ":Postilion Integration Service", ":SUCCESS", ":PROCESS", ":Postilion Config File.", ":Server " + serverIpAddress + " Port " + serverPort }));
        } catch (IOException ex) {
            logger.severe(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[] { ":" + UUID.randomUUID().toString(), ":SYSTEM", ":SYSTEM", ":Postilion Integration Service", ":EXCEPTION", ":PROCESS", ":Postilion Config File.", ":" + ExceptionUtils.getStackTrace(ex) }));
        }
        if (input != null)
            try {
                input.close();
            } catch (IOException e) {
                logger.severe(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[] { ":" + UUID.randomUUID().toString(), ":SYSTEM", ":SYSTEM", ":Postilion Integration Service", ":EXCEPTION", ":PROCESS", ":Postilion Config File.", ":" + ExceptionUtils.getStackTrace(e) }));
            }
    }

    public static InputStream getEnvSettings() throws IOException {
        if (getEnvironmentType().equals("WINDOWS")) {
            String userHome = System.getenv("USERPROFILE");
            String path = userHome + "\\gwenya-configs\\gwenya_postilion.ini";
            logger.info("Windows System: Reading configuration settings: " + path);
            return Files.newInputStream(Paths.get(path));
        }
        String path =         System.getProperty("user.home") + File.separator + "configs" + File.separator + "rest_postilion.ini";
        logger.info("Linux System: Reading configuration settings: " + path);
        return Files.newInputStream(Paths.get(path));
    }

    public static String getEnvironmentType() {
        Map<String, String> env = System.getenv();
        if (env != null && env.containsKey("COMPUTERNAME") && env.containsKey("USERNAME"))
            return "WINDOWS";
        return "LINUX";
    }

    public static void main(String[] args) {
        try {
            InputStream inputStream = getEnvSettings();
            // Do something with the input stream
        } catch (IOException e) {
            logger.severe("Error reading configuration settings: " + e.getMessage());
        }
    }
}

