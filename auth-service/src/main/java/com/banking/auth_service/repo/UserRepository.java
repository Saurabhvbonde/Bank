package com.banking.auth_service.repo;

import com.banking.auth_service.entity.AuthEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AuthEntity,Long> {
    Optional<AuthEntity>findByEmail(String email);
}
