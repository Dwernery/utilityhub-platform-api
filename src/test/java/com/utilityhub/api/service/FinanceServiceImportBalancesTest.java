package com.utilityhub.api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.utilityhub.api.db.entity.finance.Account;
import com.utilityhub.api.db.entity.finance.AccountCategory;
import com.utilityhub.api.db.entity.finance.AccountType;
import com.utilityhub.api.db.repository.finance.AccountMonthlyBalanceRepository;
import com.utilityhub.api.db.repository.finance.AccountRepository;
import com.utilityhub.api.db.repository.finance.AccountTypeRepository;
import com.utilityhub.api.db.repository.finance.IncomeSourceRepository;
import com.utilityhub.api.db.repository.finance.NetWorthSnapshotRepository;
import com.utilityhub.api.db.repository.finance.TransactionRepository;
import com.utilityhub.api.dto.request.BalanceImportRequestDTO.Entry;
import com.utilityhub.api.exception.InvalidRequestException;
import com.utilityhub.api.exception.ResourceNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/** Plain unit test with mocked repositories: importing a month's balances and the import match. */
class FinanceServiceImportBalancesTest {

    private static final LocalDate DECEMBER = LocalDate.of(2026, 12, 1);

    private AccountMonthlyBalanceRepository balances;
    private AccountRepository accounts;
    private FinanceService service;

    @BeforeEach
    void setUp() {
        balances = mock(AccountMonthlyBalanceRepository.class);
        accounts = mock(AccountRepository.class);
        service = new FinanceService(
                mock(NetWorthSnapshotRepository.class),
                balances,
                mock(TransactionRepository.class),
                accounts,
                mock(AccountTypeRepository.class),
                mock(IncomeSourceRepository.class));
    }

    @Test
    void savesEveryBalanceForTheMonth() {
        given(accounts.existsById(any())).willReturn(true);

        service.importBalances(DECEMBER, List.of(
                new Entry(1, new BigDecimal("507.26")),
                new Entry(2, new BigDecimal("494863.43"))));

        verify(balances).upsertBalance(1, DECEMBER, new BigDecimal("507.26"));
        verify(balances).upsertBalance(2, DECEMBER, new BigDecimal("494863.43"));
    }

    @Test
    void savesNothingWhenAnAccountIsMissing() {
        given(accounts.existsById(1)).willReturn(true);
        given(accounts.existsById(9)).willReturn(false);

        assertThatThrownBy(() -> service.importBalances(DECEMBER, List.of(
                        new Entry(1, BigDecimal.ONE), new Entry(9, BigDecimal.TEN))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(balances, never()).upsertBalance(any(), any(), any());
    }

    @Test
    void rejectsTheSameAccountTwice() {
        assertThatThrownBy(() -> service.importBalances(DECEMBER, List.of(
                        new Entry(1, BigDecimal.ONE), new Entry(1, BigDecimal.TEN))))
                .isInstanceOf(InvalidRequestException.class);
        verify(balances, never()).upsertBalance(any(), any(), any());
    }

    @Test
    void rejectsADateThatIsNotTheFirstOfAMonth() {
        assertThatThrownBy(() -> service.importBalances(
                        LocalDate.of(2026, 12, 12), List.of(new Entry(1, BigDecimal.ONE))))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("2026-12-01");
    }

    @Test
    void trimsTheImportMatchAndClearsItWhenBlank() {
        AccountType type = new AccountType();
        type.setName("Cash & Savings");
        type.setCategory(AccountCategory.ASSET);
        Account account = new Account();
        account.setId(3);
        account.setName("Checking");
        account.setAccountType(type);
        given(accounts.findById(3)).willReturn(Optional.of(account));
        given(accounts.save(account)).willReturn(account);

        assertThat(service.updateImportMatch(3, "  3034 ").importMatch()).isEqualTo("3034");
        assertThat(service.updateImportMatch(3, "   ").importMatch()).isNull();
    }
}
