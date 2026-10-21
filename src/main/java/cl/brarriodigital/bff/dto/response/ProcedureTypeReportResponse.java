package cl.brarriodigital.bff.dto.response;

import java.util.UUID;

public record ProcedureTypeReportResponse(UUID procedureTypeId, long total) {
}
