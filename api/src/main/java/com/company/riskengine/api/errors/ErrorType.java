package com.company.riskengine.api.errors;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorType {
  DEFAULT_ERROR("Default Error", "ERROR"),
  VALIDATION_ERROR("Validation Error", "VALIDATION_ERROR"),
  ENTITY_NOT_FOUND_ERROR("Entity Not Found Error", "NOT_FOUND"),
  FORBIDDEN_ERROR("Forbidden Error", "FORBIDDEN");

  private final String title;
  private final String type;
}
