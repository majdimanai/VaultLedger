package org.example.bankproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.DepositRequest;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.dto.TransferRequest;
import org.example.bankproject.dto.WalletResponse;
import org.example.bankproject.services.WalletService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/wallets")
public class WalletController {
    private final WalletService walletService;
    @GetMapping("/me")
    public ResponseEntity<WalletResponse> getmyWallet(Authentication authentication){
        return ResponseEntity.ok(walletService.getMyWallet(authentication.getName()));
    }
    @PostMapping("/deposit")
    public ResponseEntity<WalletResponse> desposit(Authentication authentication, @Valid @RequestBody DepositRequest depositRequest){
return ResponseEntity.ok(walletService.deposit(authentication.getName(),depositRequest));

    }
    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request
    ) {
        return ResponseEntity.ok(walletService.transaction(authentication.getName(), request));
    }

    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionResponse>> getTransactionHistory(
            Authentication authentication,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(walletService.getTransactionHistory(authentication.getName(), pageable));
    }
}
