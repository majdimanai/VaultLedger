package org.example.bankproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.AuthResponse;
import org.example.bankproject.dto.LoginRequest;
import org.example.bankproject.dto.RefreshTokenRequest;
import org.example.bankproject.dto.RegitreRequest;
import org.example.bankproject.entities.RefreshToken;
import org.example.bankproject.entities.User;
import org.example.bankproject.exception.ResourceNotFoundException;
import org.example.bankproject.repositories.RefreshTokenRepository;
import org.example.bankproject.security.JwtService;
import org.example.bankproject.services.AuthService;
import org.example.bankproject.servicesImpl.AuthServiceImpl;
import org.example.bankproject.servicesImpl.RefreshTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registre(@Valid @RequestBody RegitreRequest regitreRequest){
     return    ResponseEntity.status(HttpStatus.CREATED).body(authService.registre(regitreRequest));}

@PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest){
        return ResponseEntity.ok(authService.login(loginRequest));
}
@PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest refreshTokenRequest){
        RefreshToken refreshToken=refreshTokenRepository.findByToken(refreshTokenRequest.refreshToken())
                .map(refreshTokenService::verifyExpirationDate)
                .orElseThrow(()->new ResourceNotFoundException("Invalid refresh Token"));
    User user=refreshToken.getUser();
    String newaccesToken=jwtService.generateToken(user);
    return ResponseEntity.ok(
            new AuthResponse(
                    newaccesToken,
                    refreshToken.getToken(),
                    user.getEmail(),
                    user.getRole().name()
            )
    );

}
    @PostMapping("/logout")
    public ResponseEntity<String> logout(Authentication authentication) {
        refreshTokenService.revokeByUserEmail(authentication.getName());
        return ResponseEntity.ok("Logged out successfully");
    }
}
