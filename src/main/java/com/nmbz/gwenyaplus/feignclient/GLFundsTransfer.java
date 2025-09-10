package com.nmbz.gwenyaplus.feignclient;

import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.AccountValidationRequest;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.GLTransferRequest;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.MerchantFundsTransferRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(url = "http://192.168.119.114:8096", value = "gl-funds-transfer-service")
public interface GLFundsTransfer {
    @PostMapping("/olive/publisher/fundtransfer")
    ResponseEntity<String> glFundsTransfer(@RequestBody GLTransferRequest glTransferRequest);

}


