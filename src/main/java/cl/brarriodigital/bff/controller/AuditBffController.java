package cl.brarriodigital.bff.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.brarriodigital.bff.dto.response.AuditEventResponse;
import cl.brarriodigital.bff.service.AuditBffService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/audit/requests")
@RequiredArgsConstructor
public class AuditBffController {

    private final AuditBffService auditService;

    @GetMapping("/{requestId}/timeline")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    public List<AuditEventResponse> findTimeline(@PathVariable UUID requestId) {
        return auditService.findTimeline(requestId);
    }
}
