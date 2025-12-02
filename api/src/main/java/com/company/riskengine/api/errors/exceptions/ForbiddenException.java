package com.company.riskengine.api.errors.exceptions;

import static com.company.riskengine.api.errors.ErrorType.FORBIDDEN_ERROR;

public class ForbiddenException extends FraudBaseException {
  public ForbiddenException(String code, String details) {
    super(code, FORBIDDEN_ERROR.getTitle(), details, FORBIDDEN_ERROR.getType());
  }
}
