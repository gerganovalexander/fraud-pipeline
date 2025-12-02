package com.company.riskengine.persistence.config;

import static com.company.riskengine.persistence.config.SharedConstants.*;

import com.company.riskengine.persistence.entity.BlacklistedCountry;
import com.company.riskengine.persistence.service.BlacklistedCountryService;
import com.company.riskengine.persistence.service.TransactionService;
import com.company.riskengine.persistence.service.dto.CountryTimestamp;
import com.company.riskengine.persistence.service.dto.TransactionCache;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CacheInitializer {

  private final HazelcastInstance hazelcastInstance;
  private final TransactionService transactionService;
  private final BlacklistedCountryService blacklistedCountryService;

  @EventListener(ApplicationReadyEvent.class)
  public void populateCaches() {
    log.info("Commenced pre-populating caches on startup");

    // Blacklisted countries
    IMap<String, Set<String>> cache = hazelcastInstance.getMap(CACHE_BLACKLISTED_COUNTRIES);

    List<BlacklistedCountry> allCountries = blacklistedCountryService.findAllBlacklistedCountries();
    Set<String> countryCodes =
        allCountries.stream().map(BlacklistedCountry::getCountryCode).collect(Collectors.toSet());

    cache.put(GLOBAL_KEY, countryCodes);
    log.info("Loaded {} blacklisted countries into cache", countryCodes.size());

    // Recent locations & countries
    Instant distanceCutoff = getCutoffInstant(DISTANCE_WINDOW_MINUTES);
    Instant countryCutoff = getCutoffInstant(COUNTRIES_WINDOW_MINUTES);

    IMap<UUID, List<TransactionCache>> locationsCache =
        hazelcastInstance.getMap(CACHE_RECENT_LOCATIONS);
    IMap<UUID, List<CountryTimestamp>> countriesCache =
        hazelcastInstance.getMap(CACHE_RECENT_COUNTRIES);

    transactionService.findAllTransactions().forEach(transaction -> {
      // Locations
      locationsCache.compute(transaction.getUser().getId(), (userId, transactionCacheList) -> {
        if (transactionCacheList == null) transactionCacheList = new ArrayList<>();
        if (!transaction.getTransactionTimestamp().isBefore(distanceCutoff))
          transactionCacheList.add(TransactionCache.builder()
              .countryCode(transaction.getCountryCode())
              .latitude(transaction.getLatitude())
              .longitude(transaction.getLongitude())
              .transactionTimestamp(transaction.getTransactionTimestamp())
              .build());
        return transactionCacheList;
      });

      // Countries
      countriesCache.compute(transaction.getUser().getId(), (userId, countryTimestampList) -> {
        if (countryTimestampList == null) countryTimestampList = new ArrayList<>();
        if (!transaction.getTransactionTimestamp().isBefore(countryCutoff))
          countryTimestampList.add(CountryTimestamp.builder()
              .countryCode(transaction.getCountryCode())
              .timestamp(transaction.getTransactionTimestamp())
              .build());
        return countryTimestampList;
      });
    });
    log.info("Loaded locations and countries cache");

    log.info("Cache pre-population completed");
  }

  private static Instant getCutoffInstant(int window) {
    return Instant.now().minus(window, ChronoUnit.MINUTES);
  }
}
