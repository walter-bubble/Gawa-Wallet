package com.gawa_wallet.Gawa_wallet.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record BucketAllocationItem(
        UUID bucketId,
        String bucketName,
        BigDecimal amountAdded,
        BigDecimal newBucketBalance
) {
}
