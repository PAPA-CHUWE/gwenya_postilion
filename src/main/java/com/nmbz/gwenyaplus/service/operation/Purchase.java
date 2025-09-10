package com.nmbz.gwenyaplus.service.operation;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:38 AM
 */

import com.nmbz.gwenyaplus.config.PosInit;
import com.nmbz.gwenyaplus.messages.HyperComIsoMessageGeneration;
import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
import com.nmbz.gwenyaplus.service.DBService;
import com.nmbz.gwenyaplus.service.LoggingService;
import com.nmbz.gwenyaplus.service.OperationMapperService;
import com.nmbz.gwenyaplus.utils.ByteDataFormatterUtil;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class Purchase implements OperationMapperService {


    private static Logger logger = Logger.getLogger(Purchase.class.getName());

    public NMBApiResponse process(NMBZApiRequest nmbzApiRequest) {
        try {
            logger.info("POS Purchase.");
            logger.info("NMBZApiRequest : " + nmbzApiRequest);

            return ByteDataFormatterUtil.response((new HyperComIsoMessageGeneration()).cardPosPurchase(nmbzApiRequest), "HYPERCOM");

//            Map<Object, Object> reason = new HashMap<>();
//            reason.put("reason", "You have successfully done your pos purchase of .");
//            return new NMBApiResponse("200", "SUCCESS", reason);
        } catch (Exception ex) {
            Map<Object, Object> reason = new HashMap<>();
            reason.put("reason", "Failed to process POS Purchase, Kindly contact DevOps or Service Delivery.");
            return new NMBApiResponse("200", "FAILED", reason);
        }
    }
}