package org.example.bankproject.services;

import org.example.bankproject.dto.AuthResponse;
import org.example.bankproject.dto.LoginRequest;
import org.example.bankproject.dto.RegitreRequest;

public interface AuthService {
    public AuthResponse registre(RegitreRequest regitreRequest);
    public AuthResponse login(LoginRequest loginRequest);

}
