package com.company.riskengine.api.operation.transaction;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequest {
  @Schema(
      description = "Transaction ID",
      requiredMode = Schema.RequiredMode.REQUIRED,
      example = "550e8400-e29b-41d4-a716-446655440000")
  @JsonProperty("tran_id")
  @NotNull(message = "Transaction ID cannot be null")
  private UUID transactionId;

  @Schema(
      description = "User ID",
      requiredMode = Schema.RequiredMode.REQUIRED,
      example = "c56a4180-65aa-42ec-a945-5fd21dec0538")
  @NotNull(message = "User ID cannot be null")
  private UUID userId;

  @Schema(
      description = "Transaction amount",
      requiredMode = Schema.RequiredMode.REQUIRED,
      example = "123.45")
  @NotNull(message = "Amount is required")
  @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
  private BigDecimal amount;

  @Schema(
      description = "Transaction timestamp",
      requiredMode = Schema.RequiredMode.REQUIRED,
      example = "2025-12-01T14:30:00Z")
  @NotNull(message = "Timestamp is required")
  private Instant timestamp;

  @Schema(
      description = "Country code of transaction",
      requiredMode = Schema.RequiredMode.REQUIRED,
      example = "US")
  @JsonProperty("country")
  @NotBlank(message = "Country cannot be blank")
  private String countryCode;

  @Schema(
      description = "Latitude coordinate",
      requiredMode = Schema.RequiredMode.REQUIRED,
      example = "48.8566")
  @JsonProperty("lat_coord")
  @NotNull(message = "Latitude is required")
  @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
  @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
  private Double latitudeCoordinates;

  @Schema(
      description = "Longitude coordinate",
      requiredMode = Schema.RequiredMode.REQUIRED,
      example = "2.3522")
  @JsonProperty("long_coord")
  @NotNull(message = "Longitude is required")
  @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
  @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
  private Double longitudeCoordinates;
}
