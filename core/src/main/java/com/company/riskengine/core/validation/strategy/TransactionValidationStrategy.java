package com.company.riskengine.core.validation.strategy;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.core.validation.rules.TransactionRule;
import com.company.riskengine.persistence.enumeration.ReasonType;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Executes all configured transaction validation rules and collects the reasons for any failures.
 *
 * The flow is as follows:
 * Iterate over all registered rules.
 * Execute each rule against the provided transaction data.
 * If a rule fails, collect its failure reason.
 * Return the full list of accumulated failure reasons
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionValidationStrategy {
  private final List<TransactionRule> rules;

  public List<ReasonType> validate(final TransactionData transactionData) {
    List<ReasonType> reasons = new ArrayList<>();

    rules.forEach(rule -> {
      RuleResult ruleResult = rule.validate(transactionData);
      if (!ruleResult.passed()) {
        reasons.add(ruleResult.reason());
      }
    });
    return reasons;
  }
}
