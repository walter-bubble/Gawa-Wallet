package com.gawa_wallet.Gawa_wallet.dto.request;

import com.gawa_wallet.Gawa_wallet.enums.PaymentSource;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record DepositRequest(
        @NotNull(message = "wallet id is required")
        UUID walletId,

        @NotBlank(message = "External transaction reference is required")
        @Size(max = 100,message = "External transaction reference can not exceed 100 characters")
        String externalRef,

        @NotNull(message = "Payment source is required(M_PESA or PAYPALL)")
        PaymentSource paymentSource,

        @NotNull(message = "Deposit amount required")
        @DecimalMin(value = "1.00",message = "Minimum deposit amount is 1.00")
        BigDecimal amount
) {}
