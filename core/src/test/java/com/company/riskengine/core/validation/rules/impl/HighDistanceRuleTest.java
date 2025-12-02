package com.company.riskengine.core.validation.rules.impl;

import static org.instancio.Select.field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.TransactionService;
import com.company.riskengine.persistence.service.dto.TransactionCache;
import java.util.List;
import java.util.UUID;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HighDistanceRuleTest {

  private static final UUID USER_ID = UUID.randomUUID();

  @Mock
  private TransactionService transactionService;

  @InjectMocks
  private HighDistanceRule rule;

  @Test
  void validate_shouldFail_whenDistanceExceedsThreshold() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .set(field(TransactionData::getLatitude), 0.0)
        .set(field(TransactionData::getLongitude), 0.0)
        .create();

    TransactionCache farTransaction = Instancio.of(TransactionCache.class)
        .set(field(TransactionCache::getLatitude), 10.0)
        .set(field(TransactionCache::getLongitude), 10.0)
        .create();

    when(transactionService.getRecentTransactionsForDistanceCheck(USER_ID))
        .thenReturn(List.of(farTransaction));

    RuleResult result = rule.validate(data);

    assertFalse(result.passed());
    assertEquals(ReasonType.HIGH_DISTANCE, result.reason());
    verify(transactionService).getRecentTransactionsForDistanceCheck(USER_ID);
  }

  @Test
  void validate_shouldPass_whenAllDistancesWithinThreshold() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .set(field(TransactionData::getLatitude), 0.0)
        .set(field(TransactionData::getLongitude), 0.0)
        .create();

    TransactionCache closeTransaction = Instancio.of(TransactionCache.class)
        .set(field(TransactionCache::getLatitude), 0.5)
        .set(field(TransactionCache::getLongitude), 0.5)
        .create();

    when(transactionService.getRecentTransactionsForDistanceCheck(USER_ID))
        .thenReturn(List.of(closeTransaction));

    RuleResult result = rule.validate(data);

    assertTrue(result.passed());
    assertNull(result.reason());
    verify(transactionService).getRecentTransactionsForDistanceCheck(USER_ID);
  }
}
