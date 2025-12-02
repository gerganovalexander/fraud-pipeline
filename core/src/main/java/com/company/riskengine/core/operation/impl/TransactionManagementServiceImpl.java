package com.company.riskengine.core.operation.impl;

import static com.company.riskengine.api.config.ErrorDescriptionMessageConstants.AUTHENTICATED_USER_MISMATCH_MESSAGE;
import static com.company.riskengine.api.config.ErrorDescriptionMessageConstants.USER_BY_ID_DOES_NOT_EXIST;
import static com.company.riskengine.api.config.RestApiErrors.AUTHENTICATED_USER_MISMATCH;
import static com.company.riskengine.api.config.RestApiErrors.USER_NOT_FOUND;

import com.company.riskengine.api.enumeration.FraudReasonType;
import com.company.riskengine.api.errors.exceptions.EntityNotFoundException;
import com.company.riskengine.api.errors.exceptions.ForbiddenException;
import com.company.riskengine.core.dto.TransactionRequestInput;
import com.company.riskengine.core.dto.TransactionRequestOutput;
import com.company.riskengine.core.operation.TransactionManagementService;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.core.validation.strategy.TransactionValidationStrategy;
import com.company.riskengine.persistence.entity.FraudResult;
import com.company.riskengine.persistence.entity.Transaction;
import com.company.riskengine.persistence.entity.User;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.FraudResultService;
import com.company.riskengine.persistence.service.TransactionService;
import com.company.riskengine.persistence.service.UserService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles the full validation lifecycle of an incoming transaction request.
 *
 * The flow is as follows:
 * Load the user from the transaction request.
 * Verify the authenticated user matches the transaction owner.
 * Check if the transaction already exists; if it does, return the known fraud result to ensure idempotency.
 * If the transaction is new, persist it.
 * Run the fraud validation strategy -
 * if the list of reasons is empty - transaction IS NOT MARKED as fraud
 * if the list of reasons is not empty - transaction IS MARKED as fraud
 * Persist the computed fraud result.
 * Return the output with the fraud flag and reasons.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionManagementServiceImpl implements TransactionManagementService {
  private final TransactionValidationStrategy validationStrategy;
  private final TransactionService transactionService;
  private final FraudResultService fraudResultService;
  private final UserService userService;

  @Transactional
  @Override
  public TransactionRequestOutput validateTransaction(
      TransactionRequestInput transactionRequestInput) {
    log.info("Commenced fraud validation of transaction");
    UUID inputTransactionId = transactionRequestInput.getTransactionId();

    User user = getUserOrElseThrow(transactionRequestInput);

    validateAuthenticatedUserOwnsTransaction(transactionRequestInput, user);
    log.info("User validations passed successfully");

    boolean existing = transactionService.existsById(inputTransactionId);
    if (existing) {
      log.info(
          "Transaction with id {} already exists. Returning known fraud result",
          inputTransactionId);
      Optional<FraudResult> optionalFraudResult =
          fraudResultService.findByTransactionId(inputTransactionId);
      if (optionalFraudResult.isPresent()) {
        FraudResult fraudResult = optionalFraudResult.get();
        return buildOutput(inputTransactionId, fraudResult.isFraud(), fraudResult.getReasons());
      }
    }

    Transaction newTransaction =
        buildTransactionEntity(transactionRequestInput, inputTransactionId, user);
    newTransaction = transactionService.saveTransaction(newTransaction);
    log.info("Transaction persisted successfully");

    log.info("Commenced fraud validations");
    List<ReasonType> fraudReasons =
        validationStrategy.validate(buildValidatorData(transactionRequestInput));

    FraudResult fraudResultEntity = buildFraudResult(fraudReasons, newTransaction);
    fraudResultService.save(fraudResultEntity);
    log.info("Fraud result persisted successfully");

    return buildOutput(inputTransactionId, !fraudReasons.isEmpty(), fraudReasons);
  }

  private User getUserOrElseThrow(TransactionRequestInput transactionRequestInput) {
    return userService
        .findById(transactionRequestInput.getUserId())
        .orElseThrow(() -> new EntityNotFoundException(USER_NOT_FOUND, USER_BY_ID_DOES_NOT_EXIST));
  }

  private static void validateAuthenticatedUserOwnsTransaction(
      TransactionRequestInput transactionRequestInput, User user) {
    if (!user.getEmail().equals(transactionRequestInput.getEmail())) {
      throw new ForbiddenException(
          AUTHENTICATED_USER_MISMATCH, AUTHENTICATED_USER_MISMATCH_MESSAGE);
    }
  }

  private static Transaction buildTransactionEntity(
      TransactionRequestInput transactionRequestInput, UUID inputTransactionId, User user) {
    return Transaction.builder()
        .id(inputTransactionId)
        .user(user)
        .transactionTimestamp(transactionRequestInput.getTimestamp())
        .amount(transactionRequestInput.getAmount())
        .countryCode(transactionRequestInput.getCountryCode())
        .latitude(transactionRequestInput.getLatitudeCoordinates())
        .longitude(transactionRequestInput.getLongitudeCoordinates())
        .build();
  }

  private static TransactionData buildValidatorData(
      TransactionRequestInput transactionRequestInput) {
    return TransactionData.builder()
        .userId(transactionRequestInput.getUserId())
        .countryCode(transactionRequestInput.getCountryCode())
        .latitude(transactionRequestInput.getLatitudeCoordinates())
        .longitude(transactionRequestInput.getLongitudeCoordinates())
        .build();
  }

  private static FraudResult buildFraudResult(
      List<ReasonType> fraudReasons, Transaction newTransaction) {
    return FraudResult.builder()
        .isFraud(!fraudReasons.isEmpty())
        .transaction(newTransaction)
        .reasons(new HashSet<>(fraudReasons))
        .build();
  }

  private static TransactionRequestOutput buildOutput(
      UUID inputTransactionId, boolean fraudResult, Collection<ReasonType> reasons) {
    return TransactionRequestOutput.builder()
        .transactionId(inputTransactionId)
        .isFraud(fraudResult)
        .reasons(mapToOutputReasons(reasons))
        .build();
  }

  private static Set<FraudReasonType> mapToOutputReasons(Collection<ReasonType> reasons) {
    return reasons.stream()
        .map(reasonType -> FraudReasonType.valueOf(reasonType.name()))
        .collect(Collectors.toSet());
  }
}
