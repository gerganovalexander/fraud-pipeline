package com.company.riskengine.api.errors.exceptions;

import static com.company.riskengine.api.errors.ErrorType.VALIDATION_ERROR;

public class ValidationException extends FraudBaseException {
  public ValidationException(String code, String details) {
    super(code, VALIDATION_ERROR.getTitle(), details, VALIDATION_ERROR.getType());
  }
}
