package com.utilityhub.api.dto.request;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** Body of PUT /balances/{balanceDate}: several balances for one month, saved together. */
public record BalanceImportRequestDTO(@NotEmpty List<@Valid @NotNull Entry> balances) {

    public record Entry(
            @NotNull Integer accountId,
            @NotNull @Digits(integer = 13, fraction = 2) BigDecimal balance) {}
}
