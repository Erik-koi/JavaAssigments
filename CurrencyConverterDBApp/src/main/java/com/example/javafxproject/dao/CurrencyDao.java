package com.example.javafxproject.dao;

import com.example.javafxproject.datasource.MariaDbConnection;
import com.example.javafxproject.entity.Currency;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CurrencyDao {
    public List<Currency> findAll() throws SQLException {
        String sql = "SELECT code, name, usd_per_unit FROM currencies ORDER BY code";
        List<Currency> currencies = new ArrayList<>();

        try (Connection connection = MariaDbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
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

    public double getExchangeRate(String abbreviation) throws SQLException {
        String sql = "SELECT usd_per_unit FROM currencies WHERE code = ?";

        try (Connection connection = MariaDbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, abbreviation);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("No exchange rate found for currency " + abbreviation + ".");
                }
                return resultSet.getDouble("usd_per_unit");
            }
        }
    }
}
