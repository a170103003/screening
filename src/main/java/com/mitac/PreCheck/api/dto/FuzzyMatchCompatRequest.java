package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Raw request for FuzzyMatchWebService compatibility endpoint. */
public record FuzzyMatchCompatRequest(
        @NotBlank String birthDate,
        @NotBlank String englishName,
        @NotBlank String gender,
        @NotBlank String nation,
        @NotBlank String passportNo,
        String immigrationType,
        String systemType,
        String txn
) {
}
