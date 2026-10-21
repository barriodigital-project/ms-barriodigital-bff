package cl.brarriodigital.bff.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import cl.brarriodigital.bff.client.CrewsClient;
import cl.brarriodigital.bff.dto.request.CreateCrewAssignmentRequest;
import cl.brarriodigital.bff.dto.request.CreateCrewRequest;
import cl.brarriodigital.bff.dto.response.CrewAssignmentResponse;
import cl.brarriodigital.bff.dto.response.CrewResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CrewsBffService {

    private final CrewsClient crewsClient;

    public List<CrewResponse> findAll() {
        return crewsClient.findAll();
    }

    public CrewResponse create(CreateCrewRequest request) {
        return crewsClient.create(request);
    }

    public List<CrewAssignmentResponse> findAssignments(UUID requestId, UUID crewId) {
        return crewsClient.findAssignments(requestId, crewId);
    }

    public CrewAssignmentResponse createAssignment(CreateCrewAssignmentRequest request) {
        return crewsClient.createAssignment(request);
    }
}
