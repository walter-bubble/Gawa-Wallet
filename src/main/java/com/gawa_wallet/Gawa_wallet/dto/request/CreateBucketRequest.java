package com.gawa_wallet.Gawa_wallet.dto.request;

import com.gawa_wallet.Gawa_wallet.enums.AllocationMode;
import com.gawa_wallet.Gawa_wallet.enums.BucketCategory;
import com.gawa_wallet.Gawa_wallet.enums.ResetPolicy;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateBucketRequest(
        @NotBlank(message = "Bucket name is required")
        @Size(max = 100,message = "Bucket name can't exceed 150 characters")
        String bucketName,

        @NotNull(message = "Bucket category is required")
        BucketCategory category,

        @NotNull(message = "Allocation mode is required fixed or percentage")
        AllocationMode allocationMode,

        @NotNull(message = "Allocation value is required")
        @DecimalMin(value = "0.01",message = "Allocation value must be greater than 0")
        BigDecimal allocationValue,

        @DecimalMin(value = "0.01",message = "Target amount must be greater than 0")
        BigDecimal targetAmount,

        @NotNull(message = "Priority order is required")
        @Min(value = 1,message = "Priority must be 1 or higher")
        Integer priority,

        @NotNull(message = "Reset policy is required (MONTHLY_SWEEP or ACCUMULATE)")
        ResetPolicy resetPolicy,

        boolean locked
) {}