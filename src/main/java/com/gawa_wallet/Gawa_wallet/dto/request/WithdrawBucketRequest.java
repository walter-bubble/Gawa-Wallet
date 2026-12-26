package com.gawa_wallet.Gawa_wallet.dto.request;

import com.gawa_wallet.Gawa_wallet.enums.PaymentSource;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record WithdrawBucketRequest(
        @NotNull(message = "Bucket ID is required")
        UUID bucketId,

        @NotNull(message = "Withdrawal amount is required")
        @DecimalMin(value = "1.00", message = "Minimum withdrawal amount is 1.00")
        BigDecimal amount,

        @NotNull(message = "Destination channel is required (MPESA or PAYPAL)")
        PaymentSource destinationChannel,

        @NotBlank(message = "Recipient phone number, Paybill, or PayPal email is required")
        @Size(max = 100)
        String recipientAccount,

        @Size(max = 200)
        String note
) {}
