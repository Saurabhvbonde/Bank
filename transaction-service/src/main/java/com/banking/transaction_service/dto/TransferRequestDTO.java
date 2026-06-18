package com.banking.transaction_service.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransferRequestDTO {
    private Long fromAccountId;

    private Long toAccountId;

    private BigDecimal amount;
}
