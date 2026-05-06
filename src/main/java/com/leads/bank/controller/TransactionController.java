package com.leads.bank.controller;

import com.leads.bank.service.TransactionService;
import com.leads.bank.transaction.Transaction;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for transaction operations.
 * Day 1: Standardized REST endpoints.
 */
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/sum")
    public ResponseEntity<BigDecimal> sumTransactions(@RequestBody List<Transaction> transactions) {
        return ResponseEntity.ok(transactionService.sumTransactions(transactions));
    }

    @PostMapping("/filter/account")
    public ResponseEntity<List<Transaction>> findByAccountId(
            @RequestBody List<Transaction> transactions,
            @RequestParam String accountId) {
        return ResponseEntity.ok(transactionService.findByAccountId(transactions, accountId));
    }

    @PostMapping("/filter/type")
    public ResponseEntity<List<Transaction>> findByType(
            @RequestBody List<Transaction> transactions,
            @RequestParam String type) {
        return ResponseEntity.ok(transactionService.findByType(transactions, type));
    }

    @PostMapping("/sum/account")
    public ResponseEntity<BigDecimal> sumByAccountId(
            @RequestBody List<Transaction> transactions,
            @RequestParam String accountId) {
        return ResponseEntity.ok(transactionService.sumByAccountId(transactions, accountId));
    }

    @PostMapping("/sum/type")
    public ResponseEntity<BigDecimal> sumByType(
            @RequestBody List<Transaction> transactions,
            @RequestParam String type) {
        return ResponseEntity.ok(transactionService.sumByType(transactions, type));
    }

    @PostMapping("/max")
    public ResponseEntity<Transaction> findMaxTransaction(@RequestBody List<Transaction> transactions) {
        Optional<Transaction> max = transactionService.findMaxTransaction(transactions);
        return max.map(ResponseEntity::ok)
                  .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/min")
    public ResponseEntity<Transaction> findMinTransaction(@RequestBody List<Transaction> transactions) {
        Optional<Transaction> min = transactionService.findMinTransaction(transactions);
        return min.map(ResponseEntity::ok)
                  .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/validate")
    public ResponseEntity<String> validateTransaction(@Valid @RequestBody Transaction transaction) {
        return ResponseEntity.ok("Transaction is valid: " + transaction.transactionId());
    }
}
