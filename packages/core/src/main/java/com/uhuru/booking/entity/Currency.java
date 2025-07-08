package com.uhuru.booking.entity;

/**
 * Currency Enumeration
 * 
 * Supports major world currencies with focus on tourism markets.
 * Easily extensible for additional currencies as needed.
 * 
 * @author Uhuru Travel Platform
 * @version 1.0.0
 */
public enum Currency {
    
    // Major international currencies
    USD("US Dollar", "$", 2),
    EUR("Euro", "€", 2),
    GBP("British Pound", "£", 2),
    
    // African currencies (tourism focus)
    ZAR("South African Rand", "R", 2),
    KES("Kenyan Shilling", "KSh", 2),
    TZS("Tanzanian Shilling", "TSh", 2),
    UGX("Ugandan Shilling", "USh", 0),
    RWF("Rwandan Franc", "RF", 0),
    ETB("Ethiopian Birr", "Br", 2),
    GHS("Ghanaian Cedi", "₵", 2),
    NGN("Nigerian Naira", "₦", 2),
    EGP("Egyptian Pound", "£E", 2),
    MAD("Moroccan Dirham", "د.م.", 2),
    
    // Other tourism destinations
    AUD("Australian Dollar", "A$", 2),
    CAD("Canadian Dollar", "C$", 2),
    CHF("Swiss Franc", "CHF", 2),
    JPY("Japanese Yen", "¥", 0),
    CNY("Chinese Yuan", "¥", 2),
    INR("Indian Rupee", "₹", 2),
    THB("Thai Baht", "฿", 2),
    
    // Regional currencies
    XAF("Central African CFA Franc", "FCFA", 0),
    XOF("West African CFA Franc", "FCFA", 0);

    private final String displayName;
    private final String symbol;
    private final int decimalPlaces;

    Currency(String displayName, String symbol, int decimalPlaces) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.decimalPlaces = decimalPlaces;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getDecimalPlaces() {
        return decimalPlaces;
    }

    /**
     * Get the currency code (same as enum name)
     */
    public String getCode() {
        return this.name();
    }

    /**
     * Format an amount with currency symbol
     */
    public String format(java.math.BigDecimal amount) {
        if (amount == null) {
            return symbol + "0";
        }
        
        if (decimalPlaces == 0) {
            return symbol + amount.setScale(0, java.math.RoundingMode.HALF_UP).toString();
        } else {
            return symbol + amount.setScale(decimalPlaces, java.math.RoundingMode.HALF_UP).toString();
        }
    }

    /**
     * Check if currency supports decimal places
     */
    public boolean hasDecimals() {
        return decimalPlaces > 0;
    }

    /**
     * Get default currencies for different regions
     */
    public static Currency[] getAfricanCurrencies() {
        return new Currency[]{ZAR, KES, TZS, UGX, RWF, ETB, GHS, NGN, EGP, MAD, XAF, XOF};
    }

    public static Currency[] getMajorCurrencies() {
        return new Currency[]{USD, EUR, GBP, ZAR, AUD, CAD, CHF, JPY};
    }

    /**
     * Get currency by code (case-insensitive)
     */
    public static Currency fromCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return null;
        }
        
        try {
            return Currency.valueOf(code.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Check if currency code is valid
     */
    public static boolean isValidCode(String code) {
        return fromCode(code) != null;
    }
}