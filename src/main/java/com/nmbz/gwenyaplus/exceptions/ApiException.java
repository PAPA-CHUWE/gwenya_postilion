package com.nmbz.gwenyaplus.exceptions;

import lombok.Getter;

@Getter
public class ApiException extends RuntimeException {
    private final int statusCode;
    private final String message;
    private final String reason;
    private final String possibleFixes;

    public ApiException(int statusCode, String message, String reason, String possibleFixes) {
        super(message);
        this.statusCode = statusCode;
        this.message = message;
        this.reason = reason;
        this.possibleFixes = possibleFixes;
    }

}
