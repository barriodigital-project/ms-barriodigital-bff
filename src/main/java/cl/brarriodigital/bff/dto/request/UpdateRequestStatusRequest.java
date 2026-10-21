package cl.brarriodigital.bff.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateRequestStatusRequest(@NotNull RequestStatus status) {
}
