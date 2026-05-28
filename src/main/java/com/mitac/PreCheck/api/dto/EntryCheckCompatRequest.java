package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Compatibility payload for APPServer's legacy App2HyWebEntryCheck call.
 * This endpoint is raw pre-check only and never returns ERC.
 * gender: Integer (0=M, 1=F, 2=X) — matches the original Axis EntryCheckReq.gender type.
 */
public record EntryCheckCompatRequest(
        @NotBlank String flightNo,
        @NotBlank String flightDate,
        @NotBlank String mainDocNo,
        @NotBlank String mainDocType,
        String mainDocExpiryDate,
        @NotBlank String nationality,
        @NotBlank String passengerEnName,
        @NotNull Integer gender,
        @NotBlank String dateOfBirth,
        @NotNull Integer passengerType,
        @NotNull Integer immigrationType,
        String departAirport,
        String arriveAirport,
        Integer portNo,
        String systemType,
        Integer terminalId,
        String terminalIp,
        String terminalTime,
        String userId,
        String pnrRecord
) {
}
