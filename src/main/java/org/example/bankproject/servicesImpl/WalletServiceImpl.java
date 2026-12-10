package org.example.bankproject.servicesImpl;


import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.DepositRequest;
import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.dto.TransferRequest;
import org.example.bankproject.dto.WalletResponse;
import org.example.bankproject.entities.Ledger_transaction;
import org.example.bankproject.entities.Wallets;
import org.example.bankproject.enums.TransactionStatus;
import org.example.bankproject.enums.TransactionType;
import org.example.bankproject.exception.InsufficientBalanceException;
import org.example.bankproject.exception.ResourceNotFoundException;
import org.example.bankproject.repositories.Ledger_transactionRespository;
import org.example.bankproject.repositories.WalletRepository;
import org.example.bankproject.services.WalletService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor

public class WalletServiceImpl implements WalletService {
    private final WalletRepository walletRepository;
    private final Ledger_transactionRespository ledgerTransactionRespository;

    @Override
    @Transactional(readOnly=true)
    public WalletResponse getMyWallet(String email) {
        Wallets mywamllet=findByEmail(email);
        return mapTowalletResponse(mywamllet,email);
    }


    @Transactional
    @Override
    public WalletResponse deposit(String email, DepositRequest depositRequest) {
        Wallets wallets =findByEmail(email);
        if (wallets.isFrozen()) {
            throw new IllegalStateException("Wallet is frozen. Contact support.");
        }
        wallets.setBalance((long)(wallets.getBalance()+ depositRequest.ammount()));
        walletRepository.save(wallets);
        Ledger_transaction ex =Ledger_transaction.builder()
                .sourceWallet(null)
                .targetWallet(wallets)
                .ammount(depositRequest.ammount())
                .type(TransactionType.DEPOSIT)
                .status(TransactionStatus.COMPLETED)
                .createdAt(LocalDateTime.now())
                .description("EXTERNAL WALLET DEPOSIT ")
                .build();
        ledgerTransactionRespository.save(ex);
        return mapTowalletResponse(wallets,email);

    }

    @Override
    @Transactional
    public TransactionResponse transaction(String email, TransferRequest transferRequest) {
        if(email.equalsIgnoreCase(transferRequest.receiverEmail()))
            throw new IllegalArgumentException("Cannot transfer funds to your own wallet");
        Wallets senderwallets=findByEmail(email);
        Wallets reciverEmail=walletRepository.findByUser_Email(transferRequest.receiverEmail()).orElseThrow(
                ()->new ResourceNotFoundException("Receiver wallet not found for email: " + transferRequest.receiverEmail())
        );
        if (senderwallets.isFrozen()) {
            throw new IllegalStateException("Sender wallet is frozen. Contact support.");
        }
        if (reciverEmail.isFrozen()) {
            throw new IllegalStateException("Receiver wallet is frozen. Contact support.");
        }
        if (senderwallets.getBalance() < transferRequest.ammount()) {
            throw new InsufficientBalanceException("Insufficient balance in wallet");
        }
        if (!senderwallets.getCurrency().equals(reciverEmail.getCurrency())) {
            throw new IllegalArgumentException("Currency mismatch between wallets");
        }
        senderwallets.setBalance((long) (senderwallets.getBalance()-transferRequest.ammount()));
        reciverEmail.setBalance((long)(reciverEmail.getBalance()+transferRequest.ammount()));
        walletRepository.save(reciverEmail);
        walletRepository.save(senderwallets);

        Ledger_transaction tx=Ledger_transaction.builder()
                .sourceWallet(senderwallets)
                .targetWallet(reciverEmail)
                .ammount(transferRequest.ammount())
                .createdAt(LocalDateTime.now())
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.COMPLETED)
                .description(transferRequest.description()!=null ? transferRequest.description():("P2P Transfer "))
                .build();
        Ledger_transaction savedtx=ledgerTransactionRespository.save(tx);
        return  mapToTransactionResponse(savedtx,senderwallets.getId());
    }



    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(String email, Pageable pageable) {
        Wallets mywallet=findByEmail(email);
        return ledgerTransactionRespository.findAllBySourceWalletAndTargetWallet(
                mywallet.getId(),pageable
        ).map(tx->mapToTransactionResponse(tx, mywallet.getId()));
    }



    private Wallets findByEmail(String email) {
        return walletRepository.findByUser_Email(email).orElseThrow(()->new ResourceNotFoundException("Wallet Not Founnd"));
    }

    private WalletResponse mapTowalletResponse(Wallets mywamllet, String email) {
        return new WalletResponse(
                mywamllet.getId(),
                email,
                mywamllet.getBalance(),
                mywamllet.getCurrency()
        );
    }
    private TransactionResponse mapToTransactionResponse(Ledger_transaction savedtx, Long id) {
        boolean isOutgoing=savedtx.getSourceWallet()!=null && savedtx.getSourceWallet().getId().equals(id);
        String direcetion=isOutgoing ?"OUT" :"IN";
         String countParty;
if(savedtx.getSourceWallet()==null){
    countParty="EXTERNAL_DEPOSIT";
}
else if(isOutgoing){
    countParty=savedtx.getTargetWallet().getUser().getEmail();

}else {
    countParty=savedtx.getSourceWallet().getUser().getEmail();
}
    return new TransactionResponse(
            savedtx.getId(),
            savedtx.getType().name(),
            direcetion,
            savedtx.getAmmount(),
            countParty,
            savedtx.getDescription(),
            savedtx.getCreatedAt()
    );
    }
}


