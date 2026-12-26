package com.gawa_wallet.Gawa_wallet.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private AppUser user;

    @Column(name = "total_balance",precision = 19,scale = 2,nullable = false)
    private BigDecimal totalBalance=BigDecimal.ZERO;

    @Column(name = "unallocated_balance",precision = 19,scale = 2,nullable = false)
    private BigDecimal unallocatedBalance = BigDecimal.ZERO;

    @OneToMany(mappedBy = "wallet",cascade = CascadeType.ALL,orphanRemoval = true)
    @OrderBy("priority ASC")
    private List<ExpenseBucket>buckets = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at",nullable = false)
    private Instant updatedAt;
}
