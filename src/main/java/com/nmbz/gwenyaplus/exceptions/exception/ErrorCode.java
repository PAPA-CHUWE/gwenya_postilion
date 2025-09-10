package com.nmbz.gwenyaplus.exceptions.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.io.Serial;


@Component
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorCode extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;
    private String errorCode;
    private String errorMessage;
}
