package com.company.riskengine.core.dto;

import com.company.riskengine.api.enumeration.FraudReasonType;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequestOutput {
  private UUID transactionId;
  private boolean isFraud;
  private Set<FraudReasonType> reasons = new HashSet<>();
}
