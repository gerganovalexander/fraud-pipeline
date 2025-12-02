package com.company.riskengine.api.errors.exceptions;

import static com.company.riskengine.api.errors.ErrorType.ENTITY_NOT_FOUND_ERROR;

public class EntityNotFoundException extends FraudBaseException {
  public EntityNotFoundException(String code, String details) {
    super(code, ENTITY_NOT_FOUND_ERROR.getTitle(), details, ENTITY_NOT_FOUND_ERROR.getType());
  }
}
