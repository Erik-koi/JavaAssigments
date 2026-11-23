package com.example.javafxproject;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CurrencyController {
    private final CurrencyModel model;
    private final CurrencyConverterView view;

    public CurrencyController(CurrencyModel model, CurrencyConverterView view) {
        this.model = model;
        this.view = view;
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

            BigDecimal result = amount.multiply(from.usdPerUnit())
                    .divide(to.usdPerUnit(), 10, RoundingMode.HALF_UP);
            view.showResult(result.setScale(2, RoundingMode.HALF_UP).toPlainString());
        } catch (NumberFormatException exception) {
            view.showError("Enter a valid amount, for example 12.50.");
        } catch (IllegalArgumentException exception) {
            view.showError(exception.getMessage());
        }
    }
}
