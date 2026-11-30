package com.example.javafxproject.controller;

import com.example.javafxproject.dao.CurrencyDao;
import com.example.javafxproject.entity.Currency;
import com.example.javafxproject.view.CurrencyConverterView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CurrencyController {
    private static final Logger LOGGER = Logger.getLogger(CurrencyController.class.getName());

    private final CurrencyDao currencyDao;
    private final CurrencyConverterView view;

    public CurrencyController(CurrencyDao currencyDao, CurrencyConverterView view) {
        this.currencyDao = currencyDao;
        this.view = view;
    }

    public void loadCurrencies() {
        try {
            List<Currency> currencies = currencyDao.findAll();
            if (currencies.isEmpty()) {
                view.setCurrencies(List.of());
                view.showError("No currencies are available in the database.");
                return;
            }
            view.setCurrencies(currencies);
            view.showReady();
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load currencies from the database.", exception);
            view.setCurrencies(List.of());
            view.showError("Cannot connect to the currency database. Check MariaDB and DB settings.");
        }
    }

    public void handleConvert() {
        String amountText = view.getAmountInput().trim();
        if (amountText.isEmpty()) {
            view.showError("Enter an amount to convert.");
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountText);
            if (amount.signum() < 0) {
                view.showError("Amount must be zero or greater.");
                return;
            }

            Currency from = view.getSourceCurrency();
            Currency to = view.getTargetCurrency();
            if (from == null || to == null) {
                view.showError("Select both currencies.");
                return;
            }

            BigDecimal fromRate = BigDecimal.valueOf(currencyDao.getExchangeRate(from.code()));
            BigDecimal toRate = BigDecimal.valueOf(currencyDao.getExchangeRate(to.code()));
            BigDecimal result = amount.multiply(fromRate)
                    .divide(toRate, 10, RoundingMode.HALF_UP);
            view.showResult(result.setScale(2, RoundingMode.HALF_UP).toPlainString());
        } catch (NumberFormatException exception) {
            view.showError("Enter a valid amount, for example 12.50.");
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not retrieve exchange rates from the database.", exception);
            view.showError("Cannot retrieve exchange rates. Check the database connection and try again.");
        }
    }
}
