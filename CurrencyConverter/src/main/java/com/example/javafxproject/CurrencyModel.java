package com.example.javafxproject;

import java.math.BigDecimal;
import java.util.List;

public class CurrencyModel {
    private final List<Currency> currencies = List.of(
            new Currency("USD", "US Dollar", new BigDecimal("1.00")),
            new Currency("EUR", "Euro", new BigDecimal("1.08")),
            new Currency("GBP", "British Pound", new BigDecimal("1.27")),
            new Currency("JPY", "Japanese Yen", new BigDecimal("0.0067")),
            new Currency("CAD", "Canadian Dollar", new BigDecimal("0.74")),
            new Currency("AUD", "Australian Dollar", new BigDecimal("0.66")),
            new Currency("CHF", "Swiss Franc", new BigDecimal("1.12"))
    );

    public List<Currency> getCurrencies() {
        return currencies;
    }
}
