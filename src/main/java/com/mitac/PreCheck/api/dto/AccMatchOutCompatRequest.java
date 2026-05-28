package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Raw request for AccMatchOutWebService compatibility endpoint. */
public record AccMatchOutCompatRequest(
        @NotBlank String birthDate,
        @NotBlank String englishName,
        @NotBlank String gender,
        @NotBlank String nation,
        @NotBlank String passportNo,
        String systemType,
        String txn,
        String chineseName,
        String firstReceiveNo,
        String immigrationType,
        String mainlandIdNo,
        String overseaIdNo,
        String passengerId,
        String personId,
        String residentIdNo
) {
}
