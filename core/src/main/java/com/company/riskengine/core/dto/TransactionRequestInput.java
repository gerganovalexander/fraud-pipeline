package com.company.riskengine.core.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequestInput {
  private UUID transactionId;
  private UUID userId;
  private BigDecimal amount;
  private Instant timestamp;
  private String countryCode;
  private Double latitudeCoordinates;
  private Double longitudeCoordinates;
  private String email;
}
