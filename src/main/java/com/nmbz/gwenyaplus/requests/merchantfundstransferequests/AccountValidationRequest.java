package com.nmbz.gwenyaplus.requests.merchantfundstransferequests;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
@Getter
@Setter
@ToString
public class AccountValidationRequest {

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

        private String cif;
        private String accountNumber;
        private String channelId;

    }
}
