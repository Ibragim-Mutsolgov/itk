package com.testproject.itk.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "wallet")
public class Wallet {

    @Id
    @Column(name = "wallet_UUID", nullable = false, unique = true)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID walletUUID;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Version
    @Column(nullable = false)
    private Long version;
}
