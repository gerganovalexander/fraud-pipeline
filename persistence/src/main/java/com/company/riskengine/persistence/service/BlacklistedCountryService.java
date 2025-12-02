package com.company.riskengine.persistence.service;

import com.company.riskengine.persistence.entity.BlacklistedCountry;
import java.util.List;

public interface BlacklistedCountryService {
  /**
   * Scenario 3: Validate whether a transaction has been made within a territory of a blacklisted country.
   */
  boolean isCountryBlacklisted(String countryCode);

  List<BlacklistedCountry> findAllBlacklistedCountries();
}
