package com.company.riskengine.core.validation.rules.impl;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.core.validation.rules.TransactionRule;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Validates whether the user exceeds the allowed number of transactions per minute - 10.
 *
 * The flow is as follows:
 * Fetch all user transactions within the past minute.
 * Count the number of retrieved transactions.
 * If the count exceeds the allowed limit, return a failed rule result.
 * Otherwise, return a passed rule result.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MaxTransactionsPerMinuteRule implements TransactionRule {
  public static final int MAX_ALLOWED_TRANSACTION_PER_MINUTE = 10;
  private final TransactionService transactionService;

  @Override
  public RuleResult validate(TransactionData transactionData) {
    log.info("Validating max transactions per minute");
    long count = transactionService
        .findTransactionsByUserWithin1Minute(transactionData.getUserId())
        .size();
    return count > MAX_ALLOWED_TRANSACTION_PER_MINUTE
        ? RuleResult.fail(ReasonType.TOO_MANY_TRANSACTIONS)
        : RuleResult.pass();
  }
}
