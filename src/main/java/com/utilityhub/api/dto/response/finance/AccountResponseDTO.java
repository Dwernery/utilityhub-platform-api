package com.utilityhub.api.dto.response.finance;

public record AccountResponseDTO(
        Integer id, String accountName, String accountType, String category, boolean archived, String importMatch) {}
