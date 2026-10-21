package cl.brarriodigital.bff.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateProcedureTypeRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotNull @PositiveOrZero Integer dailyQuota,
        List<String> requirements) {
}
