package com.nmbz.gwenyaplus.Enums;

public enum AccountType {
    SME_SOLE_TRADER("SME Sole Trader", Currency.USD, "4202"),
    INDIVIDUAL_CURRENT_ACCOUNT("Individual Current Account", Currency.USD, "3002"),
    CIVIL_SERVANTS_CURRENT_ACCOUNT("Civil Servants Current Account", Currency.USD, "3302"),
    SAVINGS_ACCOUNT("Savings account", Currency.USD, "2302"),
    TOBACCO_FARMER_CURRENT_ACCOUNT("Tobacco Farmer Current Account", Currency.USD, "1666"),
    INSTANT_NMB_LITE_ACCOUNT_ZWL("Instant NMB Lite Account", Currency.ZWL, "3101"),
    INSTANT_NMB_LITE_ACCOUNT_USD("Instant NMB Lite Account", Currency.USD, "3102"),
    SME_SOLE_TRADER_ZWL("SME Sole Trader", Currency.ZWL, "4201"),
    INDIVIDUAL_CURRENT_ACCOUNT_ZWL("Individual Current Account", Currency.ZWL, "3001"),
    CIVIL_SERVANTS_CURRENT_ACCOUNT_ZWL("Civil Servants Current Account", Currency.ZWL, "3301"),
    SAVINGS_ACCOUNT_ZWL("Savings account", Currency.ZWL, "2001"),
    TOBACCO_FARMER_CURRENT_ACCOUNT_ZWL("Tobacco Farmer Current Account", Currency.ZWL, "1627");

    private final String name;
    private final Currency currency;
    private final String code;

    AccountType(String name, Currency currency, String code) {
        this.name = name;
        this.currency = currency;
        this.code = code;
    }


    public static enum Currency {
        USD, ZWL
    }
}
