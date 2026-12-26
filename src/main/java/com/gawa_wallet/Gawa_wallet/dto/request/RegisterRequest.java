package com.gawa_wallet.Gawa_wallet.dto.request;

import com.walter.toolkit.security_starter.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(
        @NotBlank(message = "Full name is required")
        String  fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String emailAddress,

        @NotBlank(message = "phone number is required")
        @Pattern(regexp = "^(?:\\+254|254|0)([17]\\d{8})$"
                ,message = "Invalid Phone number. use formats like 07xxxxxxxx,01xxxxxxxx,+2547xxxxxxxx,2547xxxxxxxx")
        String phoneNumber,

        @NotBlank(message = "Password is required")
        @StrongPassword
        String password
) {}
