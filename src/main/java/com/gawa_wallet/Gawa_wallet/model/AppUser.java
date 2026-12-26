package com.gawa_wallet.Gawa_wallet.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gawa_wallet.Gawa_wallet.enums.Role;
import com.walter.toolkit.security_starter.user.SecurityUser;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "app_users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AppUser implements SecurityUser {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name",nullable = false,length = 50)
    private String fullName;

    @Column(name = "email_address",nullable = false,unique = true,length = 100)
    private String emailAddress;

    @Column(name = "phone_number",nullable = false,unique = true,length = 20)
    private String phoneNumber;

    @Column(name = "password_hash",nullable = false)
    private String passwordHash;

   @Enumerated(EnumType.STRING)
   @Column(name = "role",nullable = false,length = 10)
    private Role role;

   @Column(name = "is_active",nullable = false)
    private boolean active = true;

   @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at",nullable = false)
    private Instant updatedAt;

    @JsonIgnore
    @Override
    public @Nullable String getPassword() {
        return passwordHash;
    }

    @Override
    public Collection<String> getRoles() {
        return List.of(this.role.name());
    }

    @Override
    public boolean isEnabled() {
        return SecurityUser.super.isEnabled();
    }

    @Override
    public String getEmailAddress() {
        return emailAddress;
    }
}
