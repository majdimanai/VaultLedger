package org.example.bankproject.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TransferRequest(

        @NotBlank(message = "Receiver email is required")
        @Email(message = "Invalid receiver email format")
        String receiverEmail,
        @NotNull
        double ammount,

        String description
) {
}
