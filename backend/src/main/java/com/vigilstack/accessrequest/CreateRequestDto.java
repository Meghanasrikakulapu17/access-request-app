package com.vigilstack.accessrequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Body of POST /api/requests. The @NotBlank / @NotNull rules are checked automatically by @Valid. */
public record CreateRequestDto(
        @NotBlank(message = "name is required") String requesterName,
        @NotNull(message = "system is required") AccessSystem system,
        @NotBlank(message = "reason is required") String reason) { }
