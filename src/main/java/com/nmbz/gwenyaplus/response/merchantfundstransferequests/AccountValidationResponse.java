package com.nmbz.gwenyaplus.response.merchantfundstransferequests;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AccountValidationResponse {

    private String operation;
    private String channel;
    private String accessToken;
    private String uuid;
    private boolean asyncRequest;
    private ResponseBody responseBody;

    @Getter
    @Setter
    @ToString
    public class ResponseBody {


        private String lastName;
        private String accountBranchName;
        private String mobileNumber;
        private String title;
        private String accountHolderName;
        private String availableBalance;
        private String availableBalanceLCY;
        private String modeOfOperation;
        private String accountTypeDescription;
        private String overdraftBalance;
        private String iFSCCode;
        private String currency;
        private String unClearBalance;
        private String channelId;
        private String email;
        private String nomineeRelationship;
        private String accountType;
        private String overdraftLimit;
        private String nomineeName;
        private String accountNumber;
        private String customerNumber;
        private String lienAmount;
        private String branchCode;
        private String firstName;
        private String statusDescription;
        private String communicationAddress;
        private String nationalId;
        private String overdraftLimitExpiry;
    }
}
