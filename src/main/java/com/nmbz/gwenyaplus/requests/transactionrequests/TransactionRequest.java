package com.nmbz.gwenyaplus.requests.transactionrequests;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigInteger;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class TransactionRequest {
    private String currency;
    private String   postilionStatusCode;
    private String merchantBankAccount;
    private String amount;
    private String debitBankAccount;
    private String merchantId;
    private  String postilionResponse;
    private String currencyCode;
    private  String stan;
    private  String terminalId;
    private  String pan;
    private String rrn;
    private String saleTransactionReference;
    private String  postedDate;
    private String paymentMethod;
    private String merchantName;
    private String merchantIdentifier;
    private String creditBankAccountNumber;
    private String creditBankAccountName;
    private String commission;
    private String profitAndLossBankAccount;
}
