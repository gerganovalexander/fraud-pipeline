package com.company.riskengine.core.validation.rules.impl;

import static org.instancio.Select.field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.BlacklistedCountryService;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BlacklistedCountriesRuleTest {

  private static final String BG_COUNTRY_CODE = "BG";
  private static final String DE_COUNTRY_CODE = "DE";

  @Mock
  private BlacklistedCountryService blacklistedCountryService;

  @InjectMocks
  private BlacklistedCountriesRule rule;

  @Test
  void validate_shouldFail_whenCountryIsBlacklisted() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getCountryCode), BG_COUNTRY_CODE)
        .create();

    when(blacklistedCountryService.isCountryBlacklisted(BG_COUNTRY_CODE)).thenReturn(true);

    RuleResult result = rule.validate(data);

    assertFalse(result.passed());
    assertEquals(ReasonType.BLACKLISTED_COUNTRY, result.reason());
    verify(blacklistedCountryService).isCountryBlacklisted(BG_COUNTRY_CODE);
  }

  @Test
  void validate_shouldPass_whenCountryIsNotBlacklisted() {
    TransactionData data = Instancio.of(TransactionData.class)
        .set(field(TransactionData::getCountryCode), DE_COUNTRY_CODE)
        .create();

    when(blacklistedCountryService.isCountryBlacklisted(DE_COUNTRY_CODE)).thenReturn(false);

    RuleResult result = rule.validate(data);

    assertTrue(result.passed());
    assertNull(result.reason());
    verify(blacklistedCountryService).isCountryBlacklisted(DE_COUNTRY_CODE);
  }
}
