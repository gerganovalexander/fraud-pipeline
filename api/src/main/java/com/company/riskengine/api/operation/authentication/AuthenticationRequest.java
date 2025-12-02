package com.company.riskengine.api.operation.authentication;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationRequest {
  @Email(message = "Input must be in valid email format")
  @NotBlank(message = "Email must not be blank")
  private String email;
}
