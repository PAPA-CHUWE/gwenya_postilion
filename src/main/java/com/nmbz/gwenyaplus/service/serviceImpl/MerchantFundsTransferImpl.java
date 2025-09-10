package com.nmbz.gwenyaplus.service.serviceImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nmbz.gwenyaplus.feignclient.FundsTransfer;
import com.nmbz.gwenyaplus.feignclient.GLFundsTransfer;
import com.nmbz.gwenyaplus.model.Transaction;
import com.nmbz.gwenyaplus.repository.TransactionRepository;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.AccountValidationRequest;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.GLTransferRequest;
import com.nmbz.gwenyaplus.requests.merchantfundstransferequests.MerchantFundsTransferRequest;
import com.nmbz.gwenyaplus.response.GwenyaResponse;
import com.nmbz.gwenyaplus.securityConfig.SSLUtil;
import com.nmbz.gwenyaplus.service.FundsTransferService;
import com.nmbz.gwenyaplus.service.MerchantFundsTransferService;
import com.nmbz.gwenyaplus.utils.ApiConstantsConfig;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.nmbz.gwenyaplus.pojo.Constants.FAILED;
import static com.nmbz.gwenyaplus.pojo.Constants.SUCCESS;
import static com.nmbz.gwenyaplus.utils.ApiConstantsConfig.USD_TERMINAL_ID;
import static com.nmbz.gwenyaplus.utils.ApiConstantsConfig.ZIG_TERMINAL_ID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MerchantFundsTransferImpl implements MerchantFundsTransferService {
    private static final String ECOCASH = "ECOCASH";
    private static final String CUSTOM_DATE = "dd-MM-yyyy";
    private static final String CUSTOM_TIME = "yyyyMMddHHmmss";
    private static final String ERR_OCCURED = "Unknown error occurred";
    private static final String MESSAGE = "message";
    private final TransactionRepository transactionRepository;
    private final FundsTransfer merchantFundsTransferService;
    private final FundsTransferService fundsTransferService;
    private final GLFundsTransfer glFundsTransfer;
    private final String globalLog = "\u001B[34m******%%%%%%%::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::%%%%%%%******\u001B[0m";
    private final Random random = new Random();

    @Override
    public GwenyaResponse<?> internalFundsTransfer(@NonNull final MerchantFundsTransferRequest merchantFundsTransferRequest) {
        log.info(globalLog);
        log.info("Performing internal funds transfer ************************:");
        return fundsTransferService.internalFundsTransfer(merchantFundsTransferRequest);

    }

    @Override
    public GwenyaResponse<?> accountValidation(AccountValidationRequest accountValidationRequest) {
        log.info(globalLog);
        log.info("IDC ACCOUNT VALIDATION REQUEST ---------------{}", accountValidationRequest);
        return merchantFundsTransferService.accountValidation(accountValidationRequest).getBody();
    }

    @Override
    public GwenyaResponse<?> glFundsTransfer(GLTransferRequest glTransferRequest) throws JsonProcessingException {
        try {
            SSLUtil.trustAllCertificates();
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> errorBody = new HashMap<>();
            errorBody.put("responseMessage", "Failed to initialize SSL context");
            return new GwenyaResponse<>("500", "FAILED", errorBody);
        }
        var response = glFundsTransfer.glFundsTransfer(glTransferRequest);
        Map<String, String> responseBody = new HashMap<>();
        if (response.getStatusCode().is2xxSuccessful()) {
            ObjectMapper objectMapper = new ObjectMapper();
            Map idcResponse = objectMapper.readValue(response.getBody(), Map.class);

            responseBody.put("transferDaySerial", idcResponse.get("transferDaySerial").toString());
            responseBody.put("batchNumber", idcResponse.get("batchNumber").toString());
            responseBody.put("referenceNumber", idcResponse.get("referenceNumber").toString());
            responseBody.put("responseMessage", idcResponse.get("responseMessage").toString());
            responseBody.put("responseCode", idcResponse.get("responseCode").toString());

            return new GwenyaResponse<>("200", SUCCESS, responseBody);
        }
        responseBody.put("responseMessage", response.getBody());
        return new GwenyaResponse<>("500", FAILED, responseBody);
    }

    @Scheduled(fixedRate = 1000 * 10)
    public void poll() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        final List<Transaction> nonCreditedTransactions = transactionRepository.findNonCreditedTransactionsWithTimeLimit(threshold);

        log.info("Found Gwenya Suspense non credited transactions total : {} ", nonCreditedTransactions.size());

        for (Transaction transaction : nonCreditedTransactions) {
            log.info("Processing transaction {} with Postilion response: {}", transaction.getSaleTransactionReference(), transaction.getPostilionResponse());

            // ✅ Skip if Postilion response != 00
            String postilionResponse = transaction.getPostilionResponse();
            if (postilionResponse == null || !postilionResponse.trim().equalsIgnoreCase("00 : Approved or completed successfully")) {
                log.info("\u001B[33mSkipping GL posting because Postilion response is not 00. ResponseCode={}\u001B[0m", postilionResponse);
                transaction.setTransferStatus("SKIPPED");
                transactionRepository.save(transaction);
                continue;
            }

            if (ECOCASH.equalsIgnoreCase(transaction.getPaymentMethod())) {
                log.info("DEBITING NMB ECOCASH GL ACCOUNT AND CREDITING GWENYA SUSPENSE ACCOUNT");
            }

            GLTransferRequest.TransferDetail requestBody = getEcocashGLRequestBody(transaction);

            GLTransferRequest glFundsTransfer = new GLTransferRequest();
            glFundsTransfer.setTransferNarration1("NMB GWENYA ACCOUNT -> GWENYA P%L ACCOUNT");
            glFundsTransfer.setTransferNarration2("GL Crediting ");
            glFundsTransfer.setTransferNarration3(transaction.getMerchantName() + transaction.getMerchantIdentifier());
            glFundsTransfer.setTransferDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
            glFundsTransfer.setUserID("IDCADMIN");
            glFundsTransfer.setUXRID("ECO " + transaction.getSaleTransactionReference()
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern(CUSTOM_TIME))
                    + String.format("%04d", random.nextInt(10000)).replaceAll("[:\\-\\s]", ""));
            glFundsTransfer.setTransferDetail(requestBody);

            try {
                log.info("Sending Profit And Loss Request: {}", glFundsTransfer);
                var response = glFundsTransfer(glFundsTransfer);
                log.info("Profit And Loss Internal Funds Transfer Response: {}", response);

                if ("200".equalsIgnoreCase(response.getStatusCode()) || SUCCESS.equalsIgnoreCase(response.getMessage())) {
                    log.info("\u001B[32mSUCCESS ECOCASH PL DEBITING TO GWENYA SUSPENSE\u001B[0m");
                    transaction.setEcocashTransferDescription(response.getResponseBody().getOrDefault("batchNumber", "").toString());
                    transaction.setSuspenseCredited(true);
                    transaction.setLastIdcTransactionPostDate(LocalDateTime.now());
                    transaction.setTransferStatus(SUCCESS);
                    transaction.setTransferReference((String) response.getResponseBody().get("referenceNumber"));
                } else {
                    transaction.setTransferStatus("FAILED");
                    transaction.setTransferDescription((String) response.getResponseBody().getOrDefault("reason", ERR_OCCURED));
                }
                transactionRepository.save(transaction);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }


    @Scheduled(fixedRate = 1000 * 10)
    protected void pollMerchantCrediting() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        final List<Transaction> merchantNonCreditedTransactions = transactionRepository.findMerchantNonCreditedTransactionsWithTimeLimit(threshold);

        log.info("Found Merchant non credited transactions total : {} ", merchantNonCreditedTransactions.size());

        for (Transaction transaction : merchantNonCreditedTransactions) {
            log.info("Processing merchant transaction {} with Postilion response: {}", transaction.getSaleTransactionReference(), transaction.getPostilionResponse());

            String postilionResponse = transaction.getPostilionResponse();
            if (postilionResponse == null || !postilionResponse.trim().equalsIgnoreCase("00 : Approved or completed successfully")) {
                log.info("\u001B[33mSkipping Merchant Crediting because Postilion response is not 00. ResponseCode={}\u001B[0m", postilionResponse);
                transaction.setMerchantTransferStatus("SKIPPED");
                transactionRepository.save(transaction);
                continue;
            }

            if (ECOCASH.equalsIgnoreCase(transaction.getPaymentMethod()) ) {
                log.info("DEBITING GWENYA SUSPENSE AND CREDITING MERCHANT ACCOUNT");
            }

            GLTransferRequest.TransferDetail requestBody = getMerchantCreditingGLRequestBody(transaction);

            GLTransferRequest glFundsTransfer = new GLTransferRequest();
            glFundsTransfer.setTransferNarration1("Gwenya Plus Transfer Merchant Crediting");
            glFundsTransfer.setTransferNarration2("NMB GWENYA ACCOUNT -> MERCHANT ACCOUNT");
            glFundsTransfer.setTransferNarration3(transaction.getMerchantName() + transaction.getMerchantIdentifier());
            glFundsTransfer.setTransferDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
            glFundsTransfer.setUserID("IDCADMIN");
            glFundsTransfer.setUXRID("GWN " + transaction.getSaleTransactionReference()
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern(CUSTOM_TIME))
                    + String.format("%04d", random.nextInt(10000)).replaceAll("[:\\-\\s]", ""));
            glFundsTransfer.setTransferDetail(requestBody);

            try {
                log.info("Sending Merchant Request {}", glFundsTransfer);
                var response = glFundsTransfer(glFundsTransfer);
                log.info("Merchant Internal Funds Transfer Response {}", response);

                if ("200".equalsIgnoreCase(response.getStatusCode()) || SUCCESS.equalsIgnoreCase(response.getMessage())) {
                    log.info("\u001B[32mSUCCESS MERCHANT CREDITING FROM GWENYA SUSPENSE ACC\u001B[0m");
                    transaction.setMerchantTransferDescription(response.getResponseBody().getOrDefault("batchNumber", "").toString());
                    transaction.setMerchantCredited(true);
                    transaction.setLastIdcTransactionPostDate(LocalDateTime.now());
                    transaction.setMerchantTransferStatus(SUCCESS);
                    transaction.setMerchantTransferReference((String) response.getResponseBody().get("referenceNumber"));
                } else {
                    transaction.setMerchantTransferStatus("FAILED");
                    transaction.setMerchantTransferDescription((String) response.getResponseBody().getOrDefault("reason", ERR_OCCURED));
                }
                transactionRepository.save(transaction);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }


    @Scheduled(fixedRate = 1000 * 10)
    protected void pollGLFundsTransfer() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        final List<Transaction> profitAndLossNonCreditedTransactions = transactionRepository.findProfitAndLossNonCreditedTransactionsWithTimeLimit(threshold);

        log.info("Found Profit And Loss GL non credited transactions total : {} ", profitAndLossNonCreditedTransactions.size());

        for (Transaction transaction : profitAndLossNonCreditedTransactions) {
            log.info("Processing P&L transaction {} with Postilion response: {}", transaction.getSaleTransactionReference(), transaction.getPostilionResponse());

            String postilionResponse = transaction.getPostilionResponse();
            if (postilionResponse == null || !postilionResponse.trim().equalsIgnoreCase("00 : Approved or completed successfully")) {
                log.info("\u001B[33mSkipping P&L Crediting because Postilion response is not 00. ResponseCode={}\u001B[0m", postilionResponse);
                transaction.setProfitAndLossTransferStatus("SKIPPED");
                transactionRepository.save(transaction);
                continue;
            }

            if (ECOCASH.equalsIgnoreCase(transaction.getPaymentMethod())) {
                log.info("DEBITING MERCHANT ACCOUNT AND CREDITING GWENYA PROFIT AND LOSS ACCOUNT");
            }

            GLTransferRequest.TransferDetail requestBody = getGLRequestBody(transaction);

            GLTransferRequest glFundsTransfer = new GLTransferRequest();
            glFundsTransfer.setTransferNarration1("NMB GWENYA ACCOUNT -> GWENYA P%L ACCOUNT");
            glFundsTransfer.setTransferNarration2("GL Crediting ");
            glFundsTransfer.setTransferNarration3(transaction.getMerchantName() + transaction.getMerchantIdentifier());
            glFundsTransfer.setTransferDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
            glFundsTransfer.setUserID("IDCADMIN");
            glFundsTransfer.setUXRID("GWN " + transaction.getSaleTransactionReference()
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern(CUSTOM_TIME))
                    + String.format("%04d", random.nextInt(10000)).replaceAll("[:\\-\\s]", ""));
            glFundsTransfer.setTransferDetail(requestBody);

            GwenyaResponse<?> response;
            try {
                if (new BigDecimal(transaction.getCommissionAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    log.info("\u001B[32mHOLD GWENYA PL CREDITING FROM MERCHANT ACC AMOUNT IS 0\u001B[0m");
                    transaction.setProfitAndLossTransferDescription("Commission Amount is 0");
                    transaction.setProfitAndLossCredited(true);
                    transaction.setLastIdcTransactionPostDate(LocalDateTime.now());
                    transaction.setProfitAndLossTransferStatus("HOLD");
                    transaction.setProfitAndLosTransferReference(UUID.randomUUID().toString());
                } else {
                    response = glFundsTransfer(glFundsTransfer);
                    log.info("Profit And Loss Internal Funds Transfer Response {}", response);

                    if ("200".equalsIgnoreCase(response.getStatusCode()) || SUCCESS.equalsIgnoreCase(response.getMessage())) {
                        log.info("\u001B[32mSUCCESS GL DEBITING FROM MERCHANT ACCOUNT TO GWENYA P%L ACCOUNT\u001B[0m");
                        transaction.setProfitAndLossTransferDescription(response.getResponseBody().getOrDefault("batchNumber", "").toString());
                        transaction.setProfitAndLossCredited(true);
                        transaction.setLastIdcTransactionPostDate(LocalDateTime.now());
                        transaction.setProfitAndLossTransferStatus(SUCCESS);
                        transaction.setProfitAndLosTransferReference((String) response.getResponseBody().get("referenceNumber"));
                    } else {
                        transaction.setProfitAndLossTransferStatus("FAILED");
                        transaction.setProfitAndLossTransferDescription((String) response.getResponseBody().getOrDefault("reason", ERR_OCCURED));
                    }
                }
                transactionRepository.save(transaction);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }


    private GLTransferRequest.TransferDetail getEcocashGLRequestBody(Transaction transaction) {
        // Simulating account validation and request body preparation

        GLTransferRequest.TransferDetail requestBody = new GLTransferRequest.TransferDetail();
        GLTransferRequest.TransferDetail.Record debitRecord = new GLTransferRequest.TransferDetail.Record();
        GLTransferRequest.TransferDetail.Record creditRecord = new GLTransferRequest.TransferDetail.Record();

// Set details for the debit record
        debitRecord.setDeliveryChannel("");
        debitRecord.setTransferAmountTCy(transaction.getTransactionAmount());
        creditRecord.setAccountCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        debitRecord.setValueDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
        debitRecord.setTransactionCode("USSDTD");  // Debit transaction code
        debitRecord.setAccountNumber("");  // Debit account
        debitRecord.setConversionRate("1");
        debitRecord.setBranchCode("1");
        debitRecord.setDebitCreditFlag("D");  // 'D' for Debit
        debitRecord.setTransferCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        debitRecord.setNarration(narrationGenerator(transaction.getMerchantName(),transaction.getRrn(),transaction.getPan(),getTerminalId(transaction.getCurrency()),"Gwenya+"));
        debitRecord.setGlAccessCode(transaction.getDebitBankAccount());
        debitRecord.setTransferAmountBCy("0");
        debitRecord.setChargeCd("");  // Optional field

// Set details for the credit record
        creditRecord.setDeliveryChannel("");
        creditRecord.setTransferAmountTCy(transaction.getTransactionAmount());
        creditRecord.setAccountCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        creditRecord.setValueDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
        creditRecord.setTransactionCode("USSDTC");  // Credit transaction code
        creditRecord.setAccountNumber("");  // Credit account
        creditRecord.setConversionRate("1");
        creditRecord.setBranchCode("1");
        creditRecord.setDebitCreditFlag("C");  // 'C' for Credit
        creditRecord.setTransferCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        creditRecord.setNarration(narrationGenerator(transaction.getMerchantName(),transaction.getRrn(),transaction.getPan(),getTerminalId(transaction.getCurrency()),"Gwenya+"));
        creditRecord.setGlAccessCode(transaction.getProfitAndLossBankAccount());
        creditRecord.setTransferAmountBCy("0");
        creditRecord.setChargeCd("");  // Optional field

        requestBody.setRecord(List.of(debitRecord, creditRecord));

        return requestBody;
    }

    private GLTransferRequest.TransferDetail getGLRequestBody(Transaction transaction) {
        // Simulating account validation and request body preparation

        GLTransferRequest.TransferDetail requestBody = new GLTransferRequest.TransferDetail();
        GLTransferRequest.TransferDetail.Record debitRecord = new GLTransferRequest.TransferDetail.Record();
        GLTransferRequest.TransferDetail.Record creditRecord = new GLTransferRequest.TransferDetail.Record();

// Set details for the debit record
        debitRecord.setDeliveryChannel("");
        debitRecord.setTransferAmountTCy(transaction.getCommissionAmount());
        debitRecord.setAccountCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        debitRecord.setValueDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
        debitRecord.setTransactionCode("USSDTD");  // Debit transaction code
        debitRecord.setAccountNumber(transaction.getMerchantBankAccount());  // Debit account
        debitRecord.setConversionRate("1");
        debitRecord.setBranchCode("1");
        debitRecord.setDebitCreditFlag("D");  // 'D' for Debit
        debitRecord.setTransferCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        debitRecord.setNarration(narrationGenerator(transaction.getMerchantName(),transaction.getRrn(),transaction.getPan(),getTerminalId(transaction.getCurrency()),"Gwenya+"));
        debitRecord.setGlAccessCode("");
        debitRecord.setTransferAmountBCy("0");
        debitRecord.setChargeCd("");  // Optional field

// Set details for the credit record
        creditRecord.setDeliveryChannel("");
        creditRecord.setTransferAmountTCy(transaction.getCommissionAmount());
        creditRecord.setAccountCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        creditRecord.setValueDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
        creditRecord.setTransactionCode("USSDTC");  // Credit transaction code
        creditRecord.setAccountNumber("");  // Credit account
        creditRecord.setConversionRate("1");
        creditRecord.setBranchCode("1");
        creditRecord.setDebitCreditFlag("C");  // 'C' for Credit
        creditRecord.setTransferCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        creditRecord.setNarration(narrationGenerator(transaction.getMerchantName(),transaction.getRrn(),transaction.getPan(),getTerminalId(transaction.getCurrency()),"Gwenya+"));
        creditRecord.setGlAccessCode(transaction.getProfitAndLossBankAccount());
        creditRecord.setTransferAmountBCy("0");
        creditRecord.setChargeCd("");  // Optional field

        requestBody.setRecord(List.of(debitRecord, creditRecord));

        return requestBody;
    }

    private GLTransferRequest.TransferDetail getMerchantCreditingGLRequestBody(Transaction transaction) {
        // Simulating account validation and request body preparation

        GLTransferRequest.TransferDetail requestBody = new GLTransferRequest.TransferDetail();
        GLTransferRequest.TransferDetail.Record debitRecord = new GLTransferRequest.TransferDetail.Record();
        GLTransferRequest.TransferDetail.Record creditRecord = new GLTransferRequest.TransferDetail.Record();

// Set details for the debit record
        debitRecord.setDeliveryChannel("");
        debitRecord.setTransferAmountTCy(transaction.getTransactionAmount());
        debitRecord.setAccountCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        debitRecord.setValueDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
        debitRecord.setTransactionCode("USSDTD");  // Debit transaction code
        debitRecord.setAccountNumber(transaction.getDebitBankAccount().length() < 12 ? "" : transaction.getDebitBankAccount());
        debitRecord.setConversionRate("1");
        debitRecord.setBranchCode("1");
        debitRecord.setDebitCreditFlag("D");  // 'D' for Debit
        debitRecord.setTransferCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        debitRecord.setNarration(narrationGenerator(transaction.getMerchantName(),transaction.getRrn(),transaction.getPan(),getTerminalId(transaction.getCurrency()),"Gwenya+"));
        debitRecord.setGlAccessCode(transaction.getDebitBankAccount().length() > 12 ? "" : transaction.getDebitBankAccount());
        debitRecord.setTransferAmountBCy("0");
        debitRecord.setChargeCd("");  // Optional field

// Set details for the credit record
        creditRecord.setDeliveryChannel("");
        creditRecord.setTransferAmountTCy(transaction.getTransactionAmount());
        creditRecord.setAccountCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        creditRecord.setValueDate(LocalDate.now().format(DateTimeFormatter.ofPattern(CUSTOM_DATE)));
        creditRecord.setTransactionCode("USSDTC");  // Credit transaction code
        creditRecord.setAccountNumber(transaction.getMerchantBankAccount());  // Credit account
        creditRecord.setConversionRate("1");
        creditRecord.setBranchCode("1");
        creditRecord.setDebitCreditFlag("C");  // 'C' for Credit
        creditRecord.setTransferCurrency(transaction.getCurrency().equalsIgnoreCase("USD") ? "USD" : "ZIG");
        creditRecord.setNarration(narrationGenerator(transaction.getMerchantName(),transaction.getRrn(),transaction.getPan(),getTerminalId(transaction.getCurrency()),"Gwenya+"));
        creditRecord.setGlAccessCode("");
        creditRecord.setTransferAmountBCy("0");
        creditRecord.setChargeCd("");  // Optional field

        requestBody.setRecord(List.of(debitRecord, creditRecord));

        return requestBody;
    }
    private String narrationGenerator(String description,String rrn,String cardNumber,String terminalId,String channel){
        return description+"-"+rrn+"-"+cardNumber+"-"+terminalId+"-"+channel;
    }

    private String getTerminalId(String currency) {
        return currency.equalsIgnoreCase("USD") ? USD_TERMINAL_ID :  ZIG_TERMINAL_ID;
    }


}
