package com.gawa_wallet.Gawa_wallet.dto.response;

import com.gawa_wallet.Gawa_wallet.enums.PaymentSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DepositSplitResponse(
        UUID depositId,
        String externalRef,
        PaymentSource source,
        BigDecimal totalDeposited,
        BigDecimal unallocatedAdded,
        BigDecimal newWalletBalance,
        List<BucketAllocationItem> allocations,
        Instant processedAt
) {
}
