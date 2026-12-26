package com.gawa_wallet.Gawa_wallet.controller;

import com.gawa_wallet.Gawa_wallet.dto.request.DepositRequest;
import com.gawa_wallet.Gawa_wallet.dto.response.DepositSplitResponse;
import com.gawa_wallet.Gawa_wallet.service.WaterfallSplittingService;
import com.walter.toolkit.security_starter.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/deposit")
@RequiredArgsConstructor
public class DepositController {
    private final WaterfallSplittingService splittingService;

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<DepositSplitResponse>> processDeposit(@Valid @RequestBody DepositRequest request){
        DepositSplitResponse splitResult = splittingService.processDeposit(request);
        return ResponseEntity.ok(ApiResponse.success("Deposit split across expense buckets",splitResult));
    }
}
