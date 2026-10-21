package cl.brarriodigital.bff.dto.response;

import java.time.Instant;
import java.util.UUID;

public record CrewAssignmentResponse(
        UUID id,
        UUID requestId,
        UUID crewId,
        Instant scheduledAt,
        String status) {
}
