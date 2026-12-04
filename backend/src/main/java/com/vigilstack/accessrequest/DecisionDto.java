package com.vigilstack.accessrequest;

import jakarta.validation.constraints.NotBlank;

/** Body of approve / reject. "reason" is only required when rejecting (checked in the service). */
public record DecisionDto(
        @NotBlank(message = "manager name is required") String managerName,
        String reason) { }
