package com.company.riskengine.api.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RestApiRoutes {
  public static final String VERSION = "";
  public static final String TRANSACTIONS = VERSION + "/transactions";
  public static final String AUTHENTICATE = "/authenticate";
}
