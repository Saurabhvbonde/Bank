package com.banking.account_service.service;
import com.banking.account_service.entity.Account;
import com.banking.account_service.repo.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    private String generateAccountNumber() {
        return "ACC" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    public Account createAccount(Account account){
        if (accountRepository.findByEmail(account.getEmail()).isPresent()) {
            throw new RuntimeException(
                    "Account already exists with email : " + account.getEmail()
            );
        }
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus("ACTIVE");
        return accountRepository.save(account);
    }

    public Account getAccountById(Long id) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

//        boolean isAdmin = SecurityContextHolder.getContext()
//                .getAuthentication().getAuthorities()
//                .stream()
//                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
//
//        if (isAdmin) {
//            return account;
//        }

        if (!account.getEmail().equals(email)) {
            throw new RuntimeException("Access Denied");
        }

        return account;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Account updateAccount(Long id, Account updatedAccount) {

        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !existing.getEmail().equals(email)) {
            throw new RuntimeException("Access Denied");
        }

        existing.setAccountType(updatedAccount.getAccountType());
        existing.setStatus(updatedAccount.getStatus());

//        BigDecimal currentBalance = existing.getBalance();
//        if (currentBalance == null) {
//            currentBalance = new BigDecimal("0");
//        }
//        BigDecimal newAmount = updatedAccount.getBalance();
//        if (newAmount != null) {
//            BigDecimal finalBalance = currentBalance.add(newAmount);
//            existing.setBalance(finalBalance);

       existing.setBalance(updatedAccount.getBalance());

        return accountRepository.save(existing);
    }

    public void deleteAccount(Long id) {

        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !existing.getEmail().equals(email)) {
            throw new RuntimeException("Access Denied");
        }

        accountRepository.deleteById(id);
    }

    public Account getAccountInternal(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
}
