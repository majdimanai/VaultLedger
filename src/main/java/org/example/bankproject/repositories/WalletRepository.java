package org.example.bankproject.repositories;

import org.example.bankproject.entities.Wallets;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallets,Long> {
    Optional<Wallets> findByUser_Id(int id);

    Optional<Wallets> findByUser_Email(String userEmail);

}
