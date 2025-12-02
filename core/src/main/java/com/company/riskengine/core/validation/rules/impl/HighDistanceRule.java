package com.company.riskengine.core.validation.rules.impl;

import com.company.riskengine.core.validation.dto.RuleResult;
import com.company.riskengine.core.validation.dto.TransactionData;
import com.company.riskengine.core.validation.rules.TransactionRule;
import com.company.riskengine.persistence.enumeration.ReasonType;
import com.company.riskengine.persistence.service.TransactionService;
import com.company.riskengine.persistence.service.dto.TransactionCache;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Validates whether the user's new transaction is geographically too far (300km+)
 * from their recent activity within the last 30 minutes.
 *
 * The flow is as follows:
 * Load the user's recent transactions used for distance comparison.
 * For each recent location, calculate the distance via the Haversine formula.
 * If any distance exceeds the allowed threshold, return a failed rule result.
 * If all distances are within limits, return a passed rule result.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HighDistanceRule implements TransactionRule {
  private static final Double MAX_ALLOWED_DISTANCE_BETWEEN_PLACES_ON_EARTH_KM = 300.0;

  private final TransactionService transactionService;

  @Override
  public RuleResult validate(TransactionData transactionData) {
    log.info("Validating high distance rule via haversine");
    List<TransactionCache> recent =
        transactionService.getRecentTransactionsForDistanceCheck(transactionData.getUserId());

    for (TransactionCache t : recent) {
      double distance = haversine(
          transactionData.getLatitude(),
          transactionData.getLongitude(),
          t.getLatitude(),
          t.getLongitude());
      if (distance > MAX_ALLOWED_DISTANCE_BETWEEN_PLACES_ON_EARTH_KM) {
        return RuleResult.fail(ReasonType.HIGH_DISTANCE);
      }
    }

    return RuleResult.pass();
  }

  /**
   * Returns distance in kilometers between two points using Haversine formula.
   */
  private double haversine(double lat1, double lon1, double lat2, double lon2) {
    final int R = 6371; // Earth radius in km
    double dLat = Math.toRadians(lat2 - lat1);
    double dLon = Math.toRadians(lon2 - lon1);
    double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
        + Math.cos(Math.toRadians(lat1))
            * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2)
            * Math.sin(dLon / 2);
    double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return R * c;
  }
}
