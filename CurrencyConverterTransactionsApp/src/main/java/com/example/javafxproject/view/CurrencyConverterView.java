package com.example.javafxproject.view;

import com.example.javafxproject.controller.CurrencyController;
import com.example.javafxproject.dao.CurrencyDao;
import com.example.javafxproject.dao.TransactionDao;
import com.example.javafxproject.datasource.JpaEntityManagerFactory;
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
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class CurrencyConverterView extends Application {
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("\\d*(\\.\\d{0,8})?");
    private static final Pattern RATE_PATTERN = Pattern.compile("\\d*(\\.\\d{0,8})?");

    private final TextField amountField = new TextField();
    private final TextField resultField = new TextField();
    private final ComboBox<Currency> sourceCurrency = new ComboBox<>();
    private final ComboBox<Currency> targetCurrency = new ComboBox<>();
    private final Label statusLabel = new Label();
    private final Button convertButton = new Button("Convert");
    private CurrencyController controller;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        controller = new CurrencyController(new CurrencyDao(), new TransactionDao(), this);

        Label title = new Label("Currency Converter");
        title.getStyleClass().add("title");
        Label instructions = new Label(
                "Choose currencies retrieved from the database, then select Convert.");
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

        Button addCurrencyButton = new Button("Add currency");
        addCurrencyButton.setOnAction(event -> openAddCurrencyWindow());

        statusLabel.getStyleClass().add("status");
        VBox root = new VBox(16, title, instructions, form, convertButton, addCurrencyButton, statusLabel);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(28));
        root.getStyleClass().add("root");

        Scene scene = new Scene(root, 560, 400);
        addStylesheet(scene);
        stage.setTitle("Currency Converter");
        stage.setMinWidth(500);
        stage.setMinHeight(360);
        stage.setScene(scene);
        stage.show();

        controller.loadCurrencies();
    }

    private void openAddCurrencyWindow() {
        Stage newStage = new Stage();
        newStage.initOwner(primaryStage);
        newStage.initModality(Modality.WINDOW_MODAL);
        newStage.setTitle("Add Currency");

        TextField codeField = new TextField();
        codeField.setPromptText("e.g. EUR");
        codeField.setTextFormatter(new TextFormatter<String>(change -> {
            String newText = change.getControlNewText().toUpperCase(Locale.ROOT);
            return newText.length() <= 3 && newText.matches("[A-Z]*") ? change : null;
        }));

        TextField nameField = new TextField();
        nameField.setPromptText("Currency name");
        TextField rateField = new TextField();
        rateField.setPromptText("USD per unit, e.g. 1.08000000");
        rateField.setTextFormatter(new TextFormatter<String>(change ->
                RATE_PATTERN.matcher(change.getControlNewText()).matches() ? change : null));
        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("status");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.add(new Label("Code"), 0, 0);
        form.add(codeField, 1, 0);
        form.add(new Label("Name"), 0, 1);
        form.add(nameField, 1, 1);
        form.add(new Label("Rate (USD)"), 0, 2);
        form.add(rateField, 1, 2);

        Button saveButton = new Button("Save currency");
        saveButton.getStyleClass().add("convert-button");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(event -> {
            try {
                String code = codeField.getText().trim().toUpperCase(Locale.ROOT);
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("Enter the currency name.");
                }
                Currency currency = new Currency(code, name, new BigDecimal(rateField.getText().trim()));
                var error = controller.addCurrency(currency);
                if (error.isPresent()) {
                    showDialogError(errorLabel, error.get());
                    return;
                }
                newStage.close();
            } catch (IllegalArgumentException exception) {
                showDialogError(errorLabel, exception.getMessage());
            }
        });

        VBox content = new VBox(14, form, saveButton, errorLabel);
        content.setPadding(new Insets(24));
        content.setAlignment(Pos.CENTER_LEFT);
        content.getStyleClass().add("root");
        Scene scene = new Scene(content, 430, 250);
        addStylesheet(scene);
        newStage.setScene(scene);
        newStage.showAndWait();

        controller.loadCurrencies();
    }

    private void showDialogError(Label label, String message) {
        label.setText(message);
        if (!label.getStyleClass().contains("error")) {
            label.getStyleClass().add("error");
        }
    }

    private void addStylesheet(Scene scene) {
        var stylesheet = getClass().getResource("/com/example/javafxproject/currency-converter.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }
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
        clearError();
    }

    public void clearError() {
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

    @Override
    public void stop() {
        JpaEntityManagerFactory.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
