package org.example.bankproject.controller;

import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.dto.WalletResponse;
import org.example.bankproject.entities.Ledger_transaction;
import org.example.bankproject.repositories.Ledger_transactionRespository;
import org.example.bankproject.repositories.WalletRepository;
import org.example.bankproject.services.WalletService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
public class AdminController {
    private final Ledger_transactionRespository ledgerTransactionRespository;
    private final WalletService walletService;
    @GetMapping("/transactions")
   @Transactional(readOnly = true)
    public ResponseEntity<Page<TransactionResponse>> getAllSystemTransactions(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<TransactionResponse> page = ledgerTransactionRespository.findAll(pageable)
                .map(this::mapToAuditResponse);
        return ResponseEntity.ok(page);
    }
    @GetMapping("/users/{email}/wallet")
    public ResponseEntity<WalletResponse> inspectUserWallet(@PathVariable String email) {
        return ResponseEntity.ok(walletService.getMyWallet(email));
    }

    private TransactionResponse mapToAuditResponse(Ledger_transaction tx) {
        String source = tx.getSourceWallet() != null
                ? tx.getSourceWallet().getUser().getEmail()
                : "EXTERNAL_SYSTEM";
        String target = tx.getTargetWallet() != null
                ? tx.getTargetWallet().getUser().getEmail()
                : "EXTERNAL_SYSTEM";

        return new TransactionResponse(
                tx.getId(),
                tx.getType().name(),
                "AUDIT",
                tx.getAmmount(),
                source + " -> " + target,
                tx.getDescription(),
                tx.getCreatedAt()
        );
    }
}
