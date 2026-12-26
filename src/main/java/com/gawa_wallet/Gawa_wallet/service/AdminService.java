package com.gawa_wallet.Gawa_wallet.service;

import com.gawa_wallet.Gawa_wallet.dto.response.AdminOverviewResponse;
import com.gawa_wallet.Gawa_wallet.dto.response.UserResponse;
import com.gawa_wallet.Gawa_wallet.model.AppUser;
import com.gawa_wallet.Gawa_wallet.model.Wallet;
import com.gawa_wallet.Gawa_wallet.repository.AppUserRepository;
import com.gawa_wallet.Gawa_wallet.repository.DepositTransactionRepository;
import com.gawa_wallet.Gawa_wallet.repository.WalletRepository;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AppUserRepository appUserRepository;
    private final WalletRepository walletRepository;
    private final DepositTransactionRepository depositRepository;

    @Transactional(readOnly = true)
    public AdminOverviewResponse getPlatformOverview() {
        long totalUsers = appUserRepository.count();
        long totalWallets = walletRepository.count();
        BigDecimal totalLiquidity = walletRepository.sumAllWalletBalances();
        BigDecimal totalDeposits = depositRepository.sumAllCompletedDeposits();

        return new AdminOverviewResponse(
                totalUsers,
                totalWallets,
                totalLiquidity,
                totalDeposits
        );
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return appUserRepository.findAll(pageable)
                .map(user -> {
                    UUID walletId = walletRepository.findByUserId(user.getId())
                            .map(Wallet::getId)
                            .orElse(null);
                    return UserResponse.from(user, walletId);
                });
    }

    @Transactional
    public UserResponse toggleUserStatus(UUID targetUserId, boolean active) {
        AppUser user = appUserRepository.findById(targetUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

        user.setActive(active);
        AppUser updated = appUserRepository.save(user);

        UUID walletId = walletRepository.findByUserId(updated.getId())
                .map(Wallet::getId)
                .orElse(null);

        return UserResponse.from(updated, walletId);
    }

}
