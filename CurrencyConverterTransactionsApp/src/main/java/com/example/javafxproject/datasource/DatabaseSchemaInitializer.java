package com.example.javafxproject.datasource;

import com.example.javafxproject.entity.Currency;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class DatabaseSchemaInitializer {
    private static final String DEFAULT_URL =
            "jdbc:mariadb://localhost:3306/currency_converter_transactions";
    private static final String DEFAULT_USER = "appuser";
    private static final Set<String> REQUIRED_TABLES = Set.of("currencies", "exchange_transactions");

    private DatabaseSchemaInitializer() {
    }

    public static synchronized void initializeIfNeeded() throws SQLException {
        Map<String, Object> properties = connectionProperties();
        String url = (String) properties.get("jakarta.persistence.jdbc.url");
        String user = (String) properties.get("jakarta.persistence.jdbc.user");
        String password = (String) properties.get("jakarta.persistence.jdbc.password");

        List<Currency> existingCurrencies;
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            Set<String> tables = getTableNames(connection);
            if (tables.containsAll(REQUIRED_TABLES)) {
                return;
            }
            existingCurrencies = tables.contains("currencies")
                    ? readCurrencies(connection)
                    : defaultCurrencies();
            if (existingCurrencies.isEmpty()) {
                existingCurrencies = defaultCurrencies();
            }
        }

        try (EntityManagerFactory schemaFactory =
                     Persistence.createEntityManagerFactory("currencySchemaPU", properties)) {
            // The drop-and-create persistence unit is only used when the schema is missing.
        }

        EntityManager entityManager = JpaEntityManagerFactory.getInstance().createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            for (Currency currency : existingCurrencies) {
                entityManager.persist(currency);
            }
            transaction.commit();
        } catch (RuntimeException exception) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw exception;
        } finally {
            entityManager.close();
        }
    }

    private static Map<String, Object> connectionProperties() {
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Set the DB_PASSWORD environment variable for the appuser database account.");
        }
        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.password", password);
        properties.put("jakarta.persistence.jdbc.url", environmentOrDefault("DB_URL", DEFAULT_URL));
        properties.put("jakarta.persistence.jdbc.user", environmentOrDefault("DB_USER", DEFAULT_USER));
        return properties;
    }

    private static Set<String> getTableNames(Connection connection) throws SQLException {
        Set<String> tables = new java.util.HashSet<>();
        try (ResultSet resultSet = connection.getMetaData()
                .getTables(connection.getCatalog(), null, "%", new String[]{"TABLE"})) {
            while (resultSet.next()) {
                tables.add(resultSet.getString("TABLE_NAME").toLowerCase(Locale.ROOT));
            }
        }
        return tables;
    }

    private static List<Currency> readCurrencies(Connection connection) throws SQLException {
        List<Currency> currencies = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT code, name, usd_per_unit FROM currencies ORDER BY code");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                currencies.add(new Currency(
                        resultSet.getString("code"),
                        resultSet.getString("name"),
                        resultSet.getBigDecimal("usd_per_unit")));
            }
        }
        return currencies;
    }

    private static List<Currency> defaultCurrencies() {
        return List.of(
                new Currency("USD", "US Dollar", new BigDecimal("1.00000000")),
                new Currency("EUR", "Euro", new BigDecimal("1.08000000")),
                new Currency("GBP", "British Pound", new BigDecimal("1.27000000")),
                new Currency("JPY", "Japanese Yen", new BigDecimal("0.00670000")),
                new Currency("CAD", "Canadian Dollar", new BigDecimal("0.74000000")),
                new Currency("AUD", "Australian Dollar", new BigDecimal("0.66000000")),
                new Currency("CHF", "Swiss Franc", new BigDecimal("1.12000000")),
                new Currency("CNY", "Chinese Yuan", new BigDecimal("0.14000000")),
                new Currency("MXN", "Mexican Peso", new BigDecimal("0.05800000")));
    }

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
