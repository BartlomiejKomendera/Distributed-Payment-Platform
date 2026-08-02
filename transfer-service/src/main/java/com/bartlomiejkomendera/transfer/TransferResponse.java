package com.bartlomiejkomendera.transfer;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

public record TransferResponse(
        UUID id,
        UUID fromAccountId,
        UUID toAccountId,
        BigDecimal amount,
        Currency currency,
        String status,
        String failureReason
) {
}
