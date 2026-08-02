package com.bartlomiejkomendera.transfer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository repository;

    private final AccountClient accountClient;

    public TransferResponse getTransfer(UUID id) {
        Transfer transfer = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transfer not found: " + id));
        return new TransferResponse(
                transfer.getId(),
                transfer.getFromAccountId(),
                transfer.getToAccountId(),
                transfer.getAmount(),
                transfer.getCurrency(),
                transfer.getStatus().name(),
                transfer.getFailureReason()
        );
    }

    @Transactional
    public UUID createTransfer(CreateTransferRequest request) {
        validate(request);

        Transfer transfer = new Transfer(
                UUID.randomUUID(),
                request.fromAccountId(),
                request.toAccountId(),
                request.amount(),
                Instant.now()
        );

        repository.save(transfer);

        try {
            accountClient.withdraw(
                    request.fromAccountId(),
                    transfer.getId(),
                    request.amount()
            );

            accountClient.deposit(
                    request.toAccountId(),
                    transfer.getId(),
                    request.amount()
            );

            transfer.complete();
        } catch (Exception exception) {
            transfer.fail(exception.getMessage());
        }

        repository.save(transfer);
        return transfer.getId();
    }

    private void validate(CreateTransferRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new IllegalArgumentException(
                    "Source and destination accounts must be different"
            );
        }

        if (request.amount() == null || request.amount().signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}