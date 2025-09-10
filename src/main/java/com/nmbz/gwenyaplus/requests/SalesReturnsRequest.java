package com.nmbz.gwenyaplus.requests;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class SalesReturnsRequest {
    private  String productSku;
    private String customerPhone;
    private int quantityReturned;
    private BigDecimal productUnitPrice;
    private  BigDecimal totalValue;
    private String reason;
}
