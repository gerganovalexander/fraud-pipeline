package com.company.riskengine.api.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorDescriptionMessageConstants {
  public static final String USER_BY_ID_DOES_NOT_EXIST = "User with this id does not exist";
  public static final String USER_BY_EMAIL_DOES_NOT_EXIST = "User with this email does not exist";
  public static final String AUTHENTICATED_USER_MISMATCH_MESSAGE =
      "Authenticated user does not match the transaction owner";
  public static final String ENDPOINT_ARGUMENTS_FAILED_BASIC_VALIDATION =
      "Endpoint arguments failed basic validation";
}
