package com.company.riskengine.persistence.service.dto;

import java.time.Instant;
import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CountryTimestamp {
  private String countryCode;
  private Instant timestamp;
}
