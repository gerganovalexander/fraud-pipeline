package com.company.riskengine.core.operation.impl;

import static org.instancio.Select.field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.company.riskengine.api.enumeration.FraudReasonType;
import com.company.riskengine.api.errors.exceptions.ForbiddenException;
import com.company.riskengine.core.dto.TransactionRequestInput;
import com.company.riskengine.core.dto.TransactionRequestOutput;
import com.company.riskengine.core.validation.strategy.TransactionValidationStrategy;
import com.company.riskengine.persistence.entity.FraudResult;
import com.company.riskengine.persistence.entity.Transaction;
import com.company.riskengine.persistence.entity.User;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.FraudResultService;
import com.company.riskengine.persistence.service.TransactionService;
import com.company.riskengine.persistence.service.UserService;
import java.util.*;
import org.instancio.Instancio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionManagementServiceImplTest {

  @Mock
  private TransactionValidationStrategy validationStrategy;

  @Mock
  private TransactionService transactionService;

  @Mock
  private FraudResultService fraudResultService;

  @Mock
  private UserService userService;

  @InjectMocks
  private TransactionManagementServiceImpl service;

  @Test
  void validateTransaction_shouldReturnNotFraud_whenReasonsAreEmpty() {
    TransactionRequestInput input = Instancio.of(TransactionRequestInput.class)
        .set(field(TransactionRequestInput::getTransactionId), UUID.randomUUID())
        .set(field(TransactionRequestInput::getEmail), "user@mail.com")
        .create();

    User user = Instancio.of(User.class)
        .set(field(User::getId), input.getUserId())
        .set(field(User::getEmail), input.getEmail())
        .create();

    Transaction savedTransaction = Instancio.of(Transaction.class)
        .set(field(Transaction::getId), input.getTransactionId())
        .create();

    when(userService.findById(input.getUserId())).thenReturn(Optional.of(user));
    when(transactionService.existsById(input.getTransactionId())).thenReturn(false);
    when(transactionService.saveTransaction(any())).thenReturn(savedTransaction);
    when(validationStrategy.validate(any())).thenReturn(Collections.emptyList());
    when(fraudResultService.save(any())).thenAnswer(inv -> inv.getArgument(0));

    TransactionRequestOutput output = service.validateTransaction(input);

    assertFalse(output.isFraud());
    assertTrue(output.getReasons().isEmpty());
    assertEquals(input.getTransactionId(), output.getTransactionId());
    verify(transactionService).saveTransaction(any());
    verify(fraudResultService).save(any());
  }

  @Test
  void validateTransaction_shouldReturnFraud_whenReasonsExist() {
    TransactionRequestInput input = Instancio.of(TransactionRequestInput.class)
        .set(field(TransactionRequestInput::getTransactionId), UUID.randomUUID())
        .set(field(TransactionRequestInput::getEmail), "user@mail.com")
        .create();

    User user = Instancio.of(User.class)
        .set(field(User::getId), input.getUserId())
        .set(field(User::getEmail), input.getEmail())
        .create();

    Transaction savedTransaction = Instancio.of(Transaction.class)
        .set(field(Transaction::getId), input.getTransactionId())
        .create();

    when(userService.findById(input.getUserId())).thenReturn(Optional.of(user));
    when(transactionService.existsById(input.getTransactionId())).thenReturn(false);
    when(transactionService.saveTransaction(any())).thenReturn(savedTransaction);

    List<ReasonType> reasons = List.of(ReasonType.BLACKLISTED_COUNTRY);
    when(validationStrategy.validate(any())).thenReturn(reasons);
    when(fraudResultService.save(any())).thenAnswer(inv -> inv.getArgument(0));

    TransactionRequestOutput output = service.validateTransaction(input);

    assertTrue(output.isFraud());
    assertTrue(output.getReasons().contains(FraudReasonType.BLACKLISTED_COUNTRY));
    assertEquals(1, output.getReasons().size());
    verify(validationStrategy).validate(any());
    verify(fraudResultService).save(any());
  }

  @Test
  void validateTransaction_shouldReturnExistingFraudResult_whenTransactionAlreadyExists() {
    UUID transactionId = UUID.randomUUID();

    TransactionRequestInput input = Instancio.of(TransactionRequestInput.class)
        .set(field(TransactionRequestInput::getTransactionId), transactionId)
        .set(field(TransactionRequestInput::getEmail), "user@mail.com")
        .create();

    User user = Instancio.of(User.class)
        .set(field(User::getId), input.getUserId())
        .set(field(User::getEmail), input.getEmail())
        .create();

    FraudResult existing = FraudResult.builder()
        .transaction(Transaction.builder().id(transactionId).build())
        .isFraud(true)
        .reasons(Set.of(ReasonType.BLACKLISTED_COUNTRY))
        .build();

    when(userService.findById(input.getUserId())).thenReturn(Optional.of(user));
    when(transactionService.existsById(transactionId)).thenReturn(true);
    when(fraudResultService.findByTransactionId(transactionId)).thenReturn(Optional.of(existing));

    TransactionRequestOutput output = service.validateTransaction(input);

    assertTrue(output.isFraud());
    assertTrue(output.getReasons().contains(FraudReasonType.BLACKLISTED_COUNTRY));
    verify(transactionService, never()).saveTransaction(any());
    verify(validationStrategy, never()).validate(any());
  }

  @Test
  void validateTransaction_shouldThrowForbidden_whenEmailDoesNotMatch() {
    TransactionRequestInput input = Instancio.of(TransactionRequestInput.class)
        .set(field(TransactionRequestInput::getEmail), "a@mail.com")
        .create();

    User user = Instancio.of(User.class)
        .set(field(User::getId), input.getUserId())
        .set(field(User::getEmail), "abc@mail.com")
        .create();

    when(userService.findById(input.getUserId())).thenReturn(Optional.of(user));

    assertThrows(ForbiddenException.class, () -> service.validateTransaction(input));
    verify(transactionService, never()).saveTransaction(any());
    verify(validationStrategy, never()).validate(any());
  }
}
