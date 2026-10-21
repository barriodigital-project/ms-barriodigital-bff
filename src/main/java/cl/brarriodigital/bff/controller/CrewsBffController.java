package cl.brarriodigital.bff.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.brarriodigital.bff.dto.request.CreateCrewAssignmentRequest;
import cl.brarriodigital.bff.dto.request.CreateCrewRequest;
import cl.brarriodigital.bff.dto.response.CrewAssignmentResponse;
import cl.brarriodigital.bff.dto.response.CrewResponse;
import cl.brarriodigital.bff.service.CrewsBffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Validated
public class CrewsBffController {

    private final CrewsBffService crewsService;

    @GetMapping("/api/v1/crews")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public List<CrewResponse> findAll() {
        return crewsService.findAll();
    }

    @PostMapping("/api/v1/crews")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CrewResponse> create(@Valid @RequestBody CreateCrewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(crewsService.create(request));
    }

    @GetMapping("/api/v1/crew-assignments")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public List<CrewAssignmentResponse> findAssignments(
            @RequestParam(required = false) UUID requestId,
            @RequestParam(required = false) UUID crewId) {
        return crewsService.findAssignments(requestId, crewId);
    }

    @PostMapping("/api/v1/crew-assignments")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<CrewAssignmentResponse> createAssignment(
            @Valid @RequestBody CreateCrewAssignmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(crewsService.createAssignment(request));
    }
}
