package com.company.riskengine.persistence.service.impl;

import static com.company.riskengine.persistence.config.SharedConstants.CACHE_BLACKLISTED_COUNTRIES;
import static com.company.riskengine.persistence.config.SharedConstants.GLOBAL_KEY;

import com.company.riskengine.persistence.entity.BlacklistedCountry;
import com.company.riskengine.persistence.service.BlacklistedCountryService;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

/**
 * Manages blacklisted countries and maintains a global Hazelcast cache for fast lookups.
 *
 * The flow is as follows:
 * On application startup, load all blacklisted countries from the database into Hazelcast.
 * When checking if a country is blacklisted, first consult the cache.
 * If the cache is empty, fall back to the database, repopulate the cache, and return the result.
 * Ensures fast, consistent lookups while minimizing database access.
 * DB index on country code is created to ensure fast lookup during fraud rule validation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BlacklistedCountryServiceImpl implements BlacklistedCountryService {

  private final HazelcastInstance hazelcastInstance;
  private final BlacklistedCountryRepository blacklistedCountryRepository;

  @Override
  public boolean isCountryBlacklisted(String countryCode) {
    IMap<String, Set<String>> cache = hazelcastInstance.getMap(CACHE_BLACKLISTED_COUNTRIES);
    Set<String> blacklisted = cache.get(GLOBAL_KEY);

    // Cache fallback - fetch from DB
    if (blacklisted == null) {
      log.warn("Blacklisted countries cache is empty, fetching from DB as fallback");
      List<BlacklistedCountry> allCountries = blacklistedCountryRepository.findAll();
      blacklisted =
          allCountries.stream().map(BlacklistedCountry::getCountryCode).collect(Collectors.toSet());
      cache.put(GLOBAL_KEY, blacklisted);
    }

    return blacklisted.contains(countryCode);
  }

  @Override
  public List<BlacklistedCountry> findAllBlacklistedCountries() {
    return blacklistedCountryRepository.findAll();
  }

  @Repository
  public interface BlacklistedCountryRepository extends JpaRepository<BlacklistedCountry, UUID> {}
}
