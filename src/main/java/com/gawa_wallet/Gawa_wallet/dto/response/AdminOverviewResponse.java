package com.gawa_wallet.Gawa_wallet.dto.response;

import java.math.BigDecimal;

public record AdminOverviewResponse(
        long totalUsers,
        long totalWallets,
        BigDecimal totalPooledLiquidityKes,
        BigDecimal totalProcessedDepositsKes
) {}