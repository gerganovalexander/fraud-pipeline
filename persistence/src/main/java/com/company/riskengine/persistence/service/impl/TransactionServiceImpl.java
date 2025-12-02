package com.company.riskengine.persistence.service.impl;

import static com.company.riskengine.persistence.config.SharedConstants.CACHE_RECENT_COUNTRIES;
import static com.company.riskengine.persistence.config.SharedConstants.CACHE_RECENT_LOCATIONS;

import com.company.riskengine.persistence.entity.Transaction;
import com.company.riskengine.persistence.service.TransactionService;
import com.company.riskengine.persistence.service.dto.CountryTimestamp;
import com.company.riskengine.persistence.service.dto.TransactionCache;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

/**
 * Manages transactions and recent activity caches used for fraud rules.
 * Persists transactions, updates Hazelcast caches for locations and countries using locks
 * to prevent race conditions and ensure data consistency.
 * Provides methods to check existence, fetch recent transactions, and recent countries
 * from cache or database with automatic pruning of expired entries.
 * saveTransaction updates caches atomically; getRecentTransactionsForDistanceCheck and
 * getRecentCountriesForUser populate caches with locks when needed.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

  private static final int DISTANCE_WINDOW_MINUTES = 30; // Scenario 2
  private static final int COUNTRIES_WINDOW_MINUTES = 10; // Scenario 4

  private final HazelcastInstance hazelcastInstance;
  private final TransactionRepository transactionRepository;

  @Override
  public List<Transaction> findAllTransactions() {
    return transactionRepository.findAll();
  }

  /**
   * Saves the transaction and updates both the recent-locations and recent-countries Hazelcast caches.
   *
   * The flow is as follows:
   * Persist the transaction.
   * Acquire locks on Hazelcast caches to prevent race conditions during updates.
   * Update the user's recent location list and evict entries outside the time window.
   * Update the user's recent country list, evict old entries, and deduplicate by country.
   * Release locks and store updated data back into Hazelcast with TTL.
   */
  @Override
  public Transaction saveTransaction(Transaction transaction) {
    UUID userId = transaction.getUser().getId();

    Transaction savedTransaction = transactionRepository.save(transaction);

    // Recent locations
    IMap<UUID, List<TransactionCache>> locationsCache =
        hazelcastInstance.getMap(CACHE_RECENT_LOCATIONS);

    // Lock to prevent race conditions
    locationsCache.lock(userId);
    try {
      List<TransactionCache> recentLocations =
          locationsCache.getOrDefault(userId, new ArrayList<>());

      recentLocations.add(buildTransactionCacheDto(savedTransaction));

      // Remove transactions outside the window
      Instant distanceCutoff = getCutoffInstant(DISTANCE_WINDOW_MINUTES);
      recentLocations.removeIf(tx -> tx.getTransactionTimestamp().isBefore(distanceCutoff));

      // Update and reset window
      locationsCache.set(userId, recentLocations, DISTANCE_WINDOW_MINUTES, TimeUnit.MINUTES);
      log.info(
          "Locations cache updated for user {} with {} transactions",
          userId,
          recentLocations.size());
    } finally {
      locationsCache.unlock(userId);
    }

    // Recent countries
    IMap<UUID, List<CountryTimestamp>> countriesCache =
        hazelcastInstance.getMap(CACHE_RECENT_COUNTRIES);

    // Lock to prevent race conditions
    countriesCache.lock(userId);
    try {
      List<CountryTimestamp> recentCountries =
          countriesCache.getOrDefault(userId, new ArrayList<>());

      recentCountries.add(buildCountryTimestampDto(transaction));

      // Remove entries outside the window
      Instant countriesCutoff = getCutoffInstant(COUNTRIES_WINDOW_MINUTES);
      recentCountries.removeIf(ct -> ct.getTimestamp().isBefore(countriesCutoff));

      // Deduplicate by country code, keeping latest timestamp
      Map<String, CountryTimestamp> deduplicated = deduplicateByCountryCode(recentCountries);
      recentCountries = new ArrayList<>(deduplicated.values());

      // Update and reset window
      countriesCache.set(userId, recentCountries, COUNTRIES_WINDOW_MINUTES, TimeUnit.MINUTES);
      log.info("Countries cache updated for user {}: {} countries", userId, recentCountries.size());
    } finally {
      countriesCache.unlock(userId);
    }
    return savedTransaction;
  }

  @Override
  public boolean existsById(UUID transactionId) {
    return transactionRepository.existsById(transactionId);
  }

  /**
   * Loads all user transactions from the past minute, ordered by most recent first.
   * DB index on userId and timestamp is created to ensure fast lookup during fraud rule validation.
   */
  @Override
  public List<Transaction> findTransactionsByUserWithin1Minute(UUID userId) {
    Instant now = Instant.now();
    Instant oneMinuteAgo = now.minus(1, ChronoUnit.MINUTES);
    log.info("Fetching transactions for user {} from {} to {}", userId, oneMinuteAgo, now);
    return transactionRepository
        .findAllByUser_IdAndTransactionTimestampBetweenOrderByTransactionTimestampDesc(
            userId, oneMinuteAgo, now);
  }

  /**
   * Returns recent transactions used for distance validation.
   *
   * The flow is as follows:
   * Attempt to read recent locations from Hazelcast and prune expired entries.
   * If valid cached data exists, return it; otherwise fetch recent transactions from the database.
   * Acquire a lock when populating the cache to prevent race conditions.
   * DB index on userId and timestamp is created to ensure fast lookup during fraud rule validation.
   */
  @Override
  public List<TransactionCache> getRecentTransactionsForDistanceCheck(UUID userId) {

    IMap<UUID, List<TransactionCache>> cache = hazelcastInstance.getMap(CACHE_RECENT_LOCATIONS);
    List<TransactionCache> cachedLocations = cache.get(userId);

    Instant cutoff = getCutoffInstant(DISTANCE_WINDOW_MINUTES);

    if (cachedLocations != null) {
      cachedLocations.removeIf(
          transaction -> transaction.getTransactionTimestamp().isBefore(cutoff));

      if (!cachedLocations.isEmpty()) {
        log.info("Cache hit for user {}: {} transactions", userId, cachedLocations.size());
        return List.copyOf(cachedLocations);
      }
    }

    // Cache fallback - fetch from DB
    List<Transaction> recentTransactions = transactionRepository.findRecentByUser(userId, cutoff);
    List<TransactionCache> recentLocations = recentTransactions.stream()
        .map(transaction -> buildTransactionCacheDto(transaction))
        .filter(transaction -> !transaction.getTransactionTimestamp().isBefore(cutoff))
        .toList();

    if (!recentTransactions.isEmpty()) {
      cache.lock(userId);
      try {
        cache.set(userId, recentLocations, DISTANCE_WINDOW_MINUTES, TimeUnit.MINUTES);
        log.info("Cache populated for user {}: {} transactions", userId, recentTransactions.size());
      } finally {
        cache.unlock(userId);
      }
    }

    return recentLocations;
  }

  /**
   * Returns the list of recent countries associated with the user's transactions.
   *
   * The flow is as follows:
   * Attempt to read recent country activity from Hazelcast and prune expired entries.
   * If valid cached data exists, return distinct country codes.
   * Otherwise, fetch recent transactions from the database, deduplicate by country.
   * Acquire a lock when populating the cache to prevent race conditions and ensure consistency.
   * DB index on userId and timestamp is created to ensure fast lookup during fraud rule validation.
   */
  @Override
  public List<String> getRecentCountriesForUser(UUID userId) {

    IMap<UUID, List<CountryTimestamp>> cache = hazelcastInstance.getMap(CACHE_RECENT_COUNTRIES);
    List<CountryTimestamp> cachedCountries = cache.get(userId);

    Instant cutoff = getCutoffInstant(COUNTRIES_WINDOW_MINUTES);

    if (cachedCountries != null) {
      cachedCountries.removeIf(ct -> ct.getTimestamp().isBefore(cutoff));

      if (!cachedCountries.isEmpty()) {
        log.info("Cache hit for user {}: {} countries", userId, cachedCountries.size());
        return cachedCountries.stream()
            .map(CountryTimestamp::getCountryCode)
            .distinct()
            .toList();
      }
    }

    // Cache fallback - fetch from DB
    List<Transaction> recentTransactions = transactionRepository.findRecentByUser(userId, cutoff);

    List<CountryTimestamp> recentCountryTimestamps = recentTransactions.stream()
        .map(transaction -> buildCountryTimestampDto(transaction))
        .filter(ct -> !ct.getTimestamp().isBefore(cutoff))
        .toList();

    // Deduplicate by country code, keeping latest timestamp
    Map<String, CountryTimestamp> deduplicated = deduplicateByCountryCode(recentCountryTimestamps);
    recentCountryTimestamps = new ArrayList<>(deduplicated.values());

    if (!recentCountryTimestamps.isEmpty()) {
      cache.lock(userId);
      try {
        cache.set(userId, recentCountryTimestamps, COUNTRIES_WINDOW_MINUTES, TimeUnit.MINUTES);
        log.info(
            "Cache populated for user {}: {} countries", userId, recentCountryTimestamps.size());
      } finally {
        cache.unlock(userId);
      }
    }

    return recentCountryTimestamps.stream()
        .map(CountryTimestamp::getCountryCode)
        .toList();
  }

  private static Instant getCutoffInstant(int window) {
    return Instant.now().minus(window, ChronoUnit.MINUTES);
  }

  private static TransactionCache buildTransactionCacheDto(Transaction savedTransaction) {
    return TransactionCache.builder()
        .countryCode(savedTransaction.getCountryCode())
        .latitude(savedTransaction.getLatitude())
        .longitude(savedTransaction.getLongitude())
        .transactionTimestamp(savedTransaction.getTransactionTimestamp())
        .build();
  }

  private static CountryTimestamp buildCountryTimestampDto(Transaction transaction) {
    return CountryTimestamp.builder()
        .countryCode(transaction.getCountryCode())
        .timestamp(transaction.getTransactionTimestamp())
        .build();
  }

  private static Map<String, CountryTimestamp> deduplicateByCountryCode(
      List<CountryTimestamp> recentCountries) {
    return recentCountries.stream()
        .collect(Collectors.toMap(
            CountryTimestamp::getCountryCode, ct -> ct, (existing, replacement) -> replacement));
  }

  @Repository
  public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    // Scenario 1 : more than 10 transactions for 1 min
    List<Transaction> findAllByUser_IdAndTransactionTimestampBetweenOrderByTransactionTimestampDesc(
        UUID userId, Instant from, Instant to);

    // Scenario 2 and 4 : recent transactions for distance check (last 30 min) and for countries
    @Query(
        """
        select t
        from Transaction t
        where t.user.id = :userId
          and t.transactionTimestamp >= :from
        order by t.transactionTimestamp desc
    """)
    List<Transaction> findRecentByUser(@Param("userId") UUID userId, @Param("from") Instant from);
  }
}
