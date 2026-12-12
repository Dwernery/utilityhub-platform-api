package com.utilityhub.api.db.entity.finance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "accounts")
@Getter
@Setter
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    /**
     * Archived accounts keep all their balances (history is unchanged) but are
     * no longer offered for new months. See db/2026-11-23-finance-account-archived.sql.
     */
    @Column(name = "archived", nullable = false)
    private boolean archived;

    /**
     * Text that finds this account's row in a pasted Morgan Stanley Home page,
     * e.g. the last four digits or "Empower". Null: not imported.
     * See db/2026-12-12-finance-account-import-match.sql.
     */
    @Column(name = "import_match", length = 50)
    private String importMatch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_type_id", nullable = false)
    private AccountType accountType;
}
