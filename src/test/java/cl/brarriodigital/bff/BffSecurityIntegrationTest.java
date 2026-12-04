package cl.brarriodigital.bff;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.brarriodigital.bff.dto.response.KpiResponse;
import cl.brarriodigital.bff.service.CatalogBffService;
import cl.brarriodigital.bff.service.RequestsBffService;
import cl.brarriodigital.bff.service.ReportBffService;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false",
        "spring.cloud.discovery.enabled=false"
})
@AutoConfigureMockMvc
class BffSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReportBffService reportService;

    @MockitoBean
    private RequestsBffService requestsService;

    @MockitoBean
    private CatalogBffService catalogService;

    @Test
    void rejectsRequestsWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/reports/kpis"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void permitsAdminOnReports() throws Exception {
        when(reportService.findKpis()).thenReturn(new KpiResponse(0, 0, 0, 0, 0, 0, 0));

        mockMvc.perform(get("/api/v1/reports/kpis")
                        .with(jwt().authorities(() -> "ROLE_ADMIN"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void forbidsCitizenOnReports() throws Exception {
        mockMvc.perform(get("/api/v1/reports/kpis")
                        .with(jwt().authorities(() -> "ROLE_CITIZEN")))
                .andExpect(status().isForbidden());
    }

    @Test
    void permitsAdminToDeleteProcedureType() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/procedure-types/{id}", id)
                        .with(jwt().authorities(() -> "ROLE_ADMIN")))
                .andExpect(status().isNoContent());

        verify(catalogService).delete(id);
    }

    @Test
    void forbidsCitizenFromDeletingProcedureType() throws Exception {
        mockMvc.perform(delete("/api/v1/procedure-types/{id}", UUID.randomUUID())
                        .with(jwt().authorities(() -> "ROLE_CITIZEN")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(catalogService);
    }

    @Test
    void forwardsAuthenticatedCitizenSubjectToMyRequestsService() throws Exception {
        when(requestsService.findMine("citizen-sub")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/requests/me")
                        .with(jwt()
                                .jwt(token -> token.subject("citizen-sub"))
                                .authorities(() -> "ROLE_CITIZEN")))
                .andExpect(status().isOk());

        verify(requestsService).findMine("citizen-sub");
    }

    @Test
    void rejectsRequestFieldsExceedingRequestsLimits() throws Exception {
        String procedureTypeId = UUID.randomUUID().toString();
        String tooLongDescription = "x".repeat(2001);
        String tooLongAddress = "x".repeat(501);

        mockMvc.perform(post("/api/v1/requests")
                        .with(jwt()
                                .jwt(token -> token.subject("citizen-sub"))
                                .authorities(() -> "ROLE_CITIZEN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"procedureTypeId":"%s","description":"%s","address":"Address"}
                                """.formatted(procedureTypeId, tooLongDescription)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/requests")
                        .with(jwt()
                                .jwt(token -> token.subject("citizen-sub"))
                                .authorities(() -> "ROLE_CITIZEN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"procedureTypeId":"%s","description":"Description","address":"%s"}
                                """.formatted(procedureTypeId, tooLongAddress)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(requestsService);
    }
}
