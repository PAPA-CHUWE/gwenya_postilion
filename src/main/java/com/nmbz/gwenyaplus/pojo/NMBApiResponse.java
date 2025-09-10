package com.nmbz.gwenyaplus.pojo;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:33 AM
 */
import lombok.Getter;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Getter
public class NMBApiResponse<T> implements Serializable {
    private static final long serialVersionUID = -3668890959086309518L;

    private String statusCode;

    private String message;

    private Map responseBody = new HashMap<>();

    public NMBApiResponse() {}

    public NMBApiResponse(String statusCode, String message, Map responseBody) {
        this.statusCode = statusCode;
        this.message = message;
        this.responseBody = responseBody;
    }

    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setResponseBody(Map<String, String> responseBody) {
        this.responseBody = responseBody;
    }

    public static long getSerialversionuid() {
        return -3668890959086309518L;
    }

    public String toString() {
        return "NMBApiResponse [statusCode=" + this.statusCode + ", message=" + this.message + ", responseBody=" + this.responseBody + "]";
    }
}
