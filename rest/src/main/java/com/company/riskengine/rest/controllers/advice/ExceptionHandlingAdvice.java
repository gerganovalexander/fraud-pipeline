package com.company.riskengine.rest.controllers.advice;

import static com.company.riskengine.api.config.ErrorDescriptionMessageConstants.ENDPOINT_ARGUMENTS_FAILED_BASIC_VALIDATION;
import static com.company.riskengine.api.config.RestApiErrors.BASIC_VALIDATION_FAILURE;
import static com.company.riskengine.api.errors.ErrorType.*;

import com.company.riskengine.api.errors.ErrorResponse;
import com.company.riskengine.api.errors.FieldErrorResponse;
import com.company.riskengine.api.errors.exceptions.FraudBaseException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ExceptionHandlingAdvice {

  private final Map<String, HttpStatus> statuses = Map.of(
      ENTITY_NOT_FOUND_ERROR.getTitle(),
      HttpStatus.NOT_FOUND,
      VALIDATION_ERROR.getTitle(),
      HttpStatus.BAD_REQUEST,
      DEFAULT_ERROR.getTitle(),
      HttpStatus.INTERNAL_SERVER_ERROR,
      FORBIDDEN_ERROR.getTitle(),
      HttpStatus.FORBIDDEN);

  @ExceptionHandler(FraudBaseException.class)
  public ResponseEntity<ErrorResponse> handleBaseException(FraudBaseException ex) {
    var status = statuses.get(ex.getTitle());
    if (status == null) {
      status = statuses.get(DEFAULT_ERROR.getTitle());
    }
    var errorResponse = ErrorResponse.builder()
        .status(status.value())
        .errorCode(ex.getCode())
        .title(ex.getTitle())
        .type(ex.getType())
        .detail(ex.getDetails())
        .build();
    return ResponseEntity.status(status).body(errorResponse);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationExceptions(
      MethodArgumentNotValidException ex) {

    var errors = ex.getBindingResult().getFieldErrors().stream()
        .map(fieldError -> FieldErrorResponse.builder()
            .field(fieldError.getField())
            .message(fieldError.getDefaultMessage())
            .build())
        .toList();

    var errorResponse = ErrorResponse.builder()
        .status(HttpStatus.BAD_REQUEST.value())
        .errorCode(BASIC_VALIDATION_FAILURE)
        .title(VALIDATION_ERROR.getTitle())
        .type(VALIDATION_ERROR.getType())
        .detail(ENDPOINT_ARGUMENTS_FAILED_BASIC_VALIDATION)
        .fieldErrors(errors)
        .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }
}
