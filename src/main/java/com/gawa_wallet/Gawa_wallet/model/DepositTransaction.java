package com.gawa_wallet.Gawa_wallet.model;

import com.gawa_wallet.Gawa_wallet.enums.PaymentSource;
import com.gawa_wallet.Gawa_wallet.enums.TransactionStatus;
import jakarta.persistence.*;
import jdk.jfr.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;


import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deposit_transactions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DepositTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "wallet_id",nullable = false)
    private Wallet wallet;

    @Enumerated(EnumType.STRING)
    @Column(name = "source",nullable = false,length = 10)
    private PaymentSource source;

    @Column(name = "external_ref",length = 25,unique = true,nullable = false)
    private String externalRef;

    @Column(name = "amount", nullable = false,precision = 19,scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false,length = 20)
    private TransactionStatus status = TransactionStatus.PENDING;

    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;
}
