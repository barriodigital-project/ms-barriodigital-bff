package cl.brarriodigital.bff.dto.response;

import java.time.Instant;
import java.util.UUID;

public record RequestResponse(
        UUID id,
        String trackingCode,
        UUID procedureTypeId,
        String citizenId,
        String description,
        String address,
        String status,
        UUID assignedCrewId,
        Instant createdAt,
        Instant updatedAt) {
}
