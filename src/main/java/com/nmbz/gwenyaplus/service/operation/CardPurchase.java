package com.nmbz.gwenyaplus.service.operation;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:38 AM
 */

import com.nmbz.gwenyaplus.messages.HyperComIsoMessageGeneration;
import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
import com.nmbz.gwenyaplus.service.OperationMapperService;
import com.nmbz.gwenyaplus.utils.ByteDataFormatterUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import static com.nmbz.gwenyaplus.pojo.Constants.CARD_ACCEPTOR;
import static com.nmbz.gwenyaplus.pojo.Constants.TERMINAL_ID;

public class CardPurchase implements OperationMapperService {


    private static Logger logger = Logger.getLogger(CardPurchase.class.getName());

    public NMBApiResponse process(NMBZApiRequest nmbzApiRequest) {
        try {

            // Call ByteDataFormatterUtil.response method
            NMBApiResponse postilionResponse = ByteDataFormatterUtil.response(
                    (new HyperComIsoMessageGeneration()).cardPosPurchase(nmbzApiRequest), "HYPERCOM");
            logger.info("POS Purchase.");
            logger.info("NMBZApiRequest : " + nmbzApiRequest);
            Map<Object, Object> map=new HashMap<>();
            map.put("merchantId",ByteDataFormatterUtil.MERCH_ID);
            map.put("terminalId",ByteDataFormatterUtil.TERM_ID);

            logger.info("::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
            logger.info("CURRENT RESPONSE :{}"+postilionResponse);
            // Handle the response accordingly
            String message = postilionResponse.getMessage();
            String reason = postilionResponse.getResponseBody().get("reason").toString();
            String statusCode = ByteDataFormatterUtil.lastResponse;
            map.put("postilionResponse",statusCode+" : "+reason);
            map.put("batch", ByteDataFormatterUtil.BATCH);
            map.put("pan", ByteDataFormatterUtil.PAN);
            map.put("stan", ByteDataFormatterUtil.STAN);
            map.put("rrn", ByteDataFormatterUtil.RRN);
            map.put("postilionStatusCode", statusCode);

            logger.info("NOW BEFORE WE GIVE FRONT END  "+map.toString());

            return new NMBApiResponse<>("200",message,map);
        } catch (Exception ex) {
            Map<Object, Object> reason = new HashMap<>();
            reason.put("reason", "Failed to process POS Purchase, Kindly contact DevOps or Service Delivery.");
            return new NMBApiResponse("200", "FAILED", reason);
        }
    }

//

}