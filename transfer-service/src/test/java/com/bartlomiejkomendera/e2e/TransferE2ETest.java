package com.bartlomiejkomendera.e2e;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransferE2ETest {

    private static final String ACCOUNT_SERVICE_URL =
            "http://localhost:8080";

    private static final String TRANSFER_SERVICE_URL =
            "http://localhost:8081";

    private final RestClient accountClient =
            RestClient.create(ACCOUNT_SERVICE_URL);

    private final RestClient transferClient =
            RestClient.create(TRANSFER_SERVICE_URL);

    @Test
    void shouldTransferMoneyBetweenAccounts() {
        // given
        UUID sourceAccountId = createAccount(new BigDecimal("0.00"), "PLN");
        UUID targetAccountId = createAccount(new BigDecimal("0.00"), "PLN");

        deposit(sourceAccountId, new BigDecimal("100.00"));

        // when
        UUID transferId = createTransfer(
                sourceAccountId,
                targetAccountId,
                new BigDecimal("40.00")
        );

        // then
        AccountResponse updatedSource = getAccount(sourceAccountId);
        AccountResponse updatedTarget = getAccount(targetAccountId);
        TransferResponse updatedTransfer = getTransfer(transferId);

        assertThat(updatedSource.balance())
                .isEqualByComparingTo("60.00");

        assertThat(updatedTarget.balance())
                .isEqualByComparingTo("40.00");

        assertThat(updatedTransfer.status())
                .isEqualTo("COMPLETED");

        assertThat(updatedTransfer.failureReason())
                .isNull();
    }

    private UUID createAccount(BigDecimal initialBalance, String currency) {
        return accountClient.post()
                .uri("/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateAccountRequest(initialBalance, currency))
                .retrieve()
                .body(UUID.class);
    }

    private void deposit(UUID accountId, BigDecimal amount) {
        accountClient.post()
                .uri("/accounts/{id}/deposit/optimistic?amount={amount}", accountId, amount)
                .retrieve()
                .toBodilessEntity();
    }

    private AccountResponse getAccount(UUID accountId) {
        return accountClient.get()
                .uri("/accounts/{accountId}", accountId)
                .retrieve()
                .body(AccountResponse.class);
    }

    private UUID createTransfer(
            UUID fromAccountId,
            UUID toAccountId,
            BigDecimal amount
    ) {
        return transferClient.post()
                .uri("/transfers")
                .contentType(MediaType.APPLICATION_JSON)
                .body(new CreateTransferRequest(
                        fromAccountId,
                        toAccountId,
                        amount
                ))
                .retrieve()
                .body(UUID.class);
    }

    private TransferResponse getTransfer(UUID id) {
        return transferClient.get()
                .uri("/transfers/{id}", id)
                .retrieve()
                .body(TransferResponse.class);
    }

    private record CreateAccountRequest(
            BigDecimal initialBalance,
            String currency
    ) {
    }

    private record CreateTransferRequest(
            UUID fromAccountId,
            UUID toAccountId,
            BigDecimal amount
    ) {
    }

    private record AccountResponse(
            UUID id,
            BigDecimal balance,
            String currency,
            Long version
    ) {
    }

    private record TransferResponse(
            UUID id,
            UUID fromAccountId,
            UUID toAccountId,
            BigDecimal amount,
            String currency,
            String status,
            String failureReason
    ) {
    }
}