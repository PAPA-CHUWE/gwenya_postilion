package com.nmbz.gwenyaplus.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.AccountValidationRequest;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.GLTransferRequest;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.MerchantFundsTransferRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;

public interface MerchantFundsTransferService {
   GwenyaResponse<?> internalFundsTransfer(MerchantFundsTransferRequest merchantFundsTransferRequest);
   GwenyaResponse<?> accountValidation(AccountValidationRequest accountValidationRequest);
   GwenyaResponse<?> glFundsTransfer(GLTransferRequest glTransferRequest) throws JsonProcessingException;
}
