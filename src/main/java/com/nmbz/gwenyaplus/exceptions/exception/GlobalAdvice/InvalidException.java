package com.nmbz.gwenyaplus.exceptions.exception.GlobalAdvice;


import com.nmbz.gwenyaplus.exceptions.exception.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class InvalidException {
    @ExceptionHandler(ErrorCode.class)
    public ResponseEntity<String> handleErrorCode(ErrorCode errorCode) {
        String errorMessage = errorCode.getErrorMessage();

        HttpStatus httpStatus = HttpStatus.BAD_REQUEST;
        try {
            httpStatus = HttpStatus.valueOf(errorCode.getErrorCode());
        } catch (IllegalArgumentException e) {
            // Unknown error code, fallback to HttpStatus.BAD_REQUEST
        }

        return ResponseEntity.status(httpStatus).body(errorMessage);
    }

}