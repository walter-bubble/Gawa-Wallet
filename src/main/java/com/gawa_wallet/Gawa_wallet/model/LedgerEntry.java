package com.gawa_wallet.Gawa_wallet.model;

import com.gawa_wallet.Gawa_wallet.enums.LedgerDirection;
import com.gawa_wallet.Gawa_wallet.enums.LedgerEntryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ledger_entries")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "transaction_ref",nullable = false,length = 100)
    private String transactionRef;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "wallet_id",nullable = false)
    private Wallet wallet;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "bucket_id",nullable = false)
    private ExpenseBucket bucket;

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type",nullable = false,length = 20)
    private LedgerEntryType entryType;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction",nullable = false,length = 20)
    private LedgerDirection direction;

    @Column(name = "amount",nullable = false,precision = 19,scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_after",precision = 19,scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "description",length = 250)
    private String description;

    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;
}