package com.example.javafxproject.datasource;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public final class JpaEntityManagerFactory {
    private static EntityManagerFactory entityManagerFactory;

    private JpaEntityManagerFactory() {
    }

    public static synchronized EntityManagerFactory getInstance() {
        if (entityManagerFactory == null) {
            String password = System.getenv("DB_PASSWORD");
            if (password == null || password.isBlank()) {
                throw new IllegalStateException("Set the DB_PASSWORD environment variable for the appuser database account.");
            }

            Map<String, Object> properties = new HashMap<>();
            properties.put("jakarta.persistence.jdbc.password", password);
            overrideFromEnvironment(properties, "DB_URL", "jakarta.persistence.jdbc.url");
            overrideFromEnvironment(properties, "DB_USER", "jakarta.persistence.jdbc.user");
            entityManagerFactory = Persistence.createEntityManagerFactory("currencyConverterPU", properties);
        }
        return entityManagerFactory;
    }

    private static void overrideFromEnvironment(Map<String, Object> properties, String environmentName, String propertyName) {
        String value = System.getenv(environmentName);
        if (value != null && !value.isBlank()) {
            properties.put(propertyName, value);
        }
    }

    public static synchronized void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
            entityManagerFactory = null;
        }
    }
}
