package com.gawa_wallet.Gawa_wallet.dto.response;

import com.gawa_wallet.Gawa_wallet.enums.AllocationMode;
import com.gawa_wallet.Gawa_wallet.enums.BucketCategory;
import com.gawa_wallet.Gawa_wallet.enums.ResetPolicy;
import com.gawa_wallet.Gawa_wallet.model.ExpenseBucket;

import java.math.BigDecimal;
import java.util.UUID;

public record BucketResponse(
        UUID id,
        String bucketName,
        BucketCategory category,
        AllocationMode allocationMode,
        BigDecimal allocationValue,
        BigDecimal targetAmount,
        BigDecimal currentBalance,
        BigDecimal remainingToTarget,
        Integer priority,
        ResetPolicy resetPolicy,
        boolean locked,
        boolean active
) {
    public static BucketResponse from(ExpenseBucket bucket){
        BigDecimal remaining = BigDecimal.ZERO;
        if(bucket.getTargetAmount() != null && bucket.getTargetAmount().compareTo(bucket.getCurrentBalance())>0){
            remaining =  bucket.getTargetAmount().subtract(bucket.getCurrentBalance());
        }
        return new BucketResponse(
                bucket.getId(),
                bucket.getBucketName(),
                bucket.getCategory(),
                bucket.getAllocationMode(),
                bucket.getAllocationValue(),
                bucket.getTargetAmount(),
                bucket.getCurrentBalance(),
                remaining,
                bucket.getPriority(),
                bucket.getResetPolicy(),
                bucket.isLocked(),
                bucket.isActive()
        );
    }
}
