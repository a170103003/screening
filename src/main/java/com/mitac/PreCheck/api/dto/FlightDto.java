package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;

public record FlightDto(
        @NotBlank String flightNo,
        @NotBlank String departLoc,
        @NotBlank String arriveLoc,
        @NotBlank String flightDateTime
) {
}
