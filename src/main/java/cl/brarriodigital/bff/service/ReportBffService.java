package cl.brarriodigital.bff.service;

import java.util.List;

import org.springframework.stereotype.Service;

import cl.brarriodigital.bff.client.ReportClient;
import cl.brarriodigital.bff.dto.response.KpiResponse;
import cl.brarriodigital.bff.dto.response.ProcedureTypeReportResponse;
import cl.brarriodigital.bff.dto.response.RequestsByStatusResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportBffService {

    private final ReportClient reportClient;

    public KpiResponse findKpis() {
        return reportClient.findKpis();
    }

    public List<RequestsByStatusResponse> findRequestsByStatus() {
        return reportClient.findRequestsByStatus();
    }

    public List<ProcedureTypeReportResponse> findTopProcedureTypes() {
        return reportClient.findTopProcedureTypes();
    }
}
