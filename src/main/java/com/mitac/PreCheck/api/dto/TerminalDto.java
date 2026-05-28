package com.mitac.PreCheck.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TerminalDto(
        @NotNull Integer terminalId,
        @NotBlank String terminalIp,
        @NotBlank String userId
) {
}
