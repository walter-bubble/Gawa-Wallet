package com.gawa_wallet.Gawa_wallet.dto.response;

import com.gawa_wallet.Gawa_wallet.enums.LedgerDirection;
import com.gawa_wallet.Gawa_wallet.enums.LedgerEntryType;
import com.gawa_wallet.Gawa_wallet.model.LedgerEntry;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LedgerEntryResponse(
        UUID id,
        String transactionRef,
        UUID bucketId,
        String bucketName,
        LedgerEntryType entryType,
        LedgerDirection direction,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String description,
        Instant createdAt
) {
    public static LedgerEntryResponse from(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getTransactionRef(),
                entry.getBucket() != null ? entry.getBucket().getId() : null,
                entry.getBucket() != null ? entry.getBucket().getBucketName(): "Unallocated",
                entry.getEntryType(),
                entry.getDirection(),
                entry.getAmount(),
                entry.getBalanceAfter(),
                entry.getDescription(),
                entry.getCreatedAt()
        );
    }
}
