package com.nmbz.gwenyaplus.service.impl;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:37 AM
 */
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
import com.nmbz.gwenyaplus.service.LoggingService;
import java.util.logging.Logger;
import org.springframework.stereotype.Service;

@Service
public class LoggingServiceImpl implements LoggingService {
    private static Logger logger = Logger.getLogger(com.nmbz.gwenyaplus.service.impl.LoggingServiceImpl.class.getName());

    private static final String service = "Postilion Integration Service";

    private String logKey;

    private String user;

    private String channel;


    public void log(String type, String status, String source, String data) {
        if (type.equalsIgnoreCase("SUCCESS")) {
            logger.info(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[] { ":" + this.logKey, ":" + this.channel, ":" + this.user, ":Postilion Integration Service", ":" + type, ":" + status, ":" + source, ":" + data }));
        } else if (type.equalsIgnoreCase("FAILED")) {
            logger.severe(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[] { ":" + this.logKey, ":" + this.channel, ":" + this.user, ":Postilion Integration Service", ":" + type, ":" + status, ":" + source, ":" + data }));
        } else {
            logger.warning(String.format("%-38s%-15s%-35s%-30s%-10s%-10s%-25s%-10s", new Object[] { ":" + this.logKey, ":" + this.channel, ":" + this.user, ":Postilion Integration Service", ":" + type, ":" + status, ":" + source, ":" + data }));
        }
    }

    public void setLogKey(String logKey) {
        this.logKey = logKey;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public void setParameters(NMBZApiRequest nmbzApiRequest) {
        setChannel(nmbzApiRequest.getChannel());
        setLogKey(nmbzApiRequest.getUuid());
        try {
            setUser(nmbzApiRequest.getRequestBody().get("user").toString());
        } catch (NullPointerException ex) {
            setUser("UNKNOWN");
        }
    }
}
