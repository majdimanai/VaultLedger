package org.example.bankproject.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EscrowRequest(
@NotBlank(message = "Reciver email is required")
@Email(message = "Invalid receiver email")
String receiverEmail,
@NotNull(message = "Amount is required")
@Positive(message = "Amount must be positive")
Double ammount,
String description


) {
}
