package com.nmbz.gwenyaplus.messages;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:31 AM
 */

import com.nmbz.gwenyaplus.IsoValidation.*;
import com.nmbz.gwenyaplus.config.PosInit;
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
import com.nmbz.gwenyaplus.trafficEncryptor.AESUtil;
import com.nmbz.gwenyaplus.utils.*;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.logging.Logger;

import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.LoggerFactory;
import postilion.realtime.sdk.message.bitmap.*;
import postilion.realtime.sdk.util.DateTime;
import postilion.realtime.sdk.util.convert.Pack;
import postilion.realtime.sdk.util.convert.Transform;

import static com.nmbz.gwenyaplus.utils.ApiConstantsConfig.*;
import static com.nmbz.gwenyaplus.utils.EncryptCustomerPin.xorHex;

public class HyperComIsoMessageGeneration {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(HyperComIsoMessageGeneration.class);
    private static Logger logger = Logger.getLogger(HyperComIsoMessageGeneration.class.getName());


    String zigTerminalID = "M0021T01";

    String zigCardAccptorID = "NMBBANKM0021T01";
    private final String globalLog = "\u001B[34m******%%%%%%%::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::%%%%%%%******\u001B[0m";


    String usdTerminalID = "M0032T01";   //"M0021T01";
    String usdCardAccptorID = "NMBBANKM0021T01";

    private static TPDU tpdu = new TPDU();

    private static String sourceIP = "";
    private static String destinationIP = DESTINATION_IP;


    public byte[] posComm(String currency) {
        init();
        log.info(globalLog);
        logger.info("POS Connection check...");
        try {
            HypercomIso msg = new HypercomIso();
            tpdu.setField("Src address", sourceIP);
            tpdu.setField("Dest address", destinationIP);
            msg.setTPDU(tpdu);
            msg.setTPDU(String.valueOf(tpdu));
            HypercomIso.setTPDULength(6);
            msg.putMsgType(2048);
            msg.putField(3, "990000");
            msg.putField(24, "003");
            msg.putField(41, currency.equalsIgnoreCase("ZIG") ? zigTerminalID : usdTerminalID);
            msg.putField(42, currency.equalsIgnoreCase("ZIG") ? zigCardAccptorID : usdCardAccptorID);

            logger.info(msg.toString().replaceAll(":", ""));
            logger.info("Request ISO8583 message\n" + msg.toString());

            byte[] iso8385Message = ByteDataFormatterUtil.byteHeaderPacket(msg.toMsg());
            return iso8385Message;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public byte[] posAuth(String currency) {
        log.info(globalLog);
        logger.info("POS Key Exchange...");
        try {
            HypercomIso msg = new HypercomIso();
            tpdu.setField("Src address", sourceIP);
            tpdu.setField("Dest address", destinationIP);
            msg.setTPDULength(6);
            msg.setTPDU(tpdu);
            msg.setTPDU(String.valueOf(tpdu));
            msg.putMsgType(2048);
            msg.putField(3, "920000");
            msg.putField(11, RandomStringUtils.randomNumeric(6));
            msg.putField(24, "003");
            msg.putField(41, currency.equalsIgnoreCase("ZIG") ? zigTerminalID : usdTerminalID);
            msg.putField(42, currency.equalsIgnoreCase("ZIG") ? zigCardAccptorID : usdCardAccptorID);
            logger.info(msg.toString().replaceAll(":", ""));
            byte[] iso8385Message = ByteDataFormatterUtil.new2byteHeaderPacket(msg.toMsg());
            return iso8385Message;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public Map<String, String> extractPinAndCardNumber(String pinBlock, String cardNumber) throws Exception {
        int cardLen = cardNumber.length();
        // Format the PAN (card number) segment used in the original pinBlock generation
        String panSegment = "0000" + cardNumber.substring(cardLen - 13, cardLen - 1);

        // XOR the PIN block with the PAN segment to retrieve the formatted PIN block
        String decodedPinBlock = xorHex(pinBlock, panSegment);

        // Extract the PIN length and PIN from the decoded PIN block
        int pinLength = Character.getNumericValue(decodedPinBlock.charAt(1)); // Get the PIN length
        String pin = decodedPinBlock.substring(2, 2 + pinLength); // Extract the PIN based on length

        // Return the PIN and card number in a map
        Map<String, String> result = new HashMap<>();
        result.put("pin", pin);
        result.put("cardNumber", cardNumber);
        //log.info("RESULTS------------{}", result.entrySet());
        return result;
    }


    public byte[] cardPosPurchase(NMBZApiRequest nmbzApiRequest) {
        log.info(globalLog);
        logger.info("Card POS Purchase...");
        try {


            String channel = nmbzApiRequest.getChannel();
            String pin = "";
            String amount;
            String cardNumber = "";
            String cardExpiry = "";
            String cardType = AESUtil.decrypt(nmbzApiRequest.getRequestBody().get("cardType").toString());
            String currency = AESUtil.decrypt(nmbzApiRequest.getRequestBody().get("currency").toString());

//            log.info(":::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
//            log.info("Currency is  :{}", currency);


            String srl = AESUtil.decrypt(nmbzApiRequest.getRequestBody().get("icData55").toString());
            IccDataHypercom srd = new IccDataHypercom();
            IccDataHypercom srd2 = new IccDataHypercom();

//            srd.fromMsg(srd.fromString2ByteArray(srl));

//            System.out.println("Srl :\t" + srl + "\n\n\n\n");
//            System.out.println("*****************************************");
//            System.out.println(Transform.fromHexToBin(srl));
//            System.out.println("*****************************************");
            srd.fromMsg(srd.fromString2ByteArray(Objects.requireNonNull(Transform.fromHexToBin(srl))));

//            System.out.println("*****************************************");
//
//            System.out.println("MESSAGE : " + Transform.fromBinToHex(Transform.getString(srd.toMsg())));


//            srd.fromMsg(srd.fromString2ByteArray(iccDataHypercom.toString()));

            String decryptedC2field;
//            String firstIccData = Transform.fromBinToHex(srd.toString());
            if (channel.equals("GWENYAPLUS-POS")) {
                logTags.posDevice(srd);   //
                if (cardType.equals("03")) {
                    pin = "";
                } else {
                    pin = Objects.requireNonNull(AESUtil.decrypt(nmbzApiRequest.getRequestBody().get("pinblock").toString()));
                    //  pin = Objects.requireNonNull(AESUtil.decrypt(nmbzApiRequest.getRequestBody().get("pinblock").toString())).substring(2).replace("F","");

                }
                cardNumber = AESUtil.decrypt(nmbzApiRequest.getRequestBody().get("cardNo").toString());
                cardExpiry = AESUtil.decrypt(nmbzApiRequest.getRequestBody().get("cardValidThru").toString());

                srd.toMsg();

            } else if (channel.equals("GWENYAPLUS-MOBILE")) {
                decryptedC2field = logTags.mobileDevice(srd).substring(2);
               // System.out.println("Decrypted data : " + decryptedC2field);

                srd2.fromMsg(srd2.fromString2ByteArray(Transform.fromHexToBin(decryptedC2field)));
                srd.merge(srd2);
                Transform.fromBinToHex(Transform.getString(srd.toMsg()));
                srd.toMsg();
                logger.info("\n\n\n");
                srd.removePDSData("C2");
                cardNumber = Transform.fromBinToHex(srd.getPDSData("5A"));
                //cardExpiry = Transform.fromBinToHex(srd.getPDSData("5F24"));
                pin = logTags.pinBlockDecryption(srd);
            }

            //System.out.println("*****************************************\n\nEntering The Tag Loop ");
            Hashtable<String, String> listOfIccDataTags = srd.getAllPDSData();
            Enumeration<String> e = listOfIccDataTags.keys();
            while (e.hasMoreElements()) {
                String iccTag = e.nextElement();
//                System.out.println("Key --> " + iccTag);
//                System.out.println("Val --> " + listOfIccDataTags.get(iccTag));
            }
            // System.out.println("*****************************************\n\nExiting The Tag Loop ");
//            srd.toString();


//            logger.info("FULL DATA
//
//
//            \n" + " : " + srd);


            //srd.fromMsg(srd.fromString2ByteArray(Transform.fromHexToBin(decryptedC2field)));
            System.out.println("\n\n\ncombinedIccData logging tags : \n\n");
            logTags.generalLogging(srd);
//            System.out.println("\n\n\ncombinedIccData Done Logging");
//            System.out.println("\n\n\n\n");
            //logger.info("C7 : " + srd.getPDSData("C7"));

            //srd.fromMsg(srd.fromString2ByteArray(iccData));

//            logger.info("9F02 : " + srd.getPDSData("9F02"));
//            logger.info("9F03 : " + srd.getPDSData("9F03"));
//            logger.info("84 : " + srd.getPDSData("84"));


//            EncryptionUtil encryptionUtil = new EncryptionUtil();
//            Map pinBloack = encryptionUtil.generateEncryptedPinBlock(pin, cardNumber, PosInit.posKwp).getResponseBody();
//            String encryptedPinBlock = pinBloack.get("pinBlock").toString();
//
//            logger.info("encryptedPinBlock : " + encryptedPinBlock);


//            amount =Transform.fromBinToHex(srd.getPDSData("9F02"));
            String hexAmount = srd.getPDSData("9F02");

            amount = Transform.fromBinToHex(hexAmount);
            String TrackTwo=srd.getPDSData("57");
            String field35=Transform.fromBinToHex(TrackTwo);

            System.out.println("\n\n\ncurrencyCode : " + currency);
            System.out.println("\n\n\nAmount : " + Transform.fromBinToHex(srd.getPDSData("9F02")));

            log.info("cardType : {}", cardType);

            HypercomIso msg = new HypercomIso();

            if (cardType.equals("03")) {
                tpdu.setField("Src address", sourceIP);
                tpdu.setField("Dest address", destinationIP);
                HypercomIso.setTPDULength(5);
                msg.setTPDU(tpdu);
                msg.setTPDU(String.valueOf(tpdu));
                msg.putMsgType(Iso8583Post.MsgType._0200_TRAN_REQ);
                msg.putField(2, cardNumber);
                msg.putField(3, "000000");
                msg.putField(4, Pack.resize(amount, 12, '0', false));
                msg.putField(11, RandomStringUtils.randomNumeric(6));
                msg.putField(12, (new DateTime()).get("hhmmss"));
                msg.putField(13, (new SimpleDateFormat("MMdd")).format(new Date()));
                msg.putField(14, cardExpiry);
                msg.putField(15, (new SimpleDateFormat("MMdd")).format(new Date()));
                msg.putField(16, (new SimpleDateFormat("MMdd")).format(new Date()));
                msg.putField(18, "5999");

                msg.putField(22, "071");
                msg.putField(23, "001");
                msg.putField(24, "001");
                msg.putField(25, "00");
                msg.putField(26, "04");
//                msg.putField(28, "D00068000");
                msg.putField(28, "C00000000");
                msg.putField(29, "C00000000");
//                msg.putField(30, "D00000000");
                msg.putField(30, "C00000000");
                msg.putField(31, "C00000000");
//                msg.putField(32, "502810");
                msg.putField(32, "421158");
                msg.putTrack2Data(new Track2(cardNumber + "D" + cardExpiry + "22610000041001"));
                msg.putField(35, cardNumber + "=" + cardExpiry);
                msg.putField(37, "0000" + RandomStringUtils.randomNumeric(4) + (new DateTime()).get("mmss"));
                msg.putField(40, "226");
                msg.putField(41, currency.equalsIgnoreCase("840") ? usdTerminalID : zigTerminalID);
                msg.putField(42, currency.equalsIgnoreCase("840") ? usdCardAccptorID : zigCardAccptorID);
//                          msg.putField(41, usdTerminalID);
//               msg.putField(42, usdCardAccptorID);

                if (currency.equalsIgnoreCase("840")) {
                    msg.putField(43, Pack.resize(this.usdCardAccptorID, 40, ' ', true));
                } else {
                    msg.putField(43, Pack.resize(this.zigCardAccptorID, 40, ' ', true));
                }


//                else {
//                    msg.putField(43, Pack.resize(this.zigCardAccptorID, 40, ' ', true));
//                }
////                EncryptionUtil encryptionUtil = new EncryptionUtil();
//                Map pinBloack = null;
//                if (channel.equals("GWENYAPLUS-POS")){
//                    pinBloack = encryptionUtil.generateEncryptedPinBlock("",cardNumber,PosInit.posKwp).getResponseBody();
//                }
//                if (channel.equals("GWENYAPLUS-MOBILE")){
//                    pinBloack = encryptionUtil.generateEncryptedPinBlockFromMobile("",PosInit.posKwp).getResponseBody();
//                }
//                String encryptedPinBlock = pinBloack.get("pinBlock").toString();
//                System.out.println("\n\n\nPinblock Encrypted:"+encryptedPinBlock);
//            transaction
                msg.putField(49, currency);
//            settlement
                msg.putField(50, "840");
//                msg.putField(52, Transform.fromHexToBin(encryptedPinBlock));
//                msg.putField(52, Transform.fromHexToBin(encryptedPinBlock));
                msg.putField(55, Transform.fromHexToBin(Transform.fromBinToHex(srd.toString())));
                msg.putField(62, Transform.fromHexToBin(Transform.fromBinToHex(RandomStringUtils.randomNumeric(6))));
                msg.putField(59, (new DateTime()).get("MMddhhmmss"));
//                msg.putField(123, "511101012344101");
                msg.putField(59, "0982536733");

                StructuredData structuredData = new StructuredData();
                structuredData.put("56", "1510");
                structuredData.put("59", "0982536733");
                structuredData.put("123", "A10101713346001");




//                msg.putField(Iso8583Post.Bit._123_POS_DATA_CODE,"A10101713346001");
//            msg.putField(Iso8583Post.PrivBit._002_SWITCH_KEY, "511101012344101");
//msg.putField(30, "D00000000");
//            msg.putField(HypercomIso.Bit._055_ICC_DATA, RandomStringUtils.randomNumeric(12) + (new DateTime()).get("MMddhhmmss") + RandomStringUtils.randomAlphanumeric(4));

            } else {


                tpdu.setField("Src address", sourceIP);
                tpdu.setField("Dest address", destinationIP);
                HypercomIso.setTPDULength(5);
                msg.setTPDU(tpdu);
                msg.setTPDU(String.valueOf(tpdu));
                msg.putMsgType(Iso8583Post.MsgType._0200_TRAN_REQ);
                msg.putField(2, cardNumber);
                msg.putField(3, "000000");
                msg.putField(4, Pack.resize(amount, 12, '0', false));
                msg.putField(11, RandomStringUtils.randomNumeric(6));
                msg.putField(12, (new DateTime()).get("hhmmss"));
                msg.putField(13, (new SimpleDateFormat("MMdd")).format(new Date()));
                msg.putField(14, cardExpiry);
                msg.putField(15, (new SimpleDateFormat("MMdd")).format(new Date()));
                msg.putField(16, (new SimpleDateFormat("MMdd")).format(new Date()));
                msg.putField(18, "5411");

                msg.putField(22, "051");
                msg.putField(23, "011");
                msg.putField(24, "001");
                msg.putField(25, "00");
                msg.putField(26, "04");
                msg.putField(28, "D00068000");
                msg.putField(29, "C00000000");
                msg.putField(30, "D00000000");
                msg.putField(31, "C00000000");
                //  msg.putField(32, "502810");//TODO I JUST COMMENTED THIS OUT 01/10/24
                msg.putField(32, "421158");
                msg.putTrack2Data(new Track2(cardNumber + "D" + cardExpiry + "22610000041001"));
//                msg.putField(35, cardNumber + "=" + cardExpiry);
                msg.putField(35,field35);
                msg.putField(37, "0000" + RandomStringUtils.randomNumeric(4) + (new DateTime()).get("mmss"));
                msg.putField(40, "226");


                msg.putField(41, currency.equalsIgnoreCase("840") ? usdTerminalID : zigTerminalID);
                msg.putField(42, currency.equalsIgnoreCase("840") ? usdCardAccptorID : zigCardAccptorID);
//                if(currency.equalsIgnoreCase("USD")) {
//                    log.info("WE ARE INSIDE USD ::::::::::::::::::::::::::");
//                               msg.putField(41,usdTerminalID);
//             msg.putField(42, usdCardAccptorID);
//                }
//                currency=null;
//                if(currency.equalsIgnoreCase("ZIG")) {
//                    msg.putField(41,zigTerminalID);
//                    msg.putField(42, zigCardAccptorID);
//                }
                if (currency.equalsIgnoreCase("840")) {
                    msg.putField(43, Pack.resize(this.usdCardAccptorID, 40, ' ', true));
                } else {
                    msg.putField(43, Pack.resize(this.zigCardAccptorID, 40, ' ', true));

                }
                EncryptionUtil encryptionUtil = new EncryptionUtil();
                Map pinBloack = null;

                if (channel.equals("GWENYAPLUS-POS")) {
//                    log.info("Original Pin Block: {}", pin);
//                    log.info("Original Card Number {}",cardNumber);
//                    log.info("Processing for GWENYAPLUS-POS channel...");
                    var response = extractPinAndCardNumber(pin, cardNumber);

//log.info("Pin  is {}", response.get("pin"));
                    pin = response.get("pin").toString();
                    //  pinBloack = encryptionUtil.generateEncryptedPinBlockOG( response.get("pin"),cardNumber,currency.equalsIgnoreCase("840") ?PosInit.posKwpUSD: PosInit.posKwpZIG).getResponseBody();
                    pinBloack = encryptionUtil.generateEncryptedPinBlockOG(pin, cardNumber, currency.equalsIgnoreCase("840") ? PosInit.posKwpUSD : PosInit.posKwpZIG).getResponseBody();


                    // log.info("Encrypted Pin Block: {}", pinBloack);
                }

                if (channel.equals("GWENYAPLUS-MOBILE")) {
                    //  pinBloack = encryptionUtil.generateEncryptedPinBlockFromMobile(pin,currency.equalsIgnoreCase("840") ? PosInit.posKwpUSD:PosInit.posKwpZIG).getResponseBody();
                    pinBloack = encryptionUtil.generateEncryptedPinBlockFromMobile(pin, PosInit.posKwpUSD).getResponseBody();
                }
                String encryptedPinBlock = pinBloack.get("pinBlock").toString();
                //  System.out.println("\n\n\nPinblock Encrypted:"+encryptedPinBlock);
//            transaction
//                log.info("CURRENCY DOWN HERE IS :::::::::::"+currency);
                msg.putField(49, currency);
//            settlement
                //  msg.putField(50, "840");
//                  msg.putField(50, currency);
                msg.putField(52, Transform.fromHexToBin(encryptedPinBlock));
//            msg.putField(52, Transform.fromHexToBin(encryptedPinBlock));
                msg.putField(55, Transform.fromHexToBin(Transform.fromBinToHex(srd.toString())));
                msg.putField(62, Transform.fromHexToBin(Transform.fromBinToHex(RandomStringUtils.randomNumeric(6))));
                msg.putField(59, (new DateTime()).get("MMddhhmmss"));
                msg.putField(123, "511101012344101");
            }

            logger.info("Test1" + msg.toString().replaceAll(":", ""));
            byte[] iso8385Message = ByteDataFormatterUtil.new2byteHeaderPacket(msg.toMsg());

            log.info("::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
            log.info("CURRENT RESPONSE :{}" + iso8385Message);
            return iso8385Message;
        } catch (Exception e) {
            e.printStackTrace();

            return null;
        }
    }


}

