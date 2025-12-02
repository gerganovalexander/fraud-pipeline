package com.company.riskengine.persistence.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SharedConstants {
  public static final String CACHE_RECENT_LOCATIONS = "recent-locations";
  public static final String CACHE_BLACKLISTED_COUNTRIES = "blacklisted-countries";
  public static final String CACHE_RECENT_COUNTRIES = "recent-countries";
  public static final String GLOBAL_KEY = "global";
  public static final int DISTANCE_WINDOW_MINUTES = 30;
  public static final int COUNTRIES_WINDOW_MINUTES = 10;
}
