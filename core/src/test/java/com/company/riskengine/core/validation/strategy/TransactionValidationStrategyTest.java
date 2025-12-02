package com.company.riskengine.core.validation.strategy;

import static org.instancio.Select.field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.core.validation.rules.TransactionRule;
import com.company.riskengine.persistence.enumeration.ReasonType;
import java.util.List;
import java.util.UUID;
import org.instancio.Instancio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionValidationStrategyTest {

  @Mock
  private TransactionRule rule1;

  @Mock
  private TransactionRule rule2;

  private TransactionValidationStrategy strategy;

  private static final UUID USER_ID = UUID.randomUUID();

  @BeforeEach
  void setUp() {
    strategy = new TransactionValidationStrategy(List.of(rule1, rule2));
  }

  @Test
  void validate_shouldCollectReasonsFromAllFailedRules() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .create();

    when(rule1.validate(data)).thenReturn(RuleResult.fail(ReasonType.BLACKLISTED_COUNTRY));
    when(rule2.validate(data)).thenReturn(RuleResult.fail(ReasonType.HIGH_DISTANCE));

    List<ReasonType> reasons = strategy.validate(data);

    assertEquals(2, reasons.size());
    assertTrue(reasons.contains(ReasonType.BLACKLISTED_COUNTRY));
    assertTrue(reasons.contains(ReasonType.HIGH_DISTANCE));

    verify(rule1).validate(data);
    verify(rule2).validate(data);
  }

  @Test
  void validate_shouldReturnEmptyListWhenAllRulesPass() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .create();

    when(rule1.validate(data)).thenReturn(RuleResult.pass());
    when(rule2.validate(data)).thenReturn(RuleResult.pass());

    List<ReasonType> reasons = strategy.validate(data);

    assertTrue(reasons.isEmpty());
    verify(rule1).validate(data);
    verify(rule2).validate(data);
  }

  @Test
  void validate_shouldCollectOnlyFailedRules() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .create();

    when(rule1.validate(data)).thenReturn(RuleResult.fail(ReasonType.TOO_MANY_TRANSACTIONS));
    when(rule2.validate(data)).thenReturn(RuleResult.pass());

    List<ReasonType> reasons = strategy.validate(data);

    assertEquals(1, reasons.size());
    assertEquals(ReasonType.TOO_MANY_TRANSACTIONS, reasons.getFirst());
    verify(rule1).validate(data);
    verify(rule2).validate(data);
  }
}
