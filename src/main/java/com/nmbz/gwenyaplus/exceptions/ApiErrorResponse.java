package com.nmbz.gwenyaplus.exceptions;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiErrorResponse {
    private int statusCode;
    private String message;
    private String reason;
    private String possibleFixes;

    public ApiErrorResponse(int statusCode, String message, String reason, String possibleFixes) {
        this.statusCode = statusCode;
        this.message = message;
        this.reason = reason;
        this.possibleFixes = possibleFixes;
    }


}
