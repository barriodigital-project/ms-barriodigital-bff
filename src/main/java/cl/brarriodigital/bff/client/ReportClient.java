package cl.brarriodigital.bff.client;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import cl.brarriodigital.bff.dto.response.KpiResponse;
import cl.brarriodigital.bff.dto.response.ProcedureTypeReportResponse;
import cl.brarriodigital.bff.dto.response.RequestsByStatusResponse;

@Component
public class ReportClient {

    private final RestClient restClient;
    private final DownstreamCallExecutor executor;

    public ReportClient(
            @Qualifier("loadBalancedRestClientBuilder") RestClient.Builder builder,
            DownstreamCallExecutor executor,
            @Value("${app.services.report.base-url}") String baseUrl) {
        this.restClient = builder.clone().baseUrl(baseUrl).build();
        this.executor = executor;
    }

    public KpiResponse findKpis() {
        return executor.execute("report", () -> restClient.get()
                .uri("/api/v1/reports/kpis")
                .retrieve()
                .body(KpiResponse.class));
    }

    public List<RequestsByStatusResponse> findRequestsByStatus() {
        return executor.execute("report", () -> restClient.get()
                .uri("/api/v1/reports/requests-by-status")
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }

    public List<ProcedureTypeReportResponse> findTopProcedureTypes() {
        return executor.execute("report", () -> restClient.get()
                .uri("/api/v1/reports/top-procedure-types")
                .retrieve()
                .body(new ParameterizedTypeReference<>() { }));
    }
}
