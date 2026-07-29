package com.bartlomiejkomendera.account;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

public record AccountDto(
        UUID id,
        BigDecimal balance,
        Currency currency,
        Long version
) {
}
