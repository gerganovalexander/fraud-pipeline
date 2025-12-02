package com.company.riskengine.core.validation.rules.impl;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.core.validation.rules.TransactionRule;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.TransactionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Validates whether the user has performed transactions in 3 or more different countries
 * within the last 10 minutes.
 *
 * The flow is as follows:
 * Fetch the list of recent countries the user has transacted from.
 * Determine how many distinct countries appear.
 * If the count exceeds the allowed threshold, return a failed rule result.
 * Otherwise, return a passed rule result.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MultiCountriesRule implements TransactionRule {
  public static final int MAX_ALLOWED_TRANSACTION_IN_DIFFERENT_COUNTRIES = 3;
  private final TransactionService transactionService;

  @Override
  public RuleResult validate(TransactionData transactionData) {
    log.info("Validating multi countries rule");
    List<String> countries =
        transactionService.getRecentCountriesForUser(transactionData.getUserId());

    return countries.size() >= MAX_ALLOWED_TRANSACTION_IN_DIFFERENT_COUNTRIES
        ? RuleResult.fail(ReasonType.MULTIPLE_COUNTRIES)
        : RuleResult.pass();
  }
}
