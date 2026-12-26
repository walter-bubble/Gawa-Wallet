package com.gawa_wallet.Gawa_wallet.repository;

import com.gawa_wallet.Gawa_wallet.model.DepositTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface DepositTransactionRepository extends JpaRepository<DepositTransaction, UUID> {

    boolean existsByExternalRef(String externalRef);

    Optional<DepositTransaction> findByExternalRef(String externalRef);

    Page<DepositTransaction>findByWalletIdOrderByCreatedAtDesc(UUID walletId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM DepositTransaction d WHERE d.status = 'COMPLETED'")
    BigDecimal sumAllCompletedDeposits();

}
