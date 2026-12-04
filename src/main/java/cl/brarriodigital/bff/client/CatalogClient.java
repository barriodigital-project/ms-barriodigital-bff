package cl.brarriodigital.bff.client;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import cl.brarriodigital.bff.dto.request.CreateProcedureTypeRequest;
import cl.brarriodigital.bff.dto.request.UpdateProcedureTypeRequest;
import cl.brarriodigital.bff.dto.request.UpdateQuotaRequest;
import cl.brarriodigital.bff.dto.response.AvailabilityResponse;
import cl.brarriodigital.bff.dto.response.ProcedureTypeResponse;

@Component
public class CatalogClient {

    private final RestClient restClient;
    private final DownstreamCallExecutor executor;

    public CatalogClient(
            RestClient.Builder builder,
            DownstreamCallExecutor executor,
            @Value("${app.services.catalog.base-url}") String baseUrl) {
        this.restClient = builder.clone().baseUrl(baseUrl).build();
        this.executor = executor;
    }

    public List<ProcedureTypeResponse> findAll() {
        return executor.execute("catalog", () -> restClient.get()
                .uri("/api/v1/procedure-types")
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }

    public ProcedureTypeResponse findById(UUID id) {
        return executor.execute("catalog", () -> restClient.get()
                .uri("/api/v1/procedure-types/{id}", id)
                .retrieve()
                .body(ProcedureTypeResponse.class));
    }

    public ProcedureTypeResponse create(CreateProcedureTypeRequest request) {
        return executor.execute("catalog", () -> restClient.post()
                .uri("/api/v1/procedure-types")
                .body(request)
                .retrieve()
                .body(ProcedureTypeResponse.class));
    }

    public ProcedureTypeResponse update(UUID id, UpdateProcedureTypeRequest request) {
        return executor.execute("catalog", () -> restClient.put()
                .uri("/api/v1/procedure-types/{id}", id)
                .body(request)
                .retrieve()
                .body(ProcedureTypeResponse.class));
    }

    public AvailabilityResponse findAvailability(UUID id) {
        return executor.execute("catalog", () -> restClient.get()
                .uri("/api/v1/procedure-types/{id}/availability", id)
                .retrieve()
                .body(AvailabilityResponse.class));
    }

    public ProcedureTypeResponse updateQuota(UUID id, UpdateQuotaRequest request) {
        return executor.execute("catalog", () -> restClient.patch()
                .uri("/api/v1/procedure-types/{id}/quota", id)
                .body(request)
                .retrieve()
                .body(ProcedureTypeResponse.class));
    }

    public void delete(UUID id) {
        executor.execute("catalog", () -> restClient.delete()
                .uri("/api/v1/procedure-types/{id}", id)
                .retrieve()
                .toBodilessEntity());
    }
}
