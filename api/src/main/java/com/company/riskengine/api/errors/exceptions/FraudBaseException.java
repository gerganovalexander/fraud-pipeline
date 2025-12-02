package com.company.riskengine.api.errors.exceptions;

import lombok.Getter;

@Getter
public abstract class FraudBaseException extends RuntimeException {
  private final String code;
  private final String title;
  private final String details;
  private final String type;

  FraudBaseException(String code, String title, String details, String type) {
    super();
    this.code = code;
    this.title = title;
    this.details = details;
    this.type = type;
  }
}
