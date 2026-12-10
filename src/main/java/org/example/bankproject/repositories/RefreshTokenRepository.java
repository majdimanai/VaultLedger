package org.example.bankproject.repositories;

import org.example.bankproject.entities.RefreshToken;
import org.example.bankproject.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.sql.Ref;
import java.util.Optional;


public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long> {
    Optional<RefreshToken> findByToken(String token);

    void deleteByUser(User user);
}
