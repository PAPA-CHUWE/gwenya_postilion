package com.nmbz.gwenyaplus.requests.merchantfundstransferequests;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MerchantFundsTransferRequest {

    private String operation;
    private String channel;
    private String accessToken;
    private String uuid;
    private boolean asyncRequest;
    private RequestBody requestBody;

    @Getter
    @Setter
    @ToString
    public static class RequestBody {

        private String debtorAccount;
        private String transactionDescription;
        private String creditorAccount;
        private String beneficiaryName;
        private String cif;
        private String channelId;
        private String transferType;
        private String transactionAmount;
        private String transferCurrency;
        private String transactionMode;
        private String creditorAccountCurrency;
        private String debtorAccountCurrency;
        private String ipAddress;
    }
}
