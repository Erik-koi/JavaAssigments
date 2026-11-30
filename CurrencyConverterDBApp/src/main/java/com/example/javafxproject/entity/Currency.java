package com.example.javafxproject.entity;

import java.math.BigDecimal;
import java.util.Objects;

public record Currency(String code, String name, BigDecimal usdPerUnit) {
    public Currency {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(usdPerUnit, "usdPerUnit");
        if (code.isBlank() || name.isBlank() || usdPerUnit.signum() <= 0) {
            throw new IllegalArgumentException("Currency details must be valid and the USD rate must be positive.");
        }
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
