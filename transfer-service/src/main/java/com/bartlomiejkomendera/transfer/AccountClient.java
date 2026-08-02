package com.bartlomiejkomendera.transfer;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class AccountClient {

    private final RestClient restClient;

    public AccountClient() {
        this.restClient = RestClient.builder()
                .baseUrl("http://localhost:8080")
                .build();
    }

    public void withdraw(UUID accountId, UUID transferId, BigDecimal amount) {
        restClient.post()
                .uri("/accounts/{id}/withdraw", accountId)
                .body(new BalanceOperationRequest(amount, transferId))
                .retrieve()
                .toBodilessEntity();
    }

    public void deposit(UUID accountId, UUID transferId, BigDecimal amount) {
        restClient.post()
                .uri("/accounts/{id}/deposit", accountId)
                .body(new BalanceOperationRequest(amount, transferId))
                .retrieve()
                .toBodilessEntity();
    }
}