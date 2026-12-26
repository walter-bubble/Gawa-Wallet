package com.gawa_wallet.Gawa_wallet.controller;

import com.gawa_wallet.Gawa_wallet.dto.request.CreateBucketRequest;
import com.gawa_wallet.Gawa_wallet.dto.request.UpdateBucketRequest;
import com.gawa_wallet.Gawa_wallet.dto.request.WithdrawBucketRequest;
import com.gawa_wallet.Gawa_wallet.dto.response.BucketResponse;
import com.gawa_wallet.Gawa_wallet.security.AuthenticatedUserProvider;
import com.gawa_wallet.Gawa_wallet.service.BucketManagementService;
import com.gawa_wallet.Gawa_wallet.service.BucketWithdrawalService;
import com.walter.toolkit.security_starter.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/buckets")
@RequiredArgsConstructor
public class BucketController {

    private final BucketManagementService bucketManagementService;
    private final BucketWithdrawalService bucketWithdrawalService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<BucketResponse>> createdBucket(@Valid @RequestBody CreateBucketRequest request){
        UUID userId  = authenticatedUserProvider.getCurrentUserId();
        BucketResponse created = bucketManagementService.createBucket(userId,request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense bucket created",created));
    }

    @PatchMapping("/{bucketId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<BucketResponse>>updateBucket(@PathVariable UUID bucketId,
                                                                   @Valid @RequestBody UpdateBucketRequest request){
        UUID userId = authenticatedUserProvider.getCurrentUserId();
        BucketResponse updated = bucketManagementService.updateBucket(userId,bucketId,request);
        return ResponseEntity.ok(ApiResponse.success("Expense bucket updated",updated));
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<BucketResponse>>withdrawFromBucket(@Valid @RequestBody WithdrawBucketRequest request){
        UUID userId = authenticatedUserProvider.getCurrentUserId();
        BucketResponse updated  = bucketWithdrawalService.withdrawFromBucket(userId,request);
        return ResponseEntity.ok(ApiResponse.success("Withdrawal processed successfully",updated));
    }
}
