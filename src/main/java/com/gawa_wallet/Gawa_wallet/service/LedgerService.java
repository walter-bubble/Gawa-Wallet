package com.gawa_wallet.Gawa_wallet.service;

import com.gawa_wallet.Gawa_wallet.dto.response.LedgerEntryResponse;
import com.gawa_wallet.Gawa_wallet.model.Wallet;
import com.gawa_wallet.Gawa_wallet.repository.LedgerEntryRepository;
import com.gawa_wallet.Gawa_wallet.repository.WalletRepository;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LedgerService {
    private final WalletRepository walletRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    @Transactional(readOnly = true)
    public Page<LedgerEntryResponse> getMyLedger(UUID userId, Pageable pageable){
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"WALLET_NOT_FOUND","Wallet not found"));

        return ledgerEntryRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId(),pageable)
                .map(LedgerEntryResponse::from);
    }
}
