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
import org.apache.commons.lang3.ArrayUtils;
import org.jpos.emv.EMVStandardTagType;
import org.jpos.emv.IssuerApplicationData;
import org.jpos.emv.cryptogram.CryptogramSpec;
import org.jpos.emv.cryptogram.MChipCryptogram;
import org.jpos.iso.ISOComponent;
import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOUtil;
import org.jpos.security.MKDMethod;
import org.jpos.security.SKDMethod;
import org.jpos.tlv.ISOTaggedField;
import org.jpos.tlv.TLVList;
import postilion.realtime.sdk.util.XPostilion;
import postilion.realtime.sdk.util.convert.Transform;
import postilion.realtime.sdk.xml.iccdata.IccRequest;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.jpos.emv.EMVStandardTagType.ISSUER_APPLICATION_DATA_0x9F10;

public class CryptogramUtil {

    private static Logger logger = Logger.getLogger(CryptogramUtil.class.getName());

    ISO8583Sampler sampler = new ISO8583Sampler();
    protected transient SecurityModule securityModule = new SecurityModule();


    public String calculateARQC(IccDataHypercom iccDataHypercom) throws XPostilion {
        final Collection<MessageField> iccData = asMessageFields(
                new MessageField("55.1", "000000000001", "9F02"),
                new MessageField("55.2", "000000000000", "9F03"),
                new MessageField("55.3", "0554", "9F1A"),
                new MessageField("55.4", "0000000000", "95"),
                new MessageField("55.5", "0554", "5F2A"),
                new MessageField("55.6", "230123", "9A"),
                new MessageField("55.7", "01", "9C"),
                new MessageField("55.8", "11223344", "9F37"),
                new MessageField("55.9", "5C00", "82"),
                new MessageField("55.10", "0001", "9F36"),
                new MessageField("55.11", "06011203000000", "9F10")
        );

        sampler.setFields(iccData);


        IccDataHypercom srd = new IccDataHypercom();
        srd.fromMsg(srd.fromString2ByteArray(Transform.fromHexToBin(Transform.fromBinToHex(iccDataHypercom.toString()))));


        String hexKey = "00000000000000000123456789ABCDEF";
        String fieldNo = "55";
//        String txnData = iccData.stream().map(MessageField::getContent).collect(Collectors.joining());
        String txnData = Transform.fromBinToHex(iccDataHypercom.toString());
        String padding = null;
        logger.info("txnData : " + txnData);
        logger.info("iccData : " + Transform.fromBinToHex(iccDataHypercom.toString()));
        logger.info("9F02 : " + Transform.fromBinToHex(srd.getPDSData("9F02")));
        logger.info("9F03 : " + Transform.fromBinToHex(srd.getPDSData("9F03")));
        logger.info("84 : " + Transform.fromBinToHex(srd.getPDSData("84")));


        ISOMsg msg = sampler.getRequest();

        if (fieldNo == null || fieldNo.isEmpty() || !msg.hasField(fieldNo)) {
            logger.info("No ARQC field defined, skipping ARQC calculation");
            return null;
        }
        if (hexKey == null || hexKey.isEmpty()) {
            logger.info("No IMKAC defined, skipping ARQC calculation");
            return null;
        }
        if (hexKey.length() != 32) {
            logger.severe("Incorrect IMKAC length '{}' (expecting 32 hex digits) " + hexKey);
            return null;
        }
        // First, collect all EMV data in a lookup map:
        final Map<Integer, String> emvData = new HashMap<>();
        final String arqcFieldNo;
        try {
            final ISOComponent emvField = msg.getComponent(fieldNo);
            arqcFieldNo = String.format("%s.%d", fieldNo, emvField.getMaxField()+1);

            for (Object c : emvField.getChildren().values()) {
                if (c instanceof ISOTaggedField) {
                    ISOTaggedField f = (ISOTaggedField) c;
                    int tag = Integer.parseInt(f.getTag(), 16);
                    if (f.getValue() instanceof String)
                        emvData.put(tag, (String)f.getValue());
                    else if (f.getBytes() != null && f.getBytes().length != 0)
                        emvData.put(tag, ISOUtil.byte2hex(f.getBytes()));
                } else {
                    logger.warning("Ignoring non-tagged EMV field {} " + c);
                }
            }
        } catch (ISOException e) {
            logger.severe("ARQC input extraction failed {}" + e.toString() + " " + e);
            return null;
        }
        // Then, parse IAD for cryptogram version and key derivation methods:
        IssuerApplicationData iad;
        try {
            iad = new IssuerApplicationData(Transform.fromBinToHex(srd.getPDSData("9F10")));
        } catch (Exception e) {
            logger.severe("Failed to parse Issuer Application Data" + e);
            return null;
        }
//        CryptogramSpec cSpec = iad.getCryptogramSpec();
//        MKDMethod mkdMethod = cSpec.getMKDMethod();
//        SKDMethod skdMethod = cSpec.getSKDMethod();
        //My Code
//        CryptogramSpec cSpec = new MChipCryptogram(Transform.fromBinToHex(srd.getPDSData("9F10")).substring(2,4));
//        MKDMethod mkdMethod = MKDMethod.OPTION_A;
//        SKDMethod skdMethod = cSpec.getSKDMethod();
//        logger.info("Detected MKD Method {}, SKD Method {}" + mkdMethod + " " + skdMethod);

        // Next, build input data from explicit data or message fields:
        String transactionData = txnData;
//        if (transactionData == null || transactionData.isEmpty()) {
//            TLVList tlvList = new TLVList();
//            emvData.entrySet().stream().forEach(e -> tlvList.append(e.getKey(), e.getValue()));
//            transactionData = cSpec.getDataBuilder().buildARQCRequest(tlvList, iad);
//            if (transactionData.contains("null")) {
//                logger.warning("EMV data incomplete?");
//            }
//        }
//        // Optionally, apply custom padding:
//        if (padding != null) {
//            transactionData += padding;
//        }

        // Lastly, the actual calculation:
        final String arqc = securityModule.calculateARQC(MKDMethod.OPTION_B, SKDMethod.EMV_CSKD, hexKey,"5049870100000098",
                Transform.fromBinToHex(srd.getPDSData("5F34")),
                Transform.fromBinToHex(srd.getPDSData("9F36")),
                Transform.fromBinToHex(srd.getPDSData("9F37")),
                transactionData);

        //Add cryptogram to ICC data
        logger.info("ARQC : " + arqc);

        return arqc.toUpperCase();
//        sampler.addField(arqcFieldNo, arqc, APPLICATION_CRYPTOGRAM_0x9F26.getTagNumberHex());
    }

    public static Collection<MessageField> asMessageFields(MessageField... fields) {
        Collection<MessageField> collection = new ArrayList<>();
        collection.addAll(Arrays.asList(fields));
        return collection;
    }
}

