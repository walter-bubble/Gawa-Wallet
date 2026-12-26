package com.gawa_wallet.Gawa_wallet.controller;

import com.gawa_wallet.Gawa_wallet.dto.response.LedgerEntryResponse;
import com.gawa_wallet.Gawa_wallet.dto.response.WalletResponse;
import com.gawa_wallet.Gawa_wallet.security.AuthenticatedUserProvider;
import com.gawa_wallet.Gawa_wallet.service.BucketManagementService;
import com.gawa_wallet.Gawa_wallet.service.LedgerService;
import com.walter.toolkit.security_starter.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
public class WalletController {
    private final BucketManagementService bucketManagementService;
    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final LedgerService ledgerService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<WalletResponse>>getMyWallet(){
        UUID userId = authenticatedUserProvider.getCurrentUserId();
        WalletResponse wallet = bucketManagementService.getMyWallet(userId);
        return ResponseEntity.ok(ApiResponse.success("Wallet retrieved successfully",wallet));
    }

    @GetMapping("/ledger")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<Page<LedgerEntryResponse>>>getMyLedger(@PageableDefault(size = 20)Pageable pageable){
        UUID userId = authenticatedUserProvider.getCurrentUserId();
        Page<LedgerEntryResponse>entries = ledgerService.getMyLedger(userId,pageable);
        return ResponseEntity.ok(ApiResponse.success("Ledger entries retrieved",entries));
    }
}
