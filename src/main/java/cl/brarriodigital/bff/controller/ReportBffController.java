package cl.brarriodigital.bff.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.brarriodigital.bff.dto.response.KpiResponse;
import cl.brarriodigital.bff.dto.response.ProcedureTypeReportResponse;
import cl.brarriodigital.bff.dto.response.RequestsByStatusResponse;
import cl.brarriodigital.bff.service.ReportBffService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportBffController {

    private final ReportBffService reportService;

    @GetMapping("/kpis")
    @PreAuthorize("hasRole('ADMIN')")
    public KpiResponse findKpis() {
        return reportService.findKpis();
    }

    @GetMapping("/requests-by-status")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RequestsByStatusResponse> findRequestsByStatus() {
        return reportService.findRequestsByStatus();
    }

    @GetMapping("/top-procedure-types")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ProcedureTypeReportResponse> findTopProcedureTypes() {
        return reportService.findTopProcedureTypes();
    }
}
