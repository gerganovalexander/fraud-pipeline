package com.company.riskengine.api.errors;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class FieldErrorResponse {

  private String field;
  private String message;
}
