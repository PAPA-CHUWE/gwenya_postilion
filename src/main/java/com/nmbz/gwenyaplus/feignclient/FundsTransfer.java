package com.nmbz.gwenyaplus.feignclient;

import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.AccountValidationRequest;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.MerchantFundsTransferRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(url = "http://10.250.13.98:9091/", value = "funds-transfer-service")
public interface FundsTransfer {
    @PostMapping("intellect/v1/ift")
    ResponseEntity<GwenyaResponse<?>> internalFundsTransfer(@RequestBody MerchantFundsTransferRequest  internalFundTransferRequest);

    @PostMapping("intellect/v1/account/validation")
    ResponseEntity<GwenyaResponse<?>> accountValidation(@RequestBody AccountValidationRequest accountValidationRequest);
}
