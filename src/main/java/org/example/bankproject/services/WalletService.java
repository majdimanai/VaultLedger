package org.example.bankproject.services;

import org.example.bankproject.dto.DepositRequest;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.dto.TransferRequest;
import org.example.bankproject.dto.WalletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WalletService {
    WalletResponse getMyWallet(String email);
    WalletResponse deposit(String email, DepositRequest depositRequest);
    TransactionResponse transaction(String email, TransferRequest transferRequest);
    Page<TransactionResponse> getTransactionHistory(String email, Pageable pageable);
}
