package org.example.bankproject.dto;

import org.example.bankproject.enums.Currency;

public record WalletResponse(

        Long walletId,
        String ownerEmail,
        long balance,
        Currency currency
) {
}
