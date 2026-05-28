package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;

/** Raw request for TxnNiaCheckWebService compatibility endpoint. */
public record TxnNiaCheckCompatRequest(
        @NotBlank String dateOfBirth,
        @NotBlank String flightDate,
        @NotBlank String flightNo,
        @NotBlank String gender,
        @NotBlank String immigrateType,
        @NotBlank String nationality,
        String passengerChnName,
        @NotBlank String passengerEnName,
        @NotBlank String passportNo,
        String permitNo,
        String personId,
        @NotBlank String portNo,
        String txn
) {
}
