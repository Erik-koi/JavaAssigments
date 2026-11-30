package com.example.javafxproject.dao;

import com.example.javafxproject.datasource.JpaEntityManagerFactory;
import com.example.javafxproject.entity.Currency;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;

import java.util.List;

public class CurrencyDao {
    public List<Currency> findAll() {
        EntityManager entityManager = JpaEntityManagerFactory.getInstance().createEntityManager();
        try {
            return entityManager.createQuery(
                    "SELECT currency FROM Currency currency ORDER BY currency.code", Currency.class)
                    .getResultList();
        } catch (PersistenceException exception) {
            throw new CurrencyDaoException("Could not retrieve currencies from the database.", exception);
        } finally {
            entityManager.close();
        }
    }

    public void insert(Currency currency) {
        EntityManager entityManager = JpaEntityManagerFactory.getInstance().createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        try {
            transaction.begin();
            entityManager.persist(currency);
            transaction.commit();
        } catch (PersistenceException exception) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw new CurrencyDaoException("Could not save the currency. Check that the code is unique and the database user has INSERT permission.", exception);
        } finally {
            entityManager.close();
        }
    }

    public static class CurrencyDaoException extends RuntimeException {
        public CurrencyDaoException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
