package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PassengerDto(
        @NotBlank String mainDocNo,
        @NotBlank String mainDocType,
        String mainDocExpiryDate,
        @NotBlank String nationality,
        @NotBlank String gender,
        @NotBlank String dateOfBirth,
        @NotBlank String firstName,
        String middleName,
        @NotBlank String lastName,
        String abo,
        String avf
) {
}
