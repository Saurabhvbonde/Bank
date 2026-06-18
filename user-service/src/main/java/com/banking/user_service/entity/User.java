package com.banking.user_service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name="users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String mobile;

    private String address;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist public void prePersist()
    { createdAt = LocalDateTime.now(); }

    @PreUpdate public void preUpdate()
    { updatedAt = LocalDateTime.now(); }

}
