package com.company.riskengine.core.security;

import java.util.Optional;

public interface JwtService {
  /**
   * Generate a signed JWT with the provided email as a claim.
   */
  String validateAndGenerateToken(String email);

  /**
   * Validate token and return the email claim if valid.
   */
  Optional<String> validateAndGetEmail(String token);
}
