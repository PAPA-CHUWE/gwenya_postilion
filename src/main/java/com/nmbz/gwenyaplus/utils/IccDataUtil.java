package com.nmbz.gwenyaplus.utils;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:41 AM
 */
import com.nmbz.gwenyaplus.IsoValidation.IccDataHypercom;
import com.nmbz.gwenyaplus.service.OperationMapperService;
import com.nmbz.gwenyaplus.service.operation.Purchase;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import postilion.realtime.sdk.util.XPostilion;
import postilion.realtime.sdk.util.convert.Transform;
import postilion.realtime.sdk.xml.iccdata.IccRequest;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.logging.Logger;

public class IccDataUtil {

    private static Logger logger = Logger.getLogger(IccDataUtil.class.getName());

    public IccRequest generateIccRequest(String iccString) throws XPostilion {

        IccDataHypercom srd = new IccDataHypercom();
        srd.fromMsg(srd.fromString2ByteArray(Transform.fromHexToBin(Transform.fromBinToHex(iccString))));

        IccRequest icc_request = new IccRequest();
        String pds_data = srd.getPDSData("9F02");
        if (pds_data != null) {
            icc_request.setAmountAuthorized(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F03");
        if (pds_data != null) {
            icc_request.setAmountOther(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("84");
        if (pds_data != null) {
            icc_request.setApplicationIdentifier(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("82");
        if (pds_data != null) {
            icc_request.setApplicationInterchangeProfile(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F36");
        if (pds_data != null) {
            icc_request.setApplicationTransactionCounter(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F26");
        if (pds_data != null) {
            icc_request.setCryptogram(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F27");
        if (pds_data != null) {
            icc_request.setCryptogramInformationData(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F34");
        if (pds_data != null) {
            icc_request.setCvmResults(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F1E");
        if (pds_data != null) {
            icc_request.setInterfaceDeviceSerialNumber(pds_data);
        }

        pds_data = srd.getPDSData("9F10");
        if (pds_data != null) {
            icc_request.setIssuerApplicationData(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F09");
        if (pds_data != null) {
            icc_request.setTerminalApplicationVersionNumber(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F33");
        if (pds_data != null) {
            icc_request.setTerminalCapabilities(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F1A");
        if (pds_data != null) {
            icc_request.setTerminalCountryCode(Transform.fromBinToHex(pds_data).substring(1, 4));
        }

        pds_data = srd.getPDSData("9F35");
        if (pds_data != null) {
            icc_request.setTerminalType(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("95");
        if (pds_data != null) {
            icc_request.setTerminalVerificationResult(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F53");
        if (pds_data != null) {
            icc_request.setTransactionCategoryCode(pds_data);
        }

        pds_data = srd.getPDSData("5F2A");
        if (pds_data != null) {
            icc_request.setTransactionCurrencyCode(Transform.fromBinToHex(pds_data).substring(1, 4));
        }

        icc_request.setTransactionDate(new SimpleDateFormat("yyMMdd", Locale.US).format(new Date()));
        pds_data = srd.getPDSData("9F41");
        if (pds_data != null) {
            icc_request.setTransactionSequenceCounter(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9C");
        if (pds_data != null) {
            icc_request.setTransactionType(Transform.fromBinToHex(pds_data));
        }

        pds_data = srd.getPDSData("9F37");
        if (pds_data != null) {
            icc_request.setUnpredictableNumber(Transform.fromBinToHex(pds_data));
        }

        return icc_request;
    }

    public String extractCryptogram(IccRequest iccRequest) {
        return null;
    }


    public static byte[] generateApplicationCryptogram(byte[] sessionKey, byte[] terminalData, byte[] iccData) {
        byte[] dataBytes = ArrayUtils.addAll(terminalData, iccData);
        logger.info("DATA: " + new String(dataBytes, StandardCharsets.UTF_8));
        byte[] paddedDataBytes = ArrayUtils.add(dataBytes, (byte)0x80);
        paddedDataBytes= Arrays.copyOf(paddedDataBytes, ((paddedDataBytes.length+7)/8)*8);
        logger.info("PADDED DATA: " + new String(paddedDataBytes));

        byte[] skBytes=sessionKey;
        byte[] skL = Arrays.copyOf(skBytes, 8);
        logger.info("SK_{L}: " + new String(skL));
        byte[] skR = Arrays.copyOfRange(skBytes, 8, 16);
        logger.info("SK_{R}: " + new String(skR));

//
//        byte[] pom = SwCryptUtils.desEncryptCbcZeroIv(skL, paddedDataBytes);
//        logger.info("POM: " + new String(pom));
//        pom=Arrays.copyOfRange(pom, pom.length-8, pom.length);
//        logger.info("POM: " + new String(pom));
//        pom=SwCryptUtils.desDecryptEcb(skR, pom);
//        logger.info("POM: " + new String(pom));
//        pom=SwCryptUtils.desEncryptEcb(skL, pom);
//        logger.info("POM: " + new String(pom));
//        logger.info("AC: " + new String(pom));
        return null;
    }
}

