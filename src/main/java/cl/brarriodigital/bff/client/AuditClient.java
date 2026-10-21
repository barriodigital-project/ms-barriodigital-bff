package cl.brarriodigital.bff.client;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import cl.brarriodigital.bff.dto.response.AuditEventResponse;

@Component
public class AuditClient {

    private final RestClient restClient;
    private final DownstreamCallExecutor executor;

    public AuditClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            DownstreamCallExecutor executor,
            @Value("${app.services.audit.base-url}") String baseUrl) {
        this.restClient = builder.clone().baseUrl(baseUrl).build();
        this.executor = executor;
    }

    public List<AuditEventResponse> findTimeline(UUID requestId) {
        return executor.execute("audit", () -> restClient.get()
                .uri("/api/v1/audit/requests/{requestId}/timeline", requestId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }
}
