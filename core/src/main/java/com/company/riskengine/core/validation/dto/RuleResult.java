package com.company.riskengine.core.validation.dto;

import com.company.riskengine.persistence.enumeration.ReasonType;

public record RuleResult(boolean passed, ReasonType reason) {

  public static RuleResult pass() {
    return new RuleResult(true, null);
  }

  public static RuleResult fail(ReasonType reason) {
    return new RuleResult(false, reason);
  }

  public boolean passed() {
    return passed;
  }
}
