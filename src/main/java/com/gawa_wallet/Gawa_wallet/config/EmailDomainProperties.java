package com.gawa_wallet.Gawa_wallet.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "gawa.security.domains")
public record EmailDomainProperties(
        String adminDomain,
        List<String>allowedUserDomains,
        boolean restrictUserDomains
) {}
