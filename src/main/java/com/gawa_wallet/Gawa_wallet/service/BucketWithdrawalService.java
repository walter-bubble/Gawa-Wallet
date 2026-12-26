package com.gawa_wallet.Gawa_wallet.service;

import com.PaymentKit.config.core.PaymentGateway;
import com.PaymentKit.config.core.PayoutRequest;
import com.PaymentKit.config.persistence.PaymentProvider;
import com.gawa_wallet.Gawa_wallet.dto.request.WithdrawBucketRequest;
import com.gawa_wallet.Gawa_wallet.dto.response.BucketResponse;
import com.gawa_wallet.Gawa_wallet.enums.LedgerDirection;
import com.gawa_wallet.Gawa_wallet.enums.LedgerEntryType;
import com.gawa_wallet.Gawa_wallet.model.ExpenseBucket;
import com.gawa_wallet.Gawa_wallet.model.LedgerEntry;
import com.gawa_wallet.Gawa_wallet.model.Wallet;
import com.gawa_wallet.Gawa_wallet.repository.ExpenseBucketRepository;
import com.gawa_wallet.Gawa_wallet.repository.LedgerEntryRepository;
import com.gawa_wallet.Gawa_wallet.repository.WalletRepository;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BucketWithdrawalService {

    private final WalletRepository walletRepository;
    private final ExpenseBucketRepository expenseBucketRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final TransactionTemplate transactionTemplate;
    private final PaymentGateway paymentGateway;
    private final ExchangeRateService exchangeRateService;

    public BucketResponse withdrawFromBucket(UUID userId, WithdrawBucketRequest request){
        BigDecimal withdrawAmount = request.amount().setScale(2, RoundingMode.HALF_EVEN);

        PaymentProvider provider = switch (request.destinationChannel()){
            case MPESA -> PaymentProvider.MPESA;
            case PAYPAL -> PaymentProvider.PAYPAL;
        };

        BigDecimal  payoutAmount = withdrawAmount;
        String payoutCurrency = "KES";
        if(provider == PaymentProvider.PAYPAL){
            payoutCurrency = "USD";
            payoutAmount = withdrawAmount.divide(exchangeRateService.getUsdTokesRate(),2,RoundingMode.HALF_EVEN);
            if(payoutAmount.compareTo(BigDecimal.ONE)<0){
                throw new ApiException(HttpStatus.BAD_REQUEST,"ERR_MINIMUM_PAYPAL_PAYOUT","Converted paypal payout ($" + payoutAmount + "USD) is below $1.00 USD minimum.");
            }
        }
        String payoutRef = "WDR-" + UUID.randomUUID().toString().substring(0,8).toUpperCase();
        BucketResponse response = transactionTemplate.execute(status-> {
            Wallet wallet = walletRepository.findByUserIdWithLock(userId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "WALLET_NOT_FOUND", "The wallet is not found"));
            ExpenseBucket bucket = expenseBucketRepository.findByIdAndWalletId(request.bucketId(), wallet.getId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "EXPENSE_BUCKET_NOT_FOUND", "Expense bucket not found"));
            if (bucket.isLocked()) {
                throw new ApiException(HttpStatus.CONFLICT, "ERR_BUCKET_LOCKED", "Bucket'" + bucket.getBucketName() + "'is locked.Unlock it first before withdrawing");
            }

            if (bucket.getCurrentBalance().compareTo(withdrawAmount) < 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INSUFFICIENT_BUCKET_FUNDS", "Insufficient funds in'" + bucket.getBucketName() + "'.Available " + bucket.getCurrentBalance());
            }
            bucket.setCurrentBalance(bucket.getCurrentBalance().subtract(withdrawAmount));
            wallet.setTotalBalance(wallet.getTotalBalance().subtract(withdrawAmount));
            ExpenseBucket updatedBucket = expenseBucketRepository.save(bucket);
            walletRepository.save(wallet);

            LedgerEntry debitEntry = new LedgerEntry();
            debitEntry.setTransactionRef(payoutRef);
            debitEntry.setWallet(wallet);
            debitEntry.setBucket(updatedBucket);
            debitEntry.setEntryType(LedgerEntryType.WITHDRAWAL);
            debitEntry.setDirection(LedgerDirection.DEBIT);
            debitEntry.setAmount(withdrawAmount);
            debitEntry.setBalanceAfter(updatedBucket.getCurrentBalance());
            debitEntry.setDescription("Withdrawal via " + request.destinationChannel() + "to " + request.recipientAccount());
            ledgerEntryRepository.save(debitEntry);
            return BucketResponse.from(updatedBucket);
        });

        PayoutRequest payoutRequest = new PayoutRequest(
                provider,
                payoutRef,
                withdrawAmount,
                provider==PaymentProvider.MPESA ? "KES":"USD",
                request.recipientAccount(),
                "Bucket withdrawal: " + response.bucketName()
        );
        try{
            paymentGateway.payout(payoutRequest);

        }catch (Exception e){
            refundWithdrawal(userId,request.bucketId(),withdrawAmount,payoutRef,e.getMessage());
            throw new ApiException(HttpStatus.BAD_GATEWAY,"ERR_PAYOUT_FAILED","Payout failed to initiate.Your funds have been restored.");
        }
        return response;
    }
    private void refundWithdrawal(UUID userId,UUID bucketId,BigDecimal amount,String payoutRef,String reason){
        transactionTemplate.executeWithoutResult(status->{
            Wallet wallet = walletRepository.findByUserIdWithLock(userId)
                    .orElseThrow();
            ExpenseBucket bucket = expenseBucketRepository.findByIdAndWalletId(bucketId,wallet.getId())
                    .orElseThrow();
            bucket.setCurrentBalance(bucket.getCurrentBalance().add(amount));
            wallet.setTotalBalance(wallet.getTotalBalance().add(amount));
            expenseBucketRepository.save(bucket);
            walletRepository.save(wallet);

            LedgerEntry reversal = new LedgerEntry();
            reversal.setTransactionRef(payoutRef + "-REV");
            reversal.setWallet(wallet);
            reversal.setBucket(bucket);
            reversal.setEntryType(LedgerEntryType.REVERSAL);
            reversal.setDirection(LedgerDirection.CREDIT);
            reversal.setAmount(amount);
            reversal.setBalanceAfter(bucket.getCurrentBalance());
            reversal.setDescription("Reversal for failed payout " + payoutRef + ": " + reason);
            ledgerEntryRepository.save(reversal);
        });
    }
}
