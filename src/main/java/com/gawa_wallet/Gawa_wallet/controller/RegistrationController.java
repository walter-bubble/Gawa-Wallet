package com.gawa_wallet.Gawa_wallet.controller;

import com.gawa_wallet.Gawa_wallet.dto.request.RegisterRequest;
import com.gawa_wallet.Gawa_wallet.dto.response.UserResponse;
import com.gawa_wallet.Gawa_wallet.service.RegistrationService;
import com.walter.toolkit.security_starter.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class RegistrationController {
    private final RegistrationService registrationService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>>register(@Valid @RequestBody RegisterRequest request){
        UserResponse user = registrationService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Account registered successfully",user));
    }
}
