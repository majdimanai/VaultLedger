package org.example.bankproject.servicesImpl;

import lombok.RequiredArgsConstructor;
import org.example.bankproject.entities.RefreshToken;
import org.example.bankproject.entities.User;
import org.example.bankproject.exception.ResourceNotFoundException;
import org.example.bankproject.repositories.RefreshTokenRepository;
import org.example.bankproject.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Ref;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    @Transactional
    public RefreshToken createRefreshToken(String email){
        User user=userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not Found"+email));
    refreshTokenRepository.deleteByUser(user);
    refreshTokenRepository.flush();
    RefreshToken refreshToken=RefreshToken.builder()
            .user(user)
            .token(UUID.randomUUID().toString())
            .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS))
            .build();
    return refreshTokenRepository.save(refreshToken);
    }
public RefreshToken verifyExpirationDate(RefreshToken token){
        if (token.getExpiryDate().isBefore(Instant.now())){
            refreshTokenRepository.delete(token);
            throw new IllegalStateException("Please login again");
        }
      return token;
}
@Transactional
    public void revokeByUserEmail(String email){
        User user=userRepository.findByEmail(email).orElseThrow(()->new ResourceNotFoundException("User not found" + email));
        refreshTokenRepository.deleteByUser(user);
}
}
