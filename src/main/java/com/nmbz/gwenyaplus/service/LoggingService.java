package com.nmbz.gwenyaplus.service;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:35 AM
 */
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;

public interface LoggingService {
    void log(String paramString1, String paramString2, String paramString3, String paramString4);

    void setLogKey(String paramString);

    void setUser(String paramString);

    void setChannel(String paramString);


    void setParameters(NMBZApiRequest paramNMBZApiRequest);
}
