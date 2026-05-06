package com.leads.bank.service;

import com.leads.bank.transaction.Transaction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service for processing ledger transactions using Stream API.
 * Day 1: Modern Java & Stream Processing focus.
 */
@Service
public class TransactionService {

    /**
     * Calculates the total sum of transaction amounts.
     * Handles null lists and null amounts gracefully using Optional and Stream API.
     */
    public BigDecimal sumTransactions(List<Transaction> transactions) {
        return Optional.ofNullable(transactions)
            .stream()
            .flatMap(List::stream)
            .map(Transaction::amount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Filters transactions by account ID using Stream API.
     * Returns an empty list if input is null.
     */
    public List<Transaction> findByAccountId(List<Transaction> transactions, String accountId) {
        return Optional.ofNullable(transactions)
            .stream()
            .flatMap(List::stream)
            .filter(tx -> tx.accountId() != null && tx.accountId().equals(accountId))
            .toList();
    }

    /**
     * Filters transactions by type (e.g., CREDIT, DEBIT).
     */
    public List<Transaction> findByType(List<Transaction> transactions, String type) {
        return Optional.ofNullable(transactions)
            .stream()
            .flatMap(List::stream)
            .filter(tx -> tx.type() != null && tx.type().equalsIgnoreCase(type))
            .toList();
    }

    /**
     * Calculates the sum for a specific account ID.
     */
    public BigDecimal sumByAccountId(List<Transaction> transactions, String accountId) {
        return findByAccountId(transactions, accountId).stream()
            .map(Transaction::amount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculates the sum for a specific transaction type.
     */
    public BigDecimal sumByType(List<Transaction> transactions, String type) {
        return findByType(transactions, type).stream()
            .map(Transaction::amount)
            .filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Returns the transaction with the highest amount.
     * Uses Optional to handle empty lists safely.
     */
    public Optional<Transaction> findMaxTransaction(List<Transaction> transactions) {
        return Optional.ofNullable(transactions)
            .stream()
            .flatMap(List::stream)
            .filter(tx -> tx.amount() != null)
            .max(java.util.Comparator.comparing(Transaction::amount));
    }

    /**
     * Returns the transaction with the lowest amount.
     */
    public Optional<Transaction> findMinTransaction(List<Transaction> transactions) {
        return Optional.ofNullable(transactions)
            .stream()
            .flatMap(List::stream)
            .filter(tx -> tx.amount() != null)
            .min(java.util.Comparator.comparing(Transaction::amount));
    }
}
