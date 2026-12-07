package org.example.bankproject.dto;


import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String type,           // DEPOSIT ou TRANSFER
        String direction,      // IN (reçu) ou OUT (envoyé)
        double amount,
        String counterparty,   // Email mta3 l'autre personne (walla "EXTERNAL_DEPOSIT")
        String description,
        LocalDateTime createdAt
) {
}
