package com.company.riskengine.rest.controllers;

import static com.company.riskengine.api.config.RestApiRoutes.AUTHENTICATE;

import com.company.riskengine.api.operation.authentication.AuthenticationRequest;
import com.company.riskengine.api.operation.authentication.AuthenticationResponse;
import com.company.riskengine.core.security.JwtService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
@Tag(name = "Authentication", description = "AuthenticationController")
@Slf4j
@AllArgsConstructor
public class AuthController {
  private final JwtService jwtService;

  @PostMapping(value = AUTHENTICATE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<AuthenticationResponse> authenticate(
      @RequestBody @Valid AuthenticationRequest request) {
    String token = jwtService.validateAndGenerateToken(request.getEmail());

    return ResponseEntity.ok(AuthenticationResponse.builder().token(token).build());
  }
}
