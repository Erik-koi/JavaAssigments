package com.example.javafxproject.dao;

import com.example.javafxproject.datasource.JpaEntityManagerFactory;
import com.example.javafxproject.entity.Currency;
import com.example.javafxproject.entity.ExchangeTransaction;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;

public class TransactionDao {
    public Long save(ExchangeTransaction transaction) {
        EntityManager entityManager = JpaEntityManagerFactory.getInstance().createEntityManager();
        EntityTransaction databaseTransaction = entityManager.getTransaction();
        try {
            databaseTransaction.begin();
            Currency source = entityManager.getReference(
                    Currency.class, transaction.getSourceCurrency().getCode());
            Currency target = entityManager.getReference(
                    Currency.class, transaction.getTargetCurrency().getCode());
            ExchangeTransaction record = new ExchangeTransaction(
                    transaction.getSourceAmount(),
                    transaction.getTargetAmount(),
                    source,
                    target);
            entityManager.persist(record);
            databaseTransaction.commit();
            return record.getTransactionId();
        } catch (PersistenceException exception) {
            if (databaseTransaction.isActive()) {
                databaseTransaction.rollback();
            }
            throw new TransactionDaoException("Could not save this exchange transaction.", exception);
        } finally {
            entityManager.close();
        }
    }

    public static class TransactionDaoException extends RuntimeException {
        public TransactionDaoException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
