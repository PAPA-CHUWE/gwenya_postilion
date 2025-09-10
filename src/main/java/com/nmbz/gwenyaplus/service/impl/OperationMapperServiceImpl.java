package com.nmbz.gwenyaplus.service.impl;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:37 AM
 */
import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
import com.nmbz.gwenyaplus.service.OperationMapperService;
import com.nmbz.gwenyaplus.utils.ConversationUtil;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class OperationMapperServiceImpl implements OperationMapperService {
    @Autowired
    private ApplicationContext applicationContext;

    public NMBApiResponse process(NMBZApiRequest request) {
        try {
            String className = toCamelCase(request.getOperation()).replace("_", "");
            return ConversationUtil.process(this.applicationContext, "com.nmbz.gwenyaplus.service.operation." + className).process(request);
        } catch (ClassNotFoundException ex) {
            Map<Object, Object> map = new HashMap<>();
            map.put("reason", "This operation was not found, kindly contact bank");
            return new NMBApiResponse("200", "FAILED", map);
        } catch (Exception ex) {
            ex.printStackTrace();
            Map<Object, Object> map = new HashMap<>();
            map.put("reason", "Failed to process your request");
            return new NMBApiResponse("200", "FAILED", map);
        }
    }

    static String toCamelCase(String s) {
        String[] parts = s.split("_");
        String camelCaseString = "";
        for (String part : parts)
            camelCaseString = camelCaseString + part.substring(0, 1).toUpperCase() + part.substring(1).toLowerCase();
        return camelCaseString;
    }
}
