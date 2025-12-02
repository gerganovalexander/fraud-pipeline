package com.company.riskengine.core.validation.rules.impl;

import static org.instancio.Select.field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.persistence.entity.Transaction;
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
class MaxTransactionsPerMinuteRuleTest {

  private static final UUID USER_ID = UUID.randomUUID();

  @Mock
  private TransactionService transactionService;

  @InjectMocks
  private MaxTransactionsPerMinuteRule rule;

  @Test
  void validate_shouldFail_whenTransactionsExceedLimit() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .create();

    List<Transaction> transactions =
        Instancio.ofList(Transaction.class).size(11).create();

    when(transactionService.findTransactionsByUserWithin1Minute(USER_ID)).thenReturn(transactions);

    RuleResult result = rule.validate(data);

    assertFalse(result.passed());
    assertEquals(ReasonType.TOO_MANY_TRANSACTIONS, result.reason());
    verify(transactionService).findTransactionsByUserWithin1Minute(USER_ID);
  }

  @Test
  void validate_shouldPass_whenTransactionsWithinLimit() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getUserId), USER_ID)
        .create();

    List<Transaction> transactions = Instancio.ofList(Transaction.class).size(5).create();

    when(transactionService.findTransactionsByUserWithin1Minute(USER_ID)).thenReturn(transactions);

    RuleResult result = rule.validate(data);

    assertTrue(result.passed());
    assertNull(result.reason());
    verify(transactionService).findTransactionsByUserWithin1Minute(USER_ID);
  }
}
