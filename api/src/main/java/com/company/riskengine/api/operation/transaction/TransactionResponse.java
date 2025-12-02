package com.company.riskengine.api.operation.transaction;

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
public class TransactionResponse {
  private UUID transactionId;
  private Boolean isFraud;
  private Set<FraudReasonType> reasons = new HashSet<>();
}
