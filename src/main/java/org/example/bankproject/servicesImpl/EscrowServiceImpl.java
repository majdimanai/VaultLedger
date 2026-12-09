package org.example.bankproject.servicesImpl;

import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.EscrowRequest;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.entities.Ledger_transaction;
import org.example.bankproject.entities.Wallets;
import org.example.bankproject.enums.TransactionStatus;
import org.example.bankproject.enums.TransactionType;
import org.example.bankproject.exception.InsufficientBalanceException;
import org.example.bankproject.exception.ResourceNotFoundException;
import org.example.bankproject.repositories.Ledger_transactionRespository;
import org.example.bankproject.repositories.WalletRepository;
import org.example.bankproject.services.EscrowService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EscrowServiceImpl implements EscrowService {
 private final    WalletRepository walletRepository;
   private final Ledger_transactionRespository ledgerTransactionRespository;
    @Transactional
    @Override
    public TransactionResponse holdFunds(String email, EscrowRequest escrowRequest) {
        if(email.equalsIgnoreCase(escrowRequest.receiverEmail())){
            throw  new IllegalArgumentException("Cannot create an escrow with your own wallet");
}
        Wallets senderwallets=findByEmail(email);
        Wallets reciverwallets=findByEmail(email);
    if(! senderwallets.getCurrency().equals(reciverwallets.getCurrency())){
        throw new IllegalArgumentException("Currency mismatch between wallets");
    }
if(senderwallets.getBalance()<escrowRequest.ammount()){
    throw new InsufficientBalanceException("Insufficient balance to hold escrow funds");
}
senderwallets.setBalance((long)(senderwallets.getBalance()- escrowRequest.ammount()));
walletRepository.save(senderwallets);
        Ledger_transaction legdertx =Ledger_transaction.builder()
                .sourceWallet(senderwallets)
                .targetWallet(reciverwallets)
                .ammount(escrowRequest.ammount())
                .type(TransactionType.ESCROW_HOLD)
                .status(TransactionStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .description(escrowRequest.description()!=null ? escrowRequest.description(): "Escrow Hold")
                .build();
        Ledger_transaction ledgerTransaction=ledgerTransactionRespository.save(legdertx);
        return mapToResponse(ledgerTransaction,senderwallets.getId());


    }


    @Transactional
    @Override
    public TransactionResponse releaseFunds(String email, Long transactionID) {
        Ledger_transaction tx=findPendingEscrow(transactionID);
        if(!tx.getSourceWallet().getUser().getEmail().equalsIgnoreCase(email)){
            throw new AccessDeniedException("Only the escrow sender can release funds");
        }
Wallets reciverwallet=tx.getTargetWallet();
reciverwallet.setBalance((long)(reciverwallet.getBalance()+tx.getAmmount()));
walletRepository.save(reciverwallet);
tx.setType(TransactionType.ESCROW_RELEASE);
tx.setStatus(TransactionStatus.COMPLETED);
Ledger_transaction updated=ledgerTransactionRespository.save(tx);
return mapToResponse(updated,tx.getSourceWallet().getId());


    }







    @Transactional
    @Override
    public TransactionResponse cancelEscrow(String userEmail, Long transactionId) {
     Ledger_transaction tx=findPendingEscrow(transactionId);
     boolean isSender=tx.getSourceWallet().getUser().getEmail().equalsIgnoreCase(userEmail);
     boolean isReciver=tx.getTargetWallet().getUser().getEmail().equalsIgnoreCase(userEmail);
        if (!isSender && !isReciver) {
            throw new AccessDeniedException("You are not authorized to cancel this escrow");
        }
        Wallets senderWallet=tx.getSourceWallet();
        senderWallet.setBalance((long)(senderWallet.getBalance()+tx.getAmmount()));
        walletRepository.save(senderWallet);
        tx.setStatus(TransactionStatus.CANCELED);
        Ledger_transaction ledgerTransaction=ledgerTransactionRespository.save(tx);
        return mapToResponse(ledgerTransaction,senderWallet.getId());
    }
    private TransactionResponse mapToResponse(Ledger_transaction ledgerTransaction, Long id) {
        boolean isOutgoing = ledgerTransaction.getSourceWallet() != null && ledgerTransaction.getSourceWallet().getId().equals(id);
        String direction = isOutgoing ? "OUT" : "IN";
        String counterparty = isOutgoing
                ? ledgerTransaction.getTargetWallet().getUser().getEmail()
                : ledgerTransaction.getSourceWallet().getUser().getEmail();

        return new TransactionResponse(
                ledgerTransaction.getId(),
                ledgerTransaction.getType().name(),
                direction,
                ledgerTransaction.getAmmount(),
                counterparty,
                ledgerTransaction.getDescription(),
                ledgerTransaction.getCreatedAt()
        );
    }

    private Wallets findByEmail(String email) {
        return walletRepository.findByUser_Email(email)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for email: " + email));
    }

    private Ledger_transaction findPendingEscrow(Long transactionID) {
        Ledger_transaction tx = ledgerTransactionRespository.findById(transactionID)
                .orElseThrow(() -> new ResourceNotFoundException("Escrow transaction not found with id: " + transactionID));

        if (tx.getType() != TransactionType.ESCROW_HOLD || tx.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalStateException("Transaction is not an active pending escrow");
        }
        return tx;
    }
}



