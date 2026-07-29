package com.bartlomiejkomendera.account;

import java.math.BigDecimal;
import java.util.Currency;

public record CreateAccountRequest(
        BigDecimal initialBalance,
        Currency currency
) {
}
