package com.utilityhub.api.dto.request;

import jakarta.validation.constraints.Size;

/**
 * Body of PUT /accounts/{accountId}/import-match. Blank or null clears it
 * (the account is no longer imported).
 */
public record AccountImportMatchRequestDTO(@Size(max = 50) String importMatch) {}
