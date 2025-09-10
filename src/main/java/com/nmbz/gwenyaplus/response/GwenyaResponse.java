package com.nmbz.gwenyaplus.response;

import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Contract;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Setter
@Getter

public class GwenyaResponse<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = -3668890959086309518L;

    private String statusCode;

    private String message;

    private Map responseBody = new HashMap<>();

    public GwenyaResponse() {}

    public GwenyaResponse(String statusCode, String message, Map responseBody) {
        this.statusCode = statusCode;
        this.message = message;
        this.responseBody = responseBody;
    }

    @Contract(pure = true)
    public static long getSerialversionuid() {
        return -3668890959086309518L;
    }

    public String toString() {
        return "NMBApiResponse [statusCode=" + this.statusCode + ", message=" + this.message + ", responseBody=" + this.responseBody + "]";
    }
}
