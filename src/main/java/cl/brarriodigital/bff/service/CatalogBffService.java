package cl.brarriodigital.bff.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import cl.brarriodigital.bff.client.CatalogClient;
import cl.brarriodigital.bff.dto.request.CreateProcedureTypeRequest;
import cl.brarriodigital.bff.dto.request.UpdateProcedureTypeRequest;
import cl.brarriodigital.bff.dto.request.UpdateQuotaRequest;
import cl.brarriodigital.bff.dto.response.AvailabilityResponse;
import cl.brarriodigital.bff.dto.response.ProcedureTypeResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogBffService {

    private final CatalogClient catalogClient;

    public List<ProcedureTypeResponse> findAll() {
        return catalogClient.findAll();
    }

    public ProcedureTypeResponse findById(UUID id) {
        return catalogClient.findById(id);
    }

    public ProcedureTypeResponse create(CreateProcedureTypeRequest request) {
        return catalogClient.create(request);
    }

    public ProcedureTypeResponse update(UUID id, UpdateProcedureTypeRequest request) {
        return catalogClient.update(id, request);
    }

    public AvailabilityResponse findAvailability(UUID id) {
        return catalogClient.findAvailability(id);
    }

    public ProcedureTypeResponse updateQuota(UUID id, UpdateQuotaRequest request) {
        return catalogClient.updateQuota(id, request);
    }

    public void delete(UUID id) {
        catalogClient.delete(id);
    }
}
