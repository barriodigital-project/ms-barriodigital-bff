package cl.brarriodigital.bff.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import cl.brarriodigital.bff.client.AuditClient;
import cl.brarriodigital.bff.dto.response.AuditEventResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditBffService {

    private final AuditClient auditClient;

    public List<AuditEventResponse> findTimeline(UUID requestId) {
        return auditClient.findTimeline(requestId);
    }
}
