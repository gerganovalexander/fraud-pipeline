package com.company.riskengine.core.validation.dto;

import java.util.UUID;
import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransactionData {
  private UUID userId;
  private double latitude;
  private double longitude;
  private String countryCode;
}
