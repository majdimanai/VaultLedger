package org.example.bankproject.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.example.bankproject.enums.Currency;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Entity
@Table(name = "wallets")
public class Wallets {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column (nullable = false)
    @Builder.Default
    private long balance=0;

   @Column (nullable = false)
    @Builder.Default
    private long frozen_balance=0;

    @Enumerated(EnumType.STRING)
    @Column(length = 3)
    private Currency currency;

    @Version
    private Long version;

    @UpdateTimestamp
    private LocalDateTime updated_at;

  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name ="user_id",nullable = false,unique = true )
    private User user;
    @Column(nullable = false)
    @Builder.Default
    private boolean frozen = false;




}
