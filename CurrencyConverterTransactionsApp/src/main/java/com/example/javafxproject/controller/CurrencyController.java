package com.example.javafxproject.controller;

import com.example.javafxproject.dao.CurrencyDao;
import com.example.javafxproject.dao.CurrencyDao.CurrencyDaoException;
import com.example.javafxproject.dao.TransactionDao;
import com.example.javafxproject.dao.TransactionDao.TransactionDaoException;
import com.example.javafxproject.datasource.DatabaseSchemaInitializer;
import com.example.javafxproject.entity.Currency;
import com.example.javafxproject.entity.ExchangeTransaction;
import com.example.javafxproject.view.CurrencyConverterView;
import jakarta.persistence.PersistenceException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CurrencyController {
    private static final Logger LOGGER = Logger.getLogger(CurrencyController.class.getName());

    private final CurrencyDao currencyDao;
    private final TransactionDao transactionDao;
    private final CurrencyConverterView view;

    public CurrencyController(CurrencyDao currencyDao, TransactionDao transactionDao, CurrencyConverterView view) {
        this.currencyDao = currencyDao;
        this.transactionDao = transactionDao;
        this.view = view;
    }

    public void loadCurrencies() {
        try {
            DatabaseSchemaInitializer.initializeIfNeeded();
            List<Currency> currencies = currencyDao.findAll();
            view.setCurrencies(currencies);
            if (currencies.isEmpty()) {
                view.showError("There are no currencies in the database yet.");
            } else {
                view.clearError();
            }
        } catch (CurrencyDaoException | PersistenceException | IllegalStateException | SQLException exception) {
            LOGGER.log(Level.SEVERE, "Could not load currencies using JPA.", exception);
            view.setCurrencies(List.of());
            view.showError("Cannot load currencies from the database. Check MariaDB and DB settings.");
        }
    }

    public Optional<String> addCurrency(Currency currency) {
        try {
            currencyDao.insert(currency);
            return Optional.empty();
        } catch (CurrencyDaoException | PersistenceException | IllegalStateException exception) {
            LOGGER.log(Level.SEVERE, "Could not insert currency using JPA.", exception);
            return Optional.of(exception.getMessage());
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

            BigDecimal result = amount.multiply(from.getUsdPerUnit())
                    .divide(to.getUsdPerUnit(), 10, RoundingMode.HALF_UP);
            BigDecimal storedResult = result.setScale(8, RoundingMode.HALF_UP);
            transactionDao.save(new ExchangeTransaction(amount, storedResult, from, to));
            view.showResult(result.setScale(2, RoundingMode.HALF_UP).toPlainString());
        } catch (NumberFormatException exception) {
            view.showError("Enter a valid amount, for example 12.50.");
        } catch (ArithmeticException exception) {
            view.showError("The conversion could not be calculated.");
        } catch (TransactionDaoException | PersistenceException | IllegalStateException exception) {
            LOGGER.log(Level.SEVERE, "Could not store the currency exchange transaction.", exception);
            view.showError("The conversion could not be saved to the database. Please try again.");
        }
    }
}
