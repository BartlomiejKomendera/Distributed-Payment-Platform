package com.bartlomiejkomendera.transfer;

import java.math.BigDecimal;
import java.util.UUID;

public record BalanceOperationRequest(
        BigDecimal amount,
        UUID transferId
) {}