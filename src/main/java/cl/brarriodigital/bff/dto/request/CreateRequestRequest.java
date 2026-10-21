package cl.brarriodigital.bff.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateRequestRequest(
        @NotNull UUID procedureTypeId,
        @NotBlank String description,
        @NotBlank String address) {
}
