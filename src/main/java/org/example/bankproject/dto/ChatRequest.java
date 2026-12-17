package org.example.bankproject.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank(message = "Le message ne peut pas être vide")
        String message
) {}
