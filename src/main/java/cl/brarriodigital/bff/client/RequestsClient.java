package cl.brarriodigital.bff.client;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import cl.brarriodigital.bff.dto.request.CreateRequestRequest;
import cl.brarriodigital.bff.dto.request.UpdateRequestStatusRequest;
import cl.brarriodigital.bff.dto.response.RequestResponse;

@Component
public class RequestsClient {

    private final RestClient restClient;
    private final DownstreamCallExecutor executor;

    public RequestsClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            DownstreamCallExecutor executor,
            @Value("${app.services.requests.base-url}") String baseUrl) {
        this.restClient = builder.clone().baseUrl(baseUrl).build();
        this.executor = executor;
    }

    public List<RequestResponse> findAll(String status, UUID procedureTypeId) {
        return executor.execute("requests", () -> restClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder.path("/api/v1/requests");
                    if (status != null) {
                        uri.queryParam("status", status);
                    }
                    if (procedureTypeId != null) {
                        uri.queryParam("procedureTypeId", procedureTypeId);
                    }
                    return uri.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }

    public List<RequestResponse> findAllMine(String citizenId) {
        return executor.execute("requests", () -> restClient.get()
                .uri("/api/v1/requests/me")
                .header("X-Citizen-Id", citizenId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }

    public RequestResponse findById(UUID id) {
        return executor.execute("requests", () -> restClient.get()
                .uri("/api/v1/requests/{id}", id)
                .retrieve()
                .body(RequestResponse.class));
    }

    public RequestResponse create(CreateRequestRequest request, String citizenId) {
        return executor.execute("requests", () -> restClient.post()
                .uri("/api/v1/requests")
                .header("X-Citizen-Id", citizenId)
                .body(request)
                .retrieve()
                .body(RequestResponse.class));
    }

    public RequestResponse updateStatus(UUID id, UpdateRequestStatusRequest request) {
        return executor.execute("requests", () -> restClient.patch()
                .uri("/api/v1/requests/{id}/status", id)
                .body(request)
                .retrieve()
                .body(RequestResponse.class));
    }
}
