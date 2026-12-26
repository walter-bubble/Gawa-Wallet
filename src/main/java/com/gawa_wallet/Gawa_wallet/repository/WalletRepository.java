package com.gawa_wallet.Gawa_wallet.repository;

import com.gawa_wallet.Gawa_wallet.model.Wallet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    Optional<Wallet>findByUserId(UUID userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.id =:walletId")
    Optional<Wallet>findByIdWithLock(@Param("walletId")UUID walletId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.user.id = :userId")
    Optional<Wallet>findByUserIdWithLock(@Param("userId")UUID userId);

    @Query("SELECT COALESCE(SUM(w.totalBalance), 0) FROM Wallet w")
    BigDecimal sumAllWalletBalances();

}
