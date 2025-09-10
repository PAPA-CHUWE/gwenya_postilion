package com.nmbz.gwenyaplus.requests;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;


@Getter
@Setter
public class SalesRequest {

    private String paymentMethod;
    private String transactionStatus;
    private String currency;
    private BigDecimal totalPaid;
    private String createdBy;
    private List<SubUserRequest.SalesProductRequest> salesDetails;

}
