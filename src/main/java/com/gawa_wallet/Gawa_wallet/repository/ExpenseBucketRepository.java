package com.gawa_wallet.Gawa_wallet.repository;

import com.gawa_wallet.Gawa_wallet.model.ExpenseBucket;
import com.gawa_wallet.Gawa_wallet.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseBucketRepository extends JpaRepository<ExpenseBucket, UUID> {

    List<ExpenseBucket>findByWalletIdAndActiveTrueOrderByPriorityAsc(UUID walletId);

    Optional<ExpenseBucket> findByIdAndWalletId(UUID walletId, UUID bucketId);

    boolean existsByWalletIdAndBucketNameIgnoreCase(UUID walletId,String bucketName);
}
