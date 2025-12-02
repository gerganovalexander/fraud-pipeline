package com.company.riskengine.rest.controllers;

import static com.company.riskengine.api.config.RestApiRoutes.TRANSACTIONS;

import com.company.riskengine.api.operation.transaction.TransactionRequest;
import com.company.riskengine.api.operation.transaction.TransactionResponse;
import com.company.riskengine.core.dto.TransactionRequestInput;
import com.company.riskengine.core.dto.TransactionRequestOutput;
import com.company.riskengine.core.operation.TransactionManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
@Tag(name = "Transaction", description = "TransactionController")
@SecurityRequirement(name = "Bearer Authentication")
@Slf4j
@AllArgsConstructor
public class TransactionController {
  private final TransactionManagementService transactionManagementService;

  @PostMapping(value = TRANSACTIONS, produces = MediaType.APPLICATION_JSON_VALUE)
  @Operation(summary = "Validates an incoming transaction in conjunction with specific rules")
  public ResponseEntity<TransactionResponse> transactionRequest(
      @RequestBody @Valid TransactionRequest transactionRequest, Authentication authentication) {
    String email = (String) authentication.getPrincipal();
    TransactionRequestInput input = buildInput(transactionRequest, email);

    TransactionRequestOutput result = transactionManagementService.validateTransaction(input);

    TransactionResponse transactionResponse = buildResponse(result);

    return ResponseEntity.ok(transactionResponse);
  }

  private static TransactionRequestInput buildInput(
      TransactionRequest transactionRequest, String email) {
    return TransactionRequestInput.builder()
        .transactionId(transactionRequest.getTransactionId())
        .userId(transactionRequest.getUserId())
        .amount(transactionRequest.getAmount())
        .timestamp(transactionRequest.getTimestamp())
        .countryCode(transactionRequest.getCountryCode())
        .latitudeCoordinates(transactionRequest.getLatitudeCoordinates())
        .longitudeCoordinates(transactionRequest.getLongitudeCoordinates())
        .email(email)
        .build();
  }

  private static TransactionResponse buildResponse(TransactionRequestOutput result) {
    return TransactionResponse.builder()
        .transactionId(result.getTransactionId())
        .isFraud(result.isFraud())
        .reasons(result.getReasons())
        .build();
  }
}
