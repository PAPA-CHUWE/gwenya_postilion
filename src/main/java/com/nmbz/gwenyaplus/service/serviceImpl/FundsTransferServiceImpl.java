package com.nmbz.gwenyaplus.service.serviceImpl;

import com.nmbz.gwenyaplus.feignclient.FundsTransfer;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.MerchantFundsTransferRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;
import com.nmbz.gwenyaplus.service.FundsTransferService;
import com.nmbz.gwenyaplus.service.MerchantFundsTransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMethod;

@Service
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:9990", "http://10.250.13.108:3000","http://10.250.13.108:9990","http://10.250.13.108:9112"},
        methods = {RequestMethod.POST, RequestMethod.DELETE, RequestMethod.GET, RequestMethod.PUT},
        allowedHeaders = {"Content-Type", "Authorization"},
        exposedHeaders = "Authorization",
        allowCredentials = "true")
@RequiredArgsConstructor
public class FundsTransferServiceImpl implements FundsTransferService {
    private final FundsTransfer fundsTransfer;


    @Override
    public GwenyaResponse<?> internalFundsTransfer(MerchantFundsTransferRequest merchantFundsTransferRequest) {
        log.info(":::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");

        log.info(" INTERNAL FUNDS TRANSFER TO IDC ----------------------------------{}",merchantFundsTransferRequest);
        var response = fundsTransfer.internalFundsTransfer(merchantFundsTransferRequest);

        log.info(" FUNDS TRANSFER RESPONSE FROM IDC ----------------------------------{}",response.getBody());
        log.info(":::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
        return response.getBody();
    }
}
