package cl.brarriodigital.bff.client;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import cl.brarriodigital.bff.dto.request.CreateCrewAssignmentRequest;
import cl.brarriodigital.bff.dto.request.CreateCrewRequest;
import cl.brarriodigital.bff.dto.response.CrewAssignmentResponse;
import cl.brarriodigital.bff.dto.response.CrewResponse;

@Component
public class CrewsClient {

    private final RestClient restClient;
    private final DownstreamCallExecutor executor;

    public CrewsClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            DownstreamCallExecutor executor,
            @Value("${app.services.crews.base-url}") String baseUrl) {
        this.restClient = builder.clone().baseUrl(baseUrl).build();
        this.executor = executor;
    }

    public List<CrewResponse> findAll() {
        return executor.execute("crews", () -> restClient.get()
                .uri("/api/v1/crews")
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }

    public CrewResponse create(CreateCrewRequest request) {
        return executor.execute("crews", () -> restClient.post()
                .uri("/api/v1/crews")
                .body(request)
                .retrieve()
                .body(CrewResponse.class));
    }

    public List<CrewAssignmentResponse> findAssignments(UUID requestId, UUID crewId) {
        return executor.execute("crews", () -> restClient.get()
                .uri(uriBuilder -> {
                    var uri = uriBuilder.path("/api/v1/crew-assignments");
                    if (requestId != null) {
                        uri.queryParam("requestId", requestId);
                    }
                    if (crewId != null) {
                        uri.queryParam("crewId", crewId);
                    }
                    return uri.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }

    public CrewAssignmentResponse createAssignment(CreateCrewAssignmentRequest request) {
        return executor.execute("crews", () -> restClient.post()
                .uri("/api/v1/crew-assignments")
                .body(request)
                .retrieve()
                .body(CrewAssignmentResponse.class));
    }
}
