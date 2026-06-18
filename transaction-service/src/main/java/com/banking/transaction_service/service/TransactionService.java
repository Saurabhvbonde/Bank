package com.banking.transaction_service.service;

import com.banking.transaction_service.dto.AccountDTO;
import com.banking.transaction_service.entity.Transaction;
import com.banking.transaction_service.enums.TransactionType;
import com.banking.transaction_service.feign.AccountClient;
import com.banking.transaction_service.repo.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountClient accountClient;

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }
    }

    public Transaction deposit(Long accountId, BigDecimal amount) {
        validateAmount(amount);
        AccountDTO account = accountClient.getAccountInternal(accountId);

        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);

        accountClient.updateAccount(accountId, account);

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Transaction transaction = Transaction.builder()
                .accountId(accountId)
                .type(TransactionType.DEPOSIT)
                .amount(amount)
                .transactionDate(LocalDateTime.now())
                .description("Deposit successful")
                .referenceId(UUID.randomUUID().toString())
                .initiatedBy(email)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return transactionRepository.save(transaction);
    }

    public Transaction withdraw(Long accountId, BigDecimal amount) {
        validateAmount(amount);
        AccountDTO account = accountClient.getAccountInternal(accountId);
        BigDecimal balance = account.getBalance();
        if (balance.compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient Balance");
        }
        BigDecimal newBalance = balance.subtract(amount);
        account.setBalance(newBalance);
        accountClient.updateAccount(accountId, account);

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        Transaction transaction = Transaction.builder()
                .accountId(accountId)
                .type(TransactionType.WITHDRAW)
                .amount(amount)
                .transactionDate(LocalDateTime.now())
                .description("Withdraw successful")
                .referenceId(UUID.randomUUID().toString())
                .initiatedBy(email)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return transactionRepository.save(transaction);
    }

    public void transfer(Long fromAccountId,
                         Long toAccountId,
                         BigDecimal amount) {

        validateAmount(amount);
        AccountDTO fromAccount =
                accountClient.getAccountInternal(fromAccountId);

        if (fromAccount == null) {
            throw new RuntimeException("Source account not found");
        }

        String loggedInEmail =
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getName();

        if (!fromAccount.getEmail().equals(loggedInEmail)) {

            System.out.println("Account Email : " + fromAccount.getEmail());
            System.out.println("Logged User : " + loggedInEmail);

            throw new RuntimeException(
                    "Access denied: You cannot transfer from another user's account"
            );


        }

        if (fromAccount.getBalance().compareTo(amount) < 0) {

            throw new RuntimeException(
                    "Insufficient balance for transfer"
            );
        }

        AccountDTO toAccount =
                accountClient.getAccountInternal(toAccountId);

        if (toAccount == null) {
            throw new RuntimeException(
                    "Destination account not found"
            );
        }

        fromAccount.setBalance(
                fromAccount.getBalance().subtract(amount)
        );

        toAccount.setBalance(
                toAccount.getBalance().add(amount)
        );

        accountClient.updateAccount(fromAccountId, fromAccount);

        accountClient.updateAccount(toAccountId, toAccount);

        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        String referenceId = UUID.randomUUID().toString();

        transactionRepository.save(
                Transaction.builder()
                        .accountId(fromAccountId)
                        .type(TransactionType.TRANSFER)
                        .amount(amount)
                        .transactionDate(LocalDateTime.now())
                        .description(
                                "Transferred to Account ID: " + toAccountId
                        )
                        .initiatedBy(email)
                        .referenceId(referenceId)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())

                        .build()
        );

        transactionRepository.save(
                Transaction.builder()
                        .accountId(toAccountId)
                        .type(TransactionType.TRANSFER)
                        .amount(amount)
                        .transactionDate(LocalDateTime.now())
                        .description(
                                "Received from Account ID: " + fromAccountId
                        )
                        .initiatedBy(email)
                        .referenceId(referenceId)
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build()
        );
    }

    public List<Transaction> history(Long accountId) {
        AccountDTO account = accountClient.getAccountInternal(accountId);
        if (account == null) {
            throw new RuntimeException("Account not found"); }
        String loggedInEmail = SecurityContextHolder.getContext()
                                                .getAuthentication()
                                                .getName();

        boolean isAdmin = SecurityContextHolder.getContext()
                                            .getAuthentication()
                                            .getAuthorities()
                                            .stream()
                                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !account.getEmail().equals(loggedInEmail)) {
            throw new RuntimeException("Access denied: Cannot view another user's transactions");
        }
        return transactionRepository.findByAccountId(accountId);
        }

    }
