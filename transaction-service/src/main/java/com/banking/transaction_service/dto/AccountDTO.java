package com.banking.transaction_service.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountDTO {
    private Long id;

    private String accountNumber;

    private String accountType;

    private BigDecimal balance;

    private String email;

    private String status;
}
