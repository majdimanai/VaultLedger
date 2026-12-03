package org.example.bankproject.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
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
    private double id;

    @Column (nullable = false)
    @Builder.Default
    private long balance=0;

   @Column (nullable = false)
    @Builder.Default
    private long frozen_balance=0;

    @Version
    private Long version;

    @UpdateTimestamp
    private LocalDateTime updated_at;

  @OneToOne(cascade = CascadeType.ALL)
  @JoinColumn(name ="user_id",nullable = false,unique = true )
    private User user;




}
