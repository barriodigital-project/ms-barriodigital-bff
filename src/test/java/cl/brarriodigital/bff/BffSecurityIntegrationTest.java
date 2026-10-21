package cl.brarriodigital.bff;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import cl.brarriodigital.bff.dto.response.KpiResponse;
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
}
