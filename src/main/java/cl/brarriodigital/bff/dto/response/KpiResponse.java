package cl.brarriodigital.bff.dto.response;

public record KpiResponse(
        long totalRequests,
        long ingresados,
        long admitidos,
        long enGestion,
        long enTerreno,
        long resueltos,
        long rechazados) {
}
