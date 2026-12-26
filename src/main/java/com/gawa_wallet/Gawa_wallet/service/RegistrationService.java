package com.gawa_wallet.Gawa_wallet.service;

import com.gawa_wallet.Gawa_wallet.dto.request.RegisterRequest;
import com.gawa_wallet.Gawa_wallet.dto.response.UserResponse;
import com.gawa_wallet.Gawa_wallet.enums.Role;
import com.gawa_wallet.Gawa_wallet.model.AppUser;
import com.gawa_wallet.Gawa_wallet.model.Wallet;
import com.gawa_wallet.Gawa_wallet.repository.AppUserRepository;
import com.gawa_wallet.Gawa_wallet.repository.WalletRepository;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final AppUserRepository appUserRepository;
    private final WalletRepository walletRepository;
    private final EmailDomainRoleResolver roleResolver;
    private final PasswordEncoder passwordEncoder;

    public UserResponse registerUser(RegisterRequest request){
        String normalizedEmailAddress = request.emailAddress().trim().toLowerCase();
        String normalizedPhoneNumber  = normalizeKenyanPhone(request.phoneNumber());

        if(appUserRepository.existsByEmailAddress(normalizedEmailAddress)){
            throw new ApiException(HttpStatus.CONFLICT,"EMAIL_EXISTS","The emailAddress is already registered");
        }

        if(appUserRepository.existsByPhoneNumber(normalizedPhoneNumber)){
            throw new ApiException(HttpStatus.CONFLICT,"PHONE_EXISTS","Phone Number is already registered");
        }
        Role assignedRole = roleResolver.resolveRole(normalizedEmailAddress);

        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setEmailAddress(normalizedEmailAddress);
        user.setPhoneNumber(normalizedPhoneNumber);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(assignedRole);
        user.setActive(true);

        AppUser savedUser = appUserRepository.save(user);

        UUID walletId = null;
        if(assignedRole==Role.USER){
            Wallet wallet = new Wallet();
            wallet.setUser(savedUser);
            walletRepository.save(wallet);
            Wallet savedWallet = walletRepository.save(wallet);
            walletId = savedWallet.getId();
        }
        return UserResponse.from(savedUser,walletId);
    }
    private String normalizeKenyanPhone(String rawPhone){
        String digits = rawPhone.replaceAll("[^0-9]","");
        if(digits.startsWith("0") && digits.length()==10){
            return "254" + digits.substring(1);
        }
        if(digits.startsWith("254") && digits.length()==12){
            return digits;
        }
        throw new ApiException(HttpStatus.BAD_REQUEST,"NOT_VALID_NUMBER","Use a valid kenyan number");
    }
}
