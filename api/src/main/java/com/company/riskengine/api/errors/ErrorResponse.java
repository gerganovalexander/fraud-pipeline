package com.company.riskengine.api.errors;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@EqualsAndHashCode
public class ErrorResponse {
  private int status;
  private String errorCode;
  private String type;
  private String title;
  private String detail;

  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  private List<FieldErrorResponse> fieldErrors;
}
