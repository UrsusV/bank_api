package com.leads.bank.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Immutable Transaction record representing a single ledger entry.
 * Used as DTO for API inputs and outputs.
 */
public record Transaction(
    @NotBlank(message = "Transaction ID is required")
    String transactionId,

    @NotBlank(message = "Account ID is required")
    String accountId,

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    BigDecimal amount,

    @NotNull(message = "Timestamp is required")
    Instant timestamp,

    @NotBlank(message = "Type is required")
    String type, // e.g., "CREDIT", "DEBIT"

    String description
) {
}
