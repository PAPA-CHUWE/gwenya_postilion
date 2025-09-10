package com.nmbz.gwenyaplus.requests;

import com.nmbz.gwenyaplus.Enums.AccountType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class BankAccountRequest {
    private String bankAccountNumber;
    private AccountType accountType=AccountType.INDIVIDUAL_CURRENT_ACCOUNT;
    private String pin;
    private String accountHolderName;
    private String baseCurrency;
    private BigDecimal balance;
}
