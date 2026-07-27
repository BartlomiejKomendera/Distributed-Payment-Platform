package com.bartlomiejkomendera.account;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/accounts")
@AllArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public UUID createAccount(@RequestBody CreateAccountRequest request) {
        return accountService.createAccount(request);
    }

    @GetMapping("/{id}")
    public AccountDto getAccount(@PathVariable UUID id) {
        return accountService.getAccount(id);
    }

    @PostMapping("/{id}/deposit/optimistic")
    public void depositOptimistic(
            @PathVariable UUID id,
            @RequestParam BigDecimal amount) {

        accountService.depositOptimistic(id, amount);
    }

    @PostMapping("/{id}/deposit/pessimistic")
    public void depositPessimistic(
            @PathVariable UUID id,
            @RequestParam BigDecimal amount) {

        accountService.depositPessimistic(id, amount);
    }

    @PostMapping("/{id}/deposit/atomic")
    public void depositAtomic(
            @PathVariable UUID id,
            @RequestParam BigDecimal amount) {

        accountService.depositAtomic(id, amount);
    }

}
