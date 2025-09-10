package com.nmbz.gwenyaplus.utils;

import com.nmbz.gwenyaplus.connections.PostilionRequestSender;
import com.nmbz.gwenyaplus.connections.PostilionResponseCode;
import com.nmbz.gwenyaplus.pojo.NMBApiResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import postilion.realtime.sdk.message.bitmap.Iso8583;
import postilion.realtime.sdk.util.XPostilion;

public class ByteDataFormatterUtil {

    public static String lastResponse;
    public static String STAN;
    public static String TERM_ID;
    public static String MERCH_ID;
    public static String RRN;
    public static String BATCH;
    public static String PAN;
    private static final Logger log = Logger.getLogger(ByteDataFormatterUtil.class.getName());

    public static byte[] byteHeaderPacket(byte[] data) {
        int len = data.length;
        byte[] buf = new byte[len + 2];
        buf[0] = (byte) (len >> 8 & 0xFF);
        buf[1] = (byte) (len & 0xFF);
        System.arraycopy(data, 0, buf, 2, len);
        return buf;
    }

    public static byte[] new2byteHeaderPacket(byte[] data) {
        int len = data.length;
        byte[] buf = new byte[len + 2];
        buf[0] = (byte) (len >> 8 & 0xff);
        buf[1] = (byte) (len & 0xff);
        System.arraycopy(data, 0, buf, 2, len);
        return buf;
    }

    public static NMBApiResponse response(byte[] iso8385Message, String messageType) throws XPostilion {
        Iso8583 isoMessageResponse = null;

        try {
            if (iso8385Message != null) {
                // Reset static fields before processing the new request
                resetStaticFields();

                PostilionRequestSender postilionRequestSender = new PostilionRequestSender();
                isoMessageResponse = postilionRequestSender.postToPostilion(iso8385Message, messageType);
               log.info("POSTILION RESPONSE BEFORE {}  " + isoMessageResponse.toString());
//                log.info("POSTILION RESPONSE BEFORE TERM ID {}  " + isoMessageResponse.getField(41));
//                log.info("POSTILION RESPONSE BEFORE RESPONSE CODE  {}  " + isoMessageResponse.getField(39));
//                log.info("POSTILION RESPONSE BEFORE MERCH ID {}  " + isoMessageResponse.getField(42));
//                log.info("POSTILION RESPONSE BEFORE RRN {}  " + isoMessageResponse.getField(37));
//                log.info("POSTILION RESPONSE BEFORE STAN {}  " + isoMessageResponse.getField(11));


                Map<String, String> map = PostilionResponseCode.getErrorMessage();
                if (isoMessageResponse == null) {
                    return new NMBApiResponse("200", "FAILED", null);
                }

                log.info("BEFORE STATIC :{}" + isoMessageResponse.getField(39));
                log.info("AFTER STATIC :{}" + lastResponse);

                lastResponse = isoMessageResponse.getField(39); // Store the last response
                STAN = isoMessageResponse.getField(11);
                TERM_ID = isoMessageResponse.getField(41);
                MERCH_ID = isoMessageResponse.getField(42);
                RRN = isoMessageResponse.getField(37);
                BATCH = isoMessageResponse.getField(24);
                PAN = maskPAN(isoMessageResponse.getField(2));

                String response = lastResponse;
                log.log(Level.INFO, "Postilion Response Code : " + response);

                if (response != null && response.equals("00")) {
                   log.log(Level.INFO, "Postilion Registration Code : " + response);
                    log.log(Level.INFO, "Postilion Registration Description : " + map.get(response));

                    Map<Object, Object> map1 = new HashMap<>();
                    if (isoMessageResponse.getMessageType().equalsIgnoreCase("0810")) {
                        map1.put("kwp", isoMessageResponse.toString().split("\\*")[1].substring(1, 17));
                    }

                    log.log(Level.INFO, "map1 : " + map1);
                    map1.put("reason", map.get(response));
                    return new NMBApiResponse("200", "SUCCESS", map1);
                }


                log.log(Level.WARNING, "Postilion Error Code : " + response);
                log.log(Level.WARNING, "Postilion Error Description : " + map.get(response));
                Map<Object, Object> responseMap = new HashMap<>();
                responseMap.put("reason", map.get(response));
                return new NMBApiResponse("200", "FAILED", responseMap);
            }
            else {




                Map<String, String> postilionMap = PostilionResponseCode.getErrorMessage();

                Map<String, String> map = new HashMap<>();

                map.put("merchantId","");
                map.put("terminalId","");

                String statusCode = "30";
                map.put("postilionResponse",statusCode+" : "+postilionMap.get(statusCode));
                map.put("batch", "");
                map.put("pan", "");
                map.put("stan","");
                map.put("rrn", "");
                map.put("postilionStatusCode", statusCode);

                return new NMBApiResponse("200", "FAILED", map);
            }



        } catch (XPostilion e) {
            e.printStackTrace();
            log.log(Level.FINE, "XPostilion Exception : " + e.getMessage());
            return handleException(isoMessageResponse, e);

        } catch (Exception e) {
            e.printStackTrace();
            log.log(Level.FINE, "Exception: " + e.getMessage());
            return handleException(isoMessageResponse, e);
        }
    }

    // Resets the static fields before processing a new request
    public static void resetStaticFields() {
        lastResponse = null;
        STAN = null;
        TERM_ID = null;
        MERCH_ID = null;
        RRN = null;
        BATCH = null;
        PAN = null;
    }

    // Handles exceptions and logs them correctly, ensuring response fields are not outdated
    private static NMBApiResponse handleException(Iso8583 isoMessageResponse, Exception e) throws XPostilion {
        Map<Object, Object> resp = new HashMap<>();
        resp.put("reason", e.getMessage());

        if (isoMessageResponse != null) {
            lastResponse = isoMessageResponse.getField(39);
            STAN = isoMessageResponse.getField(11);
            RRN = isoMessageResponse.getField(37);
            MERCH_ID = isoMessageResponse.getField(42);
            BATCH = isoMessageResponse.getField(24);
            PAN = maskPAN(isoMessageResponse.getField(2));
        }

        return new NMBApiResponse("200", "FAILED", resp);
    }

    private static String maskPAN(String pan) {
        if (pan != null && pan.length() > 10) {
            String maskedDigits = "******";
            String firstSixDigits = pan.substring(0, 6);
            String lastFourDigits = pan.substring(pan.length() - 4);
            return firstSixDigits + maskedDigits + lastFourDigits;
        }
        return pan;
    }
}

