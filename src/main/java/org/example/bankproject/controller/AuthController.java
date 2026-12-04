package org.example.bankproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.AuthResponse;
import org.example.bankproject.dto.LoginRequest;
import org.example.bankproject.dto.RegitreRequest;
import org.example.bankproject.services.AuthService;
import org.example.bankproject.servicesImpl.AuthServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> registre(@Valid @RequestBody RegitreRequest regitreRequest){
     return    ResponseEntity.status(HttpStatus.CREATED).body(authService.registre(regitreRequest));}

@PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest){
        return ResponseEntity.ok(authService.login(loginRequest));
}

}
