package com.company.riskengine.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Transaction extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false)
  private BigDecimal amount;

  @Column(nullable = false)
  private Instant transactionTimestamp;

  @Column(nullable = false)
  private String countryCode;

  @Column(nullable = false)
  private double latitude;

  @Column(nullable = false)
  private double longitude;
}
