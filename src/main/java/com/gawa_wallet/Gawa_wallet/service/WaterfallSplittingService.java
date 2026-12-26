package com.gawa_wallet.Gawa_wallet.service;

import com.gawa_wallet.Gawa_wallet.dto.request.DepositRequest;
import com.gawa_wallet.Gawa_wallet.dto.response.BucketAllocationItem;
import com.gawa_wallet.Gawa_wallet.dto.response.DepositSplitResponse;
import com.gawa_wallet.Gawa_wallet.enums.AllocationMode;
import com.gawa_wallet.Gawa_wallet.enums.LedgerDirection;
import com.gawa_wallet.Gawa_wallet.enums.LedgerEntryType;
import com.gawa_wallet.Gawa_wallet.enums.TransactionStatus;
import com.gawa_wallet.Gawa_wallet.model.DepositTransaction;
import com.gawa_wallet.Gawa_wallet.model.ExpenseBucket;
import com.gawa_wallet.Gawa_wallet.model.LedgerEntry;
import com.gawa_wallet.Gawa_wallet.model.Wallet;
import com.gawa_wallet.Gawa_wallet.repository.DepositTransactionRepository;
import com.gawa_wallet.Gawa_wallet.repository.ExpenseBucketRepository;
import com.gawa_wallet.Gawa_wallet.repository.LedgerEntryRepository;
import com.gawa_wallet.Gawa_wallet.repository.WalletRepository;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WaterfallSplittingService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final WalletRepository walletRepository;
    private final ExpenseBucketRepository bucketRepository;
    private final DepositTransactionRepository depositTransactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    @Transactional
    public DepositSplitResponse processDeposit(DepositRequest request){
        if(depositTransactionRepository.existsByExternalRef(request.externalRef())){
            throw new ApiException(HttpStatus.BAD_REQUEST,"DUPLICATE_TRANSACTION","Duplicate transaction reference: " + request.externalRef());
        }
        Wallet wallet = walletRepository.findByIdWithLock(request.walletId())
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND","The wallet is not found"));

        BigDecimal depositAmount = request.amount().setScale(2, RoundingMode.HALF_EVEN);

        DepositTransaction deposit = new DepositTransaction();
        deposit.setWallet(wallet);
        deposit.setExternalRef(request.externalRef());
        deposit.setSource(request.paymentSource());
        deposit.setAmount(request.amount());
        deposit.setStatus(TransactionStatus.COMPLETED);
        DepositTransaction savedDeposit = depositTransactionRepository.save(deposit);

        wallet.setTotalBalance(wallet.getTotalBalance().add(depositAmount));
        recordLedger(
                savedDeposit.getExternalRef(),
                wallet,
                null,
                LedgerEntryType.DEPOSIT,
                LedgerDirection.CREDIT,
                depositAmount,
                wallet.getTotalBalance(),
                "Deposit via " + request.paymentSource()
        );
        List<ExpenseBucket>activeBuckets = bucketRepository
                .findByWalletIdAndActiveTrueOrderByPriorityAsc(wallet.getId());

        BigDecimal remainingToSplit = depositAmount;
        List<BucketAllocationItem>allocationItems = new ArrayList<>();

        for(ExpenseBucket bucket:activeBuckets){
            if(remainingToSplit.compareTo(BigDecimal.ZERO)<=0){
                break;
            }
            BigDecimal desiredShare = calculateDesiredShare(bucket,depositAmount);
            if(bucket.getTargetAmount() !=null){
                BigDecimal shortfall = bucket.getTargetAmount().subtract(bucket.getCurrentBalance());
                if(shortfall.compareTo(BigDecimal.ZERO)<=0){
                    continue;
                }
                if(desiredShare.compareTo(shortfall)>0){
                    desiredShare = shortfall;
                }
            }
            BigDecimal actualAllocated = desiredShare.min(remainingToSplit);

            if(actualAllocated.compareTo(BigDecimal.ZERO)>0){
                bucket.setCurrentBalance(bucket.getCurrentBalance().add(actualAllocated));
                bucketRepository.save(bucket);
                remainingToSplit = remainingToSplit.subtract(actualAllocated);

                recordLedger(
                        savedDeposit.getExternalRef(),
                        wallet,
                        bucket,
                        LedgerEntryType.ALLOCATION,
                        LedgerDirection.CREDIT,
                        actualAllocated,
                        bucket.getCurrentBalance(),
                        "Auto-split to " + bucket.getBucketName()
                );
                allocationItems.add(new BucketAllocationItem(
                        bucket.getId(),
                        bucket.getBucketName(),
                        actualAllocated,
                        bucket.getCurrentBalance()
                ));
            }
        }
        if(remainingToSplit.compareTo(BigDecimal.ZERO)>0){
            wallet.setUnallocatedBalance(wallet.getUnallocatedBalance().add(remainingToSplit));
            recordLedger(
                    savedDeposit.getExternalRef(),
                    wallet,
                    null,
                    LedgerEntryType.ALLOCATION,
                    LedgerDirection.CREDIT,
                    remainingToSplit,
                    wallet.getUnallocatedBalance(),
                    "Remaining surplus moved to unallocated balance"
            );
        }
        Wallet updatedWallet = walletRepository.save(wallet);
        return new DepositSplitResponse(
                savedDeposit.getId(),
                savedDeposit.getExternalRef(),
                savedDeposit.getSource(),
                depositAmount,
                remainingToSplit,
                updatedWallet.getTotalBalance(),
                allocationItems,
                savedDeposit.getCreatedAt()
        );
    }
    private BigDecimal calculateDesiredShare(ExpenseBucket bucket,BigDecimal depositAmount){
        if(bucket.getAllocationMode() == AllocationMode.PERCENTAGE){
            return depositAmount
                    .multiply(bucket.getAllocationValue())
                    .divide(ONE_HUNDRED,2,RoundingMode.HALF_EVEN);
        }
        return bucket.getAllocationValue().setScale(2,RoundingMode.HALF_EVEN);
    }
    private void recordLedger(
            String transactionRef,
            Wallet wallet,
            ExpenseBucket bucket,
            LedgerEntryType type,
            LedgerDirection direction,
            BigDecimal amount,
            BigDecimal balanceAfter,
            String description
    ){
        LedgerEntry entry = new LedgerEntry();
        entry.setTransactionRef(transactionRef);
        entry.setWallet(wallet);
        entry.setBucket(bucket);
        entry.setEntryType(type);
        entry.setDirection(direction);
        entry.setAmount(amount);
        entry.setBalanceAfter(balanceAfter);
        entry.setDescription(description);
    }
}
