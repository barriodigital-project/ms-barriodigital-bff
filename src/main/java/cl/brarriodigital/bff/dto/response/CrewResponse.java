package cl.brarriodigital.bff.dto.response;

import java.util.UUID;

public record CrewResponse(UUID id, String name, boolean available) {
}
