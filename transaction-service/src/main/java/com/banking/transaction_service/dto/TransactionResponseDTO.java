package com.banking.transaction_service.dto;

import com.banking.transaction_service.enums.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponseDTO {
    private Long id;

    private Long accountId;

    private TransactionType type;

    private BigDecimal amount;

    private LocalDateTime transactionDate;

    private String description;

    private String status;

    private String referenceId;
}
