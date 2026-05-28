package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Raw request for AccurateMatchWebService compatibility endpoint. */
public record AccurateMatchCompatRequest(
        @NotBlank String birthDate,
        @NotBlank String englishName,
        @NotBlank String gender,
        @NotBlank String nation,
        @NotBlank String passportNo,
        String systemType,
        String txn
) {
}
