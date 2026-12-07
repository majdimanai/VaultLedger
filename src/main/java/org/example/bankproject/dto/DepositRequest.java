package org.example.bankproject.dto;

import jakarta.validation.constraints.NotNull;

public record DepositRequest(
        @NotNull
        double ammount
)

{}
