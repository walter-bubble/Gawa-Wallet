package com.gawa_wallet.Gawa_wallet.security;

import com.gawa_wallet.Gawa_wallet.repository.AppUserRepository;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthenticatedUserProvider {
    private final AppUserRepository appUserRepository;

    public UUID getCurrentUserId(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || !auth.isAuthenticated() || auth.getName()==null){
            throw new ApiException(HttpStatus.UNAUTHORIZED,"ERR_UNAUTHORIZED","Your not Authenticated");
        }
        String principal  = auth.getName();
        try{
            return UUID.fromString(principal);
        }catch (IllegalArgumentException e){
            return appUserRepository.findByEmailAddress(principal.toLowerCase())
                    .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","Authenticated user not found"))
                    .getId();
        }
    }
}
