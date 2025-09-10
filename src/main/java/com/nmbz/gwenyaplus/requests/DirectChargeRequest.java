package com.nmbz.gwenyaplus.requests;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DirectChargeRequest {
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String currencyCode;
    private BigDecimal totalPaid;
}
