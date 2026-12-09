package org.example.bankproject.services;

import org.example.bankproject.dto.EscrowRequest;
import org.example.bankproject.dto.TransactionResponse;

public interface EscrowService {
    TransactionResponse holdFunds(String email, EscrowRequest escrowRequest);
    TransactionResponse releaseFunds(String email, Long transactionID);
    TransactionResponse cancelEscrow(String userEmail, Long transactionId);
}
