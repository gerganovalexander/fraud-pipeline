package com.company.riskengine.persistence.entity;

import com.company.riskengine.persistence.enumeration.ReasonType;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "fraud_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FraudResult extends BaseEntity {
  @OneToOne
  @JoinColumn(name = "transaction_id", nullable = false)
  private Transaction transaction;

  @Column(nullable = false)
  private boolean isFraud;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(
      name = "fraud_result_reasons",
      joinColumns = @JoinColumn(name = "fraud_result_id"))
  @Column(name = "reason", nullable = false)
  @Enumerated(EnumType.STRING)
  private Set<ReasonType> reasons = new HashSet<>();
}
