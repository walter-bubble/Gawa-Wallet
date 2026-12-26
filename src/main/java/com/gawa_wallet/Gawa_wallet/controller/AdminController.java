package com.gawa_wallet.Gawa_wallet.controller;

import com.gawa_wallet.Gawa_wallet.dto.response.AdminOverviewResponse;
import com.gawa_wallet.Gawa_wallet.dto.response.UserResponse;
import com.gawa_wallet.Gawa_wallet.service.AdminService;
import com.walter.toolkit.security_starter.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<AdminOverviewResponse>> getPlatformOverview() {
        AdminOverviewResponse overview = adminService.getPlatformOverview();
        return ResponseEntity.ok(ApiResponse.success("Platform overview retrieved", overview));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(@PageableDefault(size = 20) Pageable pageable) {
        Page<UserResponse> users = adminService.getAllUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(@PathVariable UUID userId, @RequestParam boolean active) {
        UserResponse updated = adminService.toggleUserStatus(userId, active);
        String message = active ? "User account activated" : "User account suspended";
        return ResponseEntity.ok(ApiResponse.success(message, updated));
    }
}
