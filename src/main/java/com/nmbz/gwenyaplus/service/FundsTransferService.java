package com.nmbz.gwenyaplus.service;

import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.MerchantFundsTransferRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;

public interface FundsTransferService {
    GwenyaResponse<?> internalFundsTransfer(MerchantFundsTransferRequest request);
}
