package com.company.riskengine.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "blacklisted_countries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class BlacklistedCountry extends BaseEntity {
  @Column(nullable = false)
  private String countryCode;

  @Column(nullable = false)
  private String countryName;
}
