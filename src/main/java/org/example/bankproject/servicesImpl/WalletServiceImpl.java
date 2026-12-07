package org.example.bankproject.servicesImpl;

import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.DepositRequest;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.dto.TransferRequest;
import org.example.bankproject.dto.WalletResponse;
import org.example.bankproject.services.WalletService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor

public class WalletServiceImpl implements WalletService {
    @Override
    public WalletResponse getMyWallet(String email) {
        return null;
    }

    @Override
    public WalletResponse deposit(String email, DepositRequest depositRequest) {
        return null;
    }

    @Override
    public WalletResponse transaction(String email, TransferRequest transferRequest) {
        return null;
    }

    @Override
    public Page<TransactionResponse> getTransactionHistory(String email, Pageable pageable) {
        return null;
    }
}
