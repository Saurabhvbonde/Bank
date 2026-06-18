package com.banking.transaction_service.controller;

import com.banking.transaction_service.dto.TransactionRequestDTO;
import com.banking.transaction_service.dto.TransferRequestDTO;
import com.banking.transaction_service.dto.TransferResponse;
import com.banking.transaction_service.entity.Transaction;
import com.banking.transaction_service.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(
            @RequestBody TransactionRequestDTO request) {
        return ResponseEntity.ok(transactionService.deposit(request.getAccountId(), request.getAmount()));
    }


    @PreAuthorize("hasRole('USER')")
    @PostMapping("/withdraw")
    public  ResponseEntity<Transaction>withdraw(@RequestBody TransactionRequestDTO request) {
        return ResponseEntity.ok(transactionService.withdraw(request.getAccountId(),request.getAmount()));
    }


    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@RequestBody TransferRequestDTO request) {

        transactionService.transfer(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount()
        );

        TransferResponse response = new TransferResponse(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                "SUCCESS",
                "Transfer completed successfully",
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/history/{accountId}")
    public ResponseEntity<List<Transaction>> history(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.history(accountId));
    }
}
