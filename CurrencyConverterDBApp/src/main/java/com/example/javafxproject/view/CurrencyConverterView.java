package com.example.javafxproject.view;

import com.example.javafxproject.controller.CurrencyController;
import com.example.javafxproject.dao.CurrencyDao;
import com.example.javafxproject.entity.Currency;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.util.regex.Pattern;

public class CurrencyConverterView extends Application {
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("\\d*(\\.\\d*)?");

    private final TextField amountField = new TextField();
    private final TextField resultField = new TextField();
    private final ComboBox<Currency> sourceCurrency = new ComboBox<>();
    private final ComboBox<Currency> targetCurrency = new ComboBox<>();
    private final Label statusLabel = new Label();
    private final Button convertButton = new Button("Convert");
    private CurrencyController controller;

    @Override
    public void start(Stage stage) {
        controller = new CurrencyController(new CurrencyDao(), this);

        Label title = new Label("Currency Converter");
        title.getStyleClass().add("title");
        Label instructions = new Label(
                "Enter an amount, choose the currencies, then select Convert. Rates are stored against USD.");
        instructions.getStyleClass().add("instructions");
        instructions.setWrapText(true);

        amountField.setPromptText("e.g. 25.50");
        amountField.setTextFormatter(new TextFormatter<String>(change ->
                AMOUNT_PATTERN.matcher(change.getControlNewText()).matches() ? change : null));
        resultField.setEditable(false);
        resultField.setPromptText("Converted amount");
        sourceCurrency.setMaxWidth(Double.MAX_VALUE);
        targetCurrency.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(8);
        form.add(new Label("Amount to convert"), 0, 0);
        form.add(new Label("Converted amount"), 1, 0);
        form.add(amountField, 0, 1);
        form.add(resultField, 1, 1);
        form.add(new Label("From currency"), 0, 2);
        form.add(new Label("To currency"), 1, 2);
        form.add(sourceCurrency, 0, 3);
        form.add(targetCurrency, 1, 3);

        convertButton.getStyleClass().add("convert-button");
        convertButton.setDefaultButton(true);
        convertButton.setDisable(true);
        convertButton.setOnAction(event -> controller.handleConvert());

        statusLabel.getStyleClass().add("status");
        VBox root = new VBox(16, title, instructions, form, convertButton, statusLabel);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(28));
        root.getStyleClass().add("root");

        Scene scene = new Scene(root, 560, 360);
        var stylesheet = getClass().getResource("/com/example/javafxproject/currency-converter.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }

        stage.setTitle("Currency Converter");
        stage.setMinWidth(500);
        stage.setMinHeight(330);
        stage.setScene(scene);
        stage.show();

        controller.loadCurrencies();
    }

    public String getAmountInput() {
        return amountField.getText();
    }

    public Currency getSourceCurrency() {
        return sourceCurrency.getValue();
    }

    public Currency getTargetCurrency() {
        return targetCurrency.getValue();
    }

    public void setCurrencies(List<Currency> currencies) {
        sourceCurrency.getItems().setAll(currencies);
        targetCurrency.getItems().setAll(currencies);
        if (!currencies.isEmpty()) {
            sourceCurrency.setValue(currencies.get(0));
            targetCurrency.setValue(currencies.size() > 1 ? currencies.get(1) : currencies.get(0));
            convertButton.setDisable(false);
        } else {
            sourceCurrency.setValue(null);
            targetCurrency.setValue(null);
            convertButton.setDisable(true);
        }
    }

    public void showResult(String result) {
        resultField.setText(result);
        statusLabel.setText("");
        statusLabel.getStyleClass().remove("error");
    }

    public void showReady() {
        statusLabel.setText("");
        statusLabel.getStyleClass().remove("error");
    }

    public void showError(String message) {
        resultField.clear();
        statusLabel.setText(message);
        if (!statusLabel.getStyleClass().contains("error")) {
            statusLabel.getStyleClass().add("error");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
