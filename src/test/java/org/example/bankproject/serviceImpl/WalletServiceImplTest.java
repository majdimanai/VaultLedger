package org.example.bankproject.serviceImpl;

import org.example.bankproject.dto.TransactionResponse;
import org.example.bankproject.dto.TransferRequest;
import org.example.bankproject.entities.Ledger_transaction;
import org.example.bankproject.entities.User;
import org.example.bankproject.entities.Wallets;
import org.example.bankproject.enums.Currency;
import org.example.bankproject.enums.TransactionType;
import org.example.bankproject.exception.InsufficientBalanceException;
import org.example.bankproject.repositories.Ledger_transactionRespository;
import org.example.bankproject.repositories.WalletRepository;
import org.example.bankproject.servicesImpl.WalletServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceImplTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private Ledger_transactionRespository ledgerTransactionRespository;

    @InjectMocks
    private WalletServiceImpl walletService;

    private Wallets senderWallet;
    private Wallets receiverWallet;

    @BeforeEach
    void setUp() {
        User sender = new User();
        sender.setEmail("majdi@vaultledger.com");

        User receiver = new User();
        receiver.setEmail("sara@vaultledger.com");

        senderWallet = Wallets.builder()
                .id(1L)
                .user(sender)
                .balance(500L)
                .currency(Currency.EUR)
                .build();

        receiverWallet = Wallets.builder()
                .id(2L)
                .user(receiver)
                .balance(100L)
                .currency(Currency.EUR)
                .build();
    }

    @Test
    void transaction_Success_UpdatesBalancesAndSavesLedger() {
        TransferRequest request = new TransferRequest("sara@vaultledger.com", 150.0, "Rent share");

        when(walletRepository.findByUser_Email("majdi@vaultledger.com")).thenReturn(Optional.of(senderWallet));
        when(walletRepository.findByUser_Email("sara@vaultledger.com")).thenReturn(Optional.of(receiverWallet));
        when(ledgerTransactionRespository.save(any(Ledger_transaction.class))).thenAnswer(inv -> {
            Ledger_transaction tx = inv.getArgument(0);
            tx.setId(10L);
            tx.setCreatedAt(LocalDateTime.now());
            return tx;
        });

        TransactionResponse response = walletService.transaction("majdi@vaultledger.com", request);

        assertEquals(350L, senderWallet.getBalance());
        assertEquals(250L, receiverWallet.getBalance());
        assertEquals("OUT", response.direction());
        assertEquals(TransactionType.TRANSFER.name(), response.type());
        verify(walletRepository, times(2)).save(any(Wallets.class));
        verify(ledgerTransactionRespository, times(1)).save(any(Ledger_transaction.class));
    }

    @Test
    void transaction_InsufficientBalance_ThrowsException() {
        TransferRequest request = new TransferRequest("sara@vaultledger.com", 999.0, "Too high");

        when(walletRepository.findByUser_Email("majdi@vaultledger.com")).thenReturn(Optional.of(senderWallet));
        when(walletRepository.findByUser_Email("sara@vaultledger.com")).thenReturn(Optional.of(receiverWallet));

        assertThrows(InsufficientBalanceException.class,
                () -> walletService.transaction("majdi@vaultledger.com", request));

        assertEquals(500L, senderWallet.getBalance());
        verify(walletRepository, never()).save(any());
    }

    @Test
    void transaction_FrozenWallet_ThrowsIllegalStateException() {
        senderWallet.setFrozen(true);
        TransferRequest request = new TransferRequest("sara@vaultledger.com", 50.0, "Blocked");

        when(walletRepository.findByUser_Email("majdi@vaultledger.com")).thenReturn(Optional.of(senderWallet));
        when(walletRepository.findByUser_Email("sara@vaultledger.com")).thenReturn(Optional.of(receiverWallet));

        assertThrows(IllegalStateException.class,
                () -> walletService.transaction("majdi@vaultledger.com", request));

        verify(ledgerTransactionRespository, never()).save(any());
    }

    @Test
    void transaction_SelfTransfer_ThrowsIllegalArgumentException() {
        TransferRequest request = new TransferRequest("majdi@vaultledger.com", 50.0, "Self");

        assertThrows(IllegalArgumentException.class,
                () -> walletService.transaction("majdi@vaultledger.com", request));

        verifyNoInteractions(walletRepository);
    }
}