package com.gawa_wallet.Gawa_wallet.service;

import com.gawa_wallet.Gawa_wallet.config.EmailDomainProperties;
import com.gawa_wallet.Gawa_wallet.enums.Role;
import com.walter.toolkit.security_starter.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailDomainRoleResolver {

    private final EmailDomainProperties emailDomainProperties;

    public Role resolveRole(String emailAddress){
        if(emailAddress == null || !emailAddress.contains("@")){
            throw new ApiException(HttpStatus.BAD_REQUEST,"INVALID_EMAIL","Invalid emailAddress Format");
        }
        String normalizedEmailAddress = emailAddress.trim().toLowerCase();
        String adminDomain = emailDomainProperties.adminDomain().trim().toLowerCase();

        if(normalizedEmailAddress.endsWith(adminDomain)){
            return Role.ADMIN;
        }
        if(emailDomainProperties.restrictUserDomains()){
            boolean isAllowedUserDomain = emailDomainProperties.allowedUserDomains().stream()
                    .map(domain->domain.trim().toLowerCase())
                    .anyMatch(normalizedEmailAddress::endsWith);
            if(!isAllowedUserDomain){
                throw new ApiException(HttpStatus.BAD_REQUEST,"NOT_APPROVED_EMAILADDRESS","Public registration requires an approved email provider");
            }
        }
        return Role.USER;
    }
}
