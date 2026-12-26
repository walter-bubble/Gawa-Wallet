package com.gawa_wallet.Gawa_wallet.service;

import com.gawa_wallet.Gawa_wallet.dto.request.CreateBucketRequest;
import com.gawa_wallet.Gawa_wallet.dto.request.UpdateBucketRequest;
import com.gawa_wallet.Gawa_wallet.dto.response.BucketResponse;
import com.gawa_wallet.Gawa_wallet.dto.response.WalletResponse;
import com.gawa_wallet.Gawa_wallet.enums.AllocationMode;
import com.gawa_wallet.Gawa_wallet.model.ExpenseBucket;
import com.gawa_wallet.Gawa_wallet.model.Wallet;
import com.gawa_wallet.Gawa_wallet.repository.ExpenseBucketRepository;
import com.gawa_wallet.Gawa_wallet.repository.WalletRepository;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BucketManagementService {

    private final WalletRepository walletRepository;
    private final ExpenseBucketRepository expenseBucketRepository;

    @Transactional(readOnly = true)
    public WalletResponse getMyWallet(UUID userId){
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND","Wallet not found!"));
        return WalletResponse.from(wallet);
    }

    @Transactional
    public BucketResponse createBucket(UUID userId, CreateBucketRequest request){
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND","The wallet is not found"));
        String cleanName = request.bucketName().trim();
        if(expenseBucketRepository.existsByWalletIdAndBucketNameIgnoreCase(wallet.getId(),cleanName)){
            throw new ApiException(HttpStatus.CONFLICT,"ALREADY_EXISTS","You already have a bucket named " + cleanName + "'");
        }
        if(request.allocationMode() == AllocationMode.PERCENTAGE &&
                request.allocationValue().compareTo(new BigDecimal("100"))>0){
            throw new ApiException(HttpStatus.BAD_REQUEST,"PERCENTAGE_EXCEEDED","Percentage allocation cannot exceed 100%");
        }
        ExpenseBucket bucket = new ExpenseBucket();
        bucket.setWallet(wallet);
        bucket.setBucketName(cleanName);
        bucket.setCategory(request.category());
        bucket.setAllocationMode(request.allocationMode());
        bucket.setAllocationValue(request.allocationValue());
        bucket.setTargetAmount(request.targetAmount() != null
                ? request.targetAmount().setScale(2, RoundingMode.HALF_EVEN):null);
        bucket.setPriority(request.priority());
        bucket.setLocked(request.locked());
        bucket.setActive(true);

        ExpenseBucket savedBucket = expenseBucketRepository.save(bucket);
        return BucketResponse.from(savedBucket);
    }
    @Transactional
    public BucketResponse updateBucket(UUID userId, UUID bucketId, UpdateBucketRequest request){
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND","The wallet is not found"));
        ExpenseBucket bucket = expenseBucketRepository.findByIdAndWalletId(bucketId,wallet.getId())
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"EXPENSE_BUCKET_NOT_FOUND","Expense bucket not found"));
        if(request.bucketName()!=null && !request.bucketName().isBlank()){
            bucket.setBucketName(request.bucketName().trim());
        }
        if(request.allocationMode()!=null){
            bucket.setAllocationMode(request.allocationMode());
        }
        if(request.allocationValue() !=null){
            bucket.setAllocationValue(request.allocationValue());
        }
        if(request.targetAmount()!=null){
            bucket.setTargetAmount(request.targetAmount());
        }
        if(request.priority()!=null){
            bucket.setPriority(request.priority());
        }
        if(request.resetPolicy()!=null){
            bucket.setResetPolicy(request.resetPolicy());
        }
        if(request.locked()!=null){
            bucket.setLocked(request.locked());
        }
        if(request.active()!=null){
            bucket.setActive(request.active());
        }
        return BucketResponse.from(expenseBucketRepository.save(bucket));
    }
}
