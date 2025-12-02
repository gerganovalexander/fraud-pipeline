package com.company.riskengine.persistence.service;

import com.company.riskengine.persistence.entity.User;
import java.util.Optional;
import java.util.UUID;

public interface UserService {
  Optional<User> findById(UUID userId);

  boolean existsByEmail(String email);
}
