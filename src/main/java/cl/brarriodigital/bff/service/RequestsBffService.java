package cl.brarriodigital.bff.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import cl.brarriodigital.bff.client.RequestsClient;
import cl.brarriodigital.bff.dto.request.CreateRequestRequest;
import cl.brarriodigital.bff.dto.request.RequestStatus;
import cl.brarriodigital.bff.dto.request.UpdateRequestStatusRequest;
import cl.brarriodigital.bff.dto.response.RequestResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RequestsBffService {

    private final RequestsClient requestsClient;

    public List<RequestResponse> findAll(RequestStatus status, UUID procedureTypeId) {
        return requestsClient.findAll(status == null ? null : status.name(), procedureTypeId);
    }

    public List<RequestResponse> findMine(String citizenId) {
        return requestsClient.findAllMine(citizenId);
    }

    public RequestResponse findById(UUID id) {
        return requestsClient.findById(id);
    }

    public RequestResponse create(CreateRequestRequest request, String citizenId) {
        return requestsClient.create(request, citizenId);
    }

    public RequestResponse updateStatus(UUID id, UpdateRequestStatusRequest request) {
        return requestsClient.updateStatus(id, request);
    }
}
