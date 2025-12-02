package com.company.riskengine.core.validation.rules;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;

public interface TransactionRule {
  RuleResult validate(TransactionData transactionData);
}
