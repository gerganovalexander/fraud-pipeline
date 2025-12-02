package com.company.riskengine.persistence.service.impl;

import com.company.riskengine.persistence.entity.FraudResult;
import com.company.riskengine.persistence.service.FraudResultService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudResultServiceImpl implements FraudResultService {
  private final FraudResultRepository fraudResultRepository;

  @Override
  public FraudResult save(FraudResult fraudResult) {
    return fraudResultRepository.save(fraudResult);
  }

  @Override
  public Optional<FraudResult> findByTransactionId(UUID transactionId) {
    return fraudResultRepository.findByTransactionId(transactionId);
  }

  @Repository
  public interface FraudResultRepository extends JpaRepository<FraudResult, UUID> {
    Optional<FraudResult> findByTransactionId(UUID transactionId);
  }
}
