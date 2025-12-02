package com.company.riskengine.core.validation.rules.impl;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.core.validation.rules.TransactionRule;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.BlacklistedCountryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Validates whether the transaction originates from a blacklisted country.
 *
 * The flow is as follows:
 * Retrieve the country code from the transaction data.
 * Check if the country is present in the blacklist.
 * If it is blacklisted, return a failed rule result.
 * If not, return a passed rule result.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BlacklistedCountriesRule implements TransactionRule {
  private final BlacklistedCountryService blacklistedCountryService;

  @Override
  public RuleResult validate(TransactionData transactionData) {
    log.info("Validating blacklisted countries");
    return blacklistedCountryService.isCountryBlacklisted(transactionData.getCountryCode())
        ? RuleResult.fail(ReasonType.BLACKLISTED_COUNTRY)
        : RuleResult.pass();
  }
}
