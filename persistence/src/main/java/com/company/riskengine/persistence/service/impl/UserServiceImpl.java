package com.company.riskengine.persistence.service.impl;

import com.company.riskengine.persistence.entity.User;
import com.company.riskengine.persistence.service.UserService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
  private final UserRepository userRepository;

  @Override
  public Optional<User> findById(UUID userId) {
    return userRepository.findById(userId);
  }

  @Override
  public boolean existsByEmail(String email) {
    return userRepository.existsByEmail(email);
  }

  @Repository
  public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByEmail(String email);
  }
}
