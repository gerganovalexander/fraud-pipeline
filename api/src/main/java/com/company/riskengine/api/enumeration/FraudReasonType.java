package com.company.riskengine.api.enumeration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FraudReasonType {
  TOO_MANY_TRANSACTIONS("User exceeded 10 transactions in 1 minute"),
  HIGH_DISTANCE("Transactions from locations >300 km apart in 30 minutes"),
  BLACKLISTED_COUNTRY("Transaction originated from a blacklisted country"),
  MULTIPLE_COUNTRIES("User created transactions in 3+ countries in 10 minutes");

  private final String description;
}
