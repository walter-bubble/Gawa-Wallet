package com.gawa_wallet.Gawa_wallet.model;

import com.gawa_wallet.Gawa_wallet.enums.AllocationMode;
import com.gawa_wallet.Gawa_wallet.enums.BucketCategory;
import com.gawa_wallet.Gawa_wallet.enums.ResetPolicy;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "expense_buckets",uniqueConstraints = {
        @UniqueConstraint(name = "uq_wallet_bucket_name",columnNames = {"wallet_id","name"})
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseBucket {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "wallet_id",nullable = false)
    private Wallet wallet;

    @Column(name = "bucket_name",nullable = false,length = 30)
    private String bucketName;

    @Enumerated(EnumType.STRING)
    @Column(name = "category",nullable = false,length = 25)
    private BucketCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "allocation_mode",nullable = false,length = 20)
    private AllocationMode allocationMode;

    @Column(name = "allocation_value",nullable = false,precision = 19,scale = 2)
    private BigDecimal allocationValue;

    @Column(name = "target_amount",precision = 19,scale = 2)
    private BigDecimal targetAmount;

    @Column(name = "current_balance",precision = 19,scale = 2)
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "priority",nullable = false)
    private Integer priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "reset_policy",nullable = false,length = 20)
    private ResetPolicy resetPolicy = ResetPolicy.MONTHLY_SWEEP;

    @Column(name = "is_locked",nullable = false)
    private boolean locked = false;

    @Column(name = "is_active",nullable = false)
    private boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at",nullable = false)
    private Instant updatedAt;
}
