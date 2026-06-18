    package com.banking.auth_service.service;

    import com.banking.auth_service.dto.AuthResponse;
    import com.banking.auth_service.dto.LoginRequest;
    import com.banking.auth_service.dto.RegisterRequest;
    import com.banking.auth_service.entity.AuthEntity;
    import com.banking.auth_service.enums.Role;
    import com.banking.auth_service.exception.UserNotFoundException;
    import com.banking.auth_service.repo.UserRepository;
    import com.banking.auth_service.util.JwtUtil;
    import lombok.RequiredArgsConstructor;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.stereotype.Service;

    import java.util.List;

    @Service
    @RequiredArgsConstructor
    public class AuthService {

        @Autowired
        private final UserRepository userRepository;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Autowired
        private final JwtUtil jwtUtil;

        public String register(RegisterRequest request){

            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("User already exists");
            }

            if(request.getPassword().length() < 8) {
                throw new RuntimeException("Password must be at least 8 characters");
            }

            AuthEntity authEntity=AuthEntity.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(request.getRole() != null
                            ? Role.valueOf(request.getRole())
                            : Role.USER)
                    .build();

             userRepository.save(authEntity);
            return "User registered successfully";
        }

        public  AuthResponse login(LoginRequest request){

            AuthEntity authEntity=userRepository.findByEmail(request.getEmail())
                    .orElseThrow(()->new UserNotFoundException("User not found with email: " + request.getEmail())
                    );

            if (!passwordEncoder.matches(request.getPassword(), authEntity.getPassword())) {
                throw new RuntimeException("Invalid password");
            }

            String token = jwtUtil.generateToken(authEntity.getEmail(), authEntity.getRole().name());

            return new AuthResponse(token,"Login successful");

        }

        public List<AuthEntity> getAllUsers() {
            return userRepository.findAll();
        }

    }
