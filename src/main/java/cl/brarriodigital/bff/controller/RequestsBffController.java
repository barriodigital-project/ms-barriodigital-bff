package cl.brarriodigital.bff.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.brarriodigital.bff.dto.request.CreateRequestRequest;
import cl.brarriodigital.bff.dto.request.RequestStatus;
import cl.brarriodigital.bff.dto.request.UpdateRequestStatusRequest;
import cl.brarriodigital.bff.dto.response.RequestResponse;
import cl.brarriodigital.bff.service.RequestsBffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Validated
public class RequestsBffController {

    private final RequestsBffService requestsService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public List<RequestResponse> findAll(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) UUID procedureTypeId) {
        return requestsService.findAll(status, procedureTypeId);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CITIZEN')")
    public List<RequestResponse> findMine(@AuthenticationPrincipal Jwt jwt) {
        return requestsService.findMine(jwt.getSubject());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public RequestResponse findById(@PathVariable UUID id) {
        return requestsService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<RequestResponse> create(
            @Valid @RequestBody CreateRequestRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestsService.create(request, jwt.getSubject()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public RequestResponse updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateRequestStatusRequest request) {
        return requestsService.updateStatus(id, request);
    }
}
