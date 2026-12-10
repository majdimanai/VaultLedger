package org.example.bankproject.servicesImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.AuthResponse;
import org.example.bankproject.dto.LoginRequest;
import org.example.bankproject.dto.RegitreRequest;
import org.example.bankproject.entities.RefreshToken;
import org.example.bankproject.entities.User;
import org.example.bankproject.entities.Wallets;
import org.example.bankproject.enums.Currency;
import org.example.bankproject.enums.Role;
import org.example.bankproject.repositories.UserRepository;
import org.example.bankproject.repositories.WalletRepository;
import org.example.bankproject.security.JwtService;
import org.example.bankproject.services.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
   private final UserRepository userRepository;
   private final PasswordEncoder passwordEncoder;
private final WalletRepository walletRepository;
private final JwtService jwtService;
private final AuthenticationManager authenticationManager;
private final RefreshTokenService refreshTokenService;
   @Transactional
    @Override
    public AuthResponse registre(RegitreRequest regitreRequest) {
  if(userRepository.existsByEmail(regitreRequest.email())) {
      throw new IllegalArgumentException("Email is already in use");
  }
  User user= User.builder()
          .first_name(regitreRequest.firstName())
          .last_name(regitreRequest.lastName())
          .email(regitreRequest.email())
          .password(passwordEncoder.encode(regitreRequest.password()))
          .role(Role.ROLE_USER)
          .enabled(true)
          .build();
  User saveUser=userRepository.save(user);
        Wallets wallets=Wallets.builder()
                .user(saveUser)
                .currency(Currency.EUR)
                .balance(0)
                .build();
        walletRepository.save(wallets);

String jwtToken=jwtService.generateToken(saveUser);
       RefreshToken refreshToken=refreshTokenService.createRefreshToken(saveUser.getEmail());
return new AuthResponse(jwtToken,refreshToken.getToken(),saveUser.getEmail(),saveUser.getRole().name());

    }

    @Override
    public AuthResponse login(LoginRequest loginRequest) {
     Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
               loginRequest.email(),
               loginRequest.password()
       ));
               User user=(User) authentication.getPrincipal();
        String jwtToken = jwtService.generateToken(user);
        RefreshToken refreshToken =refreshTokenService.createRefreshToken(user.getEmail());
        return new AuthResponse(jwtToken,refreshToken.getToken(),user.getEmail(),user.getRole().name());

    }
}
