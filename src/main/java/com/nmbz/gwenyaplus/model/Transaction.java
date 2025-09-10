package com.nmbz.gwenyaplus.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nmbz.gwenyaplus.utils.enums.PaymentMethod;
import com.nmbz.gwenyaplus.utils.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name="gwenya_sale_transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idc_request_time",length = 100)
    private String idcRequestTime;

    @Column(name = "sale_transaction_reference",length = 100)
    private String saleTransactionReference;

    @Column(name = "transfer_reference",length = 100)
    private String transferReference;

    @Column(name = "merchant_transfer_reference",length = 100)
    private String merchantTransferReference;

    @Column(name = "profit_and_losstransfer_reference",length = 100)
    private String profitAndLosTransferReference;



    @Column(name = "sale_id",length = 100)
    private String saleId;

    @Column(name = "status_description",length = 100)
    private String statusDescription;

    @Column(name = "txn_status",length = 100)
    private String txnStatus;

    @Column(name = "channel_id",length = 100)
    private String channelId;

    @Column(name = "idc_status_code",length = 100)
    private String idcStatusCode;


    @Column(name = "transaction_amount",length = 100,nullable = false)
    private String transactionAmount;


    @Column(name = "transaction_commission",length = 100,nullable = false)
    private String commissionAmount;

    @Column(name = "payment_method",length = 100)
    private String paymentMethod;

    private String transferResponseCode;
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_status",length = 100)
    private TransactionStatus transactionStatus;

    @Column(name = "currency",length = 100)
    private String currency;

    @Column(name = "currency_code",length = 100)
    private String currencyCode;
    @Column(name = "transfer_status",length = 100)
    private String transferStatus;

    @Column(name = "merchant_transfer_status",length = 100)
    private String merchantTransferStatus;

    @Column(name = "profit_and_loss_transfer_status",length = 100)

    private String profitAndLossTransferStatus;

    @Column(name = "postilion_status_code",length = 100)
    private String   postilionStatusCode;

    @Column(name = "transfer_description;",length = 100)
    private String transferDescription;


    @Column(name = "ecocash_transfer_description;",length = 100)
    private String ecocashTransferDescription;


    @Column(name = "merchant_transfer_description;",length = 100)
    private String merchantTransferDescription;


    @Column(name = "profi_and_loss_transfer_description;",length = 100)
    private String profitAndLossTransferDescription;
private String merchantId;//TODO SAVE
    private  String postilionResponse;//TODO SAVE
    private  String stan;//TODO SAVE
    private  String terminalId;//TODO SAVE
    private  String pan;//TODO SAVE
    private String rrn;//TODO SORT OUT RRN


    @Column(name = "credit_bank_account",length = 100)
    private String creditBankAccount;

    @Column(name = "debit_bank_account",length = 100)
    private String debitBankAccount;

    @Column(name = "merchant_bank_account",length = 100)
    private String merchantBankAccount;


    @Column(name = "profit_and_loss_bank_account",length = 100)
    private String profitAndLossBankAccount;


    @Column(name = "merchant_name",length = 100)
    private String merchantName;

    private LocalDateTime idcTransactionPostDate;

      private LocalDateTime lastIdcTransactionPostDate;


    @Column(name = "merchant_identifier",length = 100)
    private String merchantIdentifier;
    @Column(name = "posted_date")
    private String  postedDate;

    private Boolean suspenseCredited;
    private Boolean merchantCredited;
    private Boolean profitAndLossCredited;

    @Column(name = "credit_bank_name",length = 100)
    private String creditBankName;


    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSSxxx")
    @JsonIgnore
    @Column(name = "created_date",length = 100)
    private OffsetDateTime createdDate;
@PrePersist
    private void persist() {
    merchantCredited = Boolean.FALSE;
    profitAndLossCredited = Boolean.FALSE;
    createdDate = OffsetDateTime.now();
}
}
