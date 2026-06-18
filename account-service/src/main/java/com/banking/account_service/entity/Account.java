package com.banking.account_service.entity;

import com.banking.account_service.enums.AccountType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name="accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     private String accountNumber;

     @Enumerated(EnumType.STRING)
     private AccountType accountType;

     private BigDecimal balance;

     private  String email;

     private  String status;

}
