package com.company.riskengine.api.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RestApiErrors {
  public static final String USER_NOT_FOUND = "UNF";
  public static final String AUTHENTICATED_USER_MISMATCH = "AUM";
  public static final String BASIC_VALIDATION_FAILURE = "BVF";
}
