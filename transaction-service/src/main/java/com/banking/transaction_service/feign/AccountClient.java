package com.banking.transaction_service.feign;

import com.banking.transaction_service.dto.AccountDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "account-service", configuration = FeignClientConfig.class)

public interface AccountClient {

    @GetMapping("/accounts/{id}")
    AccountDTO getAccount(@PathVariable("id") Long id);

    @GetMapping("/accounts/internal/{id}")
    AccountDTO getAccountInternal(@PathVariable Long id);

    @PutMapping("/accounts/{id}")
    AccountDTO updateAccount(@PathVariable("id") Long id,
                             @RequestBody AccountDTO account);

}
