package com.banking.auth_service.admin;

import com.banking.auth_service.entity.AuthEntity;
import com.banking.auth_service.enums.Role;
import com.banking.auth_service.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer {
    @Bean
    CommandLineRunner init(UserRepository repo) {
        return args -> {

            if (repo.findByEmail("admin@bank.com").isEmpty()) {

                AuthEntity admin = AuthEntity.builder()
                        .name("Admin")
                        .email("admin@bank.com")
                        .password(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("admin123"))
                        .role(Role.ADMIN)
                        .build();

                repo.save(admin);

                System.out.println("ADMIN CREATED");
            }
        };
    }
}
