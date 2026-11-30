package com.example.javafxproject.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "currencies")
public class Currency {
    @Id
    @Column(name = "code", length = 3, nullable = false)
    private String code;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "usd_per_unit", precision = 14, scale = 8, nullable = false)
    private BigDecimal usdPerUnit;

    protected Currency() {
    }

    public Currency(String code, String name, BigDecimal usdPerUnit) {
        this.code = Objects.requireNonNull(code, "code");
        this.name = Objects.requireNonNull(name, "name");
        this.usdPerUnit = Objects.requireNonNull(usdPerUnit, "usdPerUnit");
        if (!code.matches("[A-Z]{3}") || name.isBlank() || name.length() > 100
                || usdPerUnit.signum() <= 0 || usdPerUnit.precision() > 14
                || usdPerUnit.scale() > 8) {
            throw new IllegalArgumentException("Enter a 3-letter currency code, a name, and a positive rate (max 8 decimals).");
        }
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUsdPerUnit() {
        return usdPerUnit;
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
