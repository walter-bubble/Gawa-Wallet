package com.gawa_wallet.Gawa_wallet.dto.response;

import com.gawa_wallet.Gawa_wallet.model.Wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WalletResponse(
        UUID id,
        UUID userId,
        BigDecimal totalBalance,
        BigDecimal unallocatedBalance,
        List<BucketResponse>buckets,
        Instant updatedAt
) {
    public static WalletResponse from(Wallet wallet) {
        List<BucketResponse> bucketDtos = wallet.getBuckets().stream()
                .map(BucketResponse::from)
                .toList();

        return new WalletResponse(
                wallet.getId(),
                wallet.getUser().getId(),
                wallet.getTotalBalance(),
                wallet.getUnallocatedBalance(),
                bucketDtos,
                wallet.getUpdatedAt()
        );
    }
}
