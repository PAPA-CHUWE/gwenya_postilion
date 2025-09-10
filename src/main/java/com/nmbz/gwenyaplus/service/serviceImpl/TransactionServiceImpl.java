package com.nmbz.gwenyaplus.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.nmbz.gwenyaplus.exceptions.exception.ErrorCode;
import com.nmbz.gwenyaplus.model.*;
import com.nmbz.gwenyaplus.repository.*;
import com.nmbz.gwenyaplus.requests.SalesReturnsRequest;
import com.nmbz.gwenyaplus.requests.transactionrequests.TransactionRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;
import com.nmbz.gwenyaplus.service.TransactionService;
import com.nmbz.gwenyaplus.utils.AesCbcEncryptor;
import com.nmbz.gwenyaplus.utils.HttpStatusCodes;
import com.nmbz.gwenyaplus.utils.SaleIdGenerator;
import com.nmbz.gwenyaplus.utils.enums.TransactionStatus;
import jakarta.transaction.Transactional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMethod;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;


@Slf4j
@Service
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:9990", "http://10.250.13.108:3000", "http://10.250.13.108:9990", "http://10.250.13.108:9112"},
        methods = {RequestMethod.POST, RequestMethod.DELETE, RequestMethod.GET, RequestMethod.PUT},
        allowedHeaders = {"Content-Type", "Authorization"},
        exposedHeaders = "Authorization",
        allowCredentials = "true")
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final String globalLog="\u001B[32m******%%%%%%%::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::%%%%%%%******\u001B[0m";

    @Override
    public Transaction createTransaction(final @NonNull TransactionRequest transactionRequest) {
        log.info(globalLog);
        log.info("SAVING NEW TRANSACTION : {}", transactionRequest);
        Transaction transaction = new Transaction();
        transaction.setCreditBankAccount(transactionRequest.getCreditBankAccountNumber());// arrange
        transaction.setTransactionAmount(transactionRequest.getAmount());
        transaction.setSaleTransactionReference(transactionRequest.getSaleTransactionReference());
        transaction.setPostedDate(transactionRequest.getPostedDate());
        transaction.setCurrency(transactionRequest.getCurrency());
        transaction.setCurrencyCode(transactionRequest.getCurrencyCode());
        transaction.setPaymentMethod(transactionRequest.getPaymentMethod());
        transaction.setMerchantIdentifier(transactionRequest.getMerchantIdentifier());
        transaction.setMerchantName(transactionRequest.getMerchantName());
        transaction.setMerchantBankAccount(transactionRequest.getMerchantBankAccount());
        transaction.setCreditBankName(transactionRequest.getCreditBankAccountName());
        transaction.setDebitBankAccount(transactionRequest.getDebitBankAccount());
        transaction.setMerchantId(transactionRequest.getMerchantId());
        transaction.setPostilionResponse(transactionRequest.getPostilionResponse());
        transaction.setStan(transactionRequest.getStan());
        transaction.setTerminalId(transactionRequest.getTerminalId());
        transaction.setPan(transactionRequest.getPan());
        transaction.setRrn(transactionRequest.getRrn());
        transaction.setTransferStatus(TransactionStatus.PENDING.name());
        transaction.setTransactionStatus(TransactionStatus.PENDING);
        transaction.setCommissionAmount(transactionRequest.getCommission());
        transaction.setProfitAndLossBankAccount(transactionRequest.getProfitAndLossBankAccount());
        transaction.setSuspenseCredited(false);
        transaction.setPostilionStatusCode(transactionRequest.getPostilionStatusCode());
        if(transactionRequest.getPaymentMethod().equalsIgnoreCase("ZIMSWITCH")) {
            if(transactionRequest.getPostilionStatusCode().equalsIgnoreCase("00")){
            //disabling the first job of crediting gwenya
            log.info("SETTING GWENYA SUSPENSE TO CREDITED ::::::::::::::::;");
            transaction.setSuspenseCredited(true);
            transaction.setTransferStatus(TransactionStatus.SUCCESS.name());
                transaction.setTransactionStatus(TransactionStatus.SUCCESS);
        }}

        if(transactionRequest.getPaymentMethod().equalsIgnoreCase("ECOCASH")) {
            //disabling the first job of crediting gwenya
            log.info("INSIDE THE ECOCASH TRA SUCCESS ::::::::::::::::;");
        transaction.setTransactionStatus(TransactionStatus.SUCCESS);
        }

        log.info("TRANSACTION BEFORE SAVING: {}", transaction);
        log.info("Transaction Details:");
        log.info("Credit Bank Account: {}", transaction.getCreditBankAccount());
        log.info("Transaction Amount: {}", transaction.getTransactionAmount());
        log.info("Sale Reference: {}", transaction.getSaleTransactionReference());
        log.info("Payment Method: {}", transaction.getPaymentMethod());
        log.info("Merchant Name: {}", transaction.getMerchantName());
        log.info("Transaction Status: {}", transaction.getTransactionStatus());
        log.info("Suspense Credited: {}", transaction.getSuspenseCredited());
        
        transaction = transactionRepository.save(transaction);
        log.info("Saved transaction suspense credited ? : {}", transaction.getSuspenseCredited());
        return transaction;
    }
}
