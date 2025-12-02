package com.company.riskengine.core.security;

import static com.company.riskengine.api.config.ErrorDescriptionMessageConstants.USER_BY_EMAIL_DOES_NOT_EXIST;
import static com.company.riskengine.api.config.RestApiErrors.USER_NOT_FOUND;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.company.riskengine.api.errors.exceptions.EntityNotFoundException;
import com.company.riskengine.persistence.service.UserService;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Auth0-based JWT service responsible for issuing and validating user tokens.
 *
 * The flow is as follows:
 * Check whether the user exists by email before generating a token.
 * Create a signed JWT containing the email claim, issuer, and TTL.
 * Verify incoming tokens using the configured signature and issuer.
 * If verification succeeds, extract and return the email claim.
 * If verification fails, return an empty result.
 */
@Component
public class Auth0JwtServiceImpl implements JwtService {

  private static final int TTL_SECONDS = 3600;
  private static final String EMAIL_CLAIM = "email";
  private static final String ISSUER_VALUE = "fraud-pipeline";

  private final Algorithm algorithm;
  private final JWTVerifier verifier;
  private final UserService userService;

  public Auth0JwtServiceImpl(
      UserService userService,
      @Value("${jwt.secret}") String secret,
      @Value("${jwt.issuer}") String issuer) {
    this.algorithm = Algorithm.HMAC256(secret);
    this.verifier = JWT.require(algorithm).withIssuer(issuer).build();
    this.userService = userService;
  }

  @Override
  public String validateAndGenerateToken(String email) {
    boolean userExists = userService.existsByEmail(email);
    if (!userExists) {
      throw new EntityNotFoundException(USER_NOT_FOUND, USER_BY_EMAIL_DOES_NOT_EXIST);
    }
    return generateToken(email);
  }

  private String generateToken(String email) {
    Instant now = Instant.now();
    return JWT.create()
        .withIssuer(ISSUER_VALUE)
        .withIssuedAt(Date.from(now))
        .withExpiresAt(Date.from(now.plusSeconds(TTL_SECONDS)))
        .withClaim(EMAIL_CLAIM, email)
        .sign(algorithm);
  }

  @Override
  public Optional<String> validateAndGetEmail(String token) {
    try {
      DecodedJWT jwt = verifier.verify(token);
      return Optional.ofNullable(jwt.getClaim(EMAIL_CLAIM).asString());
    } catch (JWTVerificationException e) {
      return Optional.empty();
    }
  }
}
