//package com.nmbz.gwenyaplus.config;
//
/// **
// * Created by IntelliJ IDEA.
// * User: arnoldm
// * Email: arnoldmanyere@gmail.com
// * Phone: +263 779 056 314
// * Date: 12/8/22
// * Time: 11:26 AM
// */
//
//import com.nmbz.gwenyaplus.messages.HyperComIsoMessageGeneration;
//import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
//import com.nmbz.gwenyaplus.utils.ByteDataFormatterUtil;
//
//import java.util.ArrayList;
//import java.util.List;public static String posKwpZIG
//import java.util.logging.Logger;
//
//import jakarta.annotation.PostConstruct;
//import org.springframework.stereotype.Component;
//import postilion.realtime.sdk.util.XPostilion;
//
//@Component
//public class PosInit {
//    private static final Logger logger = Logger.getLogger(PosInit.class.getName());
//
//    public static String posKwp = "";
//
//
//    public static String posKwpUSD = new String();
//    public static String posKwpZIG = new String();
//
//    @PostConstruct
//    private void postConstruct() throws InterruptedException, XPostilion {
//        logger.info("Gwenya Plus Pos Starting......");
//        logger.info("Authenticating with Server....");
//
//        List<String> currencyList = new ArrayList<>();
//        //currencyList.add("ZIG"); //960
//        currencyList.add("USD"); //840
//
//
//        String key = null;
//
//
//        for (String currency : currencyList) {
//            NMBApiResponse posAuth = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posComm(currency), "HYPERCOM");
//            logger.info("POS AUTH" + posAuth);
//            if (posAuth.getMessage().equalsIgnoreCase("SUCCESS")) {
//
//
//                if (currency.equalsIgnoreCase("USD")) {
//                    posKwpUSD = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posAuth(currency), "HYPERCOM").getResponseBody().get("kwp").toString();
//                    logger.info("USD KEY HAS :::::::{}" + posKwpUSD);
//
//                }
//
//                if (currency.equalsIgnoreCase("ZIG")) {
//                    posKwpZIG = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posAuth(currency), "HYPERCOM").getResponseBody().get("kwp").toString();
//                    logger.info("ZWG KEY HAS :::::::{}" + posKwpZIG);
//
//                }
//
//                // NMBApiResponse posAuth = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posComm(), "HYPERCOM");
//
////        if (posAuth.getMessage() != null && posAuth.getMessage().equalsIgnoreCase("SUCCESS")) {
////            String key = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posAuth(), "HYPERCOM").getResponseBody().get("kwp").toString();
//
////            if (key != null) {
////                posKwp = key;
////            }
//                if(!posKwpUSD.isEmpty()){
//                    logger.warning("Key received from server is not empty.");
//                }
//                else {
//                    logger.warning("Key received from server is empty.");
//                    //TODO EXCEPTION THROWN
//                }
//            } else {
//                logger.warning("Authentication with server failed or received null response.");
//            }
//        }
//    }
//
//}


package com.nmbz.gwenyaplus.config;


import com.nmbz.gwenyaplus.messages.HyperComIsoMessageGeneration;
import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import com.nmbz.gwenyaplus.utils.ByteDataFormatterUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import postilion.realtime.sdk.util.XPostilion;

@Component
public class PosInit {
    private static final Logger logger = Logger.getLogger(PosInit.class.getName());

    public static String posKwpUSD = "";
    public static String posKwpZIG = "";


    @PostConstruct
    private void postConstruct() throws InterruptedException, XPostilion {
        logger.info("Gwenya Plus Pos Starting......");
        logger.info("Authenticating with Server....");

        List<String> currencyList = new ArrayList<>();
        currencyList.add("ZIG"); //960
        currencyList.add("USD"); //840

        for (String currency : currencyList) {
            NMBApiResponse posAuth = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posComm(currency), "HYPERCOM");
            logger.info("POS AUTH" + posAuth);
            if (posAuth.getMessage().equalsIgnoreCase("SUCCESS")) {


                if (currency.equalsIgnoreCase("USD")) {
                    posKwpUSD = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posAuth(currency), "HYPERCOM").getResponseBody().get("kwp").toString();
                    logger.info("USD KEY HAS :::::::{}" + posKwpUSD);

                }

                if (currency.equalsIgnoreCase("ZIG")) {
                    posKwpZIG = ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).posAuth(currency), "HYPERCOM").getResponseBody().get("kwp").toString();
                    logger.info("ZWG KEY HAS :::::::{}" + posKwpZIG);

                }
            }}}

}