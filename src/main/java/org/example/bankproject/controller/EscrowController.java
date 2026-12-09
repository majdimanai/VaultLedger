package org.example.bankproject.controller;

import jakarta.persistence.PostRemove;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.EscrowRequest;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.services.EscrowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/escrow")
public class EscrowController {
private final EscrowService escrowService;

@PostMapping("/hold")
    public ResponseEntity<TransactionResponse> holdfunds(Authentication authentication,
@Valid @RequestBody EscrowRequest escrowRequest){
return ResponseEntity.ok(escrowService.holdFunds(authentication.getName(),escrowRequest));
}

@PostMapping("/{transactionId}/release")
    public ResponseEntity<TransactionResponse> releaseFunds(Authentication authentication,
@PathVariable Long transactionId){
    return ResponseEntity.ok(escrowService.releaseFunds(authentication.getName(),transactionId));
}

@PostMapping("/{transactionId}/cancel")
    public ResponseEntity<TransactionResponse> cancelEscow(
            Authentication authentication,
            @PathVariable Long transactionId
){
    return ResponseEntity.ok(escrowService.cancelEscrow(authentication.getName(),transactionId));
}


}
