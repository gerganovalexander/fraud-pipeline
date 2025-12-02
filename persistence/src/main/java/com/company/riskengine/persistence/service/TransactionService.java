package com.company.riskengine.persistence.service;

import com.company.riskengine.persistence.entity.Transaction;
import com.company.riskengine.persistence.service.dto.TransactionCache;
import java.util.List;
import java.util.UUID;

public interface TransactionService {
  List<Transaction> findAllTransactions();

  Transaction saveTransaction(Transaction transaction);

  boolean existsById(UUID transactionId);
  /**
   * Scenario 1: Get all transactions of a user within a minute.
   */
  List<Transaction> findTransactionsByUserWithin1Minute(UUID userId);

  /**
   * Scenario 2: Get all transactions of a user within a 30 minutes window for distance check.
   */
  List<TransactionCache> getRecentTransactionsForDistanceCheck(UUID userId);
  /**
   * Scenario 4: Get all countries from all transactions of a user within a 10 minutes window.
   */
  List<String> getRecentCountriesForUser(UUID userId);
}
