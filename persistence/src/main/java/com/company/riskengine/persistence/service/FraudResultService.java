package com.company.riskengine.persistence.service;

import com.company.riskengine.persistence.entity.FraudResult;
import java.util.Optional;
import java.util.UUID;

public interface FraudResultService {
  FraudResult save(FraudResult fraudResult);

  Optional<FraudResult> findByTransactionId(UUID transactionId);
}
