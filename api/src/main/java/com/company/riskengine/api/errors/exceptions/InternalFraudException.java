package com.company.riskengine.api.errors.exceptions;

import static com.company.riskengine.api.errors.ErrorType.DEFAULT_ERROR;

public class InternalFraudException extends FraudBaseException {
  public InternalFraudException(String code, String details) {
    super(code, DEFAULT_ERROR.getTitle(), details, DEFAULT_ERROR.getType());
  }
}
