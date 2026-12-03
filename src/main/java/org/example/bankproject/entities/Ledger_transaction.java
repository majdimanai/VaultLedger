package org.example.bankproject.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.bankproject.enums.TransactionStatus;
import org.example.bankproject.enums.TransactionType;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Builder
@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Table(name = "leger_transaction")
public class Ledger_transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_wallet_id")
    private Wallets sourceWallet;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_wallet_id",nullable = false)
    private Wallets targetWallet;
    @Column(nullable = false)
    private Double ammount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;
    private String description;
    @CreationTimestamp
    private LocalDateTime createdAt;

}
