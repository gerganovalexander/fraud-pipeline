package com.company.riskengine.persistence.service.dto;

import java.time.Instant;
import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransactionCache {
  private Instant transactionTimestamp;
  private String countryCode;
  private double latitude;
  private double longitude;
}
