package org.example.bankproject.dto;

public record WalletResponse(

        Long walletId,
        String ownerEmail,
        long balance
) {
}
