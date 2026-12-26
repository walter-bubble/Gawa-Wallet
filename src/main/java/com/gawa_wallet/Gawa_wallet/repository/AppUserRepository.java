package com.gawa_wallet.Gawa_wallet.repository;

import com.gawa_wallet.Gawa_wallet.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser>findByEmailAddress(String emailAddress);

    Optional<AppUser>findByPhoneNumber(String phoneNumber);

    boolean existsByEmailAddress(String emailAddress);

    boolean existsByPhoneNumber(String phoneNumber);
}
