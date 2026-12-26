package com.gawa_wallet.Gawa_wallet.dto.request;

import com.gawa_wallet.Gawa_wallet.enums.AllocationMode;
import com.gawa_wallet.Gawa_wallet.enums.ResetPolicy;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateBucketRequest(
        @Size(max = 100,message = "Bucket name cannot exceed 100 characters")
        String bucketName,

        AllocationMode allocationMode,

        @DecimalMin(value = "0.01",message = "Allocation value must be greater than 0")
        BigDecimal allocationValue,

        @DecimalMin(value = "0.01",message = "Target must be greater than 0")
        BigDecimal targetAmount,

        @Min(value = 1,message = "Priority must be 1 or higher")
        Integer priority,

        ResetPolicy resetPolicy,

        Boolean locked,

        Boolean active
) {}
