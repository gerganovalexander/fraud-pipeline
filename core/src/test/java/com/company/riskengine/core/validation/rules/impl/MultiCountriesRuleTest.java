package com.company.riskengine.core.validation.rules.impl;

import static org.instancio.Select.field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.TransactionService;
import java.util.List;
import java.util.UUID;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MultiCountriesRuleTest {

  private static final UUID USER_ID = UUID.randomUUID();

  @Mock
  private TransactionService transactionService;

  @InjectMocks
  private MultiCountriesRule rule;

  @Test
  void validate_shouldFail_whenUserHasTransactionsInThreeOrMoreCountries() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .create();

    List<String> recentCountries = List.of("BG", "DE", "US");

    when(transactionService.getRecentCountriesForUser(USER_ID)).thenReturn(recentCountries);

    RuleResult result = rule.validate(data);

    assertFalse(result.passed());
    assertEquals(ReasonType.MULTIPLE_COUNTRIES, result.reason());
    verify(transactionService).getRecentCountriesForUser(USER_ID);
  }

  @Test
  void validate_shouldPass_whenUserHasTransactionsInFewerThanThreeCountries() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .create();

    List<String> recentCountries = List.of("BG", "DE");

    when(transactionService.getRecentCountriesForUser(USER_ID)).thenReturn(recentCountries);

    RuleResult result = rule.validate(data);

    assertTrue(result.passed());
    assertNull(result.reason());
    verify(transactionService).getRecentCountriesForUser(USER_ID);
  }
}
