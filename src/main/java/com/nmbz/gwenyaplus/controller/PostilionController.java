package com.nmbz.gwenyaplus.controller;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:30 AM
 */
import com.nmbz.gwenyaplus.logging.ClassicLogger;
import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import com.nmbz.gwenyaplus.pojo.NMBZApiRequest;
import com.nmbz.gwenyaplus.requests.transactionrequests.TransactionRequest;
import com.nmbz.gwenyaplus.service.LoggingService;
import com.nmbz.gwenyaplus.service.OperationMapperService;
import com.nmbz.gwenyaplus.service.TransactionService;
import com.nmbz.gwenyaplus.trafficEncryptor.AESUtil;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RestController
@RequiredArgsConstructor
public class PostilionController {
    @Autowired
    OperationMapperService operationMapperService;
    ClassicLogger classicLogger = new ClassicLogger();


    @Autowired
    private LoggingService loggingService;
    private final TransactionService transactionService;


    @PostMapping(value = {"/gwenyaplus/api/v1/"},consumes = {MediaType.APPLICATION_JSON_VALUE})
    public NMBApiResponse postilion(@RequestBody NMBZApiRequest nmbzApiRequest ) throws Exception {
        classicLogger.info("PostilionController", "RECEIVING CARD TRANSACTION");
        classicLogger.debug("PostilionController", "Card Transaction Request: " + nmbzApiRequest);

    log.info("Card Transaction Request ---------------------------{}", nmbzApiRequest);
    TransactionRequest transactionRequest = new TransactionRequest();
  transactionRequest.setCurrencyCode(AESUtil.decrypt((String) nmbzApiRequest.getRequestBody().get("currency")));
        //transactionRequest.setCurrencyCode("840");
        log.info("Controller level currency code is :::::::::::::::::::::::::;{}",AESUtil.decrypt((String) nmbzApiRequest.getRequestBody().get("currency")));
  transactionRequest.setAmount((String) nmbzApiRequest.getRequestBody().get("transactionAmount").toString());
  transactionRequest.setCreditBankAccountNumber((String) nmbzApiRequest.getRequestBody().get("creditBankAccountNumber"));
   transactionRequest.setSaleTransactionReference((String) nmbzApiRequest.getRequestBody().get("customerReference"));
        transactionRequest.setCommission( nmbzApiRequest.getRequestBody().get("commission").toString());
        transactionRequest.setProfitAndLossBankAccount(nmbzApiRequest.getRequestBody().get("profitAndLossAccountNumber").toString());
        transactionRequest.setMerchantBankAccount(nmbzApiRequest.getRequestBody().get("merchantAccountNumber").toString());
        transactionRequest.setDebitBankAccount(nmbzApiRequest.getRequestBody().get("debitBankAccount").toString());
        transactionRequest.setCreditBankAccountName(nmbzApiRequest.getRequestBody().get("creditBankName").toString());
        transactionRequest.setPostedDate((String) nmbzApiRequest.getRequestBody().get("postedDate"));
        transactionRequest.setPaymentMethod((String) nmbzApiRequest.getRequestBody().get("paymentMethod"));
        transactionRequest.setMerchantIdentifier((String) nmbzApiRequest.getRequestBody().get("merchantIdentifier"));
        transactionRequest.setMerchantName((String) nmbzApiRequest.getRequestBody().get("merchantName"));//
        transactionRequest.setCurrency((String) nmbzApiRequest.getRequestBody().get("currencyName"));
        this.loggingService.setParameters(nmbzApiRequest);
        this.loggingService.setParameters(nmbzApiRequest);
        @NonNull var postilionResponse = this.operationMapperService.process(nmbzApiRequest);

        // Log response details
        classicLogger.debug("PostilionController", "Postilion response: " + postilionResponse.getResponseBody());
        transactionRequest.setMerchantId((String) postilionResponse.getResponseBody().getOrDefault("merchantId", ""));
        transactionRequest.setPostilionResponse((String) postilionResponse.getResponseBody().getOrDefault("postilionResponse", ""));
        transactionRequest.setStan((String) postilionResponse.getResponseBody().getOrDefault("stan", ""));
        transactionRequest.setTerminalId((String) postilionResponse.getResponseBody().getOrDefault("terminalId", ""));
        transactionRequest.setPan((String) postilionResponse.getResponseBody().getOrDefault("pan", ""));
        transactionRequest.setRrn((String) postilionResponse.getResponseBody().getOrDefault("rrn", ""));
transactionRequest.setPostilionStatusCode((String) postilionResponse.getResponseBody().getOrDefault("postilionStatusCode",""));
        transactionService.createTransaction(transactionRequest);
        return postilionResponse;
        //TODO SETTLE FAILED TRANSACTIONS NOT TO TRANSMIT
    }

    @PostMapping(value = {"/gwenyaplus/api/v1/save-sale"},consumes = {MediaType.APPLICATION_JSON_VALUE})
    public NMBApiResponse saveSale(@RequestBody NMBZApiRequest nmbzApiRequest ) throws Exception {
        log.info(":::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
        log.info("RECEIVING SUCCESSFUL TRANSACTION-------------------------------------------------------------------------");
        log.info("Ecocash Transaction -------------------{}",nmbzApiRequest.getRequestBody());
        TransactionRequest transactionRequest = new TransactionRequest();
        transactionRequest.setAmount( nmbzApiRequest.getRequestBody().get("amount").toString());
        transactionRequest.setCommission( nmbzApiRequest.getRequestBody().get("commission").toString());
        transactionRequest.setProfitAndLossBankAccount(nmbzApiRequest.getRequestBody().get("profitAndLossAccountNumber").toString());
        transactionRequest.setMerchantBankAccount(nmbzApiRequest.getRequestBody().get("merchantAccountNumber").toString());
        transactionRequest.setDebitBankAccount(nmbzApiRequest.getRequestBody().get("debitBankAccount").toString());
        transactionRequest.setCreditBankAccountNumber(nmbzApiRequest.getRequestBody().get("creditBankAccount").toString());
        transactionRequest.setCreditBankAccountName(nmbzApiRequest.getRequestBody().get("creditBankName").toString());
        transactionRequest.setSaleTransactionReference((String) nmbzApiRequest.getRequestBody().get("customerReference"));
        transactionRequest.setPostedDate((String) nmbzApiRequest.getRequestBody().get("postedDate"));
        transactionRequest.setCurrency((String) nmbzApiRequest.getRequestBody().get("currencyName"));

        transactionRequest.setPaymentMethod((String) nmbzApiRequest.getRequestBody().get("paymentMethod"));
        transactionRequest.setMerchantIdentifier((String) nmbzApiRequest.getRequestBody().get("merchantIdentifier"));
        transactionRequest.setMerchantName((String) nmbzApiRequest.getRequestBody().get("merchantName"));//
        var transaction = transactionService.createTransaction(transactionRequest);
        if (Objects.nonNull(transaction)) {

            Map<String,String> map = new HashMap<>();
            map.put("transactionReference",transaction.getTransferReference());
            return new NMBApiResponse("200", "SUCCESS", map);

        } else {
            return new NMBApiResponse("418", "Failed to post transaction", null);
        }


    }}

