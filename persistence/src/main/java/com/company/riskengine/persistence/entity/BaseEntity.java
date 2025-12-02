package com.company.riskengine.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
@MappedSuperclass
public abstract class BaseEntity {
  @Id
  @Column(unique = true, nullable = false, updatable = false)
  private UUID id;

  @Setter(AccessLevel.NONE)
  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant creationTimestamp;

  @PrePersist
  public void prePersist() {
    if (id == null) {
      id = UUID.randomUUID();
    }
  }
}
