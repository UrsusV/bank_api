package com.leads.bank.service;

import com.leads.bank.transaction.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TransactionService Tests - Day 1 Stream API & Optional")
class TransactionServiceTest {

    private TransactionService transactionService;

    private Transaction tx1;
    private Transaction tx2;
    private Transaction tx3;
    private Transaction tx4;
    private Transaction txNullAmount;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService();

        tx1 = new Transaction("TX-001", "ACC-101", new BigDecimal("100.00"), Instant.now(), "CREDIT", "Salary");
        tx2 = new Transaction("TX-002", "ACC-101", new BigDecimal("50.00"), Instant.now(), "DEBIT", "Groceries");
        tx3 = new Transaction("TX-003", "ACC-102", new BigDecimal("200.00"), Instant.now(), "CREDIT", "Refund");
        tx4 = new Transaction("TX-004", "ACC-101", new BigDecimal("25.00"), Instant.now(), "DEBIT", "Coffee");
        txNullAmount = new Transaction("TX-005", "ACC-103", null, Instant.now(), "CREDIT", "Error tx");
    }

    @Test
    @DisplayName("Should sum all transaction amounts correctly")
    void shouldSumTransactions() {
        List<Transaction> transactions = List.of(tx1, tx2, tx3, tx4);

        BigDecimal result = transactionService.sumTransactions(transactions);

        assertEquals(new BigDecimal("375.00"), result);
    }

    @Test
    @DisplayName("Should return ZERO for null list")
    void shouldReturnZeroForNullList() {
        BigDecimal result = transactionService.sumTransactions(null);

        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    @DisplayName("Should handle null amounts gracefully")
    void shouldHandleNullAmounts() {
        List<Transaction> transactions = List.of(tx1, txNullAmount);

        BigDecimal result = transactionService.sumTransactions(transactions);

        assertEquals(new BigDecimal("100.00"), result);
    }

    @Test
    @DisplayName("Should filter transactions by account ID")
    void shouldFilterByAccountId() {
        List<Transaction> transactions = List.of(tx1, tx2, tx3, tx4);

        List<Transaction> result = transactionService.findByAccountId(transactions, "ACC-101");

        assertEquals(3, result.size());
        assertTrue(result.stream().allMatch(tx -> tx.accountId().equals("ACC-101")));
    }

    @Test
    @DisplayName("Should return empty list for null input when filtering by account")
    void shouldReturnEmptyListForNullInput() {
        List<Transaction> result = transactionService.findByAccountId(null, "ACC-101");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should filter transactions by type")
    void shouldFilterByType() {
        List<Transaction> transactions = List.of(tx1, tx2, tx3, tx4);

        List<Transaction> credits = transactionService.findByType(transactions, "CREDIT");
        List<Transaction> debits = transactionService.findByType(transactions, "DEBIT");

        assertEquals(2, credits.size());
        assertEquals(2, debits.size());
    }

    @Test
    @DisplayName("Should sum by account ID")
    void shouldSumByAccountId() {
        List<Transaction> transactions = List.of(tx1, tx2, tx3, tx4);

        BigDecimal result = transactionService.sumByAccountId(transactions, "ACC-101");

        assertEquals(new BigDecimal("175.00"), result);
    }

    @Test
    @DisplayName("Should sum by transaction type")
    void shouldSumByType() {
        List<Transaction> transactions = List.of(tx1, tx2, tx3, tx4);

        BigDecimal creditSum = transactionService.sumByType(transactions, "CREDIT");
        BigDecimal debitSum = transactionService.sumByType(transactions, "DEBIT");

        assertEquals(new BigDecimal("300.00"), creditSum);
        assertEquals(new BigDecimal("75.00"), debitSum);
    }

    @Test
    @DisplayName("Should find max transaction using Optional")
    void shouldFindMaxTransaction() {
        List<Transaction> transactions = List.of(tx1, tx2, tx3, tx4);

        Optional<Transaction> result = transactionService.findMaxTransaction(transactions);

        assertTrue(result.isPresent());
        assertEquals("TX-003", result.get().transactionId());
        assertEquals(new BigDecimal("200.00"), result.get().amount());
    }

    @Test
    @DisplayName("Should return empty Optional for empty list")
    void shouldReturnEmptyOptionalForEmptyList() {
        Optional<Transaction> result = transactionService.findMaxTransaction(Collections.emptyList());

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should return empty Optional for null list")
    void shouldReturnEmptyOptionalForNullList() {
        Optional<Transaction> result = transactionService.findMaxTransaction(null);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find min transaction using Optional")
    void shouldFindMinTransaction() {
        List<Transaction> transactions = List.of(tx1, tx2, tx3, tx4);

        Optional<Transaction> result = transactionService.findMinTransaction(transactions);

        assertTrue(result.isPresent());
        assertEquals("TX-004", result.get().transactionId());
        assertEquals(new BigDecimal("25.00"), result.get().amount());
    }

    @Test
    @DisplayName("Should process thousands of transactions without side effects")
    void shouldProcessLargeVolumeWithoutSideEffects() {
        List<Transaction> largeList = java.util.stream.IntStream.range(0, 10_000)
            .mapToObj(i -> new Transaction(
                "TX-" + i,
                "ACC-" + (i % 100),
                new BigDecimal("10.00"),
                Instant.now(),
                i % 2 == 0 ? "CREDIT" : "DEBIT",
                "Bulk tx"
            ))
            .toList();

        BigDecimal sum = transactionService.sumTransactions(largeList);

        assertEquals(new BigDecimal("100000.00"), sum);
    }
}
