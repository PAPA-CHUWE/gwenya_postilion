package com.nmbz.gwenyaplus.requests.merchantfundstransferequests;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class GLTransferRequest {

    private TransferDetail transferDetail;
    private String transferNarration1;
    private String transferNarration2;
    private String transferNarration3;
    private String transferDate;
    @JsonProperty("UXRID")
    private String UXRID;
    private String userID;

    @Getter
    @Setter
    @ToString
    public static class TransferDetail {
        private List<Record> record;

        @Getter
        @Setter
        @ToString
        public static class Record {
            private String deliveryChannel;
            private String transferAmountTCy;
            private String accountCurrency;
            private String valueDate;
            private String transactionCode;
            private String accountNumber;
            private String conversionRate;
            private String branchCode;
            private String debitCreditFlag;
            private String transferCurrency;
            private String narration;
            private String glAccessCode;
            private String transferAmountBCy;
            private String chargeCd;
        }
    }
}
