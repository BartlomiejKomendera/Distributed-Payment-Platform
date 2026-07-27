package com.bartlomiejkomendera.account;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AccountService {

    private final AccountRepository repository;

    public UUID createAccount(CreateAccountRequest request) {
        Instant now = Instant.now();
        Account account = new Account(UUID.randomUUID(), request.initialBalance(), request.currency(), now, now);
        return repository.save(account).getId();
    }

    public AccountDto getAccount(UUID id) {
        Account account = repository.findById(id).orElseThrow();
        return new AccountDto(account.getId(), account.getBalance(), account.getCurrency(), account.getVersion());
    }

    @Transactional
    public void depositOptimistic(UUID id, BigDecimal amount) {
        Account account = repository.findById(id).orElseThrow();
        account.deposit(amount);
    }

    @Transactional
    public void depositPessimistic(UUID id, BigDecimal amount) {
        Account account = repository.findByIdForUpdate(id).orElseThrow();
        account.deposit(amount);
    }

    @Transactional
    public void depositAtomic(UUID id, BigDecimal amount) {
        int updated = repository.depositAtomic(id, amount);
        if (updated == 0) {
            throw new NoSuchElementException("Account not found");
        }
    }
}
