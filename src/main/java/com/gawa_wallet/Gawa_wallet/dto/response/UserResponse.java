package com.gawa_wallet.Gawa_wallet.dto.response;

import com.gawa_wallet.Gawa_wallet.enums.Role;
import com.gawa_wallet.Gawa_wallet.model.AppUser;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String emailAddress,
        String phoneNumber,
        Role role,
        boolean active,
        UUID walletId,
        Instant createdAt
) {
    public static UserResponse from(AppUser user, UUID walletId) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmailAddress(),
                user.getPhoneNumber(),
                user.getRole(),
                user.isActive(),
                walletId,
                user.getCreatedAt()
        );
    }
}
