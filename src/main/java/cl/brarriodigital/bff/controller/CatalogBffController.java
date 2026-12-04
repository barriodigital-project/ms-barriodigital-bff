package cl.brarriodigital.bff.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import cl.brarriodigital.bff.dto.request.CreateProcedureTypeRequest;
import cl.brarriodigital.bff.dto.request.UpdateProcedureTypeRequest;
import cl.brarriodigital.bff.dto.request.UpdateQuotaRequest;
import cl.brarriodigital.bff.dto.response.AvailabilityResponse;
import cl.brarriodigital.bff.dto.response.ProcedureTypeResponse;
import cl.brarriodigital.bff.service.CatalogBffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/procedure-types")
@RequiredArgsConstructor
@Validated
public class CatalogBffController {

    private final CatalogBffService catalogService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'CITIZEN')")
    public List<ProcedureTypeResponse> findAll() {
        return catalogService.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'CITIZEN')")
    public ProcedureTypeResponse findById(@PathVariable UUID id) {
        return catalogService.findById(id);
    }

    @GetMapping("/{id}/availability")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'CITIZEN')")
    public AvailabilityResponse findAvailability(@PathVariable UUID id) {
        return catalogService.findAvailability(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProcedureTypeResponse> create(
            @Valid @RequestBody CreateProcedureTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProcedureTypeResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProcedureTypeRequest request) {
        return catalogService.update(id, request);
    }

    @PatchMapping("/{id}/quota")
    @PreAuthorize("hasRole('ADMIN')")
    public ProcedureTypeResponse updateQuota(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateQuotaRequest request) {
        return catalogService.updateQuota(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        catalogService.delete(id);
    }
}
